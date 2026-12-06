package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.hadith.DailyHadith
import com.example.data.quran.Ayah
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.components.HadithOfTheDayCard
import com.example.ui.theme.noorColorSpec
import com.example.ui.theme.noorContentTransform
import com.example.ui.theme.noorDirectionalContentTransform

internal enum class DailyReflectionTab {
    AYAH, HADITH
}

@Composable
internal fun DailyReflectionSection(
    selectedTab: DailyReflectionTab,
    onSelectTab: (DailyReflectionTab) -> Unit,
    currentFeaturedAyah: Ayah,
    dailyHadith: DailyHadith,
    formattedHadithDate: String,
    lang: AppLanguage,
    animationsEnabled: Boolean,
    onCopyAyah: () -> Unit,
    onShareAyahImage: () -> Unit,
    onAnotherAyah: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DashboardSegmentedPillBar(
            leftLabel = StringKey.DASHBOARD_SPIRITUAL_TAB_AYAH.resolve(lang),
            leftIcon = Icons.AutoMirrored.Filled.MenuBook,
            rightLabel = StringKey.DASHBOARD_SPIRITUAL_TAB_HADITH.resolve(lang),
            rightIcon = Icons.Default.FormatQuote,
            isLeftSelected = selectedTab == DailyReflectionTab.AYAH,
            onSelectLeft = { onSelectTab(DailyReflectionTab.AYAH) },
            onSelectRight = { onSelectTab(DailyReflectionTab.HADITH) },
            animationsEnabled = animationsEnabled,
            leftTag = "tab_reflection_ayah",
            rightTag = "tab_reflection_hadith"
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                noorDirectionalContentTransform(
                    enabled = animationsEnabled,
                    isForward = targetState.ordinal >= initialState.ordinal,
                    slideDistanceRatio = 0.14f
                )
            },
            label = "dashboard_reflection_switch"
        ) { tab ->
            if (tab == DailyReflectionTab.AYAH) {
                DailyFeaturedAyahCard(
                    currentFeaturedAyah = currentFeaturedAyah,
                    lang = lang,
                    animationsEnabled = animationsEnabled,
                    onCopy = onCopyAyah,
                    onShareImage = onShareAyahImage,
                    onAnotherAyah = onAnotherAyah
                )
            } else {
                HadithOfTheDayCard(
                    hadith = dailyHadith,
                    language = lang,
                    formattedDate = formattedHadithDate
                )
            }
        }
    }
}

@Composable
private fun DashboardSegmentedPillBar(
    leftLabel: String,
    leftIcon: ImageVector,
    rightLabel: String,
    rightIcon: ImageVector,
    isLeftSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit,
    animationsEnabled: Boolean,
    leftTag: String,
    rightTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Triple(isLeftSelected, leftLabel to leftIcon, leftTag to onSelectLeft),
                Triple(!isLeftSelected, rightLabel to rightIcon, rightTag to onSelectRight)
            ).forEach { (selected, labelIcon, tagAction) ->
                val pillBg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                    animationSpec = noorColorSpec(animationsEnabled),
                    label = "refl_pill_bg_${tagAction.first}"
                )
                val pillFg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = noorColorSpec(animationsEnabled),
                    label = "refl_pill_fg_${tagAction.first}"
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = pillBg,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = tagAction.second)
                        .minimumInteractiveComponentSize()
                        .testTag(tagAction.first)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = labelIcon.second,
                            contentDescription = null,
                            tint = pillFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = labelIcon.first,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = pillFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyFeaturedAyahCard(
    currentFeaturedAyah: Ayah,
    lang: AppLanguage,
    animationsEnabled: Boolean,
    onCopy: () -> Unit,
    onShareImage: () -> Unit,
    onAnotherAyah: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_featured_wisdom_card"),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.testTag("tab_daily_ayah")
                ) {
                    Text(
                        text = StringKey.DAILY_VERSE.resolve(lang),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("copy_wisdom_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = StringKey.COPY_TEXT.resolve(lang),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onShareImage,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("share_image_wisdom_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = StringKey.SHARE_AS_IMAGE.resolve(lang),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = currentFeaturedAyah,
                transitionSpec = { noorContentTransform(animationsEnabled, 0.05f) },
                label = "daily_ayah_content_anim"
            ) { ayah ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "« ${ayah.arabicText} »",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val surahTitle = when (lang) {
                            AppLanguage.ARABIC -> "سورة ${ayah.surahArabicName} (${ayah.ayahNumber})"
                            AppLanguage.ENGLISH -> "Surah ${ayah.surahEnglishName} (${ayah.surahNumber}:${ayah.ayahNumber})"
                            AppLanguage.FRENCH -> "Sourate ${ayah.surahFrenchName} (${ayah.surahNumber}:${ayah.ayahNumber})"
                        }

                        Text(
                            text = surahTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        FilledTonalButton(
                            onClick = onAnotherAyah,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_next_daily_ayah")
                        ) {
                            Text(
                                text = StringKey.NEW_INSPIRATION.resolve(lang),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
