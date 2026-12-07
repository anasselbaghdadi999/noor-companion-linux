package com.example.desktop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.NawawiHadith
import com.example.data.content.NawawiHadithData
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.ScreenPage
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.theme.AmiriFontFamily
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.ui.theme.IslamicGoldAccent

@Composable
fun HadithScreen(state: DesktopState) {
    var selectedId by remember { mutableStateOf<Int?>(null) }
    val selected = selectedId?.let { NawawiHadithData.getById(it) }
    if (selected != null) {
        HadithDetail(state, selected, onBack = { selectedId = null }, onSelect = { selectedId = it })
        return
    }

    val language = state.language
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    val hadiths = remember(query, favoritesOnly, state.snapshot.bookmarkedHadithIds) {
        state.hadithSearch(query).filter {
            !favoritesOnly || it.id in state.snapshot.bookmarkedHadithIds
        }
    }

    ScreenPage(
        title = state.t(DesktopScreen.HADITH.titleKey),
        subtitle = tr(
            language,
            "الأربعون النووية كاملة • نص عربي وترجمة وفوائد",
            "The complete Forty Hadith of Imam an-Nawawi • Arabic, translation and benefits",
            "Les quarante hadiths d'an-Nawawi • texte, traduction et bénéfices"
        ),
        actions = {
            FilterChip(
                selected = favoritesOnly,
                onClick = { favoritesOnly = !favoritesOnly },
                label = { Text(tr(language, "المفضلة", "Bookmarks", "Favoris")) },
                leadingIcon = { Icon(Icons.Filled.Bookmark, null, Modifier.size(15.dp)) }
            )
        }
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(tr(language, "ابحث في الأحاديث أو برقم الحديث…", "Search hadiths or by number…", "Rechercher un hadith ou son numéro…")) },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        VerticalGap(14)
        if (hadiths.isEmpty()) {
            Text(
                tr(language, "لا توجد أحاديث مطابقة", "No matching hadiths", "Aucun hadith correspondant"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 30.dp)
            )
        }
        hadiths.forEach { hadith ->
            HadithRow(state, hadith) { selectedId = hadith.id }
            VerticalGap(10)
        }
    }
}

@Composable
private fun HadithRow(state: DesktopState, hadith: NawawiHadith, onClick: () -> Unit) {
    val language = state.language
    val bookmarked = hadith.id in state.snapshot.bookmarkedHadithIds
    NoorCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier.size(46.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    localizeDigits(hadith.id, language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        hadith.title(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (bookmarked) {
                        Icon(Icons.Filled.Bookmark, null, Modifier.size(15.dp), tint = IslamicGoldAccent)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    hadith.narrator(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    hadith.translation(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun HadithDetail(
    state: DesktopState,
    hadith: NawawiHadith,
    onBack: () -> Unit,
    onSelect: (Int) -> Unit
) {
    val language = state.language
    val clipboard = LocalClipboardManager.current
    val bookmarked = hadith.id in state.snapshot.bookmarkedHadithIds
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 32.dp, top = 20.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    tr(language, "الحديث ${localizeDigits(hadith.id, language)}", "Hadith ${localizeDigits(hadith.id, language)}", "Hadith ${localizeDigits(hadith.id, language)}"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    hadith.title(language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    hadith.narrator(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = { state.toggleHadithFavorite(hadith.id) }) {
                Icon(
                    if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    null,
                    Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (bookmarked) tr(language, "محفوظ", "Saved", "Enregistré")
                    else tr(language, "حفظ", "Bookmark", "Enregistrer")
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = {
                clipboard.setText(
                    AnnotatedString(
                        "${hadith.titleAr}\n\n${hadith.arabicText}\n\n${hadith.narratorAr}\n— الأربعون النووية، الحديث ${hadith.id}"
                    )
                )
                state.message = tr(language, "تم نسخ الحديث", "Hadith copied", "Hadith copié")
            }) {
                Icon(Icons.Filled.ContentCopy, null, Modifier.size(16.dp))
            }
        }
        Column(
            Modifier.fillMaxWidth()
                .padding(horizontal = 32.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            NoorCard(Modifier.fillMaxWidth(), accent = IslamicGoldAccent) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.FormatListNumbered, null, Modifier.size(18.dp), tint = IslamicGoldAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            hadith.title(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    VerticalGap(14)
                    Text(
                        hadith.arabicText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 25.sp,
                        lineHeight = 48.sp,
                        textAlign = TextAlign.Right,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            VerticalGap(16)
            if (language != AppLanguage.ARABIC) {
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(22.dp)) {
                        Text(
                            tr(language, "Translation", "Translation", "Traduction"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        VerticalGap(8)
                        Text(
                            hadith.translation(language),
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 27.sp
                        )
                        if (hadith.narrator(language).isNotBlank()) {
                            VerticalGap(12)
                            Text(
                                hadith.narrator(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                VerticalGap(16)
            }
            NoorCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(30.dp).background(IslamicGoldAccent.copy(alpha = 0.14f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✦", color = IslamicGoldAccent, fontSize = 14.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(language, "الفوائد والدرر", "Benefits & lessons", "Bénéfices et leçons"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    VerticalGap(10)
                    Text(
                        hadith.benefits(language).ifBlank {
                            tr(language, "لا توجد فوائد مضافة لهذا الحديث.", "No additional benefits bundled.", "Aucun bénéfice additionnel.")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 25.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            VerticalGap(16)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onBack() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(tr(language, "عودة إلى قائمة الأحاديث", "Back to all hadiths", "Retour à la liste"))
                }
                if (NawawiHadithData.getById(hadith.id + 1) != null) {
                    OutlinedButton(onClick = { onSelect(hadith.id + 1) }) {
                        Text(tr(language, "الحديث التالي", "Next hadith", "Hadith suivant"))
                    }
                }
            }
        }
    }
}
