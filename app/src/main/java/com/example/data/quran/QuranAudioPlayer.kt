package com.example.data.quran

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

@Stable
class QuranAudioPlayerController(
    private val appContext: Context? = null,
    private val onAyahChangedProvider: () -> ((Int) -> Unit)
) {
    var status by mutableStateOf(AudioPlaybackStatus.IDLE)
        internal set
    var currentSurahNumber by mutableStateOf<Int?>(null)
        internal set
    var currentAyahNumber by mutableStateOf<Int?>(null)
        internal set
    var totalAyahsInSurah by mutableIntStateOf(0)
        internal set
    var activeReciter by mutableStateOf(QuranReciter.ISLAM_SOBHI)
        internal set
    var playbackReciter by mutableStateOf(QuranReciter.ISLAM_SOBHI)
        internal set
    var isFullSurahPlayback by mutableStateOf(false)
        internal set
    var isSingleAyahPlayback by mutableStateOf(false)
        internal set
    var playbackSpeed by mutableFloatStateOf(1.0f)
        internal set
    var repeatAyahEnabled by mutableStateOf(false)
        internal set

    private var rangeEndAyah: Int? = null
    private var mediaController: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var fallbackExoPlayer: ExoPlayer? = null
    private var attachedPlayer: Player? = null
    private var playerListener: Player.Listener? = null
    private var pendingMediaItem: MediaItem? = null
    private var isServiceConnecting = false
    private var isDetached = false
    private var stoppedBeforeConnect = false

    init {
        if (QuranMediaService.isServiceRunning) {
            connectToMediaServiceIfNeeded()
        }
    }

    private fun connectToMediaServiceIfNeeded() {
        val ctx = appContext ?: return
        if (mediaController != null || isServiceConnecting) return
        isDetached = false
        isServiceConnecting = true
        try {
            val token = SessionToken(ctx, ComponentName(ctx, QuranMediaService::class.java))
            val future = MediaController.Builder(ctx, token).buildAsync()
            controllerFuture = future
            future.addListener(
                {
                    isServiceConnecting = false
                    val controller = try {
                        future.get()
                    } catch (_: Exception) {
                        null
                    }
                    if (isDetached || controllerFuture !== future) {
                        if (controller != null) {
                            runCatching { controller.release() }
                        }
                        return@addListener
                    }
                    if (controller != null) {
                        onMediaControllerReady(controller)
                    } else {
                        flushPendingWithFallback()
                    }
                },
                ContextCompat.getMainExecutor(ctx)
            )
        } catch (_: Exception) {
            isServiceConnecting = false
        }
    }

    private fun onMediaControllerReady(controller: MediaController) {
        fallbackExoPlayer?.let { local ->
            try {
                playerListener?.let { local.removeListener(it) }
                local.stop()
                local.release()
            } catch (_: Exception) {
            }
            fallbackExoPlayer = null
        }

        mediaController = controller
        val listener = ensureListener()
        if (attachedPlayer !== controller) {
            attachedPlayer?.removeListener(listener)
            controller.addListener(listener)
            attachedPlayer = controller
        }

        val pending = pendingMediaItem
        pendingMediaItem = null
        if (pending != null) {
            stoppedBeforeConnect = false
            startMediaItemOnPlayer(controller, pending)
        } else if (stoppedBeforeConnect) {
            stoppedBeforeConnect = false
            runCatching {
                controller.stop()
                controller.clearMediaItems()
            }
        } else {
            syncStateFromConnectedPlayer(controller)
        }
    }

    private fun syncStateFromConnectedPlayer(player: Player) {
        val item = player.currentMediaItem ?: return
        val extras = item.mediaMetadata.extras ?: return
        val surahNum = extras.getInt(QuranMediaService.EXTRA_SURAH_NUMBER, 0)
        val ayahNum = extras.getInt(QuranMediaService.EXTRA_AYAH_NUMBER, 0)
        val total = extras.getInt(QuranMediaService.EXTRA_TOTAL_AYAHS, 0)
        val isFull = extras.getBoolean(QuranMediaService.EXTRA_IS_FULL_SURAH, false)
        val isSingle = extras.getBoolean(EXTRA_SINGLE_AYAH_MODE, false)
        val reciterId = extras.getString(QuranMediaService.EXTRA_RECITER_ID)
        val playbackReciterId = extras.getString(EXTRA_PLAYBACK_RECITER_ID)
        if (surahNum in 1..114 && ayahNum >= 1) {
            currentSurahNumber = surahNum
            currentAyahNumber = ayahNum
            totalAyahsInSurah = total.coerceAtLeast(1)
            isFullSurahPlayback = isFull
            isSingleAyahPlayback = isSingle
            playbackSpeed = player.playbackParameters.speed.coerceIn(0.5f, 2.0f)
            if (!reciterId.isNullOrBlank()) {
                activeReciter = QuranReciter.fromId(reciterId)
            }
            playbackReciter = if (!playbackReciterId.isNullOrBlank()) {
                QuranReciter.fromId(playbackReciterId)
            } else {
                activeReciter
            }
            status = when {
                player.playbackState == Player.STATE_BUFFERING -> AudioPlaybackStatus.BUFFERING
                player.isPlaying || player.playWhenReady -> AudioPlaybackStatus.PLAYING
                player.playbackState == Player.STATE_READY -> AudioPlaybackStatus.PAUSED
                else -> AudioPlaybackStatus.IDLE
            }
        }
    }

    private fun flushPendingWithFallback() {
        val pending = pendingMediaItem ?: return
        val player = ensureFallbackExoPlayer() ?: run {
            status = AudioPlaybackStatus.ERROR
            return
        }
        pendingMediaItem = null
        startMediaItemOnPlayer(player, pending)
    }

    private fun ensureListener(): Player.Listener {
        playerListener?.let { return it }
        return object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val active = activePlayer()
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        if (status != AudioPlaybackStatus.PAUSED && status != AudioPlaybackStatus.IDLE) {
                            status = AudioPlaybackStatus.BUFFERING
                        }
                    }
                    Player.STATE_READY -> {
                        if (active?.playWhenReady == true) {
                            status = AudioPlaybackStatus.PLAYING
                        }
                    }
                    Player.STATE_ENDED -> handleAyahCompleted()
                    Player.STATE_IDLE -> {
                        if (active?.currentMediaItem == null && status != AudioPlaybackStatus.ERROR) {
                            status = AudioPlaybackStatus.IDLE
                        }
                    }
                }
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                val active = activePlayer()
                if (!playWhenReady && active?.playbackState == Player.STATE_READY && status == AudioPlaybackStatus.PLAYING) {
                    status = AudioPlaybackStatus.PAUSED
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    status = AudioPlaybackStatus.PLAYING
                } else if (status == AudioPlaybackStatus.PLAYING) {
                    if (activePlayer()?.playbackState == Player.STATE_READY) {
                        status = AudioPlaybackStatus.PAUSED
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                status = AudioPlaybackStatus.ERROR
            }
        }.also { playerListener = it }
    }

    @OptIn(UnstableApi::class)
    private fun ensureFallbackExoPlayer(): ExoPlayer? {
        fallbackExoPlayer?.let { return it }
        val ctx = appContext ?: return null
        return try {
            val listener = ensureListener()
            QuranAudioHelper.buildConfiguredExoPlayer(ctx).apply {
                addListener(listener)
                attachedPlayer = this
            }.also { created ->
                fallbackExoPlayer = created
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun activePlayer(): Player? = mediaController ?: fallbackExoPlayer

    fun setReciter(reciter: QuranReciter) {
        if (activeReciter == reciter) return
        val wasPlaying = status == AudioPlaybackStatus.PLAYING || status == AudioPlaybackStatus.BUFFERING
        val wasSingleAyah = isSingleAyahPlayback
        val prevSurah = currentSurahNumber
        val prevAyah = currentAyahNumber
        val prevTotal = totalAyahsInSurah
        val prevEnd = rangeEndAyah
        activeReciter = reciter
        if (status == AudioPlaybackStatus.IDLE) {
            playbackReciter = reciter
        }
        if (wasPlaying && prevSurah != null && prevAyah != null && prevTotal > 0) {
            if (wasSingleAyah) {
                playSingleAyah(prevSurah, prevAyah, prevTotal)
            } else {
                playAyah(prevSurah, prevAyah, prevTotal, prevEnd)
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        playbackSpeed = clamped
        try {
            activePlayer()?.setPlaybackSpeed(clamped)
        } catch (_: Exception) {
        }
    }

    fun cyclePlaybackSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val idx = speeds.indexOfFirst { kotlin.math.abs(it - playbackSpeed) < 0.05f }
        setPlaybackSpeed(speeds[(idx + 1) % speeds.size])
    }

    fun toggleRepeatAyah() {
        repeatAyahEnabled = !repeatAyahEnabled
    }

    private fun handleAyahCompleted() {
        val surah = currentSurahNumber ?: return
        val ayah = currentAyahNumber ?: return
        if (isSingleAyahPlayback) {
            if (repeatAyahEnabled) playSingleAyah(surah, ayah, totalAyahsInSurah) else stop()
            return
        }
        if (repeatAyahEnabled && !isFullSurahPlayback) {
            playAyah(surah, ayah, totalAyahsInSurah, rangeEndAyah)
            return
        }
        if (isFullSurahPlayback) {
            if (repeatAyahEnabled) playFullSurah(surah, totalAyahsInSurah) else stop()
            return
        }
        val limit = (rangeEndAyah ?: totalAyahsInSurah).coerceAtMost(totalAyahsInSurah)
        if (ayah < limit) {
            playAyah(surah, ayah + 1, totalAyahsInSurah, rangeEndAyah)
        } else {
            stop()
        }
    }

    fun playAyahRange(
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        totalAyahs: Int = endAyah
    ) {
        val safeTotal = totalAyahs.coerceAtLeast(endAyah).coerceAtLeast(1)
        val safeEnd = endAyah.coerceIn(1, safeTotal)
        val safeStart = startAyah.coerceIn(1, safeEnd)
        startPlaybackInternal(
            surahNumber = surahNumber,
            ayahNumber = safeStart,
            totalAyahs = safeTotal,
            endAyahLimit = safeEnd,
            singleAyahOnly = (safeStart == safeEnd),
            forceFullSurahStream = false
        )
    }

    /**
     * Plays ONLY the specified Ayah and stops upon completion (or repeats it if repeatAyahEnabled is true).
     */
    fun playSingleAyah(
        surahNumber: Int,
        ayahNumber: Int,
        totalAyahs: Int
    ) {
        val safeTotal = totalAyahs.coerceAtLeast(1)
        val safeAyah = ayahNumber.coerceIn(1, safeTotal)
        startPlaybackInternal(
            surahNumber = surahNumber,
            ayahNumber = safeAyah,
            totalAyahs = safeTotal,
            endAyahLimit = safeAyah,
            singleAyahOnly = true,
            forceFullSurahStream = false
        )
    }

    /**
     * Plays the entire Surah from Ayah 1 using the user's selected reciter (or downloaded Surah audio).
     */
    fun playFullSurah(
        surahNumber: Int,
        totalAyahs: Int
    ) {
        startPlaybackInternal(
            surahNumber = surahNumber,
            ayahNumber = 1,
            totalAyahs = totalAyahs,
            endAyahLimit = null,
            singleAyahOnly = false,
            forceFullSurahStream = true
        )
    }

    fun toggleSingleAyah(
        surahNumber: Int,
        ayahNumber: Int,
        totalAyahs: Int
    ) {
        val safeTotal = totalAyahs.coerceAtLeast(1)
        val safeAyah = ayahNumber.coerceIn(1, safeTotal)
        val player = activePlayer()
        val isSameAyah = currentSurahNumber == surahNumber &&
            currentAyahNumber == safeAyah &&
            !isFullSurahPlayback
        when {
            isSameAyah &&
                (status == AudioPlaybackStatus.PLAYING || status == AudioPlaybackStatus.BUFFERING) &&
                player != null -> {
                try {
                    player.pause()
                    status = AudioPlaybackStatus.PAUSED
                } catch (_: Exception) {
                    stop()
                }
            }
            isSameAyah &&
                status == AudioPlaybackStatus.PAUSED &&
                isSingleAyahPlayback &&
                player != null -> {
                try {
                    player.play()
                    status = AudioPlaybackStatus.PLAYING
                } catch (_: Exception) {
                    playSingleAyah(surahNumber, safeAyah, safeTotal)
                }
            }
            else -> playSingleAyah(surahNumber, safeAyah, safeTotal)
        }
    }

    private fun startMediaItemOnPlayer(player: Player, mediaItem: MediaItem) {
        try {
            player.setMediaItem(mediaItem)
            player.setPlaybackSpeed(playbackSpeed)
            player.prepare()
            player.playWhenReady = true
            player.play()
        } catch (_: Exception) {
            status = AudioPlaybackStatus.ERROR
        }
    }

    fun playAyah(
        surahNumber: Int,
        ayahNumber: Int,
        totalAyahs: Int,
        endAyahLimit: Int? = null
    ) {
        startPlaybackInternal(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            totalAyahs = totalAyahs,
            endAyahLimit = endAyahLimit,
            singleAyahOnly = false,
            forceFullSurahStream = false
        )
    }

    internal fun resolvePlaybackPlan(
        surahNumber: Int,
        ayahNumber: Int,
        totalAyahs: Int,
        endAyahLimit: Int? = null,
        singleAyahOnly: Boolean = false,
        forceFullSurahStream: Boolean = false
    ): ResolvedAudioPlan {
        val safeTotal = totalAyahs.coerceAtLeast(1)
        val safeAyah = ayahNumber.coerceIn(1, safeTotal)
        val clampedEnd = if (singleAyahOnly) safeAyah else endAyahLimit?.coerceIn(safeAyah, safeTotal)
        val requiresVerseAccurateSource = singleAyahOnly || safeAyah > 1 || clampedEnd != null

        val localFullSurah = if (!requiresVerseAccurateSource || forceFullSurahStream) {
            appContext?.let {
                QuranAudioHelper.getLocalFullSurahFile(it, activeReciter, surahNumber)
            }?.takeIf { it.exists() && it.length() > 100L }
        } else {
            null
        }

        val effectiveReciter = activeReciter
        val localAyah = if (localFullSurah == null && effectiveReciter.ayahBaseUrl != null) {
            appContext?.let {
                QuranAudioHelper.getLocalAyahAudioFile(it, effectiveReciter, surahNumber, safeAyah)
            }?.takeIf { it.exists() && it.length() > 100L }
        } else {
            null
        }

        val mediaUri: Uri
        val fullSurahFlag: Boolean
        when {
            localFullSurah != null -> {
                fullSurahFlag = true
                mediaUri = Uri.fromFile(localFullSurah)
            }
            forceFullSurahStream -> {
                fullSurahFlag = true
                mediaUri = Uri.parse(QuranAudioHelper.buildSurahAudioUrl(surahNumber, effectiveReciter, appContext))
            }
            localAyah != null -> {
                fullSurahFlag = false
                mediaUri = Uri.fromFile(localAyah)
            }
            effectiveReciter.ayahBaseUrl != null -> {
                fullSurahFlag = false
                mediaUri = Uri.parse(QuranAudioHelper.buildAyahAudioUrl(surahNumber, safeAyah, effectiveReciter))
            }
            else -> {
                fullSurahFlag = true
                mediaUri = Uri.parse(QuranAudioHelper.buildSurahAudioUrl(surahNumber, effectiveReciter, appContext))
            }
        }

        return ResolvedAudioPlan(
            surahNumber = surahNumber,
            ayahNumber = safeAyah,
            totalAyahs = safeTotal,
            endAyahLimit = clampedEnd,
            isSingleAyah = singleAyahOnly,
            isFullSurah = fullSurahFlag,
            effectiveReciter = effectiveReciter,
            mediaUri = mediaUri
        )
    }

    private fun startPlaybackInternal(
        surahNumber: Int,
        ayahNumber: Int,
        totalAyahs: Int,
        endAyahLimit: Int?,
        singleAyahOnly: Boolean,
        forceFullSurahStream: Boolean
    ) {
        val plan = resolvePlaybackPlan(
            surahNumber, ayahNumber, totalAyahs, endAyahLimit, singleAyahOnly, forceFullSurahStream
        )
        isDetached = false
        stoppedBeforeConnect = false
        rangeEndAyah = plan.endAyahLimit
        isSingleAyahPlayback = plan.isSingleAyah
        isFullSurahPlayback = plan.isFullSurah
        playbackReciter = plan.effectiveReciter

        currentSurahNumber = plan.surahNumber
        currentAyahNumber = plan.ayahNumber
        totalAyahsInSurah = plan.totalAyahs
        status = AudioPlaybackStatus.BUFFERING
        onAyahChangedProvider().invoke(plan.ayahNumber)

        val richItem = buildRichQuranMediaItem(
            appContext = appContext,
            uri = plan.mediaUri,
            surahNumber = plan.surahNumber,
            ayahNumber = plan.ayahNumber,
            totalAyahs = plan.totalAyahs,
            isFullSurah = plan.isFullSurah,
            isSingleAyah = plan.isSingleAyah,
            activeReciter = activeReciter,
            effectiveReciter = plan.effectiveReciter
        )

        val controller = mediaController
        if (controller != null) {
            startMediaItemOnPlayer(controller, richItem)
            return
        }

        connectToMediaServiceIfNeeded()
        if (isServiceConnecting) {
            pendingMediaItem = richItem
        } else {
            val player = ensureFallbackExoPlayer()
            if (player == null) {
                status = AudioPlaybackStatus.ERROR
                return
            }
            startMediaItemOnPlayer(player, richItem)
        }
    }

    fun togglePlayPause(
        surahNumber: Int,
        defaultStartAyah: Int = 1,
        totalAyahs: Int
    ) {
        val player = activePlayer()
        when {
            (status == AudioPlaybackStatus.PLAYING || status == AudioPlaybackStatus.BUFFERING) &&
                currentSurahNumber == surahNumber &&
                player != null -> {
                try {
                    player.pause()
                    status = AudioPlaybackStatus.PAUSED
                } catch (_: Exception) {
                    stop()
                }
            }
            status == AudioPlaybackStatus.PAUSED &&
                currentSurahNumber == surahNumber &&
                player != null -> {
                try {
                    player.play()
                    status = AudioPlaybackStatus.PLAYING
                } catch (_: Exception) {
                    if (isSingleAyahPlayback) {
                        playSingleAyah(surahNumber, currentAyahNumber ?: defaultStartAyah, totalAyahs)
                    } else {
                        playAyah(surahNumber, currentAyahNumber ?: defaultStartAyah, totalAyahs, rangeEndAyah)
                    }
                }
            }
            else -> {
                val targetAyah = currentAyahNumber
                    ?.takeIf { currentSurahNumber == surahNumber }
                    ?: defaultStartAyah
                playAyah(surahNumber, targetAyah, totalAyahs)
            }
        }
    }

    fun playNext() {
        if (isFullSurahPlayback) return
        val s = currentSurahNumber ?: return
        val a = currentAyahNumber ?: return
        val effectiveEnd = if (isSingleAyahPlayback) null else rangeEndAyah
        val limit = (effectiveEnd ?: totalAyahsInSurah).coerceAtMost(totalAyahsInSurah)
        if (a < limit) {
            playAyah(s, a + 1, totalAyahsInSurah, effectiveEnd)
        } else {
            stop()
        }
    }

    fun playPrevious() {
        if (isFullSurahPlayback) return
        val s = currentSurahNumber ?: return
        val a = currentAyahNumber ?: return
        val effectiveEnd = if (isSingleAyahPlayback) null else rangeEndAyah
        if (a > 1) {
            playAyah(s, a - 1, totalAyahsInSurah, effectiveEnd)
        } else {
            try {
                activePlayer()?.seekTo(0L)
            } catch (_: Exception) {
            }
        }
    }

    fun getSurahDownloadState(surahNumber: Int, totalAyahs: Int): SurahDownloadState =
        ReciterDownloadManager.getSurahState(appContext, activeReciter, surahNumber, totalAyahs)

    fun isSurahDownloaded(surahNumber: Int, totalAyahs: Int): Boolean =
        getSurahDownloadState(surahNumber, totalAyahs).status == SurahDownloadStatus.DOWNLOADED

    fun downloadSurah(surahNumber: Int, totalAyahs: Int, onComplete: (Boolean) -> Unit = {}) {
        val ctx = appContext ?: return
        ReciterDownloadManager.enqueueSurahDownload(ctx, activeReciter, surahNumber, totalAyahs, onComplete)
    }

    fun cancelSurahDownload(surahNumber: Int) {
        ReciterDownloadManager.cancelSurahDownload(appContext, activeReciter, surahNumber)
    }

    fun deleteSurahDownload(surahNumber: Int) {
        ReciterDownloadManager.deleteSurahDownload(appContext, activeReciter, surahNumber)
    }

    fun stop() {
        stoppedBeforeConnect = isServiceConnecting
        pendingMediaItem = null
        try {
            mediaController?.stop()
            mediaController?.clearMediaItems()
        } catch (_: Exception) {
        }
        try {
            fallbackExoPlayer?.stop()
            fallbackExoPlayer?.clearMediaItems()
        } catch (_: Exception) {
        }
        status = AudioPlaybackStatus.IDLE
        currentSurahNumber = null
        currentAyahNumber = null
        totalAyahsInSurah = 0
        rangeEndAyah = null
        isFullSurahPlayback = false
        isSingleAyahPlayback = false
        playbackReciter = activeReciter
    }

    internal data class ResolvedAudioPlan(
        val surahNumber: Int,
        val ayahNumber: Int,
        val totalAyahs: Int,
        val endAyahLimit: Int?,
        val isSingleAyah: Boolean,
        val isFullSurah: Boolean,
        val effectiveReciter: QuranReciter,
        val mediaUri: Uri
    )

    companion object {
        internal const val EXTRA_SINGLE_AYAH_MODE = "noor_single_ayah_mode"
        internal const val EXTRA_PLAYBACK_RECITER_ID = "noor_playback_reciter_id"
    }

    /**
     * Releases UI controller connection on Composable disposal without killing background service playback.
     */
    fun detachFromUi() {
        isDetached = true
        isServiceConnecting = false
        pendingMediaItem = null
        try {
            playerListener?.let { listener ->
                attachedPlayer?.removeListener(listener)
            }
        } catch (_: Exception) {
        }
        controllerFuture?.let { future ->
            try {
                MediaController.releaseFuture(future)
            } catch (_: Exception) {
            }
        }
        controllerFuture = null
        mediaController = null
        try {
            fallbackExoPlayer?.stop()
            fallbackExoPlayer?.release()
        } catch (_: Exception) {
        }
        fallbackExoPlayer = null
        attachedPlayer = null
        playerListener = null
    }

    fun release() {
        stop()
        detachFromUi()
    }
}
