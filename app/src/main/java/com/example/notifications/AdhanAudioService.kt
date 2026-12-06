package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.annotation.OptIn
import androidx.annotation.RawRes
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.MainActivity
import com.example.R
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.AppState
import com.example.state.PrayerAlertMode

class AdhanAudioService : Service() {

    private var exoPlayer: ExoPlayer? = null
    private var playerListener: Player.Listener? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    @Suppress("DEPRECATION")
    private var legacyFocusListener: AudioManager.OnAudioFocusChangeListener? = null
    private var isForegroundStarted = false
    @Volatile
    private var isStopping = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val autoStopRunnable = Runnable { stopPlaybackAndSelf() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ADHAN) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }
        isStopping = false

        val language = AppState.getSavedLanguage(this)
        val prayerId = intent?.getIntExtra(EXTRA_PRAYER_ID, 0) ?: 0
        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME)?.takeIf { it.isNotBlank() }
            ?: StringKey.TITLE_PRAYER_TIMES.resolve(language)
        val modeName = intent?.getStringExtra(EXTRA_ALERT_MODE)
        val alertMode = PrayerAlertMode.entries.find { it.name == modeName } ?: PrayerAlertMode.FULL_ADHAN

        PrayerAlertNotifier.ensureChannel(this)

        isPlaying = true
        currentPrayerId = prayerId

        val tapIntent = Intent(this, AdhanLockScreenActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(AdhanLockScreenActivity.EXTRA_PRAYER_ID, prayerId)
            putExtra(AdhanLockScreenActivity.EXTRA_PRAYER_NAME, prayerName)
        }
        val tapPendingIntent = PendingIntent.getActivity(
            this,
            ADHAN_SERVICE_NOTIFICATION_ID + prayerId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopPendingIntent = PendingIntent.getBroadcast(
            this,
            ADHAN_SERVICE_NOTIFICATION_ID + 99,
            stopBroadcastIntent(this, prayerId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, PrayerNotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_noor)
            .setContentTitle("${StringKey.ADHAN_PLAYING_PREFIX.resolve(language)} $prayerName")
            .setContentText(StringKey.PRAYER_NOTIF_CALL_TO_PRAYER.resolve(language))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(true)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(tapPendingIntent)
            .addAction(
                0,
                StringKey.ADHAN_STOP_ACTION.resolve(language),
                stopPendingIntent
            )
            .build()

        val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        isForegroundStarted = try {
            ServiceCompat.startForeground(this, ADHAN_SERVICE_NOTIFICATION_ID, notification, fgType)
            true
        } catch (_: Exception) {
            // Android 12+/14+ may throw ForegroundServiceStartNotAllowedException or SecurityException
            false
        }

        mainHandler.removeCallbacks(autoStopRunnable)
        if (isCallOrRingtoneActive(this)) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        if (isForegroundStarted) {
            mainHandler.postDelayed(autoStopRunnable, MAX_PLAYBACK_DURATION_MS)
            startExoPlayer(prayerId, alertMode)
        } else {
            postFallbackSoundNotification(this, prayerId, prayerName, alertMode)
            stopPlaybackAndSelf()
        }
        return START_NOT_STICKY
    }

    @OptIn(UnstableApi::class)
    private fun startExoPlayer(prayerId: Int, alertMode: PrayerAlertMode) {
        releasePlayer()
        val rawRes = resolveRawAudioRes(prayerId, alertMode)
        try {
            requestAudioFocus()
            val media3AudioAttributes = Media3AudioAttributes.Builder()
                .setUsage(C.USAGE_ALARM)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .build()

            val listener = object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        stopPlaybackAndSelf()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    stopPlaybackAndSelf()
                }
            }
            playerListener = listener

            val player = ExoPlayer.Builder(this)
                .setWakeMode(C.WAKE_MODE_LOCAL)
                .build()
                .apply {
                    setAudioAttributes(media3AudioAttributes, /* handleAudioFocus = */ false)
                    volume = 1.0f
                    repeatMode = Player.REPEAT_MODE_OFF
                    addListener(listener)
                }

            val rawUri = Uri.parse(
                "${ContentResolver.SCHEME_ANDROID_RESOURCE}://$packageName/$rawRes"
            )
            exoPlayer = player
            player.setMediaItem(MediaItem.fromUri(rawUri))
            player.prepare()
            player.playWhenReady = true
        } catch (_: Throwable) {
            stopPlaybackAndSelf()
        }
    }

    private fun handleAudioFocusChange(focusChange: Int) {
        mainHandler.post {
            if (isStopping) return@post
            when (focusChange) {
                AudioManager.AUDIOFOCUS_GAIN -> {
                    exoPlayer?.volume = 1.0f
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    exoPlayer?.volume = 0.3f
                }
                AudioManager.AUDIOFOCUS_LOSS,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    stopPlaybackAndSelf()
                }
            }
        }
    }

    private fun requestAudioFocus() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .setWillPauseWhenDucked(false)
                .setOnAudioFocusChangeListener { change -> handleAudioFocusChange(change) }
                .build()
            audioFocusRequest = req
            audioManager.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            val legacyListener = AudioManager.OnAudioFocusChangeListener { change ->
                handleAudioFocusChange(change)
            }
            legacyFocusListener = legacyListener
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                legacyListener,
                AudioManager.STREAM_ALARM,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            )
        }
    }

    private fun releasePlayer() {
        val listener = playerListener
        playerListener = null
        try {
            exoPlayer?.let { player ->
                if (listener != null) {
                    player.removeListener(listener)
                }
                player.stop()
                player.clearMediaItems()
                player.release()
            }
        } catch (_: Throwable) {
        } finally {
            exoPlayer = null
        }

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(legacyFocusListener)
                legacyFocusListener = null
            }
        } catch (_: Exception) {
            audioFocusRequest = null
            legacyFocusListener = null
        }
    }

    private fun stopPlaybackAndSelf() {
        if (isStopping) return
        isStopping = true
        isPlaying = false
        currentPrayerId = 0
        mainHandler.removeCallbacks(autoStopRunnable)
        releasePlayer()
        if (isForegroundStarted) {
            try {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            } catch (_: Exception) {
            }
            isForegroundStarted = false
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(ADHAN_SERVICE_NOTIFICATION_ID)
        stopSelf()
    }

    override fun onDestroy() {
        isPlaying = false
        currentPrayerId = 0
        mainHandler.removeCallbacks(autoStopRunnable)
        releasePlayer()
        super.onDestroy()
    }

    companion object {
        @Volatile
        var isPlaying: Boolean = false
            private set

        @Volatile
        var currentPrayerId: Int = 0
            private set
        const val ACTION_START_ADHAN = "com.example.notifications.action.START_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.notifications.action.STOP_ADHAN"
        const val EXTRA_PRAYER_ID = "extra_prayer_id"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_ALERT_MODE = "extra_alert_mode"
        const val ADHAN_SERVICE_NOTIFICATION_ID = 9300
        const val FAJR_PRAYER_ID = 1
        private const val MAX_PLAYBACK_DURATION_MS = 5 * 60_000L

        @RawRes
        fun resolveRawAudioRes(prayerId: Int, alertMode: PrayerAlertMode): Int {
            return when (alertMode) {
                PrayerAlertMode.SHORT_TAKBEER -> R.raw.takbeer_short
                else -> if (prayerId == FAJR_PRAYER_ID) R.raw.adhan_fajr else R.raw.adhan_full
            }
        }

        fun startIntent(
            context: Context,
            prayerId: Int,
            prayerName: String,
            alertMode: PrayerAlertMode
        ): Intent {
            return Intent(context.applicationContext, AdhanAudioService::class.java).apply {
                action = ACTION_START_ADHAN
                putExtra(EXTRA_PRAYER_ID, prayerId)
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_ALERT_MODE, alertMode.name)
            }
        }

        fun stopIntent(context: Context): Intent {
            return Intent(context.applicationContext, AdhanAudioService::class.java).apply {
                action = ACTION_STOP_ADHAN
            }
        }

        fun stopBroadcastIntent(context: Context, prayerId: Int = 0): Intent {
            return Intent(context.applicationContext, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_STOP_ADHAN
                if (prayerId > 0) {
                    putExtra(PrayerNotificationScheduler.EXTRA_PRAYER_ID, prayerId)
                }
            }
        }

        fun isCallOrRingtoneActive(context: Context): Boolean {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                ?: return false
            val mode = audioManager.mode
            return mode == AudioManager.MODE_IN_CALL ||
                mode == AudioManager.MODE_IN_COMMUNICATION ||
                mode == AudioManager.MODE_RINGTONE
        }

        fun startAdhanPlayback(
            context: Context,
            prayerId: Int,
            prayerName: String,
            alertMode: PrayerAlertMode
        ): Boolean {
            if (alertMode != PrayerAlertMode.FULL_ADHAN && alertMode != PrayerAlertMode.SHORT_TAKBEER) {
                return true
            }
            val appCtx = context.applicationContext
            if (isCallOrRingtoneActive(appCtx)) {
                return true
            }
            val intent = startIntent(appCtx, prayerId, prayerName, alertMode)
            return try {
                ContextCompat.startForegroundService(appCtx, intent)
                true
            } catch (_: Exception) {
                // On Android 12+, startService() from background also throws ForegroundServiceStartNotAllowedException.
                // Play audio reliably via a high-priority audio NotificationChannel bound to the res/raw sound URI.
                postFallbackSoundNotification(appCtx, prayerId, prayerName, alertMode)
                false
            }
        }

        private fun postFallbackSoundNotification(
            context: Context,
            prayerId: Int,
            prayerName: String,
            alertMode: PrayerAlertMode
        ) {
            if (!PrayerNotificationScheduler.hasNotificationPermission(context)) return
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val rawRes = resolveRawAudioRes(prayerId, alertMode)
            val soundUri = Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/$rawRes")
            val channelId = when (rawRes) {
                R.raw.adhan_fajr -> "noor_adhan_fallback_fajr"
                R.raw.takbeer_short -> "noor_adhan_fallback_takbeer"
                else -> "noor_adhan_fallback_full"
            }
            val lang = AppState.getSavedLanguage(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val alarmAudioAttrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                val channel = NotificationChannel(
                    channelId,
                    StringKey.PRAYER_ALERTS_CHANNEL_NAME.resolve(lang),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = StringKey.PRAYER_ALERTS_DESC.resolve(lang)
                    enableVibration(true)
                    setSound(soundUri, alarmAudioAttrs)
                }
                manager.createNotificationChannel(channel)
            }

            val tapIntent = AdhanLockScreenActivity.createIntent(context, prayerId, prayerName)
            val tapPendingIntent = PendingIntent.getActivity(
                context,
                ADHAN_SERVICE_NOTIFICATION_ID + 200 + prayerId,
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val stopPending = PendingIntent.getBroadcast(
                context,
                ADHAN_SERVICE_NOTIFICATION_ID + 98,
                stopBroadcastIntent(context, prayerId),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_stat_noor)
                .setContentTitle("${StringKey.ADHAN_PLAYING_PREFIX.resolve(lang)} $prayerName")
                .setContentText(StringKey.PRAYER_NOTIF_CALL_TO_PRAYER.resolve(lang))
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSound(soundUri, AudioManager.STREAM_ALARM)
                .setAutoCancel(true)
                .setContentIntent(tapPendingIntent)
                .setFullScreenIntent(tapPendingIntent, true)
                .addAction(0, StringKey.ADHAN_STOP_ACTION.resolve(lang), stopPending)
                .build()
            try {
                manager.notify(PrayerNotificationScheduler.REQUEST_CODE_BASE + prayerId, notification)
            } catch (_: SecurityException) {
            }
        }
    }
}
