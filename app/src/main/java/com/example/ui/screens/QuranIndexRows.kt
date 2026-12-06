package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.AyahSearchResult
import com.example.data.quran.CuratedSurah
import com.example.data.quran.JuzInfo
import com.example.data.quran.KhatmahManager
import com.example.data.quran.MushafPageMapper
import com.example.data.quran.QuranRepository
import com.example.data.quran.RevelationType
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorPressFeedback

@Composable
internal fun AyahSearchResultRow(
    result: AyahSearchResult,
    language: AppLanguage,
    searchQuery: String = "",
    onClick: () -> Unit
) {
    val surahLabel = when (language) {
        AppLanguage.ARABIC -> "سورة ${result.surah.arabicName}"
        AppLanguage.ENGLISH -> "Surah ${result.surah.englishName}"
        AppLanguage.FRENCH -> "Sourate ${result.surah.frenchName}"
    }
    val animationsEnabled = LocalAnimationsEnabled.current
    val highlightBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    val highlightFg = MaterialTheme.colorScheme.primary
    val annotatedAyah = remember(result.ayah.arabicText, searchQuery, highlightBg, highlightFg) {
        buildHighlightedArabicText(
            arabicText = result.ayah.arabicText,
            query = searchQuery,
            highlightBackground = highlightBg,
            highlightColor = highlightFg
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .noorPressFeedback(animationsEnabled, pressedScale = 0.985f)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("ayah_search_result_${result.ayah.surahNumber}_${result.ayah.ayahNumber}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$surahLabel • ${StringKey.AYAH_LABEL.resolve(language)} ${result.ayah.ayahNumber}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = annotatedAyah,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AmiriFontFamily,
                lineHeight = 30.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Right,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun JuzEditorialRow(
    juz: JuzInfo,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val startSurah = remember(juz.startSurah) {
        QuranRepository.curatedSurahs.find { it.number == juz.startSurah }
    }
    val endSurah = remember(juz.endSurah) {
        QuranRepository.curatedSurahs.find { it.number == juz.endSurah }
    }
    val title = when (language) {
        AppLanguage.ARABIC -> juz.arabicName
        AppLanguage.ENGLISH -> juz.englishName
        AppLanguage.FRENCH -> juz.frenchName
    }
    val startName = when (language) {
        AppLanguage.ARABIC -> startSurah?.arabicName ?: "${juz.startSurah}"
        AppLanguage.ENGLISH -> startSurah?.englishName ?: "${juz.startSurah}"
        AppLanguage.FRENCH -> startSurah?.frenchName ?: "${juz.startSurah}"
    }
    val endName = when (language) {
        AppLanguage.ARABIC -> endSurah?.arabicName ?: "${juz.endSurah}"
        AppLanguage.ENGLISH -> endSurah?.englishName ?: "${juz.endSurah}"
        AppLanguage.FRENCH -> endSurah?.frenchName ?: "${juz.endSurah}"
    }
    val startPage = MushafPageMapper.startPageForJuz(juz.juzNumber)
    val animationsEnabled = LocalAnimationsEnabled.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .noorPressFeedback(animationsEnabled, pressedScale = 0.985f)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("juz_card_${juz.juzNumber}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            RubElHizbEmblem(number = juz.juzNumber, size = 40.dp)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$startName (${juz.startAyah}) – $endName (${juz.endAyah})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${StringKey.MUSHAF_PAGE_NUMBER.resolve(language)} $startPage",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
internal fun SurahEditorialRow(
    surah: CuratedSurah,
    language: AppLanguage,
    isOfflineReady: Boolean,
    bookmarkedAyahNumber: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startPage = remember(surah.number) {
        KhatmahManager.startPageForSurah(surah.number)
    }
    val animationsEnabled = LocalAnimationsEnabled.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .noorPressFeedback(animationsEnabled, pressedScale = 0.985f)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            RubElHizbEmblem(
                number = surah.number,
                size = 40.dp,
                accentColor = if (bookmarkedAyahNumber != null) IslamicGoldAccent else MaterialTheme.colorScheme.primary,
                textColor = if (bookmarkedAyahNumber != null) IslamicGoldAccent else MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                val localizedName = when (language) {
                    AppLanguage.ARABIC -> "سورة ${surah.arabicName}"
                    AppLanguage.ENGLISH -> surah.englishName
                    AppLanguage.FRENCH -> surah.frenchName
                }
                val localizedMeaning = when (language) {
                    AppLanguage.ARABIC -> null
                    AppLanguage.ENGLISH -> surah.englishMeaning
                    AppLanguage.FRENCH -> surah.frenchMeaning
                }
                val revelationText = if (surah.revelationType == RevelationType.MECCAN) {
                    StringKey.REVELATION_MECCAN.resolve(language)
                } else {
                    StringKey.REVELATION_MEDINAN.resolve(language)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = localizedName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isOfflineReady) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = StringKey.OFFLINE_READY.resolve(language),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (bookmarkedAyahNumber != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = IslamicGoldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "$bookmarkedAyahNumber",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = IslamicGoldAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                val metaLine = buildString {
                    if (localizedMeaning != null) {
                        append(localizedMeaning)
                        append(" • ")
                    }
                    append(revelationText)
                    append(" • ")
                    append("${surah.versesCount} ${StringKey.VERSES_COUNT.resolve(language)}")
                    append(" • ")
                    append("${StringKey.MUSHAF_PAGE_NUMBER.resolve(language)} $startPage")
                }

                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = surah.arabicName,
            style = TextStyle(
                fontFamily = AmiriFontFamily,
                fontSize = 21.sp,
                textDirection = TextDirection.Rtl
            ),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
