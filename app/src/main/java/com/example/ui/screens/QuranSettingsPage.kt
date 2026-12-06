package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.quran.QuranReciter
import com.example.data.quran.ReciterDownloadManager
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorColorSpec

@Composable
fun QuranSettingsPage(
    appState: AppState,
    onOpenReciterDownloads: (QuranReciter) -> Unit
) {
    val lang = appState.language
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val animationsEnabled = LocalAnimationsEnabled.current
    val downloadedCounts by ReciterDownloadManager.reciterDownloadedCounts.collectAsStateWithLifecycle()

    LaunchedEffect(appContext) {
        ReciterDownloadManager.refreshAllReciterDownloadedCounts(appContext)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_reciter_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = StringKey.QURAN_SINGLE_AYAH_RECITER_NOTE.resolve(lang),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        QuranReciter.entries.forEach { reciter ->
            val isSelected = appState.selectedReciter == reciter
            val downloadedCount = downloadedCounts[reciter.id] ?: 0
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                animationSpec = noorColorSpec(animationsEnabled),
                label = "reciter_bg_${reciter.id}"
            )
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { appState.setSelectedReciter(reciter) }
                    .testTag("setting_reciter_${reciter.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isSelected) 2.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reciter.nameKey.resolve(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        val capabilityLabel = if (reciter.supportsPerAyah) {
                            StringKey.QURAN_RECITER_PER_AYAH_BADGE.resolve(lang)
                        } else {
                            StringKey.QURAN_RECITER_FULL_SURAH_ONLY_BADGE.resolve(lang)
                        }
                        Text(
                            text = "$capabilityLabel • ${StringKey.RECITER_DOWNLOADED_COUNT.resolve(lang)}: $downloadedCount / 114",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { onOpenReciterDownloads(reciter) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_reciter_downloads_${reciter.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DownloadForOffline,
                                contentDescription = StringKey.RECITER_DOWNLOADS_SUBTITLE.resolve(lang),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
