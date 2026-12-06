package com.example.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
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

@Composable
fun NoorNavigationRail(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = LocalAnimationsEnabled.current

    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        BOTTOM_BAR_SCREENS.forEach { screen ->
            val isSelected = appState.currentScreen == screen
            val labelText = screen.labelKey.resolve(appState.language)
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected && animationsEnabled) 1.10f else 1.0f,
                animationSpec = noorBouncyFloatSpec(animationsEnabled),
                label = "rail_icon_scale_${screen.route}"
            )

            NavigationRailItem(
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
                alwaysShowLabel = true,
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .noorPressFeedback(animationsEnabled, pressedScale = 0.94f)
                    .testTag(screen.testTag)
            )
        }
    }
}
