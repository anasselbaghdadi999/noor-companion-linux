package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.AppState
import com.example.state.AppThemeMode
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.OneUiDecelerateEasing
import com.example.ui.theme.OneUiFadeEasing
import com.example.ui.theme.noorPressFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoorTopBar(
    appState: AppState,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null
) {
    val subNavOverride = appState.topBarOverride
    val titleText = subNavOverride?.title ?: appState.currentScreen.titleKey.resolve(appState.language)
    val showBackButton = !appState.currentScreen.showInBottomBar || subNavOverride != null
    val animationsEnabled = LocalAnimationsEnabled.current
    var showOverflowMenu by remember { mutableStateOf(false) }

    val cycleLanguage = {
        val nextLang = when (appState.language) {
            AppLanguage.ARABIC -> AppLanguage.ENGLISH
            AppLanguage.ENGLISH -> AppLanguage.FRENCH
            AppLanguage.FRENCH -> AppLanguage.ARABIC
        }
        appState.setLanguage(nextLang)
    }

    val toggleTheme = {
        val nextTheme = when (appState.themeMode) {
            AppThemeMode.LIGHT -> AppThemeMode.DARK
            AppThemeMode.DARK -> AppThemeMode.LIGHT
            AppThemeMode.SYSTEM -> AppThemeMode.DARK
        }
        appState.setThemeMode(nextTheme)
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isCompactWidth = maxWidth < 360.dp
        val isUltraNarrow = maxWidth < 320.dp
        val titleStyle = if (maxWidth < 380.dp || titleText.length > 16) {
            MaterialTheme.typography.titleMedium
        } else {
            MaterialTheme.typography.titleLarge
        }

        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedContent(
                        targetState = !showBackButton,
                        transitionSpec = {
                            if (animationsEnabled) {
                                (fadeIn(tween(220, easing = OneUiFadeEasing)) +
                                    scaleIn(initialScale = 0.8f, animationSpec = tween(260, easing = OneUiDecelerateEasing))) togetherWith
                                    (fadeOut(tween(150, easing = OneUiFadeEasing)) +
                                        scaleOut(targetScale = 0.8f, animationSpec = tween(170, easing = OneUiFadeEasing)))
                            } else {
                                EnterTransition.None togetherWith ExitTransition.None
                            }
                        },
                        label = "topbar_leading_morph"
                    ) { showLogo ->
                        if (!showLogo) {
                            val backTag = when (appState.currentScreen) {
                                AppScreen.QIBLA -> "top_bar_back_from_qibla"
                                AppScreen.SETTINGS -> "top_bar_back_from_settings"
                                else -> "top_bar_back_from_${appState.currentScreen.route}"
                            }
                            IconButton(
                                onClick = {
                                    val override = appState.topBarOverride
                                    if (override != null) {
                                        override.onBack()
                                    } else if (onBackClick != null) {
                                        onBackClick()
                                    } else if (appState.currentScreen == AppScreen.OEM_DIAGNOSTICS) {
                                        appState.navigateTo(AppScreen.SETTINGS)
                                    } else {
                                        appState.navigateTo(AppScreen.DASHBOARD)
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag(backTag)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = subNavOverride?.backContentDescription
                                        ?: StringKey.NAV_DASHBOARD.resolve(appState.language),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo_1791918569096),
                                    contentDescription = StringKey.APP_NAME.resolve(appState.language),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                        }
                    }
                    AnimatedContent(
                        targetState = titleText,
                        transitionSpec = {
                            if (animationsEnabled) {
                                (fadeIn(tween(220, easing = OneUiFadeEasing)) +
                                    slideInVertically(tween(260, easing = OneUiDecelerateEasing)) { it / 4 }) togetherWith
                                    (fadeOut(tween(140, easing = OneUiFadeEasing)) +
                                        slideOutVertically(tween(180, easing = OneUiFadeEasing)) { -it / 4 })
                            } else {
                                EnterTransition.None togetherWith ExitTransition.None
                            }
                        },
                        label = "topbar_title_transition"
                    ) { resolvedTitle ->
                        Text(
                            text = resolvedTitle,
                            style = titleStyle,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        val target = if (appState.currentScreen == AppScreen.QIBLA) {
                            AppScreen.PRAYER_TIMES
                        } else {
                            AppScreen.QIBLA
                        }
                        appState.navigateTo(target)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_bar_qibla_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = StringKey.TITLE_QIBLA.resolve(appState.language),
                        tint = if (appState.currentScreen == AppScreen.QIBLA) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }

                if (!isUltraNarrow) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .noorPressFeedback(animationsEnabled, pressedScale = 0.93f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = cycleLanguage)
                            .testTag("top_bar_language_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = if (isCompactWidth) 8.dp else 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = StringKey.LANGUAGE_LABEL.resolve(appState.language),
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = appState.language.code.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (!isCompactWidth) {
                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = toggleTheme,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_bar_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (appState.themeMode == AppThemeMode.DARK) {
                                Icons.Default.LightMode
                            } else {
                                Icons.Default.DarkMode
                            },
                            contentDescription = StringKey.THEME_TOGGLE_LABEL.resolve(appState.language),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = {
                            val target = if (appState.currentScreen == AppScreen.SETTINGS) {
                                AppScreen.DASHBOARD
                            } else {
                                AppScreen.SETTINGS
                            }
                            appState.navigateTo(target)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("top_bar_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = StringKey.TITLE_SETTINGS.resolve(appState.language),
                            tint = if (appState.currentScreen == AppScreen.SETTINGS) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                } else {
                    Box {
                        IconButton(
                            onClick = { showOverflowMenu = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_bar_overflow_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = StringKey.TITLE_SETTINGS.resolve(appState.language),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false }
                        ) {
                            if (isUltraNarrow) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${StringKey.LANGUAGE_LABEL.resolve(appState.language)}: ${appState.language.code.uppercase()}"
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Default.Translate, contentDescription = null)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        cycleLanguage()
                                    },
                                    modifier = Modifier.testTag("top_bar_language_toggle")
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(StringKey.THEME_TOGGLE_LABEL.resolve(appState.language)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (appState.themeMode == AppThemeMode.DARK) {
                                            Icons.Default.LightMode
                                        } else {
                                            Icons.Default.DarkMode
                                        },
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    toggleTheme()
                                },
                                modifier = Modifier.testTag("top_bar_theme_toggle")
                            )
                            DropdownMenuItem(
                                text = { Text(StringKey.TITLE_SETTINGS.resolve(appState.language)) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.Settings, contentDescription = null)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    val target = if (appState.currentScreen == AppScreen.SETTINGS) {
                                        AppScreen.DASHBOARD
                                    } else {
                                        AppScreen.SETTINGS
                                    }
                                    appState.navigateTo(target)
                                },
                                modifier = Modifier.testTag("top_bar_settings_button")
                            )
                        }
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.testTag("noor_top_bar")
        )
    }
}
