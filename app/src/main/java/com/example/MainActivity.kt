package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppIntentExtras
import com.example.navigation.AppScreen
import com.example.state.AppState
import com.example.state.AppThemeMode
import com.example.state.NoorViewModel
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.NoorCompanionTheme

class MainActivity : ComponentActivity() {
    private var latestIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        latestIntent = intent
        setContent {
            val noorViewModel: NoorViewModel = viewModel()
            val appState by noorViewModel.appState.collectAsStateWithLifecycle()
            val isHydrated by noorViewModel.isHydrated.collectAsStateWithLifecycle()
            val currentAppState = appState

            if (!isHydrated || currentAppState == null) {
                NoorSplashScreen()
            } else {
                NoorAppRoot(
                    appState = currentAppState,
                    pendingIntent = latestIntent,
                    onIntentConsumed = { latestIntent = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        latestIntent = intent
    }
}

@Composable
private fun NoorSplashScreen() {
    NoorCompanionTheme(
        themeMode = AppThemeMode.SYSTEM,
        animationsEnabled = false
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                                MaterialTheme.colorScheme.background,
                                MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, IslamicGoldAccent.copy(alpha = 0.72f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(104.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo_1791918569096),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LinearProgressIndicator(
                        modifier = Modifier
                            .width(120.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }
        }
    }
}

internal fun applyNavigationIntent(intent: Intent?, appState: AppState) {
    if (intent == null) return
    val targetScreenName = intent.getStringExtra(AppIntentExtras.EXTRA_TARGET_SCREEN)
    val targetScreen = AppScreen.entries.find { it.name == targetScreenName }
    if (targetScreen != null) {
        appState.navigateTo(targetScreen)
    }
    val surahToOpen = intent.getIntExtra(AppIntentExtras.EXTRA_OPEN_SURAH_NUMBER, -1)
    if (surahToOpen in 1..114) {
        appState.navigateTo(AppScreen.QURAN)
        appState.requestOpenSurah(surahToOpen)
    }
}
