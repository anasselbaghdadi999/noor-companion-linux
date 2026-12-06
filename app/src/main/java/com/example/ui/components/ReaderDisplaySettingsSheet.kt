package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SepiaPaperAccent
import com.example.ui.theme.SepiaPaperBorder
import com.example.ui.theme.SepiaPaperInk
import com.example.ui.theme.SepiaPaperSurface
import kotlin.math.roundToInt

/**
 * Clean Display & Reading Settings Bottom Sheet (Aa / Tune).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderDisplaySettingsSheet(
    activeStyle: QuranReadingStyle,
    onSelectStyle: (QuranReadingStyle) -> Unit,
    appState: AppState,
    language: AppLanguage,
    canCopyFullSurah: Boolean,
    onCopyFullSurah: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("reader_display_settings_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = StringKey.QURAN_READER_SETTINGS.resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = StringKey.CLOSE_READER.resolve(language)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = StringKey.QURAN_READING_MODE_LABEL.resolve(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReadingModeTile(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = StringKey.READER_MODE_MUSHAF.resolve(language),
                        selected = activeStyle == QuranReadingStyle.CONTINUOUS_MUSHAF,
                        onClick = { onSelectStyle(QuranReadingStyle.CONTINUOUS_MUSHAF) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reader_mode_mushaf_chip")
                    )
                    ReadingModeTile(
                        icon = Icons.Default.AutoStories,
                        label = StringKey.QURAN_PAGE_PAGER_MODE.resolve(language),
                        selected = activeStyle == QuranReadingStyle.PAGES_604,
                        onClick = { onSelectStyle(QuranReadingStyle.PAGES_604) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_toggle_mushaf_pager")
                    )
                    ReadingModeTile(
                        icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                        label = StringKey.READER_MODE_VERSES.resolve(language),
                        selected = activeStyle == QuranReadingStyle.VERSE_BY_VERSE,
                        onClick = { onSelectStyle(QuranReadingStyle.VERSE_BY_VERSE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reader_mode_verses_chip")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = StringKey.QURAN_FONT_SIZE_LABEL.resolve(language),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${appState.quranFontSizeSp} sp",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = { appState.decreaseQuranFontSize() },
                        enabled = appState.quranFontSizeSp > 18,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_decrease_quran_font")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = StringKey.FONT_SIZE_DECREASE.resolve(language)
                        )
                    }

                    Slider(
                        value = appState.quranFontSizeSp.toFloat(),
                        onValueChange = { raw ->
                            val snapped = ((raw / 2f).roundToInt() * 2).coerceIn(18, 36)
                            if (snapped != appState.quranFontSizeSp) {
                                if (snapped > appState.quranFontSizeSp) {
                                    while (appState.quranFontSizeSp < snapped) appState.increaseQuranFontSize()
                                } else {
                                    while (appState.quranFontSizeSp > snapped) appState.decreaseQuranFontSize()
                                }
                            }
                        },
                        valueRange = 18f..36f,
                        steps = 8,
                        modifier = Modifier.weight(1f)
                    )

                    FilledTonalIconButton(
                        onClick = { appState.increaseQuranFontSize() },
                        enabled = appState.quranFontSizeSp < 36,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_increase_quran_font")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = StringKey.FONT_SIZE_INCREASE.resolve(language)
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (appState.isMushafSepiaMode) {
                        SepiaPaperSurface
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ) {
                    Text(
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontSize = appState.quranFontSizeSp.sp,
                            lineHeight = (appState.quranFontSizeSp * 1.65f).sp,
                            textDirection = TextDirection.Rtl
                        ),
                        color = if (appState.isMushafSepiaMode) {
                            SepiaPaperInk
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = StringKey.QURAN_PAPER_APPEARANCE.resolve(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PaperThemeCard(
                        label = StringKey.QURAN_PAPER_STANDARD.resolve(language),
                        previewBg = MaterialTheme.colorScheme.surfaceContainerLowest,
                        previewBorder = MaterialTheme.colorScheme.outlineVariant,
                        previewInk = MaterialTheme.colorScheme.onSurface,
                        selected = !appState.isMushafSepiaMode,
                        onClick = { appState.setMushafSepiaMode(false) },
                        modifier = Modifier.weight(1f)
                    )
                    PaperThemeCard(
                        label = StringKey.QURAN_SEPIA_MODE.resolve(language),
                        previewBg = SepiaPaperSurface,
                        previewBorder = SepiaPaperBorder,
                        previewInk = SepiaPaperAccent,
                        selected = appState.isMushafSepiaMode,
                        onClick = { appState.setMushafSepiaMode(true) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_toggle_sepia_mode")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { appState.setHifzHideMode(!appState.isHifzHideMode) }
                    .padding(vertical = 4.dp)
                    .testTag("btn_toggle_hifz_mode"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StringKey.QURAN_HIFZ_MODE.resolve(language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = StringKey.QURAN_HIFZ_REVEAL_HINT.resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = appState.isHifzHideMode,
                    onCheckedChange = { appState.setHifzHideMode(it) }
                )
            }

            if (canCopyFullSurah) {
                OutlinedButton(
                    onClick = {
                        onCopyFullSurah()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("btn_copy_full_surah")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = StringKey.COPY_SURAH.resolve(language),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadingModeTile(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = if (selected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PaperThemeCard(
    label: String,
    previewBg: Color,
    previewBorder: Color,
    previewInk: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(14.dp),
        color = previewBg,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else previewBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = previewInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
