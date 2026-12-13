package com.example.desktop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quran.KhatmahManager
import com.example.data.quran.QuranReadingStyle
import com.example.data.quran.QuranReciter
import com.example.desktop.APP_VERSION
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.platform.AutostartManager
import com.example.desktop.platform.Notifier
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.PageSectionTitle
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.nova.NovaIslandPreview
import com.example.desktop.ui.theme.colorSchemeFor
import com.example.desktop.ui.tr
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.state.AppColorTheme
import com.example.state.AppThemeMode
import com.example.state.NumeralStyle
import com.example.ui.theme.IslamicGoldAccent
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.time.LocalDate

private enum class SettingsCategory(
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val icon: ImageVector
) {
    GENERAL("عام", "General", "Général", Icons.Filled.Settings),
    NOVA("جزيرة نور", "Nova Island", "Nova Island", Icons.Filled.SmartDisplay),
    APPEARANCE("المظهر", "Appearance", "Apparence", Icons.Filled.Palette),
    PRAYER("الصلاة والتنبيهات", "Prayer & alerts", "Prière et alertes", Icons.Filled.Schedule),
    QURAN("القرآن والتلاوة", "Quran & recitation", "Coran et récitation", Icons.Filled.AutoStories),
    REMINDERS("التذكيرات", "Reminders", "Rappels", Icons.Filled.NotificationsActive),
    DATA("البيانات", "Data", "Données", Icons.Filled.Save),
    ABOUT("حول التطبيق", "About", "À propos", Icons.Filled.Info)
}

