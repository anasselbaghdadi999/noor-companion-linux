package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.quran.Ayah
import com.example.data.quran.AyahSearchResult
import com.example.data.quran.CuratedSurah
import com.example.data.quran.QuranBookmark
import com.example.data.quran.QuranRepository
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve

private val QURAN_FILTER_CHIPS = listOf(
    0 to StringKey.ALL_CATEGORIES,
    1 to StringKey.REVELATION_MECCAN,
    2 to StringKey.REVELATION_MEDINAN,
    3 to StringKey.JUZ_AMMA,
    4 to StringKey.SHORT_SURAHS
)

@Composable
internal fun QuranIndexListContent(
    listState: LazyListState,
    language: AppLanguage,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    bookmarksCount: Int,
    onOpenBookmarksSheet: () -> Unit,
    resumeTarget: QuranBookmark?,
    isShowingManualBookmark: Boolean,
    onResumeReading: (CuratedSurah, Int) -> Unit,
    onClearResumeBookmark: () -> Unit,
    randomAyah: Ayah,
    isReflectionExpanded: Boolean,
    isFetchingRandomAyah: Boolean,
    onToggleReflectionExpand: () -> Unit,
    onRefreshRandomAyah: () -> Unit,
    onCopyRandomAyah: () -> Unit,
    onOpenRandomAyahSurah: () -> Unit,
    selectedBrowseTab: Int,
    onSelectBrowseTab: (Int) -> Unit,
    isSearchingAyahs: Boolean,
    ayahSearchResults: List<AyahSearchResult>,
    onSelectAyahSearchResult: (AyahSearchResult) -> Unit,
    selectedFilterCategory: Int,
    onSelectFilterCategory: (Int) -> Unit,
    filteredSurahs: List<CuratedSurah>,
    offlineReadySurahIds: Set<Int>,
    bookmarkedAyahBySurah: Map<Int, Int>,
    onSelectSurah: (CuratedSurah, Int?) -> Unit,
    onSelectJuz: (Int, Int) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("quran_screen"),
        contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp)
    ) {
        item(key = "quran_search_bar", contentType = "search_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = StringKey.QURAN_SEARCH_HINT.resolve(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = { keyboardController?.hide() }
                                ),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quran_search_field")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = StringKey.CLEAR_SEARCH.resolve(language),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    onClick = onOpenBookmarksSheet,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .height(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_open_bookmarks_sheet")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmarks,
                            contentDescription = StringKey.QURAN_BOOKMARKS_TITLE.resolve(language),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$bookmarksCount",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        if (resumeTarget != null && searchQuery.isBlank()) {
            val resumeSurah = QuranRepository.curatedSurahs
                .getOrNull(resumeTarget.surahNumber - 1)
                ?.takeIf { it.number == resumeTarget.surahNumber }
                ?: QuranRepository.curatedSurahs.find { it.number == resumeTarget.surahNumber }
            if (resumeSurah != null) {
                item(key = "resume_bookmark_card", contentType = "resume_card") {
                    CompactContinueReadingStrip(
                        bookmark = resumeTarget,
                        surah = resumeSurah,
                        language = language,
                        showClearAction = isShowingManualBookmark,
                        onResumeClick = { onResumeReading(resumeSurah, resumeTarget.ayahNumber) },
                        onClearClick = onClearResumeBookmark
                    )
                }
            }
        }

        if (searchQuery.isBlank()) {
            item(key = "random_ayah_card", contentType = "random_ayah") {
                CompactReflectionStrip(
                    randomAyah = randomAyah,
                    language = language,
                    expanded = isReflectionExpanded,
                    isRefreshing = isFetchingRandomAyah,
                    onToggleExpand = onToggleReflectionExpand,
                    onRefresh = onRefreshRandomAyah,
                    onCopy = onCopyRandomAyah,
                    onOpenSurah = onOpenRandomAyahSurah
                )
            }
        }

        item(key = "browse_tabs", contentType = "browse_tabs") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    QuranIndexSegmentTab(
                        label = StringKey.QURAN_TAB_SURAHS.resolve(language),
                        selected = selectedBrowseTab == 0,
                        onClick = { onSelectBrowseTab(0) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_tab_surahs")
                    )
                    QuranIndexSegmentTab(
                        label = StringKey.QURAN_TAB_JUZ.resolve(language),
                        selected = selectedBrowseTab == 1,
                        onClick = { onSelectBrowseTab(1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_tab_juz")
                    )
                }
            }
        }

        if (isSearchingAyahs) {
            item(key = "ayah_searching_indicator", contentType = "loading") {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        if (ayahSearchResults.isNotEmpty()) {
            item(key = "ayah_search_header", contentType = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = StringKey.QURAN_AYAH_SEARCH_RESULTS.resolve(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "${ayahSearchResults.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            items(
                items = ayahSearchResults,
                key = { "ayah_res_${it.ayah.id}" },
                contentType = { "ayah_search_result" }
            ) { result ->
                AyahSearchResultRow(
                    result = result,
                    language = langFor(language),
                    searchQuery = searchQuery,
                    onClick = {
                        keyboardController?.hide()
                        onSelectAyahSearchResult(result)
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
            }
        }

        if (selectedBrowseTab == 0 || searchQuery.isNotBlank()) {
            if (searchQuery.isBlank()) {
                item(key = "filter_chips_row", contentType = "filter_chips") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .testTag("quran_category_chips")
                    ) {
                        items(
                            items = QURAN_FILTER_CHIPS,
                            key = { it.first },
                            contentType = { "filter_chip" }
                        ) { (id, labelKey) ->
                            val selected = selectedFilterCategory == id
                            Surface(
                                onClick = { onSelectFilterCategory(id) },
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("filter_chip_$id")
                            ) {
                                Text(
                                    text = labelKey.resolve(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (filteredSurahs.isEmpty() && ayahSearchResults.isEmpty() && !isSearchingAyahs) {
                item(key = "surahs_empty_state", contentType = "empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = StringKey.SEARCH_NO_RESULTS.resolve(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(
                items = filteredSurahs,
                key = { it.number },
                contentType = { "surah_row" }
            ) { surah ->
                val isOfflineReady = surah.number in offlineReadySurahIds
                val bookmarkedAyah = bookmarkedAyahBySurah[surah.number]
                SurahEditorialRow(
                    surah = surah,
                    language = language,
                    isOfflineReady = isOfflineReady,
                    bookmarkedAyahNumber = bookmarkedAyah,
                    onClick = { onSelectSurah(surah, bookmarkedAyah) },
                    modifier = Modifier.testTag("curated_surah_${surah.number}")
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
            }
        } else {
            items(
                items = QuranRepository.allJuzList,
                key = { "juz_${it.juzNumber}" },
                contentType = { "juz_row" }
            ) { juz ->
                JuzEditorialRow(
                    juz = juz,
                    language = language,
                    onClick = { onSelectJuz(juz.startSurah, juz.startAyah) }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
            }
        }
    }
}

private fun langFor(language: AppLanguage): AppLanguage = language
