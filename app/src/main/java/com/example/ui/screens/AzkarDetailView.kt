package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.azkar.AzkarCategory
import com.example.data.azkar.AzkarRepository
import com.example.data.sebha.SebhaVibrationHelper
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorEnter
import com.example.ui.theme.noorExit
import com.example.ui.theme.noorFloatSpec

@Composable
internal fun AzkarCategoryDetailView(
    category: AzkarCategory,
    appState: AppState,
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val hapticFeedback = LocalHapticFeedback.current
    val animationsEnabled = LocalAnimationsEnabled.current

    val azkarList = remember(category) {
        AzkarRepository.getAzkarByCategory(category)
    }

    val totalCount = azkarList.size
    val completedCount by remember(azkarList, appState) {
        derivedStateOf {
            azkarList.count { item -> appState.getZikrCount(item.id) >= item.targetCount }
        }
    }
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = noorFloatSpec(animationsEnabled),
        label = "azkar_cat_progress"
    )
    val isAllCompleted = completedCount == totalCount && totalCount > 0

    var prevAllCompleted by remember(category) { mutableStateOf(isAllCompleted) }
    LaunchedEffect(isAllCompleted) {
        if (isAllCompleted && !prevAllCompleted) {
            SebhaVibrationHelper.triggerMilestoneVibration(context)
        }
        prevAllCompleted = isAllCompleted
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("azkar_detail_screen"),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "azkar_detail_header", contentType = "header") {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("azkar_progress_header_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isAllCompleted) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                    .testTag("btn_azkar_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = StringKey.AZKAR_BACK_TO_CATEGORIES.resolve(language),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon(),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = category.titleKey().resolve(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${StringKey.AZKAR_DAILY_COMPLETED_PROGRESS.resolve(language)} $completedCount ${StringKey.AZKAR_OF_LABEL.resolve(language)} $totalCount",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.testTag("azkar_daily_progress_text")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        OutlinedButton(
                            onClick = { appState.resetZikrList(azkarList.map { it.id }) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_reset_azkar_section")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = StringKey.AZKAR_RESET_ALL.resolve(language),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    AnimatedVisibility(
                        visible = isAllCompleted,
                        enter = noorEnter(animationsEnabled),
                        exit = noorExit(animationsEnabled)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = StringKey.AZKAR_CATEGORY_COMPLETED_CELEBRATION.resolve(language),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(
            items = azkarList,
            key = { _, item -> item.id },
            contentType = { _, _ -> "zikr_card" }
        ) { index, zikr ->
            val currentCount = appState.getZikrCount(zikr.id)
            val isCompleted = currentCount >= zikr.targetCount

            val handleTap: () -> Unit = {
                if (!isCompleted) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    val finished = appState.incrementZikr(zikr.id, zikr.targetCount)
                    if (finished && currentCount + 1 == zikr.targetCount) {
                        Toast.makeText(
                            context,
                            "${zikr.reference} - ${StringKey.AZKAR_COMPLETED.resolve(language)}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            ZikrCardItem(
                orderNumber = index + 1,
                zikr = zikr,
                currentCount = currentCount,
                isCompleted = isCompleted,
                language = language,
                onTap = handleTap,
                onReset = { appState.resetZikr(zikr.id) },
                onCopy = {
                    val textToCopy = when (language) {
                        AppLanguage.ARABIC -> "${zikr.arabicText}\n(${zikr.reference})"
                        AppLanguage.ENGLISH -> "${zikr.arabicText}\n${zikr.englishTranslation}\n(${zikr.reference})"
                        AppLanguage.FRENCH -> "${zikr.arabicText}\n${zikr.frenchTranslation}\n(${zikr.reference})"
                    }
                    clipboardManager.setText(AnnotatedString(textToCopy))
                    Toast.makeText(context, StringKey.COPIED_TOAST.resolve(language), Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.testTag("zikr_card_${zikr.id}")
            )
        }
    }
}