@Composable
fun SettingsScreen(state: DesktopState) {
    val language = state.language
    var category by remember { mutableStateOf(SettingsCategory.GENERAL) }
    val snapshot = state.snapshot

    Row(Modifier.fillMaxSize()) {
        Column(
            Modifier.width(240.dp).fillMaxSize().padding(horizontal = 14.dp, vertical = 20.dp)
        ) {
            Text(
                tr(language, "الإعدادات", "Settings", "Paramètres"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            Text(
                localizeDigits(tr(language, "نور $APP_VERSION", "Nour $APP_VERSION", "Nour $APP_VERSION"), language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
            VerticalGap(10)
            SettingsCategory.entries.forEach { entry ->
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (category == entry) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            else Color.Transparent
                        )
                        .clickable { category = entry }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        entry.icon,
                        null,
                        Modifier.size(19.dp),
                        tint = if (category == entry) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        tr(language, entry.titleAr, entry.titleEn, entry.titleFr),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (category == entry) FontWeight.Bold else FontWeight.Normal,
                        color = if (category == entry) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                localizeDigits(
                    tr(
                        language,
                        "الإصدار $APP_VERSION • لينكس x86_64\nملف الحزمة .deb",
                        "Version $APP_VERSION • Linux x86_64\n.deb package",
                        "Version $APP_VERSION • Linux x86_64\nPaquet .deb"
                    ),
                    language
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
        Column(
            Modifier.weight(1f).fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 8.dp, end = 34.dp, top = 24.dp, bottom = 36.dp)
        ) {
            when (category) {
                SettingsCategory.GENERAL -> GeneralSettings(state)
                SettingsCategory.NOVA -> NovaIslandSettings(state)
                SettingsCategory.APPEARANCE -> AppearanceSettings(state)
                SettingsCategory.PRAYER -> PrayerSettings(state)
                SettingsCategory.QURAN -> QuranSettings(state)
                SettingsCategory.REMINDERS -> RemindersSettings(state)
                SettingsCategory.DATA -> DataSettings(state)
                SettingsCategory.ABOUT -> AboutSettings(state)
            }
        }
    }
}

@Composable
private fun GeneralSettings(state: DesktopState) {
    val language = state.language
    SettingSection(
        title = tr(language, "اللغة", "Language", "Langue"),
        subtitle = tr(language, "تتغير واجهة التطبيق واتجاهها فوراً", "The interface and direction change instantly", "L'interface et le sens changent immédiatement")
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = state.snapshot.language == lang,
                    onClick = { state.setLanguage(lang) },
                    label = { Text(lang.nativeName) },
                    leadingIcon = {
                        if (state.snapshot.language == lang) {
                            Icon(Icons.Filled.Language, null, Modifier.size(15.dp))
                        }
                    }
                )
            }
        }
        VerticalGap(14)
        SettingSwitchRow(
            tr(language, "الحركات والانتقالات", "Animations and transitions", "Animations et transitions"),
            tr(language, "أوقفها لأداء أفضل على الأجهزة القديمة", "Disable for better performance on older machines", "Désactivez pour de meilleures performances"),
            state.snapshot.animationsEnabled
        ) { state.setAnimations(it) }
        VerticalGap(8)
        SettingSwitchRow(
            tr(language, "تشغيل مع الجلسة", "Start with session", "Démarrer avec la session"),
            tr(language, "يشغّل خادم التنبيهات تلقائياً عند تسجيل الدخول", "Starts the reminder daemon at login", "Démarre le démon à la connexion"),
            AutostartManager.isEnabled(state.paths)
        ) { enabled ->
            if (enabled) AutostartManager.enable(state.paths) else AutostartManager.disable(state.paths)
            state.message = if (enabled) {
                tr(language, "سيبدأ نور مع الجلسة", "Nour will start with your session", "Nour démarrera avec la session")
            } else {
                tr(language, "تم تعطيل التشغيل التلقائي", "Autostart disabled", "Démarrage auto désactivé")
            }
        }
        VerticalGap(8)
        Text(
            tr(
                language,
                "مجلد الإعدادات: ${state.paths.configDir}",
                "Settings folder: ${state.paths.configDir}",
                "Dossier des réglages : ${state.paths.configDir}"
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    VerticalGap(16)
    SettingSection(
        title = tr(language, "الوصول السريع", "Shortcuts", "Raccourcis"),
        subtitle = tr(language, "اختصارات لوحة المفاتيح", "Keyboard shortcuts", "Raccourcis clavier")
    ) {
        val shortcuts = listOf(
            "Ctrl+1" to tr(language, "لوحة التحكم", "Dashboard", "Tableau de bord"),
            "Ctrl+2" to tr(language, "القرآن", "Quran", "Coran"),
            "Ctrl+3" to tr(language, "مواقيت الصلاة", "Prayer times", "Horaires"),
            "Ctrl+4" to tr(language, "الأذكار", "Azkar", "Azkar"),
            "Ctrl+F" to tr(language, "بحث القرآن", "Quran search", "Recherche Coran"),
            "Ctrl+," to tr(language, "الإعدادات", "Settings", "Paramètres"),
            "Ctrl++ / Ctrl+-" to tr(language, "حجم خط المصحف", "Quran font size", "Taille du texte"),
            "Ctrl+Q" to tr(language, "الخروج", "Quit", "Quitter")
        )
        shortcuts.forEach { (key, label) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        key,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun NovaIslandSettings(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    val enabled = snapshot.novaIslandEnabled

    SettingSection(
        title = tr(language, "Nova Island — جزيرة نور", "Nova Island — Nour Island", "Nova Island — Île Nour"),
        subtitle = tr(
            language,
            "شريط تفاعلي أعلى الشاشة، مستوحى من Nova Island ومهيأ لسطح مكتب Linux",
            "An interactive capsule at the top of the screen, inspired by Nova Island and rebuilt for Linux",
            "Une capsule interactive en haut de l'écran, inspirée de Nova Island et adaptée à Linux"
        )
    ) {
        NovaIslandPreview(language, Modifier.fillMaxWidth())
        VerticalGap(14)
        SettingSwitchRow(
            tr(language, "تفعيل Nova Island", "Enable Nova Island", "Activer Nova Island"),
            tr(
                language,
                "تظهر الجزيرة فوراً أعلى الشاشة وتختفي فوراً عند الإيقاف",
                "The island appears instantly and disappears the moment it is switched off",
                "L'île apparaît immédiatement et disparaît dès la désactivation"
            ),
            enabled
        ) { state.setNovaIslandEnabled(it) }

        VerticalGap(6)
        Text(
            if (enabled) {
                tr(
                    language,
                    "الجزيرة تعمل الآن في نافذة مستقلة دائماً في المقدمة، وتبقى ظاهرة عند تصغير النافذة الرئيسية.",
                    "The island is running in its own always-on-top window and stays visible while the main window is minimised.",
                    "L'île fonctionne dans sa propre fenêtre toujours au premier plan et reste visible quand la fenêtre principale est réduite."
                )
            } else {
                tr(
                    language,
                    "الجزيرة متوقفة. فعّل المفتاح أعلاه لإظهارها مباشرة.",
                    "The island is off. Turn on the switch above to show it immediately.",
                    "L'île est désactivée. Activez l'interrupteur ci-dessus pour l'afficher."
                )
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    VerticalGap(16)
    SettingSection(
        title = tr(language, "الأذكار وتنبيهات الصلاة", "Dhikr and prayer alerts", "Azkar et alertes de prière"),
        subtitle = tr(
            language,
            "ما تعرضه الجزيرة أثناء اليوم",
            "What the island shows during the day",
            "Ce que l'île affiche pendant la journée"
        )
    ) {
        Column(Modifier.alpha(if (enabled) 1f else 0.45f)) {
            NovaSwitchRow(
                title = tr(language, "تذكيرات الأذكار والأدعية", "Dhikr and du'a reminders", "Rappels d'azkar et d'invocations"),
                subtitle = tr(
                    language,
                    "بطاقة ذكر أو دعاء أو آية تظهر من وقت لآخر",
                    "A dhikr, du'a or Qur'an verse card from time to time",
                    "Une carte de dhikr, d'invocation ou de verset de temps en temps"
                ),
                checked = snapshot.novaIslandDhikrEnabled,
                enabled = enabled,
                onCheckedChange = { state.setNovaIslandDhikrEnabled(it) }
            )
            Row(
                Modifier.fillMaxWidth().padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        tr(language, "كل", "Every", "Toutes les"),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        tr(language, "توقيت بطاقات الأذكار", "Interval between dhikr cards", "Intervalle entre les cartes"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    enabled = enabled && snapshot.novaIslandDhikrEnabled,
                    onClick = {
                        val next = previousInterval(snapshot.novaIslandDhikrIntervalMinutes)
                        state.setNovaIslandDhikrInterval(next)
                    }
                ) { Text("−") }
                Text(
                    tr(
                        language,
                        "${localizeDigits(snapshot.novaIslandDhikrIntervalMinutes, language)} دقيقة",
                        "${snapshot.novaIslandDhikrIntervalMinutes} min",
                        "${snapshot.novaIslandDhikrIntervalMinutes} min"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                OutlinedButton(
                    enabled = enabled && snapshot.novaIslandDhikrEnabled,
                    onClick = {
                        val next = nextInterval(snapshot.novaIslandDhikrIntervalMinutes)
                        state.setNovaIslandDhikrInterval(next)
                    }
                ) { Text("+") }
            }
            NovaSwitchRow(
                title = tr(language, "تنبيه الصلاة والأذان", "Prayer heads-up and adhan", "Rappel de prière et adhan"),
                subtitle = tr(
                    language,
                    "تُظهر الجزيرة اقتراب الصلاة وحلول وقتها",
                    "The island announces the approach of prayer and the adhan moment",
                    "L'île annonce l'approche de la prière et l'adhan"
                ),
                checked = snapshot.novaIslandPrayerAlertsEnabled,
                enabled = enabled,
                onCheckedChange = { state.setNovaIslandPrayerAlertsEnabled(it) }
            )
            VerticalGap(8)
            OutlinedButton(
                enabled = enabled,
                onClick = { state.previewNovaIslandDhikr() }
            ) {
                Icon(Icons.Filled.SmartDisplay, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "معاينة ذكر الآن", "Show a dhikr now", "Afficher un dhikr"))
            }
        }
    }

    VerticalGap(16)
    SettingSection(
        title = tr(language, "كيف تعمل", "How it works", "Comment ça marche"),
        subtitle = null
    ) {
        listOf(
            tr(
                language,
                "• مرّر المؤشر فوق الشريط لفتح الجزيرة، وانقر على الصلاة أو الذكر للانتقال إلى الشاشة المناسبة.",
                "• Hover over the capsule to open the island; click a prayer or dhikr to open the matching screen.",
                "• Survolez la capsule pour ouvrir l'île ; cliquez sur une prière ou un dhikr pour ouvrir l'écran correspondant."
            ),
            tr(
                language,
                "• تبقى الجزيرة ظاهرة عند تصغير النافذة الرئيسية، وتُغلق فقط عند إيقاف المفتاح أو إغلاق التطبيق.",
                "• The island stays visible while the main window is minimised; it closes only when switched off or when the app quits.",
                "• L'île reste visible quand la fenêtre principale est réduite ; elle ne se ferme qu'à la désactivation ou à la fermeture de l'application."
            ),
            tr(
                language,
                "• تُحفظ الحالة والتفضيلات في ~/.config/nour-companion/settings.json (XDG) وتُستعاد عند إعادة التشغيل.",
                "• Its state and preferences are stored in ~/.config/nour-companion/settings.json (XDG) and restored on restart.",
                "• Son état et ses préférences sont enregistrés dans ~/.config/nour-companion/settings.json (XDG) et restaurés au redémarrage."
            ),
            tr(
                language,
                "• أرقام الجزيرة تتبع خيار نوع الأرقام العام (عربية أو غربية).",
                "• Island numbers follow the global Arabic/Western numeral choice.",
                "• Les chiffres de l'île suivent le choix global des chiffres arabes ou occidentaux."
            )
        ).forEach { line ->
            Text(
                line,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }
    }
}

private val islandIntervals = listOf(5, 10, 15, 20, 30, 45, 60, 90, 120, 180, 240)

private fun nextInterval(current: Int): Int =
    islandIntervals.firstOrNull { it > current } ?: islandIntervals.last()

private fun previousInterval(current: Int): Int =
    islandIntervals.lastOrNull { it < current } ?: islandIntervals.first()

@Composable
private fun NovaSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = if (enabled) onCheckedChange else null,
            enabled = enabled
        )
    }
}

@Composable
private fun AppearanceSettings(state: DesktopState) {
    val language = state.language
    val systemDark = isSystemInDarkTheme()
    val previewDark = when (state.snapshot.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT, AppThemeMode.SEPIA -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    SettingSection(
        title = tr(language, "سمة التطبيق", "App theme", "Thème de l'application"),
        subtitle = tr(
            language,
            "اختر الوضع والسمة اللونية؛ الزمردي والذهبي هي هوية نور الأصلية",
            "Choose the mode and color palette; emerald and gold are Nour's original identity",
            "Choisissez le mode et la palette ; émeraude et or sont l'identité de Nour"
        )
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeChoice(
                state = state,
                mode = AppThemeMode.SYSTEM,
                label = tr(language, "النظام", "System", "Système"),
                icon = Icons.Filled.Settings
            )
            ThemeChoice(
                state = state,
                mode = AppThemeMode.LIGHT,
                label = tr(language, "نهاري", "Light", "Clair"),
                icon = Icons.Filled.LightMode
            )
            ThemeChoice(
                state = state,
                mode = AppThemeMode.DARK,
                label = tr(language, "ليلي", "Dark", "Sombre"),
                icon = Icons.Filled.DarkMode
            )
            ThemeChoice(
                state = state,
                mode = AppThemeMode.SEPIA,
                label = tr(language, "ورقي", "Sepia", "Sépia"),
                icon = Icons.Filled.AutoStories
            )
        }
        VerticalGap(16)
        PageSectionTitle(
            tr(language, "السمة اللونية (5 سمات)", "Color palette (5 themes)", "Palette de couleurs (5 thèmes)"),
            tr(
                language,
                "اختر هوية الألوان المفضلة؛ تتكيّف تلقائياً مع الوضعين النهاري والليلي. وضع الورق يحتفظ بلوحته الدافئة.",
                "Choose your preferred color identity; it adapts to Light and Dark modes. Sepia mode keeps its warm parchment palette.",
                "Choisissez votre identité visuelle ; elle s'adapte aux modes Clair et Sombre. Le mode Sépia garde sa palette chaude."
            )
        )
        VerticalGap(8)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppColorTheme.entries.forEach { colorTheme ->
                ColorThemeChoice(
                    state = state,
                    colorTheme = colorTheme,
                    previewDark = previewDark,
                    language = language
                )
            }
        }
        VerticalGap(14)
        PageSectionTitle(
            tr(language, "نوع الأرقام", "Numeral style", "Style des chiffres"),
            tr(
                language,
                "اختر بين الأرقام العربية (٠١٢٣) والأرقام الغربية (0123) في كل الشاشات.",
                "Choose Arabic-Indic (٠١٢٣) or Western (0123) digits across the whole app.",
                "Choisissez les chiffres arabes (٠١٢٣) ou occidentaux (0123) dans toute l'application."
            )
        )
        VerticalGap(8)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumeralChoice(
                state = state,
                style = NumeralStyle.ARABIC,
                sample = "٠١٢٣٤٥٦٧٨٩",
                label = tr(language, "عربية", "Arabic", "Arabes")
            )
            NumeralChoice(
                state = state,
                style = NumeralStyle.WESTERN,
                sample = "0123456789",
                label = tr(language, "غربية", "Western", "Occidentaux")
            )
        }
        VerticalGap(14)
        PageSectionTitle(
            tr(language, "الخطوط العربية", "Arabic fonts", "Polices arabes"),
            tr(language, "Cairo للواجهة • Amiri وAmiri Quran للنص القرآني", "Cairo for UI • Amiri and Amiri Quran for the Quran", "Cairo pour l'interface • Amiri et Amiri Quran pour le Coran")
        )
        VerticalGap(8)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FontPreview(Modifier.weight(1f), "القاهرة", "Cairo", tr(language, "واجهة التطبيق", "Interface", "Interface"))
            FontPreview(Modifier.weight(1f), "أميري", "Amiri", tr(language, "الأحاديث والأذكار", "Hadith & azkar", "Hadith et azkar"))
            FontPreview(Modifier.weight(1f), "قرآني", "Amiri Quran", tr(language, "المصحف والتشكيل", "Mushaf & diacritics", "Mushaf et diacritiques"))
        }
    }
}

@Composable
private fun NumeralChoice(
    state: DesktopState,
    style: NumeralStyle,
    sample: String,
    label: String
) {
    val selected = state.numeralStyle == style
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.clickable { state.setNumeralStyle(style) }
    ) {
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                sample,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (selected) {
                Icon(Icons.Filled.Check, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun FontPreview(modifier: Modifier, arabic: String, name: String, role: String) {
    NoorCard(modifier) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                arabic,
                fontFamily = com.example.desktop.ui.theme.AmiriFontFamily,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PrayerSettings(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    SettingSection(
        title = tr(language, "الموقع والحساب", "Location and calculation", "Lieu et calcul"),
        subtitle = tr(language, "الإعدادات الكاملة متاحة في شاشة مواقيت الصلاة", "Full controls live in the Prayer Times screen", "Les réglages complets sont dans Horaires")
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBoxCompact(tr(language, "المدينة", "City", "Ville"), snapshot.userCityName.ifBlank { "Casablanca" })
            StatBoxCompact(tr(language, "خط العرض", "Latitude", "Latitude"), "%.3f".format(snapshot.userLatitude))
            StatBoxCompact(tr(language, "خط الطول", "Longitude", "Longitude"), "%.3f".format(snapshot.userLongitude))
            StatBoxCompact(tr(language, "الطريقة", "Method", "Méthode"), state.t(com.example.data.prayer.PrayerCalculationMethods.byId(snapshot.calculationMethodId).nameKey))
        }
        VerticalGap(12)
        OutlinedButton(onClick = { state.navigate(DesktopScreen.PRAYER_TIMES) }) {
            Icon(Icons.Filled.Schedule, null, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(tr(language, "فتح إعدادات الصلاة", "Open prayer settings", "Ouvrir les réglages"))
        }
    }
    VerticalGap(16)
    SettingSection(
        title = tr(language, "التنبيهات", "Alerts", "Alertes"),
        subtitle = tr(language, "أذان وإشعارات سطح المكتب", "Desktop adhan and notifications", "Adhan et notifications")
    ) {
        SettingSwitchRow(
            tr(language, "تنبيهات الصلاة", "Prayer notifications", "Notifications de prière"),
            tr(language, "تشغيل الأذان وإشعارات المواقيت", "Play adhan and notify at prayer time", "Adhan et notification à l'heure"),
            snapshot.prayerNotificationsEnabled
        ) { state.togglePrayerNotifications() }
        SettingSwitchRow(
            tr(language, "تذكير قبل الصلاة", "Pre-prayer reminder", "Rappel avant la prière"),
            tr(language, "قبل ${snapshot.prePrayerReminderMinutes} دقيقة", "${snapshot.prePrayerReminderMinutes} min before", "${snapshot.prePrayerReminderMinutes} min avant"),
            snapshot.prePrayerReminderEnabled
        ) { state.togglePreReminder() }
        VerticalGap(8)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { Notifier.sendTest(state.paths, language) }) {
                Icon(Icons.Filled.NotificationsActive, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "إشعار تجريبي", "Test notification", "Notification test"))
            }
            OutlinedButton(onClick = { state.navigate(DesktopScreen.PRAYER_TIMES) }) {
                Text(tr(language, "إعدادات متقدمة", "Advanced settings", "Réglages avancés"))
            }
        }
        Text(
            tr(
                language,
                "يعتمد سطح المكتب على notify-send لعرض الإشعارات، وffplay أو JavaFX لتشغيل الأذان.",
                "The desktop build uses notify-send for notifications and ffplay or JavaFX for adhan audio.",
                "Le bureau utilise notify-send et ffplay ou JavaFX pour l'adhan."
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun QuranSettings(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    SettingSection(
        title = tr(language, "المصحف", "The reader", "Le lecteur"),
        subtitle = tr(language, "الوضع الافتراضي وحجم الخط", "Default mode and font size", "Mode par défaut et taille")
    ) {
        Text(
            tr(language, "وضع القراءة", "Reading mode", "Mode de lecture"),
            style = MaterialTheme.typography.labelMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = snapshot.quranReadingStyle == QuranReadingStyle.VERSE_BY_VERSE,
                onClick = {
                    state.update {
                        it.copy(
                            quranReadingStyle = QuranReadingStyle.VERSE_BY_VERSE,
                            isMushafMode = false
                        )
                    }
                },
                label = { Text(tr(language, "آية آية", "Verse by verse", "Verset par verset")) }
            )
            FilterChip(
                selected = snapshot.quranReadingStyle == QuranReadingStyle.CONTINUOUS_MUSHAF,
                onClick = {
                    state.update {
                        it.copy(
                            quranReadingStyle = QuranReadingStyle.CONTINUOUS_MUSHAF,
                            isMushafMode = true
                        )
                    }
                },
                label = { Text(tr(language, "مصحف متصل", "Continuous mushaf", "Mushaf continu")) }
            )
            FilterChip(
                selected = snapshot.quranReadingStyle == QuranReadingStyle.PAGES_604,
                onClick = { state.update { it.copy(quranReadingStyle = QuranReadingStyle.PAGES_604, isMushafMode = true) } },
                label = { Text(localizeDigits(tr(language, "صفحات 604", "604 pages", "604 pages"), language)) }
            )
        }
        VerticalGap(12)
        Text(
            tr(
                language,
                "حجم خط المصحف: ${localizeDigits(snapshot.quranFontSizeSp, language)}",
                "Quran font size: ${snapshot.quranFontSizeSp}",
                "Taille du texte : ${snapshot.quranFontSizeSp}"
            ),
            style = MaterialTheme.typography.labelMedium
        )
        Slider(
            value = snapshot.quranFontSizeSp.toFloat(),
            onValueChange = { state.setQuranFont(it.toInt()) },
            valueRange = 18f..52f,
            steps = 33
        )
        SettingSwitchRow(
            tr(language, "الوضع الورقي للمصحف", "Sepia paper mode", "Mode papier sépia"),
            tr(language, "خلفية ورقية دافئة مريحة للعين", "Warm paper background for comfortable reading", "Fond papier chaleureux"),
            snapshot.isMushafSepiaMode
        ) { state.setSepia(it) }
        SettingSwitchRow(
            tr(language, "وضع الحفظ", "Hifz mode", "Mode mémorisation"),
            tr(language, "إخفاء الآيات حتى تكشفها بنفسك", "Hide ayahs until you reveal them", "Masquer les versets"),
            snapshot.isHifzHideMode
        ) { state.setHifzHide(it) }
        SettingSwitchRow(
            tr(language, "مرافقة الختمة تلقائياً", "Auto-sync khatmah", "Sync khatmah"),
            tr(language, "تحديث موضع الختمة أثناء القراءة", "Track your khatmah position while reading", "Suivre la position de khatmah"),
            snapshot.khatmahAutoSyncEnabled
        ) { state.toggleQuranAutoSync() }
    }
    VerticalGap(16)
    SettingSection(
        title = tr(language, "القارئ والتحميل", "Reciter and downloads", "Récitateur et téléchargements")
    ) {
        Text(tr(language, "القارئ المختار", "Selected reciter", "Récitateur"), style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QuranReciter.entries.take(4).forEach { reciter ->
                FilterChip(
                    selected = snapshot.selectedReciter == reciter,
                    onClick = { state.setReciter(reciter) },
                    label = { Text(state.t(reciter.nameKey)) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QuranReciter.entries.drop(4).forEach { reciter ->
                FilterChip(
                    selected = snapshot.selectedReciter == reciter,
                    onClick = { state.setReciter(reciter) },
                    label = { Text(state.t(reciter.nameKey)) }
                )
            }
        }
        VerticalGap(10)
        Text(
            tr(
                language,
                "تُحمّل السور بصيغة MP3 إلى ${state.paths.audioDir} وتُشغّل دون اتصال.",
                "Surahs download as MP3 to ${state.paths.audioDir} and play offline.",
                "Les sourates se téléchargent en MP3 dans ${state.paths.audioDir}."
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        VerticalGap(8)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                val dir = state.paths.audioDir.toFile()
                val size = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                state.message = tr(
                    language,
                    "حجم الصوتيات: ${"%.1f".format(size / 1_048_576.0)} ميغابايت",
                    "Audio size: ${"%.1f".format(size / 1_048_576.0)} MB",
                    "Taille audio : ${"%.1f".format(size / 1_048_576.0)} Mo"
                )
            }) {
                Text(tr(language, "حساب الحجم", "Check size", "Calculer la taille"))
            }
            OutlinedButton(onClick = {
                state.clearDownloads()
                state.message = tr(language, "تم حذف التلاوات المحمّلة", "Downloaded recitations deleted", "Téléchargements supprimés")
            }) {
                Text(tr(language, "حذف التحميلات", "Clear downloads", "Supprimer"))
            }
        }
    }
}

@Composable
private fun RemindersSettings(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    val plan = snapshot.khatmahPlan
    SettingSection(
        title = tr(language, "تذكيرات الختمة", "Khatmah reminders", "Rappels de khatmah"),
        subtitle = tr(language, "ورد يومي في وقت محدد", "A daily portion at a chosen time", "Une portion quotidienne à l'heure choisie")
    ) {
        SettingSwitchRow(
            tr(language, "تذكير الختمة", "Khatmah reminder", "Rappel khatmah"),
            tr(language, "كل يوم الساعة ${localizeDigits("%02d:%02d".format(plan.reminderHour, plan.reminderMinute), language)}", "Daily at ${"%02d:%02d".format(plan.reminderHour, plan.reminderMinute)}", "Chaque jour à ${"%02d:%02d".format(plan.reminderHour, plan.reminderMinute)}"),
            plan.reminderEnabled
        ) { state.setKhatmahReminder(it) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr(language, "وقت التذكير", "Reminder time", "Heure du rappel"), modifier = Modifier.weight(1f))
            OutlinedButton(onClick = {
                state.setKhatmahReminderTime((plan.reminderHour - 1 + 24) % 24, plan.reminderMinute)
            }) { Text("−") }
            Text(
                localizeDigits("%02d:%02d".format(plan.reminderHour, plan.reminderMinute), language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            OutlinedButton(onClick = {
                state.setKhatmahReminderTime((plan.reminderHour + 1) % 24, plan.reminderMinute)
            }) { Text("+") }
        }
        VerticalGap(8)
        OutlinedButton(onClick = { state.navigate(DesktopScreen.KHATMAH) }) {
            Text(tr(language, "فتح الختمة", "Open khatmah", "Ouvrir la khatmah"))
        }
    }
    VerticalGap(16)
    SettingSection(
        title = tr(language, "تذكيرات الأذكار والجمعة", "Azkar & Friday reminders", "Azkar et vendredi")
    ) {
        SettingSwitchRow(
            tr(language, "أذكار الصباح والمساء", "Morning & evening azkar", "Azkar matin et soir"),
            tr(language, "تنبيه لطيف عند دخول الوقت", "A gentle reminder at the right time", "Un rappel au bon moment"),
            snapshot.azkarRemindersEnabled
        ) { state.toggleAzkarReminders() }
        SettingSwitchRow(
            tr(language, "تذكير الجمعة", "Friday reminders", "Rappels du vendredi"),
            tr(language, "سورة الكهف والصلاة على النبي ﷺ", "Surah Al-Kahf and salawat", "Sourate Al-Kahf et salawat"),
            snapshot.fridayRemindersEnabled
        ) { state.toggleFridayReminders() }
        SettingSwitchRow(
            tr(language, "تذكير الفجر", "Fajr reminder", "Rappel du Fajr"),
            tr(language, "قبل الفجر بـ ${snapshot.preFajrReminderMinutes} دقيقة", "${snapshot.preFajrReminderMinutes} min before Fajr", "${snapshot.preFajrReminderMinutes} min avant"),
            snapshot.preFajrReminderEnabled
        ) { state.togglePreFajrReminder() }
        SettingSwitchRow(
            tr(language, "تذكير الإقامة", "Iqamah reminder", "Rappel iqama"),
            tr(language, "بعد ${snapshot.iqamahDelayMinutes} دقيقة من الأذان", "${snapshot.iqamahDelayMinutes} min after adhan", "${snapshot.iqamahDelayMinutes} min après l'adhan"),
            snapshot.iqamahNotificationEnabled
        ) { state.toggleIqamahReminder() }
        SettingSwitchRow(
            tr(language, "تذكير القيام", "Sleep azkar reminder", "Rappel du coucher"),
            tr(language, "أذكار النوم والاستيقاظ", "Azkar before sleep and on waking", "Azkar du sommeil"),
            snapshot.sleepAzkarReminderEnabled
        ) { state.update { it.copy(sleepAzkarReminderEnabled = !it.sleepAzkarReminderEnabled) } }
        SettingSwitchRow(
            tr(language, "تذكير الصيام", "Fasting reminders", "Rappels de jeûne"),
            tr(language, "الاثنين والخميس والأيام البيض", "Mondays, Thursdays and white days", "Lundis, jeudis et jours blancs"),
            snapshot.fastingRemindersEnabled
        ) { state.update { it.copy(fastingRemindersEnabled = !it.fastingRemindersEnabled) } }
    }
    VerticalGap(16)
    SettingSection(
        title = tr(language, "الخادم الخلفي", "Background daemon", "Démon d'arrière-plan")
    ) {
        val running = AutostartManager.isDaemonRunning(state.paths)
        val autostart = AutostartManager.isEnabled(state.paths)
        Text(
            tr(
                language,
                "الخادم: ${if (running) "يعمل" else "متوقف"} • البدء التلقائي: ${if (autostart) "مفعّل" else "معطّل"}",
                "Daemon: ${if (running) "running" else "stopped"} • Autostart: ${if (autostart) "on" else "off"}",
                "Démon : ${if (running) "actif" else "arrêté"} • Démarrage auto : ${if (autostart) "oui" else "non"}"
            ),
            style = MaterialTheme.typography.bodyMedium
        )
        VerticalGap(8)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                if (AutostartManager.startDaemon(state.paths)) {
                    state.message = tr(language, "تم تشغيل الخادم", "Daemon started", "Démon démarré")
                } else {
                    state.message = tr(language, "شغّل الخادم بعد التثبيت من الحزمة", "Start the daemon after installing the package", "Démarrez après installation")
                }
            }) { Text(tr(language, "تشغيل", "Start", "Démarrer")) }
            OutlinedButton(onClick = {
                AutostartManager.stopDaemon(state.paths)
                state.message = tr(language, "تم إيقاف الخادم", "Daemon stopped", "Démon arrêté")
            }) { Text(tr(language, "إيقاف", "Stop", "Arrêter")) }
        }
    }
}

@Composable
private fun DataSettings(state: DesktopState) {
    val language = state.language
    SettingSection(
        title = tr(language, "نسخ احتياطي واستيراد", "Backup and restore", "Sauvegarde et restauration"),
        subtitle = tr(language, "إعداداتك ومحفوظاتك وتقدمك في ملف JSON واحد", "Settings, bookmarks and progress in one JSON file", "Réglages, favoris et progression dans un fichier JSON")
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val target = chooseFile(save = true, suggested = "nour-settings-${LocalDate.now()}.json")
                if (target != null) {
                    val ok = state.exportSettings(target)
                    state.message = if (ok) {
                        tr(language, "تم التصدير إلى ${target.absolutePath}", "Exported to ${target.absolutePath}", "Exporté vers ${target.absolutePath}")
                    } else {
                        tr(language, "تعذر التصدير", "Export failed", "Échec de l'export")
                    }
                }
            }) {
                Icon(Icons.Filled.Download, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "تصدير الإعدادات", "Export settings", "Exporter"))
            }
            OutlinedButton(onClick = {
                val source = chooseFile(save = false)
                if (source != null) {
                    val ok = state.importSettings(source)
                    state.message = if (ok) {
                        tr(language, "تم استيراد الإعدادات", "Settings imported", "Réglages importés")
                    } else {
                        tr(language, "ملف غير صالح", "Invalid file", "Fichier invalide")
                    }
                }
            }) {
                Icon(Icons.Filled.Upload, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "استيراد", "Import", "Importer"))
            }
        }
        VerticalGap(12)
        Text(
            tr(language, "المسارات المستخدمة (XDG)", "XDG paths used", "Chemins XDG"),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        PathRow(state.paths.configDir.toString())
        PathRow(state.paths.dataDir.toString())
        PathRow(state.paths.cacheDir.toString())
        PathRow(state.paths.stateDir.toString())
        VerticalGap(10)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { openFolder(state.paths.configDir.toFile()) }) {
                Icon(Icons.Filled.Folder, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "فتح مجلد الإعدادات", "Open config", "Ouvrir config"))
            }
            OutlinedButton(onClick = { openFolder(state.paths.dataDir.toFile()) }) {
                Icon(Icons.Filled.Folder, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "فتح مجلد البيانات", "Open data", "Ouvrir données"))
            }
        }
    }
    VerticalGap(16)
    SettingSection(
        title = tr(language, "إعادة الضبط", "Reset", "Réinitialisation"),
        subtitle = tr(language, "لا تُحذف الملفات من القرص، بل يعود التطبيق للإعدادات الافتراضية", "No files are deleted from disk; the app returns to defaults", "Aucun fichier supprimé ; retour aux valeurs par défaut")
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                state.resetSettings()
                state.message = tr(language, "تمت إعادة ضبط الإعدادات", "Settings reset", "Réglages réinitialisés")
            }) {
                Icon(Icons.Filled.Refresh, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "إعادة ضبط الإعدادات", "Reset settings", "Réinitialiser"))
            }
            OutlinedButton(onClick = {
                state.resetTasbih()
                state.resetAzkar()
                state.startKhatmah(30, 1, false)
                state.message = tr(language, "تمت إعادة ضبط العدادات", "Counters reset", "Compteurs réinitialisés")
            }) {
                Text(tr(language, "إعادة ضبط العدادات", "Reset counters", "Réinitialiser compteurs"))
            }
        }
    }
}

