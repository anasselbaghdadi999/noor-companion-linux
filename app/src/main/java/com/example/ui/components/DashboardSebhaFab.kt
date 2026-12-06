package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sebha.SebhaPhrases
import com.example.data.sebha.SebhaVibrationHelper
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.AppState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorFloatSpec
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardSebhaFab(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val lang = appState.language

    var showQuickSheet by remember { mutableStateOf(false) }
    var milestonePulseCount by remember { mutableIntStateOf(0) }
    var showMilestoneBanner by remember { mutableStateOf(false) }

    LaunchedEffect(milestonePulseCount) {
        if (milestonePulseCount > 0) {
            showMilestoneBanner = true
            delay(2600L)
            showMilestoneBanner = false
        }
    }

    val phrases = SebhaPhrases.list
    val selectedPhrase = phrases[appState.activeTasbihPhraseIndex.coerceIn(0, phrases.lastIndex)]
    val target = appState.activeTasbihTarget.coerceAtLeast(1)
    val countInRound = when {
        appState.tasbihCount == 0 -> 0
        appState.tasbihCount % target == 0 -> target
        else -> appState.tasbihCount % target
    }
    val progressFraction = if (appState.tasbihCount == 0) {
        0f
    } else {
        countInRound.toFloat() / target.toFloat()
    }
    val animationsEnabled = LocalAnimationsEnabled.current
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = noorFloatSpec(animationsEnabled, dampingRatio = 0.75f, stiffness = 360f),
        label = "sebha_fab_progress"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (isPressed && animationsEnabled) 0.93f else 1.0f,
        animationSpec = noorFloatSpec(animationsEnabled, dampingRatio = 0.55f, stiffness = 420f),
        label = "sebha_fab_scale"
    )

    val performSebhaTap = {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        appState.incrementTasbih()
        if (SebhaVibrationHelper.vibrateOnMilestone(context, appState.tasbihCount, target)) {
            milestonePulseCount++
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Animated celebration banner whenever a 33-count cycle completes
        AnimatedVisibility(
            visible = showMilestoneBanner,
            enter = if (animationsEnabled) fadeIn() + scaleIn(initialScale = 0.85f) else EnterTransition.None,
            exit = if (animationsEnabled) fadeOut() + scaleOut(targetScale = 0.85f) else ExitTransition.None
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shadowElevation = 4.dp,
                modifier = Modifier.testTag("sebha_fab_milestone_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = StringKey.SEBHA_FAB_MILESTONE_33.resolve(lang),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Secondary mini-FAB to expand Quick Sebha Sheet (phrases, reset, full screen)
        SmallFloatingActionButton(
            onClick = { showQuickSheet = true },
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("sebha_fab_sheet_btn")
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = StringKey.SEBHA_QUICK_COUNTER.resolve(lang),
                modifier = Modifier.size(20.dp)
            )
        }

        // Primary Interactive Digital Sebha FAB (Tap directly to count Dhikr)
        val isAtMilestone = SebhaVibrationHelper.isMilestone(appState.tasbihCount, target)
        val fabContainerColor = if (isAtMilestone) {
            MaterialTheme.colorScheme.secondary
        } else {
            MaterialTheme.colorScheme.primary
        }
        val fabContentColor = if (isAtMilestone) {
            MaterialTheme.colorScheme.onSecondary
        } else {
            MaterialTheme.colorScheme.onPrimary
        }

        ExtendedFloatingActionButton(
            onClick = performSebhaTap,
            interactionSource = interactionSource,
            containerColor = fabContainerColor,
            contentColor = fabContentColor,
            shape = RoundedCornerShape(50),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .scale(fabScale)
                .testTag("sebha_dashboard_fab"),
            icon = {
                Box(
                    modifier = Modifier.size(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = fabContentColor.copy(alpha = 0.25f)
                    val arcColor = if (isAtMilestone) fabContentColor else IslamicGoldAccent
                    Spacer(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithCache {
                                val strokePx = 3.dp.toPx()
                                val trackStroke = Stroke(width = strokePx)
                                val arcStroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                                onDrawBehind {
                                    drawCircle(
                                        color = trackColor,
                                        style = trackStroke
                                    )
                                    drawArc(
                                        color = arcColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        style = arcStroke
                                    )
                                }
                            }
                    )
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = StringKey.TAP_TO_COUNT_LABEL.resolve(lang),
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = selectedPhrase.arabic,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 15.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = fabContentColor.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "$countInRound / $target",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = fabContentColor,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .testTag("sebha_fab_count_badge")
                        )
                    }
                }
            }
        )
    }

    if (showQuickSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQuickSheet = false },
            sheetState = sheetState,
            modifier = Modifier.testTag("sebha_quick_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = StringKey.SEBHA_QUICK_COUNTER.resolve(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = {
                            showQuickSheet = false
                            appState.navigateTo(AppScreen.SEBHA)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("quick_sebha_open_full_btn")
                    ) {
                        Text(
                            text = StringKey.SEBHA_OPEN_FULL.resolve(lang),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Dhikr phrase chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(
                        items = phrases,
                        key = { index, _ -> index },
                        contentType = { _, _ -> "sebha_phrase_chip" }
                    ) { index, phrase ->
                        val isSelected = index == appState.activeTasbihPhraseIndex.coerceIn(0, phrases.lastIndex)
                        FilterChip(
                            selected = isSelected,
                            onClick = { appState.setActiveTasbihPhraseIndex(index) },
                            label = {
                                Text(
                                    text = phrase.arabic,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                Text(
                    text = selectedPhrase.subtitle(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Large circular 33-count tap bead button inside sheet
                val sheetInteraction = remember { MutableInteractionSource() }
                val sheetPressed by sheetInteraction.collectIsPressedAsState()
                val sheetScale by animateFloatAsState(
                    targetValue = if (sheetPressed && animationsEnabled) 0.93f else 1.0f,
                    animationSpec = if (animationsEnabled) spring(dampingRatio = 0.6f, stiffness = 400f) else snap(),
                    label = "quick_sheet_counter_scale"
                )
                Box(
                    modifier = Modifier
                        .size(184.dp)
                        .scale(sheetScale)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(
                            interactionSource = sheetInteraction,
                            indication = null,
                            onClick = performSebhaTap
                        )
                        .testTag("quick_sebha_counter_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    val primary = MaterialTheme.colorScheme.primary
                    val track = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    Spacer(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithCache {
                                val strokePx = 10.dp.toPx()
                                val trackStroke = Stroke(width = strokePx)
                                val arcStroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                                onDrawBehind {
                                    drawCircle(color = track, style = trackStroke)
                                    drawArc(
                                        color = primary,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        style = arcStroke
                                    )
                                }
                            }
                    )
                    Box(
                        modifier = Modifier
                            .size(148.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$countInRound",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                lineHeight = 48.sp
                            )
                            Text(
                                text = "/ $target",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Session Stats & Reset Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${StringKey.SEBHA_SESSION_TOTAL.resolve(lang)}: ${appState.sessionTasbihTotal}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${StringKey.SEBHA_COMPLETED_ROUNDS.resolve(lang)}: ${appState.tasbihCount / target}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedButton(
                        onClick = { appState.resetTasbih() },
                        colors = ButtonDefaults.outlinedButtonColors(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("quick_sebha_reset_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = StringKey.SEBHA_RESET.resolve(lang),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
