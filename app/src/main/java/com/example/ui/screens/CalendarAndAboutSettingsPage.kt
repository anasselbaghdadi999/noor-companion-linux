package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.prayer.HijriCalendarConverter
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import com.example.widgets.WidgetRefreshCoordinator
import java.util.Calendar

@Composable
fun CalendarAndAboutSettingsPage(appState: AppState) {
    val lang = appState.language
    val context = LocalContext.current
    val previewHijri = remember(appState.hijriDayOffset) {
        HijriCalendarConverter.gregorianToHijri(Calendar.getInstance(), dayOffset = appState.hijriDayOffset)
    }

    val syncAfterHijriOffsetChange = {
        WidgetRefreshCoordinator.requestPrayerAndWidgetSync(
            context = context,
            reschedulePrayers = appState.prayerNotificationsEnabled && appState.enabledPrayerIds.isNotEmpty(),
            reason = "hijri_offset_changed"
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = StringKey.SETTINGS_HIJRI_TITLE.resolve(lang),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_hijri_offset_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = StringKey.SETTINGS_HIJRI_DESC.resolve(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${previewHijri.weekday(lang)} • ${previewHijri.formattedHijri(lang)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("hijri_offset_preview_text")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                appState.setHijriDayOffset(appState.hijriDayOffset - 1)
                                syncAfterHijriOffsetChange()
                            },
                            enabled = appState.hijriDayOffset > -2,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_hijri_offset_dec")
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = StringKey.HIJRI_PREV_DAY.resolve(lang))
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            val signedOffset = if (appState.hijriDayOffset > 0) "+${appState.hijriDayOffset}" else "${appState.hijriDayOffset}"
                            Text(
                                text = "$signedOffset ${StringKey.HIJRI_OFFSET_DAYS.resolve(lang)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("hijri_offset_value_text")
                            )
                        }
                        FilledTonalIconButton(
                            onClick = {
                                appState.setHijriDayOffset(appState.hijriDayOffset + 1)
                                syncAfterHijriOffsetChange()
                            },
                            enabled = appState.hijriDayOffset < 2,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_hijri_offset_inc")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = StringKey.HIJRI_NEXT_DAY.resolve(lang))
                        }
                    }
                    if (appState.hijriDayOffset != 0) {
                        TextButton(
                            onClick = {
                                appState.setHijriDayOffset(0)
                                syncAfterHijriOffsetChange()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_hijri_offset_reset")
                        ) {
                            Text(text = StringKey.HIJRI_OFFSET_RESET.resolve(lang), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Text(
            text = StringKey.SETTINGS_ABOUT_TITLE.resolve(lang),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_about_card"),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo_1791918569096),
                            contentDescription = StringKey.APP_NAME.resolve(lang),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = StringKey.APP_NAME.resolve(lang),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Text(
                    text = StringKey.SETTINGS_ABOUT_DESC.resolve(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
                Text(
                    text = StringKey.DEV_STATUS.resolve(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
