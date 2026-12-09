package com.example.desktop.ui.screens

import androidx.compose.foundation.ContextMenuArea
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.Ayah
import com.example.data.quran.QuranReadingStyle
import com.example.data.quran.QuranRepository
import com.example.data.quran.QuranReciter
import com.example.desktop.DesktopState
import com.example.desktop.platform.NourAudio
import com.example.desktop.platform.RecitationDownloader
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.theme.QuranFontFamily
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.ui.theme.SepiaPaperBackground
import com.example.ui.theme.SepiaPaperBorder
import com.example.ui.theme.SepiaPaperInk
import com.example.ui.theme.SepiaPaperSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QuranReader(state: DesktopState, surahNumber: Int) {
    val language = state.language
    val surah = QuranRepository.surahByNumber(surahNumber)
    val ayahs = remember(surahNumber) { QuranRepository.loadSurahAyahs(surahNumber) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val initialPage = state.pendingPage
    var readingStyle by remember(surahNumber) {
        mutableStateOf(
            if (initialPage != null) QuranReadingStyle.PAGES_604 else state.snapshot.quranReadingStyle
        )
    }
    var showTafsir by remember { mutableStateOf<Ayah?>(null) }
    var bookmarkTarget by remember { mutableStateOf<Ayah?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var revealed by remember(surahNumber) { mutableStateOf(emptySet<Int>()) }
    var page by remember(surahNumber) {
        mutableStateOf(initialPage ?: QuranRepository.pageForAyah(surahNumber, 1))
    }
    val audio = NourAudio.state
    val onBookmarkAyah: (Ayah) -> Unit = { ayah ->
        if (state.isBookmarked(ayah.surahNumber, ayah.ayahNumber)) {
            state.toggleBookmark(ayah.surahNumber, ayah.ayahNumber)
        } else if (state.snapshot.quranBookmarks.isNotEmpty()) {
            bookmarkTarget = ayah
        } else {
            state.toggleBookmark(ayah.surahNumber, ayah.ayahNumber)
        }
    }
    val onCopyAyah: (Ayah) -> Unit = { ayah ->
        clipboard.setText(
            AnnotatedString(
                "${ayah.arabicText}\n\nسورة ${ayah.surahArabicName} — الآية ${localizeDigits(ayah.ayahNumber, language)}"
            )
        )
        state.message = tr(language, "تم النسخ", "Copied", "Copié")
    }
    val onPlayAyah: (Ayah) -> Unit = { ayah ->
        val url = state.snapshot.selectedReciter.ayahUrl(ayah.surahNumber, ayah.ayahNumber)
            ?: state.snapshot.selectedReciter.surahUrl(ayah.surahNumber)
        NourAudio.playUrl(url, "سورة ${ayah.surahArabicName} • ${localizeDigits(ayah.ayahNumber, language)}")
    }

    LaunchedEffect(state.focusedAyah, ayahs.size) {
        if (readingStyle == QuranReadingStyle.PAGES_604) {
            val focused = state.focusedAyah?.let { id -> ayahs.firstOrNull { it.id == id } }
            if (focused != null) page = QuranRepository.pageForAyah(surahNumber, focused.ayahNumber)
        } else {
            val focused = state.focusedAyah
            if (focused != null) {
                val index = ayahs.indexOfFirst { it.id == focused }
                if (index >= 0) listState.animateScrollToItem(index + 1)
            }
        }
    }

    LaunchedEffect(surahNumber) {
        state.refreshDownloads()
        state.pendingPage = null
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { state.closeSurah() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "سورة ${surah.arabicName}",
                    fontFamily = QuranFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    when (language) {
                        AppLanguage.ARABIC -> "${revelationLabel(surah, language)} • ${localizeDigits(surah.versesCount, language)} آية • الجزء ${localizeDigits(surah.juz, language)}"
                        AppLanguage.ENGLISH -> "Surah ${surah.englishName} • ${localizeDigits(surah.versesCount, language)} verses • Juz ${localizeDigits(surah.juz, language)}"
                        AppLanguage.FRENCH -> "Sourate ${surah.frenchName} • ${localizeDigits(surah.versesCount, language)} versets • Juz ${localizeDigits(surah.juz, language)}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilterChip(
                selected = readingStyle == QuranReadingStyle.VERSE_BY_VERSE,
                onClick = { readingStyle = QuranReadingStyle.VERSE_BY_VERSE },
                label = { Text(tr(language, "آية آية", "Verses", "Verset")) }
            )
            Spacer(Modifier.width(6.dp))
            FilterChip(
                selected = readingStyle == QuranReadingStyle.CONTINUOUS_MUSHAF,
                onClick = { readingStyle = QuranReadingStyle.CONTINUOUS_MUSHAF },
                label = { Text(tr(language, "مصحف", "Mushaf", "Mushaf")) }
            )
            Spacer(Modifier.width(6.dp))
            FilterChip(
                selected = readingStyle == QuranReadingStyle.PAGES_604,
                onClick = { readingStyle = QuranReadingStyle.PAGES_604 },
                label = { Text(tr(language, "604 صفحة", "604 pages", "604 pages")) }
            )
            Spacer(Modifier.width(10.dp))
            IconButton(onClick = { state.bumpQuranFont(-1) }) {
                Icon(Icons.Filled.TextDecrease, null, Modifier.size(20.dp))
            }
            Text(
                localizeDigits(state.snapshot.quranFontSizeSp, language),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(onClick = { state.bumpQuranFont(1) }) {
                Icon(Icons.Filled.TextIncrease, null, Modifier.size(20.dp))
            }
            IconButton(onClick = { state.setInlineTafsir(!state.snapshot.isInlineTafsirMode) }) {
                Icon(
                    Icons.Filled.AutoStories,
                    contentDescription = tr(language, "التفسير أسفل الآيات", "Inline tafsir", "Tafsir sous les versets"),
                    modifier = Modifier.size(20.dp),
                    tint = if (state.snapshot.isInlineTafsirMode) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(4.dp))
            if (audio.playing || audio.loading) {
                IconButton(onClick = { NourAudio.togglePlayPause() }) {
                    Icon(
                        if (audio.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { NourAudio.stop() }) {
                    Icon(Icons.Filled.Stop, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                IconButton(onClick = {
                    val local = state.localAudioFile(surahNumber)
                    if (local.isFile) {
                        NourAudio.playFile(local, "سورة ${surah.arabicName}")
                    } else {
                        NourAudio.playUrl(
                            state.snapshot.selectedReciter.surahUrl(surahNumber),
                            "سورة ${surah.arabicName}"
                        )
                    }
                }) {
                    Icon(Icons.Filled.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            if (state.downloadingSurah == surahNumber) {
                LinearProgressIndicator(
                    progress = { state.downloadProgress },
                    modifier = Modifier.width(80.dp)
                )
            } else {
                IconButton(onClick = {
                    scope.launch {
                        state.downloadingSurah = surahNumber
                        state.downloadProgress = 0f
                        runCatching {
                            RecitationDownloader.download(
                                state.paths,
                                state.snapshot.selectedReciter,
                                surahNumber
                            ) { state.downloadProgress = it }
                        }.onSuccess {
                            state.refreshDownloads()
                            state.message = tr(language, "تم تحميل السورة للاستماع دون اتصال", "Surah downloaded for offline listening", "Sourate téléchargée")
                        }.onFailure {
                            state.message = tr(language, "تعذر التحميل: ${it.message}", "Download failed: ${it.message}", "Échec : ${it.message}")
                        }
                        state.downloadingSurah = null
                    }
                }) {
                    Icon(
                        if (state.localAudioExists(surahNumber)) Icons.Filled.Check else Icons.Filled.Download,
                        null,
                        tint = if (state.localAudioExists(surahNumber)) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Filled.MoreVert, null)
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(tr(language, "الوضع الورقي (سيبيًا)", "Sepia paper mode", "Mode papier sépia")) },
                        trailingIcon = {
                            Switch(
                                checked = state.snapshot.isMushafSepiaMode,
                                onCheckedChange = { state.setSepia(it) }
                            )
                        },
                        onClick = { state.setSepia(!state.snapshot.isMushafSepiaMode) }
                    )
                    DropdownMenuItem(
                        text = { Text(tr(language, "وضع الحفظ (إخفاء النص)", "Hifz hide mode", "Mode mémorisation")) },
                        trailingIcon = {
                            Switch(
                                checked = state.snapshot.isHifzHideMode,
                                onCheckedChange = { state.setHifzHide(it) }
                            )
                        },
                        onClick = { state.setHifzHide(!state.snapshot.isHifzHideMode) }
                    )
                    DropdownMenuItem(
                        text = { Text(tr(language, "صوت القارئ", "Reciter", "Récitateur")) },
                        onClick = { showMenu = false }
                    )
                    QuranReciter.entries.forEach { reciter ->
                        DropdownMenuItem(
                            text = { Text(state.t(reciter.nameKey)) },
                            leadingIcon = {
                                if (reciter == state.snapshot.selectedReciter) {
                                    Icon(Icons.Filled.Check, null, Modifier.size(16.dp))
                                }
                            },
                            onClick = {
                                state.setReciter(reciter)
                                showMenu = false
                            }
                        )
                    }
                }
            }
        }

        if (audio.title.isNotBlank() && (audio.playing || audio.loading)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.VolumeUp, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text(
                    audio.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                listOf(0.75f, 1f, 1.25f, 1.5f).forEach { rate ->
                    TextButton(onClick = { NourAudio.setRate(rate) }) {
                        Text(
                            "${rate}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (audio.rate == rate) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        when (readingStyle) {
            QuranReadingStyle.PAGES_604 -> PageReader(
                state = state,
                surahNumber = surahNumber,
                page = page,
                onPageChange = { page = it },
                onTafsir = { showTafsir = it },
                onBookmark = onBookmarkAyah,
                onCopy = onCopyAyah,
                onPlay = onPlayAyah
            )
            QuranReadingStyle.CONTINUOUS_MUSHAF -> ContinuousReader(
                state = state,
                surahNumber = surahNumber,
                ayahs = ayahs,
                onTafsir = { showTafsir = it },
                onBookmark = onBookmarkAyah,
                onCopy = onCopyAyah,
                onPlay = onPlayAyah
            )
            QuranReadingStyle.VERSE_BY_VERSE -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 28.dp, end = 28.dp, bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "header") {
                    ReaderHeader(state, surahNumber, language)
                }
                items(ayahs, key = { it.id }) { ayah ->
                    val hidden = state.snapshot.isHifzHideMode &&
                        ayah.id !in revealed &&
                        ayah.ayahNumber != 1
                    AyahCard(
                        state = state,
                        ayah = ayah,
                        hidden = hidden,
                        focused = state.focusedAyah == ayah.id,
                        onReveal = { revealed = revealed + ayah.id },
                        onTap = {
                            state.focusedAyah = ayah.id
                            state.markLastRead(surahNumber, ayah.ayahNumber)
                        },
                        onTafsir = { showTafsir = ayah },
                        onBookmark = {
                            if (state.isBookmarked(ayah.surahNumber, ayah.ayahNumber)) {
                                state.toggleBookmark(ayah.surahNumber, ayah.ayahNumber)
                            } else if (state.snapshot.quranBookmarks.isNotEmpty()) {
                                bookmarkTarget = ayah
                            } else {
                                state.toggleBookmark(ayah.surahNumber, ayah.ayahNumber)
                            }
                        },
                        onCopy = {
                            clipboard.setText(
                                AnnotatedString(
                                    "${ayah.arabicText}\n\nسورة ${ayah.surahArabicName} — الآية ${localizeDigits(ayah.ayahNumber, language)}"
                                )
                            )
                            state.message = tr(language, "تم النسخ", "Copied", "Copié")
                        },
                        onPlay = {
                            val url = state.snapshot.selectedReciter.ayahUrl(surahNumber, ayah.ayahNumber)
                                ?: state.snapshot.selectedReciter.surahUrl(surahNumber)
                            NourAudio.playUrl(url, "سورة ${ayah.surahArabicName} • ${localizeDigits(ayah.ayahNumber, language)}")
                        }
                    )
                }
                item(key = "footer") {
                    ReaderFooter(state, surahNumber, language)
                }
            }
        }
    }

    showTafsir?.let { ayah ->
        AlertDialog(
            onDismissRequest = { showTafsir = null },
            title = {
                Text(
                    tr(language, "تفسير الآية ${localizeDigits(ayah.ayahNumber, language)}", "Tafsir of ayah ${localizeDigits(ayah.ayahNumber, language)}", "Tafsir du verset ${localizeDigits(ayah.ayahNumber, language)}")
                )
            },
            text = {
                Box(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                    Column {
                        Text(
                            ayah.arabicText,
                            fontFamily = QuranFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 40.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            ayah.tafsirText.ifBlank {
                                tr(
                                    language,
                                    "التفسير غير متوفر لهذه الآية في الملف المرفق. يمكنك قراءة الترجمة أدناه.",
                                    "Tafsir is not bundled for this ayah. The translation is shown below.",
                                    "Le tafsir n'est pas inclus pour ce verset. La traduction est ci-dessous."
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 26.sp
                        )
                        if (language != AppLanguage.ARABIC) {
                            val translation = when (language) {
                                AppLanguage.ENGLISH -> ayah.englishTranslation
                                AppLanguage.FRENCH -> ayah.frenchTranslation
                                else -> ""
                            }
                            if (translation.isNotBlank()) {
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    translation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTafsir = null }) {
                    Text(tr(language, "إغلاق", "Close", "Fermer"))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    state.toggleBookmark(surahNumber, ayah.ayahNumber)
                    showTafsir = null
                }) {
                    Text(tr(language, "حفظ الآية", "Bookmark", "Enregistrer"))
                }
            }
        )
    }

    bookmarkTarget?.let { ayah ->
        BookmarkUpdateDialog(state, ayah, onDismiss = { bookmarkTarget = null })
    }
}

@Composable
private fun BookmarkUpdateDialog(state: DesktopState, ayah: Ayah, onDismiss: () -> Unit) {
    val language = state.language
    val bookmarks = state.snapshot.quranBookmarks.sortedByDescending { it.timestampMillis }
    var selectedId by remember(bookmarks) { mutableStateOf(bookmarks.firstOrNull()?.id) }
    var addNew by remember(bookmarks) { mutableStateOf(bookmarks.isEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "موضع العلامة", "Bookmark position", "Position du signet")) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text(
                    tr(
                        language,
                        "توجد علامات محفوظة. حدّث موضع علامة سابقة لهذه الآية أو أضف علامة جديدة.",
                        "You already have bookmarks. Move an existing one to this ayah or add a new one.",
                        "Vous avez déjà des signets. Déplacez-en un vers ce verset ou ajoutez-en un nouveau."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                bookmarks.forEach { bm ->
                    val surah = QuranRepository.surahByNumber(bm.surahNumber)
                    Row(
                        Modifier.fillMaxWidth().clickable { addNew = false; selectedId = bm.id }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = !addNew && selectedId == bm.id, onClick = { addNew = false; selectedId = bm.id })
                        Column(Modifier.weight(1f)) {
                            Text("سورة ${surah.arabicName} — ${localizeDigits(bm.ayahNumber, language)}", fontWeight = FontWeight.Medium)
                            if (bm.label.isNotBlank()) Text(bm.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clickable { addNew = true }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = addNew, onClick = { addNew = true })
                    Text(tr(language, "إضافة علامة جديدة", "Add a new bookmark", "Ajouter un nouveau signet"))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val id = selectedId
                if (!addNew && id != null) {
                    state.updateQuranBookmark(id, ayah.surahNumber, ayah.ayahNumber)
                } else {
                    state.toggleBookmark(ayah.surahNumber, ayah.ayahNumber)
                }
                onDismiss()
            }) {
                Text(tr(language, "حفظ", "Save", "Enregistrer"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "إلغاء", "Cancel", "Annuler")) } }
    )
}

@Composable
private fun ReaderHeader(state: DesktopState, surahNumber: Int, language: AppLanguage) {
    val surah = QuranRepository.surahByNumber(surahNumber)
    val sepia = state.snapshot.isMushafSepiaMode
    val background = if (sepia) SepiaPaperSurface else MaterialTheme.colorScheme.surface
    val ink = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface
    val border = if (sepia) SepiaPaperBorder else MaterialTheme.colorScheme.outlineVariant
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(background)
            .padding(22.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "سورة ${surah.arabicName}",
                fontFamily = QuranFontFamily,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.primary
            )
            Text(
                when (language) {
                    AppLanguage.ARABIC -> "${revelationLabel(surah, language)} • ${localizeDigits(surah.versesCount, language)} آية"
                    AppLanguage.ENGLISH -> "${surah.englishMeaning} • ${localizeDigits(surah.versesCount, language)} verses"
                    AppLanguage.FRENCH -> "${surah.frenchMeaning} • ${localizeDigits(surah.versesCount, language)} versets"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (sepia) SepiaPaperInk.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (surahNumber != 1 && surahNumber != 9) {
                Spacer(Modifier.height(14.dp))
                Text(
                    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = QuranFontFamily,
                    fontSize = 27.sp,
                    color = ink
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(border.copy(alpha = 0.5f)))
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    tr(language, "الجزء ${localizeDigits(surah.juz, language)}", "Juz ${localizeDigits(surah.juz, language)}", "Juz ${localizeDigits(surah.juz, language)}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (sepia) SepiaPaperInk.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.snapshot.lastReadPosition?.surahNumber == surahNumber) {
                    Text(
                        tr(
                            language,
                            "آخر موضع: الآية ${state.snapshot.lastReadPosition!!.ayahNumber}",
                            "Last read: ayah ${state.snapshot.lastReadPosition!!.ayahNumber}",
                            "Dernier verset : ${state.snapshot.lastReadPosition!!.ayahNumber}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sepia) SepiaPaperInk.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AyahCard(
    state: DesktopState,
    ayah: Ayah,
    hidden: Boolean,
    focused: Boolean,
    onReveal: () -> Unit,
    onTap: () -> Unit,
    onTafsir: () -> Unit,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onPlay: () -> Unit
) {
    val language = state.language
    val sepia = state.snapshot.isMushafSepiaMode
    val bookmarked = state.isBookmarked(ayah.surahNumber, ayah.ayahNumber)
    val background = when {
        focused -> MaterialTheme.colorScheme.primary.copy(alpha = 0.07f)
        sepia -> SepiaPaperSurface
        else -> MaterialTheme.colorScheme.surface
    }
    ContextMenuArea(
        items = {
            listOf(
                ContextMenuItem(tr(language, "عرض التفسير", "View tafsir", "Voir le tafsir")) { onTafsir() },
                ContextMenuItem(
                    if (bookmarked) tr(language, "إزالة العلامة", "Remove bookmark", "Retirer le signet")
                    else tr(language, "إضافة إلى العلامات", "Add bookmark", "Ajouter un signet")
                ) { onBookmark() },
                ContextMenuItem(tr(language, "نسخ الآية", "Copy ayah", "Copier le verset")) { onCopy() },
                ContextMenuItem(tr(language, "تشغيل التلاوة", "Play recitation", "Lire la récitation")) { onPlay() },
                ContextMenuItem(tr(language, "تعليم موضع القراءة", "Save reading position", "Marquer la position")) {
                    state.markLastRead(ayah.surahNumber, ayah.ayahNumber)
                }
            )
        }
    ) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .clickable { onTap() }
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(30.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    localizeDigits(ayah.ayahNumber, language),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.weight(1f))
            if (focused) {
                Text(
                    tr(language, "موضع القراءة", "Reading position", "Position de lecture"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        if (hidden) {
            Box(
                Modifier.fillMaxWidth().height(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f))
                    .clickable { onReveal() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tr(language, "وضع الحفظ — اضغط للكشف", "Hifz mode — click to reveal", "Mode mémorisation — cliquez"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            Text(
                ayah.arabicText,
                fontFamily = QuranFontFamily,
                fontSize = state.snapshot.quranFontSizeSp.sp,
                lineHeight = (state.snapshot.quranFontSizeSp * 2.05f).sp,
                color = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (language != AppLanguage.ARABIC && !hidden) {
            val translation = when (language) {
                AppLanguage.ENGLISH -> ayah.englishTranslation
                AppLanguage.FRENCH -> ayah.frenchTranslation
                else -> ""
            }
            if (translation.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    translation,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 24.sp,
                    color = if (sepia) SepiaPaperInk.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (state.snapshot.isInlineTafsirMode && !hidden && ayah.tafsirText.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(
                        tr(language, "التفسير الميسر", "Tafsir Al-Muyassar", "Tafsir Al-Muyassar"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        ayah.tafsirText,
                        fontFamily = QuranFontFamily,
                        fontSize = 16.sp,
                        lineHeight = 28.sp,
                        textAlign = TextAlign.Right,
                        color = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBookmark) {
                Icon(
                    if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = tr(language, "حفظ", "Bookmark", "Favori"),
                    modifier = Modifier.size(18.dp),
                    tint = if (bookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                )
            }
            IconButton(onClick = onTafsir) {
                Icon(
                    Icons.Filled.MenuBook,
                    contentDescription = tr(language, "تفسير", "Tafsir", "Tafsir"),
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onCopy) {
                Icon(Icons.Filled.ContentCopy, null, Modifier.size(17.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onPlay) {
                Icon(Icons.Filled.PlayArrow, null, Modifier.size(19.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { state.markLastRead(ayah.surahNumber, ayah.ayahNumber) }) {
                Text(
                    tr(language, "علّم موضع القراءة", "Save position", "Marquer la position"),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
    }
}

private fun ayahAtTextOffset(ayahs: List<Ayah>, offset: Int): Ayah? {
    var start = 0
    ayahs.forEach { ayah ->
        val end = start + ayah.arabicText.length + " ﴿${ayah.ayahNumber}﴾".length
        if (offset < end) return ayah
        start = end + 1
    }
    return ayahs.lastOrNull()
}

/** Ayah text with a right-click menu, used by the continuous and 604-page readers. */
@Composable
private fun AyahContextText(
    state: DesktopState,
    text: String,
    ayahs: List<Ayah>,
    color: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    onTafsir: (Ayah) -> Unit,
    onBookmark: (Ayah) -> Unit,
    onCopy: (Ayah) -> Unit,
    onPlay: (Ayah) -> Unit
) {
    val language = state.language
    val density = LocalDensity.current
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    var menuTarget by remember(text) { mutableStateOf<Ayah?>(null) }
    var menuOffset by remember(text) { mutableStateOf(DpOffset.Zero) }
    Box(Modifier.fillMaxWidth()) {
        Text(
            text = text,
            fontFamily = QuranFontFamily,
            fontSize = fontSize,
            lineHeight = lineHeight,
            textAlign = TextAlign.Justify,
            color = color,
            onTextLayout = { layout = it },
            modifier = Modifier.fillMaxWidth().pointerInput(text) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            val change = event.changes.firstOrNull() ?: continue
                            val hit = layout?.let { ayahAtTextOffset(ayahs, it.getOffsetForPosition(change.position)) }
                            if (hit != null) {
                                menuOffset = with(density) {
                                    DpOffset(change.position.x.toDp(), change.position.y.toDp())
                                }
                                menuTarget = hit
                            }
                            change.consume()
                        }
                    }
                }
            }
        )
        val target = menuTarget
        if (target != null) {
            val bookmarked = state.isBookmarked(target.surahNumber, target.ayahNumber)
            DropdownMenu(
                expanded = true,
                onDismissRequest = { menuTarget = null },
                offset = menuOffset
            ) {
                DropdownMenuItem(
                    text = { Text(tr(language, "عرض التفسير", "View tafsir", "Voir le tafsir")) },
                    leadingIcon = { Icon(Icons.Filled.MenuBook, null, Modifier.size(18.dp)) },
                    onClick = { menuTarget = null; onTafsir(target) }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (bookmarked) tr(language, "إزالة العلامة", "Remove bookmark", "Retirer le signet")
                            else tr(language, "إضافة إلى العلامات", "Add bookmark", "Ajouter un signet")
                        )
                    },
                    leadingIcon = {
                        Icon(
                            if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            null,
                            Modifier.size(18.dp)
                        )
                    },
                    onClick = { menuTarget = null; onBookmark(target) }
                )
                DropdownMenuItem(
                    text = { Text(tr(language, "نسخ الآية", "Copy ayah", "Copier le verset")) },
                    leadingIcon = { Icon(Icons.Filled.ContentCopy, null, Modifier.size(17.dp)) },
                    onClick = { menuTarget = null; onCopy(target) }
                )
                DropdownMenuItem(
                    text = { Text(tr(language, "تشغيل التلاوة", "Play recitation", "Lire la récitation")) },
                    leadingIcon = { Icon(Icons.Filled.PlayArrow, null, Modifier.size(19.dp)) },
                    onClick = { menuTarget = null; onPlay(target) }
                )
                DropdownMenuItem(
                    text = { Text(tr(language, "تعليم موضع القراءة", "Save reading position", "Marquer la position")) },
                    leadingIcon = { Icon(Icons.Filled.Check, null, Modifier.size(18.dp)) },
                    onClick = {
                        menuTarget = null
                        state.markLastRead(target.surahNumber, target.ayahNumber)
                    }
                )
            }
        }
    }
}

@Composable
private fun ContinuousReader(
    state: DesktopState,
    surahNumber: Int,
    ayahs: List<Ayah>,
    onTafsir: (Ayah) -> Unit,
    onBookmark: (Ayah) -> Unit,
    onCopy: (Ayah) -> Unit,
    onPlay: (Ayah) -> Unit
) {
    val sepia = state.snapshot.isMushafSepiaMode
    val surah = QuranRepository.surahByNumber(surahNumber)
    val body = remember(ayahs) {
        ayahs.joinToString(" ") { "${it.arabicText} ﴿${it.ayahNumber}﴾" }
    }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 28.dp).padding(bottom = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (sepia) SepiaPaperSurface else MaterialTheme.colorScheme.surface)
                .padding(24.dp)
        ) {
            Column (horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "سورة ${surah.arabicName}",
                    fontFamily = QuranFontFamily,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.primary
                )
                if (surahNumber != 1 && surahNumber != 9) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        fontFamily = QuranFontFamily,
                        fontSize = 24.sp,
                        color = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(18.dp))
                AyahContextText(
                    state = state,
                    text = body,
                    ayahs = ayahs,
                    fontSize = (state.snapshot.quranFontSizeSp + 2).sp,
                    lineHeight = (state.snapshot.quranFontSizeSp * 2.2f).sp,
                    color = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface,
                    onTafsir = onTafsir,
                    onBookmark = onBookmark,
                    onCopy = onCopy,
                    onPlay = onPlay
                )
                if (state.snapshot.isInlineTafsirMode) {
                    Spacer(Modifier.height(18.dp))
                    InlineTafsirList(state, ayahs)
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    tr(
                        language = state.language,
                        "لعرض التفسير والحفظ والنسخ، بدّل إلى وضع «آية آية».",
                        "Switch to “Verses” for tafsir, bookmarks and copy actions.",
                        "Passez en mode « Verset » pour le tafsir, les favoris et la copie."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PageReader(
    state: DesktopState,
    surahNumber: Int,
    page: Int,
    onPageChange: (Int) -> Unit,
    onTafsir: (Ayah) -> Unit,
    onBookmark: (Ayah) -> Unit,
    onCopy: (Ayah) -> Unit,
    onPlay: (Ayah) -> Unit
) {
    val language = state.language
    val sepia = state.snapshot.isMushafSepiaMode
    val content = remember(page) { QuranRepository.pageContent(page) }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { onPageChange((page - 1).coerceAtLeast(1)) }, enabled = page > 1) {
                Text(tr(language, "السابقة", "Previous", "Précédente"))
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            ) {
                Text(
                    tr(language, "صفحة ${localizeDigits(page, language)} / ${localizeDigits(604, language)}", "Page ${localizeDigits(page, language)} / ${localizeDigits(604, language)}", "Page ${localizeDigits(page, language)} / ${localizeDigits(604, language)}"),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                tr(language, "الجزء ${localizeDigits(content.juzNumber, language)}", "Juz ${localizeDigits(content.juzNumber, language)}", "Juz ${localizeDigits(content.juzNumber, language)}"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = { onPageChange((page + 1).coerceAtMost(604)) }, enabled = page < 604) {
                Text(tr(language, "التالية", "Next", "Suivante"))
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(
            Modifier.fillMaxSize()
                .padding(horizontal = 28.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Box(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (sepia) SepiaPaperSurface else MaterialTheme.colorScheme.surface)
                    .padding(26.dp)
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        tr(language, "المصحف الشريف — الصفحة ${localizeDigits(page, language)}", "Mushaf — page ${localizeDigits(page, language)}", "Mushaf — page ${localizeDigits(page, language)}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sepia) SepiaPaperInk.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    content.slices.forEach { slice ->
                        if (slice.startsSurah) {
                            Text(
                                "سورة ${slice.surah.arabicName}",
                                fontFamily = QuranFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        AyahContextText(
                            state = state,
                            text = slice.ayahs.joinToString(" ") { "${it.arabicText} ﴿${it.ayahNumber}﴾" },
                            ayahs = slice.ayahs,
                            fontSize = (state.snapshot.quranFontSizeSp + 1).sp,
                            lineHeight = (state.snapshot.quranFontSizeSp * 2.15f).sp,
                            color = if (sepia) SepiaPaperInk else MaterialTheme.colorScheme.onSurface,
                            onTafsir = onTafsir,
                            onBookmark = onBookmark,
                            onCopy = onCopy,
                            onPlay = onPlay
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    val pageAyahs = content.slices.flatMap { it.ayahs }
                    if (state.snapshot.isInlineTafsirMode) {
                        Spacer(Modifier.height(14.dp))
                        InlineTafsirList(state, pageAyahs)
                    }
                    val first = content.slices.firstOrNull()?.ayahs?.firstOrNull()
                    if (first != null) {
                        TextButton(onClick = { onTafsir(first) }) {
                            Text(tr(language, "تفسير أول آية في الصفحة", "Tafsir of the first ayah", "Tafsir du premier verset"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineTafsirList(state: DesktopState, ayahs: List<Ayah>) {
    val language = state.language
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ayahs.filter { it.tafsirText.isNotBlank() }.forEach { ayah ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        tr(
                            language,
                            "تفسير الآية ${localizeDigits(ayah.ayahNumber, language)}",
                            "Tafsir of ayah ${localizeDigits(ayah.ayahNumber, language)}",
                            "Tafsir du verset ${localizeDigits(ayah.ayahNumber, language)}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        ayah.tafsirText,
                        fontFamily = QuranFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 27.sp,
                        textAlign = TextAlign.Right,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderFooter(state: DesktopState, surahNumber: Int, language: AppLanguage) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OutlinedButton(
            onClick = { state.openSurah((surahNumber - 1).coerceAtLeast(1)) },
            enabled = surahNumber > 1
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(tr(language, "السورة السابقة", "Previous surah", "Sourate précédente"))
        }
        Button(onClick = {
            state.syncKhatmahFromPage(QuranRepository.pageForAyah(surahNumber, 1))
        }) {
            Text(tr(language, "مزامنة الختمة", "Sync khatmah", "Synchroniser"))
        }
        OutlinedButton(
            onClick = { state.openSurah((surahNumber + 1).coerceAtMost(114)) },
            enabled = surahNumber < 114
        ) {
            Text(tr(language, "السورة التالية", "Next surah", "Sourate suivante"))
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp))
        }
    }
}


private fun revelationLabel(
    surah: com.example.data.quran.CuratedSurah,
    language: AppLanguage
): String = when (surah.revelationType) {
    com.example.data.quran.RevelationType.MECCAN -> tr(language, "مكية", "Meccan", "Mecquoise")
    com.example.data.quran.RevelationType.MEDINAN -> tr(language, "مدنية", "Medinan", "Médinoise")
}
