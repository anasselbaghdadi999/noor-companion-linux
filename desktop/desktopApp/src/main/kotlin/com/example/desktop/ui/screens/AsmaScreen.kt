package com.example.desktop.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.AllahName
import com.example.data.content.AsmaUlHusnaData
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.theme.AmiriFontFamily
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.ui.theme.IslamicGoldAccent

@Composable
fun AsmaScreen(state: DesktopState) {
    val language = state.language
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<AllahName?>(null) }
    val names = remember(query, favoritesOnly, state.snapshot.favoriteNameIds) {
        AsmaUlHusnaData.search(query).filter {
            !favoritesOnly || it.id in state.snapshot.favoriteNameIds
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 24.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    state.t(DesktopScreen.ASMA.titleKey),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    tr(
                        language,
                        "أسماء الله الحسنى التسعة والتسعون • معانيها وأثرها في القلب",
                        "The 99 Beautiful Names of Allah • meanings and reflections",
                        "Les 99 plus beaux noms d'Allah • sens et méditations"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = IslamicGoldAccent.copy(alpha = 0.12f)
            ) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Star, null, Modifier.size(16.dp), tint = IslamicGoldAccent)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        tr(
                            language,
                            "${localizeDigits(names.size, language)} اسماً",
                            "${names.size} names",
                            "${names.size} noms"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = IslamicGoldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(tr(language, "ابحث بالاسم أو المعنى…", "Search by name or meaning…", "Chercher par nom ou sens…")) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            FilterChip(
                selected = favoritesOnly,
                onClick = { favoritesOnly = !favoritesOnly },
                label = { Text(tr(language, "المفضلة", "Favorites", "Favoris")) },
                leadingIcon = { Icon(Icons.Filled.Bookmark, null, Modifier.size(15.dp)) }
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(230.dp),
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(names, key = { it.id }) { name ->
                NoorCard(Modifier.fillMaxWidth().clickable { selected = name }) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(26.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.09f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    localizeDigits(name.id, language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            if (name.id in state.snapshot.favoriteNameIds) {
                                Icon(Icons.Filled.Bookmark, null, Modifier.size(15.dp), tint = IslamicGoldAccent)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            name.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            name.transliteration,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            name.meaning(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    selected?.let { name ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            name.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 34.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            name.transliteration,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { state.toggleNameFavorite(name.id) }) {
                        Icon(
                            if (name.id in state.snapshot.favoriteNameIds) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            null,
                            Modifier.size(18.dp)
                        )
                    }
                }
            },
            text = {
                Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        tr(language, "المعنى", "Meaning", "Sens"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(name.meaning(language), style = MaterialTheme.typography.bodyLarge, lineHeight = 26.sp)
                    VerticalGap(14)
                    Text(
                        tr(language, "التحقيق الإيماني", "Reflection", "Méditation"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        name.reflection(language),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 25.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (name.quranRef.isNotBlank()) {
                        VerticalGap(12)
                        Text(
                            tr(language, "المرجع القرآني", "Quran reference", "Référence coranique"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(name.quranRef, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selected = null }) {
                    Text(tr(language, "إغلاق", "Close", "Fermer"))
                }
            }
        )
    }
}
