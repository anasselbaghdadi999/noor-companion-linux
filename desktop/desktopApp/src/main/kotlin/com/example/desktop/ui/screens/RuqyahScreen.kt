package com.example.desktop.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.RuqyahData
import com.example.data.content.RuqyahQuranItem
import com.example.data.content.RuqyahSunnahItem
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.platform.NourAudio
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.ScreenPage
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.theme.AmiriFontFamily
import com.example.desktop.ui.theme.QuranFontFamily
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.ui.theme.IslamicGoldAccent

@Composable
fun RuqyahScreen(state: DesktopState) {
    val language = state.language
    var surahTab by remember { mutableStateOf(true) }
    val audio = NourAudio.state

    ScreenPage(
        title = state.t(DesktopScreen.RUQYAH.titleKey),
        subtitle = tr(
            language,
            "الرقية الشرعية من القرآن والسنة • تُقرأ بيقين وتوكل على الله",
            "Authentic ruqyah from the Quran and Sunnah • read with certainty and trust in Allah",
            "Ruqya authentique du Coran et de la Sunna • à lire avec certitude"
        )
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = surahTab,
                onClick = { surahTab = true },
                label = { Text(tr(language, "الرقية القرآنية", "Quranic ruqyah", "Ruqya coranique")) },
                leadingIcon = { Icon(Icons.Filled.Shield, null, Modifier.size(15.dp)) }
            )
            FilterChip(
                selected = !surahTab,
                onClick = { surahTab = false },
                label = { Text(tr(language, "الأدعية النبوية", "Prophetic duas", "Invocations prophétiques")) },
                leadingIcon = { Icon(Icons.Filled.HealthAndSafety, null, Modifier.size(15.dp)) }
            )
        }
        VerticalGap(14)

        if (surahTab) {
            RuqyahIntro(language)
            VerticalGap(14)
            RuqyahData.quranicItems.forEach { item ->
                QuranicRuqyahCard(state, item, audio.playing, audio.title) {
                    val reciter = state.snapshot.selectedReciter
                    val url = reciter.ayahUrl(item.surahNumber, item.startAyah)
                        ?: reciter.surahUrl(item.surahNumber)
                    if (audio.playing) NourAudio.stop()
                    else NourAudio.playUrl(url, item.title(language))
                }
                VerticalGap(12)
            }
        } else {
            RuqyahData.sunnahDuas.forEach { item ->
                SunnahRuqyahCard(state, item)
                VerticalGap(12)
            }
        }
    }
}

@Composable
private fun RuqyahIntro(language: AppLanguage) {
    NoorCard(Modifier.fillMaxWidth(), accent = IslamicGoldAccent) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).background(IslamicGoldAccent.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Shield, null, Modifier.size(22.dp), tint = IslamicGoldAccent)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    tr(language, "كيف تقرأ الرقية؟", "How to recite ruqyah", "Comment réciter la ruqya"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    tr(
                        language,
                        "ضع يدك على موضع الألم، اقرأ الآيات بترتيل ويقين، وكرّر ما ورد تكراره. الرقية سبب، والشافي هو الله وحده.",
                        "Place your hand where it hurts, recite with certainty, and repeat what is prescribed. Ruqyah is a means; Allah alone heals.",
                        "Posez la main sur la douleur, récitez avec certitude et répétez ce qui est prescrit. Allah seul guérit."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuranicRuqyahCard(
    state: DesktopState,
    item: RuqyahQuranItem,
    playing: Boolean,
    audioTitle: String,
    onPlay: () -> Unit
) {
    val language = state.language
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                ) {
                    Text(
                        tr(
                            language,
                            "سورة ${localizeDigits(item.surahNumber, language)}",
                            "Surah ${item.surahNumber}",
                            "Sourate ${item.surahNumber}"
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onPlay) {
                    Icon(
                        if (playing && audioTitle == item.title(language)) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = tr(language, "استماع", "Listen", "Écouter"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                item.arabicText,
                fontFamily = QuranFontFamily,
                fontSize = 23.sp,
                lineHeight = 44.sp,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            val translation = item.translation(language)
            if (translation.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 24.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                item.reference(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SunnahRuqyahCard(state: DesktopState, item: RuqyahSunnahItem) {
    val language = state.language
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        item.title(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        tr(
                            language,
                            "تُكرّر ${localizeDigits(item.repeatCount, language)} مرة",
                            "Repeat ${item.repeatCount} times",
                            "Répéter ${item.repeatCount} fois"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        localizeDigits(item.repeatCount, language),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                item.arabicText,
                fontFamily = AmiriFontFamily,
                fontSize = 23.sp,
                lineHeight = 44.sp,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            val translation = item.translation(language)
            if (translation.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    translation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 24.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                item.source(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