@Composable
private fun AboutSettings(state: DesktopState) {
    val language = state.language
    SettingSection(
        title = tr(language, "نور — رفيقك اليومي", "Nour — your daily companion", "Nour — votre compagnon"),
        subtitle = localizeDigits(tr(language, "نسخة سطح مكتب أصلية من تطبيق نور $APP_VERSION", "A native desktop port of Nour $APP_VERSION", "Portage natif de Nour $APP_VERSION"), language)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            com.example.desktop.ui.components.NoorLogo(64)
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Nour Companion $APP_VERSION", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    tr(language, "Kotlin • Compose Multiplatform 1.7.3 • JDK 17", "Kotlin • Compose Multiplatform 1.7.3 • JDK 17", "Kotlin • Compose Multiplatform 1.7.3 • JDK 17"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    tr(language, "حزمة Linux amd64 — /opt/nour-companion", "Linux amd64 package — /opt/nour-companion", "Paquet Linux amd64 — /opt/nour-companion"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        VerticalGap(16)
        Text(
            tr(
                language,
                "نور تطبيق إسلامي شامل: القرآن الكريم كاملاً مع التفسير والترجمة، مواقيت الصلاة، الأذكار، الأربعون النووية، أسماء الله الحسنى، الرقية الشرعية، المسبحة، وختمة القرآن. صُمم للحاسوب مع دعم كامل للعربية والإنجليزية والفرنسية، وواجهة RTL/LTR، واختصارات لوحة مفاتيح.",
                "Nour is a complete Islamic desktop companion: the full Quran with tafsir and translation, prayer times, azkar, the Forty Hadith, the 99 Names, ruqyah, tasbih and khatmah. Built for the desktop with Arabic, English and French, RTL/LTR and keyboard shortcuts.",
                "Nour est un compagnon islamique complet : le Coran avec tafsir et traduction, horaires, azkar, les Quarante Hadiths, les 99 Noms, ruqya, chapelet et khatmah."
            ),
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 25.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        VerticalGap(14)
        InfoLine(tr(language, "الخطوط", "Fonts", "Polices"), "Amiri, Amiri Quran, Cairo — SIL Open Font License 1.1")
        InfoLine(tr(language, "النصوص", "Texts", "Textes"), "Quran JSON, tafsir, translations bundled offline")
        InfoLine(tr(language, "الرخصة", "License", "Licence"), "GPL-3.0-or-later • © Nour contributors")
        InfoLine(tr(language, "الموقع", "Website", "Site"), "https://github.com/anasselbaghdadi999/noor-companion-linux")
        VerticalGap(14)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { state.navigate(DesktopScreen.DASHBOARD) }) {
                Text(tr(language, "العودة للوحة التحكم", "Back to dashboard", "Retour au tableau"))
            }
        }
    }
}

