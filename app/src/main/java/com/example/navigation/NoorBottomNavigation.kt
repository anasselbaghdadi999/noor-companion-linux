package com.example.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorBouncyFloatSpec
import com.example.ui.theme.noorPressFeedback

internal val BOTTOM_BAR_SCREENS = AppScreen.entries.filter { it.showInBottomBar }

@Composable
fun NoorBottomNavigation(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = LocalAnimationsEnabled.current

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val showAlwaysLabels = maxWidth >= 340.dp

        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            BOTTOM_BAR_SCREENS.forEach { screen ->
                val isSelected = appState.currentScreen == screen
                val labelText = screen.labelKey.resolve(appState.language)
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected && animationsEnabled) 1.12f else 1.0f,
                    animationSpec = noorBouncyFloatSpec(animationsEnabled),
                    label = "nav_icon_scale_${screen.route}"
                )

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { appState.navigateTo(screen) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                            contentDescription = labelText,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                        )
                    },
                    label = {
                        Text(
                            text = labelText,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    alwaysShowLabel = showAlwaysLabels,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .noorPressFeedback(animationsEnabled, pressedScale = 0.92f)
                        .testTag(screen.testTag)
                )
            }
        }
    }
}
