package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahPlan
import com.example.data.quran.KhatmahStatus
import com.example.data.quran.QuranRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.navigation.AppScreen
import com.example.state.AppState
import com.example.ui.theme.noorFloatSpec
import kotlin.math.roundToInt

@Composable
internal fun DailyIbadahKhatmahContent(
    appState: AppState,
    khatmahPlan: KhatmahPlan,
    lang: AppLanguage,
    animationsEnabled: Boolean
) {
    val dailyPages = khatmahPlan.dailyRequiredPages()
    val progressPct = (khatmahPlan.progressFraction * 100f).roundToInt().coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = khatmahPlan.progressFraction,
        animationSpec = noorFloatSpec(animationsEnabled),
        label = "dash_khatmah_progress"
    )
    val currentSurahNum = KhatmahManager.surahNumberForPage(khatmahPlan.safeCurrentPage)
    val currentSurah = QuranRepository.curatedSurahs.getOrNull(currentSurahNum - 1)
    val currentSurahLabel = when {
        currentSurah == null -> "${StringKey.MUSHAF_PAGE_NUMBER.resolve(lang)} ${khatmahPlan.safeCurrentPage}"
        lang == AppLanguage.ARABIC -> "سورة ${currentSurah.arabicName}"
        lang == AppLanguage.FRENCH -> "Sourate ${currentSurah.frenchName}"
        else -> "Surah ${currentSurah.englishName}"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { appState.navigateTo(AppScreen.KHATMAH) }
            .testTag("dashboard_khatmah_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                Icon(
                    imageVector = Icons.Default.BookmarkAdded,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$currentSurahLabel • ${StringKey.MUSHAF_PAGE_NUMBER.resolve(lang)} ${khatmahPlan.safeCurrentPage} / ${KhatmahManager.TOTAL_MUSHAF_PAGES}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "$progressPct%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (khatmahPlan.status == KhatmahStatus.COMPLETED) {
                    StringKey.KHATMAH_COMPLETED_TITLE.resolve(lang)
                } else {
                    "${StringKey.KHATMAH_DAILY_PORTION.resolve(lang)}: $dailyPages ${StringKey.KHATMAH_PAGES_UNIT.resolve(lang)}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                onClick = {
                    val targetSurah = KhatmahManager.surahNumberForPage(khatmahPlan.safeCurrentPage)
                    appState.requestOpenSurah(targetSurah, 1)
                    appState.navigateTo(AppScreen.QURAN)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_dashboard_khatmah_read_portion")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = StringKey.KHATMAH_READ_PORTION_BTN.resolve(lang),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun DailyIbadahAzkarContent(
    appState: AppState,
    morningDone: Int,
    morningTotal: Int,
    eveningDone: Int,
    eveningTotal: Int,
    totalAzkarDone: Int,
    totalAzkarCount: Int,
    lang: AppLanguage,
    animationsEnabled: Boolean
) {
    val azkarProgressFraction = (totalAzkarDone.toFloat() / totalAzkarCount.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = azkarProgressFraction,
        animationSpec = noorFloatSpec(animationsEnabled),
        label = "dash_azkar_progress"
    )
    val allDailyAzkarDone = totalAzkarDone >= totalAzkarCount

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { appState.navigateTo(AppScreen.AZKAR) }
            .testTag("dashboard_azkar_tracker_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                Icon(
                    imageVector = if (allDailyAzkarDone) Icons.Default.CheckCircle else Icons.Default.AutoStories,
                    contentDescription = null,
                    tint = if (allDailyAzkarDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${StringKey.AZKAR_DAILY_COMPLETED_PROGRESS.resolve(lang)} $totalAzkarDone ${StringKey.AZKAR_OF_LABEL.resolve(lang)} $totalAzkarCount",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = { appState.navigateTo(AppScreen.AZKAR) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = StringKey.NAV_AZKAR.resolve(lang),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AzkarPeriodPill(
                label = StringKey.AZKAR_MORNING.resolve(lang),
                doneCount = morningDone,
                totalCount = morningTotal,
                icon = Icons.Default.WbSunny,
                modifier = Modifier.weight(1f)
            )
            AzkarPeriodPill(
                label = StringKey.AZKAR_EVENING.resolve(lang),
                doneCount = eveningDone,
                totalCount = eveningTotal,
                icon = Icons.Default.NightsStay,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AzkarPeriodPill(
    label: String,
    doneCount: Int,
    totalCount: Int,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val isComplete = totalCount > 0 && doneCount >= totalCount
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isComplete) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isComplete) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isComplete) Icons.Default.CheckCircle else icon,
                contentDescription = null,
                tint = if (isComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$doneCount / $totalCount",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
