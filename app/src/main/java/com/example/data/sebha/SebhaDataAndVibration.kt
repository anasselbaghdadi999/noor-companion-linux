package com.example.data.sebha

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Immutable
import com.example.localization.AppLanguage

@Immutable
data class TasbihPhrase(
    val arabic: String,
    val transliteration: String,
    val translationEn: String,
    val translationFr: String
) {
    fun subtitle(language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> transliteration
        AppLanguage.ENGLISH -> translationEn
        AppLanguage.FRENCH -> translationFr
    }
}

object SebhaPhrases {
    val list: List<TasbihPhrase> = listOf(
        TasbihPhrase(
            arabic = "سُبْحَانَ اللَّهِ",
            transliteration = "Subhan Allah",
            translationEn = "Glory be to Allah",
            translationFr = "Gloire à Allah"
        ),
        TasbihPhrase(
            arabic = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            translationEn = "Praise be to Allah",
            translationFr = "Louange à Allah"
        ),
        TasbihPhrase(
            arabic = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            translationEn = "Allah is the Greatest",
            translationFr = "Allah est le Plus Grand"
        ),
        TasbihPhrase(
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ",
            transliteration = "La ilaha illallah",
            translationEn = "None has the right to be worshipped but Allah",
            translationFr = "Nulle divinité sauf Allah"
        ),
        TasbihPhrase(
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            transliteration = "Astaghfirullah",
            translationEn = "I seek forgiveness from Allah",
            translationFr = "Je demande pardon à Allah"
        ),
        TasbihPhrase(
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "Subhan Allahi wa bihamdihi",
            translationEn = "Glory and praise be to Allah",
            translationFr = "Gloire et louange à Allah"
        ),
        TasbihPhrase(
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "La hawla wa la quwwata illa billah",
            translationEn = "There is no power nor strength except with Allah",
            translationFr = "Il n'y a de force ni de puissance que par Allah"
        )
    )
}

object SebhaVibrationHelper {
    const val MILESTONE_INTERVAL = 33

    fun isMilestone(count: Int, target: Int = MILESTONE_INTERVAL): Boolean {
        return count > 0 && target > 0 && count % target == 0
    }

    fun isThirtyThreeMilestone(count: Int): Boolean {
        return isMilestone(count, MILESTONE_INTERVAL)
    }

    /**
     * Triggers distinct double-pulse vibration feedback whenever [newCount] completes a round
     * of [target] (e.g., 33, 66, 99, or custom targets such as 100). Returns true if triggered.
     */
    fun vibrateOnMilestone(
        context: Context,
        newCount: Int,
        target: Int = MILESTONE_INTERVAL
    ): Boolean {
        if (!isMilestone(newCount, target)) return false
        triggerMilestoneVibration(context)
        return true
    }

    fun vibrateEvery33Counts(context: Context, newCount: Int): Boolean {
        return vibrateOnMilestone(context, newCount, MILESTONE_INTERVAL)
    }

    fun triggerMilestoneVibration(context: Context) {
        try {
            val vibrator = resolveVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return

            val timings = longArrayOf(0L, 90L, 70L, 140L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitudes = intArrayOf(0, 200, 0, 255)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        } catch (_: Exception) {
            // Gracefully ignore on devices without hardware vibrator permission or actuator
        }
    }

    private fun resolveVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
