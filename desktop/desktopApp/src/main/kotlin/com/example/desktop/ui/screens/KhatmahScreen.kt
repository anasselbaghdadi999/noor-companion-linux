package com.example.desktop.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.KhatmahManager
import com.example.data.quran.KhatmahStatus
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.InfoRow
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.PageSectionTitle
import com.example.desktop.ui.components.ScreenPage
import com.example.desktop.ui.components.TwoPane
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.percent
import com.example.desktop.ui.tr
import com.example.ui.theme.IslamicGoldAccent

@Composable
fun KhatmahScreen(state: DesktopState) {
    val language = state.language
    val plan = state.snapshot.khatmahPlan
    val completed = plan.status == KhatmahStatus.COMPLETED
    var jumpPage by remember(plan.currentPage) { mutableStateOf(plan.currentPage.toString()) }

    ScreenPage(
        title = state.t(DesktopScreen.KHATMAH.titleKey),
        subtitle = localizeDigits(
            tr(
                language,
                "خطة ختم القرآن الكريم كاملاً • 604 صفحات • متابعة يومية",
                "A complete Quran khatmah plan • 604 pages • daily tracking",
                "Plan de khatmah complet • 604 pages • suivi quotidien"
            ),
            language
        )
    ) {
        TwoPane(
            expanded = true,
            leftWeight = 1.5f,
            left = {
                KhatmahProgressCard(state, completed)
                VerticalGap(16)
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        PageSectionTitle(
                            tr(language, "وردك اليوم", "Today's portion", "Votre portion du jour"),
                            tr(
                                language,
                                "من الصفحة ${localizeDigits(plan.safeCurrentPage, language)} إلى ${localizeDigits(plan.targetEndPageToday(), language)}",
                                "From page ${plan.safeCurrentPage} to ${plan.targetEndPageToday()}",
                                "De la page ${plan.safeCurrentPage} à ${plan.targetEndPageToday()}"
                            )
                        )
                        VerticalGap(12)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { state.openPage(plan.safeCurrentPage) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.MenuBook, null, Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(language, "اقرأ الآن", "Read now", "Lire"))
                            }
                            OutlinedButton(
                                onClick = { state.advanceKhatmah() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Check, null, Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(language, "أنجزت الورد", "Mark portion done", "Portion terminée"))
                            }
                        }
                        VerticalGap(12)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = jumpPage,
                                onValueChange = { jumpPage = it.filter { ch -> ch.isDigit() }.take(3) },
                                modifier = Modifier.weight(1f),
                                label = { Text(tr(language, "انتقل إلى صفحة", "Jump to page", "Aller à la page")) },
                                singleLine = true
                            )
                            OutlinedButton(
                                onClick = {
                                    val page = jumpPage.toIntOrNull()
                                    if (page != null && page in 1..604) {
                                        state.jumpKhatmah(page)
                                        state.message = tr(language, "تم الانتقال إلى الصفحة $page", "Jumped to page $page", "Page $page")
                                    }
                                },
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text(tr(language, "انتقال", "Go", "Aller"))
                            }
                        }
                    }
                }
                VerticalGap(16)
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            tr(language, "إحصائيات الختمة", "Khatmah statistics", "Statistiques"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        VerticalGap(10)
                        InfoRow(tr(language, "الصفحة الحالية", "Current page", "Page actuelle"), localizeDigits(plan.safeCurrentPage, language))
                        InfoRow(tr(language, "إجمالي الصفحات", "Total pages", "Pages totales"), localizeDigits(604, language))
                        InfoRow(
                            tr(language, "الأيام المتبقية", "Days remaining", "Jours restants"),
                            localizeDigits(plan.remainingDays(), language)
                        )
                        InfoRow(
                            tr(language, "الورد اليومي", "Daily portion", "Portion quotidienne"),
                            tr(
                                language,
                                "${localizeDigits(plan.dailyRequiredPages(), language)} صفحة",
                                "${plan.dailyRequiredPages()} pages",
                                "${plan.dailyRequiredPages()} pages"
                            )
                        )
                        InfoRow(
                            tr(language, "الورد المكتمل", "Completed portions", "Portions terminées"),
                            localizeDigits(plan.completedPortionsCount, language)
                        )
                        InfoRow(
                            tr(language, "نسبة الإنجاز", "Progress", "Progression"),
                            tr(
                                language,
                                "${localizeDigits(percent(plan.progressFraction), language)}٪",
                                "${percent(plan.progressFraction)}%",
                                "${percent(plan.progressFraction)}%"
                            )
                        )
                    }
                }
            },
            right = {
                NoorCard(Modifier.fillMaxWidth(), accent = IslamicGoldAccent) {
                    Column(Modifier.padding(20.dp)) {
                        PageSectionTitle(
                            tr(language, "ضبط الخطة", "Plan settings", "Réglages du plan"),
                            tr(language, "اختر المدة التي تريد ختم القرآن فيها", "Choose your target duration", "Choisissez la durée cible")
                        )
                        VerticalGap(10)
                        Text(
                            tr(language, "المدة بالأيام", "Target days", "Jours cibles"),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(30, 60, 90, 365).forEach { days ->
                                FilterChip(
                                    selected = plan.targetDays == days,
                                    onClick = { state.setKhatmahTargetDays(days) },
                                    label = {
                                        Text(
                                            tr(
                                                language,
                                                "${localizeDigits(days, language)} يوماً",
                                                "$days days",
                                                "$days jours"
                                            )
                                        )
                                    }
                                )
                            }
                        }
                        VerticalGap(8)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tr(language, "تذكير يومي", "Daily reminder", "Rappel quotidien"), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    tr(language, "أثناء تشغيل التطبيق أو الخادم", "While the app or daemon runs", "Pendant que l'app ou le démon tourne"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = plan.reminderEnabled,
                                onCheckedChange = { state.setKhatmahReminder(it) }
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(language, "الوقت", "Time", "Heure"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                state.setKhatmahReminderTime((plan.reminderHour - 1 + 24) % 24, plan.reminderMinute)
                            }) { Text("−") }
                            Text(
                                com.example.desktop.ui.formatTime(plan.reminderHour, plan.reminderMinute, language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = {
                                state.setKhatmahReminderTime((plan.reminderHour + 1) % 24, plan.reminderMinute)
                            }) { Text("+") }
                        }
                        VerticalGap(8)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tr(language, "مزامنة تلقائية", "Auto-sync", "Synchronisation auto"), style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    tr(language, "يتحدّث موضع الختمة تلقائياً مع القراءة", "Updates as you read", "Se met à jour avec la lecture"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.snapshot.khatmahAutoSyncEnabled,
                                onCheckedChange = { state.toggleQuranAutoSync() }
                            )
                        }
                        VerticalGap(10)
                        OutlinedButton(
                            onClick = {
                                state.startKhatmah(30, 1, plan.reminderEnabled)
                                state.message = tr(language, "بدأت ختمة جديدة", "New khatmah started", "Nouvelle khatmah")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Refresh, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(localizeDigits(tr(language, "بدء ختمة جديدة من الصفحة 1", "Restart from page 1", "Recommencer page 1"), language))
                        }
                    }
                }
                VerticalGap(16)
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                tr(language, "تذكيرات إضافية", "More reminders", "Autres rappels"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        VerticalGap(10)
                        ReminderToggle(
                            tr(language, "أذكار الصباح والمساء", "Morning & evening azkar", "Azkar matin et soir"),
                            state.snapshot.azkarRemindersEnabled
                        ) { state.toggleAzkarReminders() }
                        ReminderToggle(
                            tr(language, "تذكير الجمعة (الكهف والصلاة على النبي)", "Friday reminders (Kahf & salawat)", "Rappels du vendredi"),
                            state.snapshot.fridayRemindersEnabled
                        ) { state.toggleFridayReminders() }
                        Text(
                            tr(
                                language,
                                "تُدار التذكيرات من الخادم الخلفي عند التثبيت، أو أثناء فتح التطبيق.",
                                "Reminders fire from the background daemon once installed, or while the app is open.",
                                "Les rappels passent par le démon après installation, ou pendant que l'app est ouverte."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun ReminderToggle(title: String, checked: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun KhatmahProgressCard(state: DesktopState, completed: Boolean) {
    val language = state.language
    val plan = state.snapshot.khatmahPlan
    val primaryColor = MaterialTheme.colorScheme.primary
    NoorCard(Modifier.fillMaxWidth(), accent = if (completed) IslamicGoldAccent else MaterialTheme.colorScheme.primary) {
        Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(150.dp)) {
                    val stroke = 11f
                    val inset = stroke / 2 + 3
                    drawArc(
                        color = Color(0x14000000),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(primaryColor, IslamicGoldAccent)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * plan.progressFraction,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${localizeDigits(percent(plan.progressFraction), language)}٪",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        if (completed) tr(language, "مكتملة", "Complete", "Terminée")
                        else tr(language, "مستمرة", "In progress", "En cours"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(20.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (completed) tr(language, "تقبّل الله ختمتك", "May Allah accept your khatmah", "Qu'Allah accepte votre khatmah")
                    else tr(language, "ختمة القرآن الكريم", "Quran khatmah", "Khatmah du Coran"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (completed) IslamicGoldAccent else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    tr(
                        language,
                        "الصفحة ${localizeDigits(plan.safeCurrentPage, language)} من ${localizeDigits(604, language)} • ${localizeDigits(plan.remainingDays(), language)} يوماً متبقياً",
                        "Page ${plan.safeCurrentPage} of 604 • ${plan.remainingDays()} days left",
                        "Page ${plan.safeCurrentPage} sur 604 • ${plan.remainingDays()} jours restants"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    ) {
                        Text(
                            tr(
                                language,
                                "${localizeDigits(plan.dailyRequiredPages(), language)} صفحات اليوم",
                                "${plan.dailyRequiredPages()} pages today",
                                "${plan.dailyRequiredPages()} pages aujourd'hui"
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = IslamicGoldAccent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            tr(
                                language,
                                "هدف ${localizeDigits(plan.targetDays, language)} يوماً",
                                "${plan.targetDays}-day goal",
                                "Objectif ${plan.targetDays} jours"
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = IslamicGoldAccent
                        )
                    }
                }
            }
            if (completed) {
                Box(
                    Modifier.size(56.dp).background(IslamicGoldAccent.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, null, Modifier.size(28.dp), tint = IslamicGoldAccent)
                }
            } else {
                Icon(Icons.Filled.AutoStories, null, Modifier.size(34.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            }
        }
    }
}
