package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit
import com.example.ui.theme.noorFloatSpec

private val SEBHA_TARGET_OPTIONS = listOf(33, 99, 100)

@Composable
fun SebhaScreen(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val hapticFeedback = LocalHapticFeedback.current
    val animationsEnabled = LocalAnimationsEnabled.current

    val phrases = SebhaPhrases.list

    val selectedPhraseIndex = appState.activeTasbihPhraseIndex.coerceIn(0, phrases.size - 1)
    val activePhrase = phrases[selectedPhraseIndex]
    val target = appState.activeTasbihTarget

    val currentCountInRound = if (target > 0) appState.tasbihCount % target else appState.tasbihCount
    val completedRounds = if (target > 0) appState.tasbihCount / target else 0
    val progressFraction = if (target > 0) (currentCountInRound.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 1f
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = noorFloatSpec(animationsEnabled),
        label = "sebha_arc_progress"
    )

    // Interaction animation states for visual tap feedback
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed && animationsEnabled) 0.92f else 1.0f,
        animationSpec = noorFloatSpec(animationsEnabled, dampingRatio = 0.6f, stiffness = 400f),
        label = "sebha_click_scale"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
                .testTag("sebha_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // 1. Common Tasbeeh Phrase Selector Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("sebha_phrase_chips")
        ) {
            itemsIndexed(
                items = phrases,
                key = { _, phrase -> phrase.arabic },
                contentType = { _, _ -> "tasbih_chip" }
            ) { index, phrase ->
                val isSelected = selectedPhraseIndex == index
                FilterChip(
                    selected = isSelected,
                    onClick = { appState.setActiveTasbihPhraseIndex(index) },
                    label = {
                        Text(
                            text = phrase.arabic,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("phrase_chip_$index")
                )
            }
        }

        // Active Phrase Display Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sebha_active_phrase_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = activePhrase.arabic,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                val subTranslation = when (lang) {
                    com.example.localization.AppLanguage.ARABIC -> activePhrase.transliteration
                    com.example.localization.AppLanguage.ENGLISH -> activePhrase.translationEn
                    com.example.localization.AppLanguage.FRENCH -> activePhrase.translationFr
                }

                Text(
                    text = subTranslation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Target Selector Chips (33, 99, 100)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${StringKey.SEBHA_TARGET_LABEL.resolve(lang)}:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SEBHA_TARGET_OPTIONS.forEach { targetOption ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (target == targetOption) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { appState.setActiveTasbihTarget(targetOption) }
                                .testTag("target_option_$targetOption")
                        ) {
                            Text(
                                text = "$targetOption",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (target == targetOption) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Large Circular Click Counter with Visual Ripple & Progress Arc
        Box(
            modifier = Modifier
                .size(260.dp)
                .scale(animatedScale)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    appState.incrementTasbih()
                    SebhaVibrationHelper.vibrateOnMilestone(
                        context = context,
                        newCount = appState.tasbihCount,
                        target = appState.activeTasbihTarget
                    )
                }
                .testTag("sebha_circular_counter_button"),
            contentAlignment = Alignment.Center
        ) {
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)

            // Circular progress indicator ring
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val strokeWidth = 12.dp.toPx()
                        val trackStroke = Stroke(width = strokeWidth)
                        val progressStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        onDrawBehind {
                            drawCircle(
                                color = trackColor,
                                style = trackStroke
                            )
                            drawArc(
                                color = primaryColor,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = progressStroke
                            )
                        }
                    }
            )

            // Inner disc
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$currentCountInRound",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 58.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 62.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("sebha_round_count_display")
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "/ $target",
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = StringKey.TAP_TO_COUNT_LABEL.resolve(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                    )
                }
            }
        }

        // Round completion celebration banner
        AnimatedVisibility(
            visible = currentCountInRound == 0 && appState.tasbihCount > 0,
            enter = noorEnter(animationsEnabled),
            exit = noorExit(animationsEnabled)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = StringKey.SEBHA_ROUND_COMPLETE.resolve(lang),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // 3. Lifetime & Session Stats Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sebha_session_stats_card"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${appState.sessionTasbihTotal}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("sebha_session_total_display")
                    )
                    Text(
                        text = StringKey.SEBHA_SESSION_TOTAL.resolve(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$completedRounds",
                        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.testTag("sebha_completed_rounds_display")
                    )
                    Text(
                        text = StringKey.SEBHA_COMPLETED_ROUNDS.resolve(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Clean Reset Action Controls (primary tap is the central counter bead)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { appState.resetTasbih() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("btn_reset_current_round")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = StringKey.SEBHA_RESET.resolve(lang),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = { appState.resetSessionTasbih() },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("btn_reset_session_total")
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = StringKey.SEBHA_RESET.resolve(lang),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
