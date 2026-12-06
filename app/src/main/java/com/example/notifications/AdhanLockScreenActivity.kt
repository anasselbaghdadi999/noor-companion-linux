package com.example.notifications

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.CoreUtils
import com.example.data.prayer.HijriCalendarConverter
import com.example.di.AppContainer
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.NoorCompanionTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Calendar

class AdhanLockScreenActivity : ComponentActivity() {

    private var activePrayerId by mutableIntStateOf(3)
    private var explicitPrayerNameExtra by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenWindow()

        val settingsRepo = AppContainer.getInstance(applicationContext).settingsRepository
        updateFromIntent(intent)

        setContent {
            val settings by settingsRepo.settingsFlow.collectAsStateWithLifecycle()
            LaunchedEffect(settingsRepo) {
                withContext(Dispatchers.IO) {
                    settingsRepo.ensureHydrated()
                }
            }
            val language = settings.language
            val activePrayerName = remember(activePrayerId, explicitPrayerNameExtra, language) {
                explicitPrayerNameExtra?.takeIf { it.isNotBlank() }
                    ?: PrayerNotificationScheduler.prayerNameKeyForId(activePrayerId).resolve(language)
            }

            val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                NoorCompanionTheme(
                    themeMode = settings.themeMode,
                    animationsEnabled = settings.animationsEnabled
                ) {
                    AdhanLockScreenContent(
                        prayerId = activePrayerId,
                        prayerName = activePrayerName,
                        language = language,
                        hijriOffset = settings.hijriDayOffset,
                        onSnooze = {
                            stopAdhanAndClearNotification(activePrayerId)
                            PrayerNotificationScheduler.scheduleSnoozeAdhan(
                                context = applicationContext,
                                prayerId = activePrayerId,
                                delayMinutes = 5
                            )
                            finish()
                        },
                        onDismiss = {
                            stopAdhanAndClearNotification(activePrayerId)
                            finish()
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateFromIntent(intent)
    }

    private fun updateFromIntent(intent: Intent?) {
        val prayerId = intent?.getIntExtra(EXTRA_PRAYER_ID, 3) ?: 3
        activePrayerId = prayerId
        explicitPrayerNameExtra = intent?.getStringExtra(EXTRA_PRAYER_NAME)?.takeIf { it.isNotBlank() }
    }

    private fun configureLockScreenWindow() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    private fun stopAdhanAndClearNotification(prayerId: Int) {
        val appCtx = applicationContext
        runCatching {
            appCtx.sendBroadcast(AdhanAudioService.stopBroadcastIntent(appCtx, prayerId))
        }
        runCatching {
            appCtx.stopService(Intent(appCtx, AdhanAudioService::class.java))
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.cancel(PrayerNotificationScheduler.REQUEST_CODE_BASE + prayerId)
        nm?.cancel(AdhanAudioService.ADHAN_SERVICE_NOTIFICATION_ID)
    }

    companion object {
        const val EXTRA_PRAYER_ID = "extra_lock_prayer_id"
        const val EXTRA_PRAYER_NAME = "extra_lock_prayer_name"

        fun createIntent(context: Context, prayerId: Int, prayerName: String): Intent {
            return Intent(context.applicationContext, AdhanLockScreenActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_PRAYER_ID, prayerId)
                putExtra(EXTRA_PRAYER_NAME, prayerName)
            }
        }
    }
}

@Composable
private fun AdhanLockScreenContent(
    prayerId: Int,
    prayerName: String,
    language: AppLanguage,
    hijriOffset: Int,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val animationsEnabled = LocalAnimationsEnabled.current
    val haloScale = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "adhan_halo")
        val animated by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "halo_scale"
        )
        animated
    } else {
        1.0f
    }

    var nowMillis by remember(prayerId) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(prayerId) {
        while (true) {
            delay(15_000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val nowCal = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val currentTimeText = remember(nowCal) {
        CoreUtils.formatTime24(
            nowCal.get(Calendar.HOUR_OF_DAY),
            nowCal.get(Calendar.MINUTE)
        )
    }
    val hijriText = remember(nowCal.get(Calendar.DAY_OF_YEAR), hijriOffset, language) {
        HijriCalendarConverter.gregorianToHijri(nowCal, dayOffset = hijriOffset).formattedHijri(language)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = StringKey.APP_NAME.resolve(language),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = hijriText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(164.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(152.dp)
                            .scale(haloScale)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                    )
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NightsStay,
                            contentDescription = prayerName,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                Text(
                    text = currentTimeText,
                    style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "${StringKey.PRAYER_NOTIF_ADHAN_ONLY_PREFIX.resolve(language)} $prayerName",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("adhan_lock_prayer_title")
                )

                Text(
                    text = StringKey.ADHAN_LOCK_SUBTITLE.resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("adhan_lock_snooze_btn"),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Snooze,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = StringKey.ADHAN_LOCK_SNOOZE.resolve(language),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("adhan_lock_dismiss_btn"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = StringKey.ADHAN_LOCK_DISMISS.resolve(language),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
