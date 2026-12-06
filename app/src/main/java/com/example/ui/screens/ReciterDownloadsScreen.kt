package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.prayer.PrayerTimesRepository
import com.example.data.quran.QuranReciter
import com.example.data.quran.QuranRepository
import com.example.data.quran.ReciterDownloadManager
import com.example.data.quran.SurahDownloadState
import com.example.data.quran.SurahDownloadStatus
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Dedicated audio-only Surah Download Manager opened when selecting a Reciter in Settings.
 * Surahs in this list CANNOT be opened for reading; every row exposes strictly
 * Download / Stop-Cancel / Delete audio actions.
 */
@Composable
fun ReciterDownloadsScreen(
    reciter: QuranReciter,
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val coroutineScope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = true) {
        onBack()
    }

    LaunchedEffect(reciter) {
        ReciterDownloadManager.refreshReciterMetadataIfNeeded(appContext)
        ReciterDownloadManager.refreshReciterDownloadedCount(appContext, reciter)
    }

    val downloadedCounts by ReciterDownloadManager.reciterDownloadedCounts.collectAsStateWithLifecycle()
    val revision = ReciterDownloadManager.stateRevision
    val downloadedCount = downloadedCounts[reciter.id] ?: 0
    val isAnyActive = ReciterDownloadManager.isAnyDownloadActive(reciter)

    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            QuranRepository.curatedSurahs
        } else {
            QuranRepository.searchCuratedSurahs(searchQuery)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("reciter_downloads_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reciter_downloads_header"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reciter.nameKey.resolve(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${StringKey.RECITER_DOWNLOADED_COUNT.resolve(language)}: $downloadedCount / 114",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = StringKey.RECITER_AUDIO_ONLY_HINT.resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                if (!PrayerTimesRepository.isNetworkAvailable(appContext)) {
                                    Toast.makeText(
                                        appContext,
                                        StringKey.RECITER_DOWNLOAD_FAILED_MSG.resolve(language),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    coroutineScope.launch(Dispatchers.IO) {
                                        ReciterDownloadManager.enqueueAllMissingSurahs(appContext, reciter)
                                    }
                                }
                            },
                            enabled = downloadedCount < 114,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("btn_download_all_surahs"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = StringKey.RECITER_DOWNLOAD_ALL_BTN.resolve(language),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isAnyActive) {
                            FilledTonalButton(
                                onClick = {
                                    coroutineScope.launch(Dispatchers.IO) {
                                        ReciterDownloadManager.cancelAllForReciter(appContext, reciter)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_stop_all_downloads"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = StringKey.RECITER_STOP_ALL_BTN.resolve(language),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reciter_surah_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text(
                        text = StringKey.RECITER_SEARCH_SURAH_HINT.resolve(language),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = StringKey.CLEAR_SEARCH.resolve(language)
                            )
                        }
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("reciter_surahs_list"),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filteredSurahs,
                    key = { it.number },
                    contentType = { "reciter_surah_row" }
                ) { surah ->
                    val downloadState by produceState(
                        initialValue = SurahDownloadState(SurahDownloadStatus.NOT_DOWNLOADED),
                        key1 = reciter.id,
                        key2 = surah.number,
                        key3 = revision
                    ) {
                        value = withContext(Dispatchers.IO) {
                            ReciterDownloadManager.getSurahState(
                                context = appContext,
                                reciter = reciter,
                                surahNumber = surah.number,
                                totalAyahs = surah.versesCount
                            )
                        }
                    }
                    ReciterSurahDownloadRow(
                        surah = surah,
                        downloadStatus = downloadState.status,
                        progress = downloadState.progress,
                        language = language,
                        onDownload = {
                            ReciterDownloadManager.enqueueSurahDownload(
                                context = appContext,
                                reciter = reciter,
                                surahNumber = surah.number,
                                totalAyahs = surah.versesCount
                            ) { ok ->
                                if (!ok) {
                                    coroutineScope.launch {
                                        val latest = withContext(Dispatchers.IO) {
                                            ReciterDownloadManager.getSurahState(
                                                appContext,
                                                reciter,
                                                surah.number,
                                                surah.versesCount
                                            )
                                        }
                                        if (latest.status == SurahDownloadStatus.FAILED) {
                                            Toast.makeText(
                                                appContext,
                                                StringKey.RECITER_DOWNLOAD_FAILED_MSG.resolve(language),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        },
                        onCancel = {
                            coroutineScope.launch(Dispatchers.IO) {
                                ReciterDownloadManager.cancelSurahDownload(appContext, reciter, surah.number)
                            }
                        },
                        onDelete = {
                            coroutineScope.launch(Dispatchers.IO) {
                                ReciterDownloadManager.deleteSurahDownload(appContext, reciter, surah.number)
                            }
                        }
                    )
                }
            }
        }
    }
}
