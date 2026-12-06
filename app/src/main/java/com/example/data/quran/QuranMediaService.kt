package com.example.data.quran

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.di.AppIntentExtras
import com.example.navigation.AppScreen

/**
 * Persistent Media3 background audio service for Quran & Ruqyah recitations.
 * Provides system lock-screen media controls, notification tray controls, and audio focus handling.
 */
@OptIn(UnstableApi::class)
class QuranMediaService : MediaSessionService() {

    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        val exoPlayer = QuranAudioHelper.buildConfiguredExoPlayer(applicationContext)
            .apply {
                setHandleAudioBecomingNoisy(true)
                setWakeMode(C.WAKE_MODE_NETWORK)
            }
        player = exoPlayer

        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AppIntentExtras.EXTRA_TARGET_SCREEN, AppScreen.QURAN.name)
        }
        val sessionActivityPi = PendingIntent.getActivity(
            applicationContext,
            SESSION_ACTIVITY_REQ_CODE,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(sessionActivityPi)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val currentPlayer = mediaSession?.player ?: player
        if (currentPlayer == null ||
            !currentPlayer.playWhenReady ||
            currentPlayer.mediaItemCount == 0 ||
            currentPlayer.playbackState == Player.STATE_ENDED
        ) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        val currentSession = mediaSession
        val currentPlayer = currentSession?.player ?: player
        mediaSession = null
        player = null
        if (currentSession != null) {
            try {
                currentSession.release()
            } catch (_: Exception) {
            }
        }
        if (currentPlayer != null) {
            try {
                currentPlayer.release()
            } catch (_: Exception) {
            }
        }
        isServiceRunning = false
        super.onDestroy()
    }

    companion object {
        @Volatile
        var isServiceRunning: Boolean = false
            private set

        private const val SESSION_ACTIVITY_REQ_CODE = 8402
        const val EXTRA_SURAH_NUMBER = "noor_surah_number"
        const val EXTRA_AYAH_NUMBER = "noor_ayah_number"
        const val EXTRA_TOTAL_AYAHS = "noor_total_ayahs"
        const val EXTRA_IS_FULL_SURAH = "noor_is_full_surah"
        const val EXTRA_RECITER_ID = "noor_reciter_id"
    }
}
