package com.example.desktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.AyahSearchResult
import com.example.data.quran.KhatmahManager
import com.example.data.quran.MushafPageMapper
import com.example.core.NourLog
import com.example.data.quran.QuranRepository
import com.example.data.quran.RevelationType
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.NoorLogo
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.theme.QuranFontFamily
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private enum class QuranLibraryTab { SURAHS, JUZ, BOOKMARKS }

@Composable
fun QuranScreen(state: DesktopState) {
    val surah = state.selectedSurah
    if (surah == null) {
        QuranLibrary(state)
    } else {
        QuranReader(state, surah)
    }
}

@Composable
private fun QuranLibrary(state: DesktopState) {
    val language = state.language
    var tab by remember { mutableStateOf(QuranLibraryTab.SURAHS) }
    var query by remember { mutableStateOf("") }
    var ayahMode by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var filter by remember { mutableStateOf(0) } // 0 all, 1 Meccan, 2 Medinan

    LaunchedEffect(state.searchFocusRequest) {
        if (state.searchFocusRequest > 0) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    LaunchedEffect(ayahMode, query) {
        if (!ayahMode || query.trim().length < 2) {
            state.quranSearchResults = null
            state.quranSearchBusy = false
            return@LaunchedEffect
        }
        delay(220)
        state.quranSearchBusy = true
        val outcome = withContext(Dispatchers.Default) {
            runCatching { QuranRepository.searchAllAyahs(query, 80) }
                .onFailure { NourLog.warn("QuranScreen.search(\"$query\")", it) }
        }
        state.quranSearchResults = outcome.getOrDefault(emptyList())
        if (outcome.isFailure) {
            state.message = tr(
                language,
                "تعذّر البحث في القرآن، حاول مرة أخرى",
                "Quran search failed, please try again",
                "La recherche dans le Coran a échoué, réessayez"
            )
        }
        state.quranSearchBusy = false
    }

    val surahs = remember(query, filter) {
        val base = QuranRepository.searchCuratedSurahs(query)
        when (filter) {
            1 -> base.filter { it.revelationType == RevelationType.MECCAN }
            2 -> base.filter { it.revelationType == RevelationType.MEDINAN }
            else -> base
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 24.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    state.t(DesktopScreen.QURAN.titleKey),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    localizeDigits(
                        tr(
                            language,
                            "المصحف الشريف كاملاً • 114 سورة • 6236 آية مع التفسير والترجمة",
                            "The complete Quran • 114 surahs • 6,236 ayahs with tafsir and translation",
                            "Le Coran complet • 114 sourates • 6 236 versets avec tafsir et traduction"
                        ),
                        language
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val last = state.snapshot.lastReadPosition
            if (last != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    modifier = Modifier.clickable { state.openSurah(last.surahNumber) }
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MenuBook, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            tr(language, "متابعة القراءة", "Continue reading", "Continuer"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                placeholder = {
                    Text(
                        if (ayahMode) tr(language, "ابحث في نص القرآن أو اكتب 2:255", "Search the Quran text or 2:255", "Rechercher dans le Coran ou 2:255")
                        else tr(language, "ابحث باسم السورة أو رقمها…", "Search by surah name or number…", "Chercher par nom ou numéro…")
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    focusManager.clearFocus()
                    if (!ayahMode && surahs.size == 1) state.openSurah(surahs.first().number)
                })
            )
            FilterChip(
                selected = ayahMode,
                onClick = { ayahMode = !ayahMode },
                label = { Text(tr(language, "بحث الآيات", "Ayah search", "Versets")) }
            )
            FilterChip(
                selected = tab == QuranLibraryTab.BOOKMARKS,
                onClick = { tab = QuranLibraryTab.BOOKMARKS },
                label = { Text(tr(language, "المحفوظات", "Bookmarks", "Favoris")) }
            )
        }
        Spacer(Modifier.height(10.dp))

        if (ayahMode) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    query.trim().length < 2 -> EmptyQuranHint(
                        tr(language, "اكتب كلمتين على الأقل، أو رقم سورة وآية مثل 2:255", "Type at least two letters, or a reference like 2:255", "Tapez au moins deux lettres, ou 2:255")
                    )
                    state.quranSearchBusy -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    state.quranSearchResults.isNullOrEmpty() -> EmptyQuranHint(
                        tr(language, "لا توجد نتائج مطابقة", "No matching ayahs", "Aucun verset correspondant")
                    )
                    else -> {
                        val results = state.quranSearchResults.orEmpty()
                        LazyColumn(
                            Modifier.fillMaxSize().padding(horizontal = 32.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Text(
                                    tr(
                                        language,
                                        "${localizeDigits(results.size, language)} نتيجة",
                                        "${results.size} results",
                                        "${results.size} résultats"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(results, key = { it.ayah.id }) { result ->
                                AyahSearchCard(state, result)
                            }
                            item { Spacer(Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        } else {
            when (tab) {
                QuranLibraryTab.SURAHS -> {
                    Row(
                        Modifier.padding(horizontal = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(filter == 0, { filter = 0 }, label = { Text(tr(language, "الكل", "All", "Toutes")) })
                        FilterChip(filter == 1, { filter = 1 }, label = { Text(tr(language, "مكية", "Meccan", "Mecquoise")) })
                        FilterChip(filter == 2, { filter = 2 }, label = { Text(tr(language, "مدنية", "Medinan", "Médinoise")) })
                        Spacer(Modifier.weight(1f))
                        Text(
                            tr(language, "اضغط على أي سورة لفتح المصحف", "Click any surah to open the reader", "Cliquez sur une sourate"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(250.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 32.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(surahs, key = { it.number }) { item ->
                            SurahCard(state, item.number) { state.openSurah(item.number) }
                        }
                    }
                }
                QuranLibraryTab.JUZ -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(190.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 32.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(30) { index ->
                            val juz = index + 1
                            val startPage = MushafPageMapper.startPageForJuz(juz)
                            val surahNumber = KhatmahManager.surahNumberForPage(startPage)
                            NoorCard(Modifier.fillMaxWidth().clickable { state.openSurah(surahNumber) }) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(42.dp)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            localizeDigits(juz, language),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            tr(language, "الجزء $juz", "Juz $juz", "Juz $juz"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            tr(language, "صفحة ${localizeDigits(startPage, language)}", "Page ${localizeDigits(startPage, language)}", "Page ${localizeDigits(startPage, language)}"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                QuranLibraryTab.BOOKMARKS -> {
                    val bookmarks = state.snapshot.quranBookmarks
                    if (bookmarks.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            EmptyQuranHint(tr(language, "لا توجد آيات محفوظة بعد", "No saved ayahs yet", "Aucun verset enregistré"))
                        }
                    } else {
                        LazyColumn(
                            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 32.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(bookmarks, key = { "${it.surahNumber}:${it.ayahNumber}" }) { bookmark ->
                                val surah = QuranRepository.surahByNumber(bookmark.surahNumber)
                                NoorCard(
                                    Modifier.fillMaxWidth().clickable { state.openSurah(bookmark.surahNumber) }
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Bookmark, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                tr(language, "سورة ${surah.arabicName}", "Surah ${surah.englishName}", "Sourate ${surah.frenchName}"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                tr(language, "الآية ${bookmark.ayahNumber}", "Ayah ${bookmark.ayahNumber}", "Verset ${bookmark.ayahNumber}"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { state.toggleBookmark(bookmark.surahNumber, bookmark.ayahNumber) }) {
                                            Icon(Icons.Filled.Delete, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun SurahCard(state: DesktopState, number: Int, onClick: () -> Unit) {
    val language = state.language
    val surah = QuranRepository.surahByNumber(number)
    NoorCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    localizeDigits(number, language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    surah.arabicName,
                    fontFamily = QuranFontFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    when (language) {
                        AppLanguage.ARABIC -> "${surah.englishName} • ${localizeDigits(surah.versesCount, language)} آية"
                        AppLanguage.ENGLISH -> "${surah.englishMeaning} • ${surah.versesCount} verses"
                        AppLanguage.FRENCH -> "${surah.frenchMeaning} • ${surah.versesCount} versets"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
            ) {
                Text(
                    when (surah.revelationType) {
                        RevelationType.MECCAN -> tr(language, "مكية", "Meccan", "Mecquoise")
                        RevelationType.MEDINAN -> tr(language, "مدنية", "Medinan", "Médinoise")
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun AyahSearchCard(state: DesktopState, result: AyahSearchResult) {
    val language = state.language
    NoorCard(Modifier.fillMaxWidth().clickable {
        state.openSurah(result.surah.number)
        state.focusedAyah = result.ayah.id
    }) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${result.surah.arabicName} • ${localizeDigits(result.ayah.ayahNumber, language)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                Text(
                    localizeDigits("${result.surah.number}:${result.ayah.ayahNumber}", language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                result.ayah.arabicText,
                fontFamily = QuranFontFamily,
                fontSize = 21.sp,
                lineHeight = 40.sp,
                textAlign = TextAlign.Right,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            val translation = when (language) {
                AppLanguage.ARABIC -> ""
                AppLanguage.ENGLISH -> result.ayah.englishTranslation
                AppLanguage.FRENCH -> result.ayah.frenchTranslation
            }
            if (translation.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    translation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EmptyQuranHint(text: String) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(80.dp))
        NoorLogo(60)
        Spacer(Modifier.height(14.dp))
        Text(
            "﷽",
            fontFamily = QuranFontFamily,
            fontSize = 34.sp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