@Composable
private fun SettingSection(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    NoorCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp)) {
            PageSectionTitle(title, subtitle)
            VerticalGap(12)
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ThemeChoice(
    state: DesktopState,
    mode: AppThemeMode,
    label: String,
    icon: ImageVector
) {
    val selected = state.snapshot.themeMode == mode
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.clickable { state.setTheme(mode) }
    ) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                null,
                Modifier.size(24.dp),
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ColorThemeChoice(
    state: DesktopState,
    colorTheme: AppColorTheme,
    previewDark: Boolean,
    language: AppLanguage
) {
    val selected = state.snapshot.colorTheme == colorTheme
    val preview = colorSchemeFor(colorTheme, previewDark)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.75.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { state.setColorTheme(colorTheme) }
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(preview.surfaceContainer)
                    .border(1.dp, preview.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(horizontal = 7.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(preview.primary)
                )
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(preview.secondary)
                )
            }
            Text(
                colorThemeLabel(colorTheme, language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(Icons.Filled.Check, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

private fun colorThemeLabel(colorTheme: AppColorTheme, language: AppLanguage): String = when (colorTheme) {
    AppColorTheme.EMERALD_GOLD -> tr(
        language,
        "الأخضر الزمردي والذهبي (الافتراضية)",
        "Emerald & Gold (Default)",
        "Émeraude & Or (Par défaut)"
    )
    AppColorTheme.ROYAL_NAVY -> tr(
        language,
        "الأزرق الغامق والعنبر",
        "Royal Navy & Warm Amber",
        "Bleu Marine & Ambre"
    )
    AppColorTheme.ROYAL_BURGUNDY -> tr(
        language,
        "العنابي الملكي والبرونز",
        "Royal Burgundy & Bronze",
        "Bordeaux Royal & Bronze"
    )
    AppColorTheme.DEEP_TEAL -> tr(
        language,
        "التركواز الداكن والطيني",
        "Deep Teal & Terracotta",
        "Turquoise Foncé & Terre Cuite"
    )
    AppColorTheme.OLIVE_SAND -> tr(
        language,
        "الزيتوني الكاكي والرملي",
        "Olive Khaki & Warm Sand",
        "Kaki Olive & Sable Chaud"
    )
}

@Composable
private fun StatBoxCompact(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PathRow(path: String) {
    Text(
        path,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 1.dp)
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(120.dp))
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

private fun chooseFile(save: Boolean, suggested: String = "nour-settings.json"): File? {
    return runCatching {
        val dialog = FileDialog(null as Frame?, if (save) "Export Nour settings" else "Import Nour settings", if (save) FileDialog.SAVE else FileDialog.LOAD)
        if (save) dialog.file = suggested
        dialog.isVisible = true
        val name = dialog.file ?: return null
        File(dialog.directory ?: System.getProperty("user.home"), name)
    }.getOrNull()
}

private fun openFolder(folder: File) {
    runCatching {
        folder.mkdirs()
        val desktop = java.awt.Desktop.getDesktop()
        if (desktop.isSupported(java.awt.Desktop.Action.OPEN)) desktop.open(folder)
    }
}
