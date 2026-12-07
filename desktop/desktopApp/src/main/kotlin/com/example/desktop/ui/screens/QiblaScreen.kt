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
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.qibla.QiblaMath
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.InfoRow
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.PageSectionTitle
import com.example.desktop.ui.components.ScreenPage
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.formatTime
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.qiblaDirectionLabel
import com.example.desktop.ui.tr
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.KaabaCubeDark

/** Keep digits, signs and degree marks in left-to-right order inside Arabic text. */
private fun ltr(value: String): String = "\u2066$value\u2069"

@Composable
fun QiblaScreen(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    val bearing = remember(snapshot.userLatitude, snapshot.userLongitude) {
        QiblaMath.bearingFromNorth(snapshot.userLatitude, snapshot.userLongitude)
    }
    val distance = remember(snapshot.userLatitude, snapshot.userLongitude) {
        QiblaMath.distanceToMakkahKm(snapshot.userLatitude, snapshot.userLongitude)
    }
    val direction = qiblaDirectionLabel(bearing, language)

    ScreenPage(
        title = state.t(DesktopScreen.QIBLA.titleKey),
        subtitle = tr(
            language,
            "اتجاه الكعبة من موقعك دون الحاجة إلى حسّاسات أو كاميرا",
            "The Kaaba direction from your location, no sensors or camera required",
            "La direction de la Kaaba depuis votre position, sans capteurs ni caméra"
        ),
        actions = {
            OutlinedButton(onClick = { state.navigate(DesktopScreen.PRAYER_TIMES) }) {
                Icon(Icons.Filled.LocationOn, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(language, "تغيير الموقع", "Change location", "Changer de lieu"))
            }
        }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            NoorCard(Modifier.weight(1f)) {
                Column(
                    Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        tr(language, "بوصلة القبلة", "Qibla compass", "Boussole de la qibla"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        tr(
                            language,
                            "الشمال في الأعلى • المؤشر الذهبي نحو الكعبة",
                            "North is up • the gold needle points to the Kaaba",
                            "Le nord est en haut • l'aiguille dorée vers la Kaaba"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(22.dp))
                    CompassDial(bearing, language)
                    Spacer(Modifier.height(22.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    ) {
                        Text(
                            tr(
                                language,
                                "${ltr(localizeDigits("%.1f".format(bearing), language) + "°")} • $direction",
                                "${ltr("%.1f".format(bearing) + "°")} • $direction",
                                "${ltr("%.1f".format(bearing) + "°")} • $direction"
                            ),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBox(
                            Modifier.weight(1f),
                            tr(language, "المسافة إلى مكة", "Distance to Makkah", "Distance à La Mecque"),
                            tr(
                                language,
                                "${ltr(localizeDigits("%.0f".format(distance), language))} كم",
                                "${ltr("%.0f".format(distance))} km",
                                "${ltr("%.0f".format(distance))} km"
                            )
                        )
                        StatBox(
                            Modifier.weight(1f),
                            tr(language, "الموقع", "Location", "Lieu"),
                            snapshot.userCityName.ifBlank { tr(language, "موقعك", "Your location", "Votre lieu") }
                        )
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                NoorCard(Modifier.fillMaxWidth(), accent = IslamicGoldAccent) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(38.dp).background(IslamicGoldAccent.copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Explore, null, Modifier.size(20.dp), tint = IslamicGoldAccent)
                            }
                            Spacer(Modifier.width(10.dp))
                            PageSectionTitle(
                                tr(language, "بيانات الاتجاه", "Bearing details", "Détails de l'azimut"),
                                tr(language, "محسوبة من إحداثياتك الحالية", "Calculated from your coordinates", "Calculé depuis vos coordonnées")
                            )
                        }
                        VerticalGap(14)
                        InfoRow(
                            tr(language, "زاوية القبلة", "Qibla bearing", "Azimut de la qibla"),
                            tr(
                                language,
                                ltr(localizeDigits("%.2f".format(bearing), language) + "°"),
                                ltr("%.2f".format(bearing) + "°"),
                                ltr("%.2f".format(bearing) + "°")
                            )
                        )
                        InfoRow(
                            tr(language, "الاتجاه التقريبي", "Approximate direction", "Direction approximative"),
                            direction
                        )
                        InfoRow(
                            tr(language, "خط العرض", "Latitude", "Latitude"),
                            ltr(localizeDigits("%.4f".format(snapshot.userLatitude), language) + "°")
                        )
                        InfoRow(
                            tr(language, "خط الطول", "Longitude", "Longitude"),
                            ltr(localizeDigits("%.4f".format(snapshot.userLongitude), language) + "°")
                        )
                        InfoRow(
                            tr(language, "المسافة", "Distance", "Distance"),
                            tr(
                                language,
                                "${ltr(localizeDigits("%.0f".format(distance), language))} كم",
                                "${ltr("%.0f".format(distance))} km",
                                "${ltr("%.0f".format(distance))} km"
                            )
                        )
                    }
                }
                VerticalGap(16)
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Navigation,
                                null,
                                Modifier.size(19.dp),
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                tr(language, "كيف تستخدم البوصلة؟", "How to use the compass", "Comment utiliser la boussole"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        VerticalGap(10)
                        GuideLine(tr(language, "ضع الجهاز أو الخريطة بحيث يكون الشمال في أعلى الشاشة.", "Orient your device or map so north is at the top.", "Orientez l'appareil ou la carte avec le nord en haut."))
                        GuideLine(tr(language, "المؤشر الذهبي يُظهر اتجاه الكعبة مباشرة.", "The gold needle shows the Kaaba direction.", "L'aiguille dorée indique la direction de la Kaaba."))
                        GuideLine(tr(language, "على الحاسوب لا نحتاج إلى مغناطيسية: الاتجاه ثابت ودقيق من إحداثياتك.", "A laptop has no magnetometer: the direction is fixed and accurate from your coordinates.", "Un ordinateur n'a pas de magnétomètre : la direction est fixe et exacte."))
                        GuideLine(tr(language, "يمكنك تغيير الموقع من شاشة مواقيت الصلاة أو إدخال إحداثيات يدوياً.", "Change your location from Prayer Times or enter coordinates manually.", "Changez de lieu depuis les horaires ou saisissez des coordonnées."))
                    }
                }
                VerticalGap(16)
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            tr(language, "صيغة الحساب", "Calculation", "Calcul"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        VerticalGap(6)
                        Text(
                            tr(
                                language,
                                "زاوية الدائرة العظمى بين موقعك والكعبة (21.4225° شمالاً، 39.8262° شرقاً)، مع اتجاه الشمال الحقيقي لا المغناطيسي.",
                                "Great-circle initial bearing between your position and the Kaaba (21.4225° N, 39.8262° E), relative to true north, not magnetic north.",
                                "Azimut initial du grand cercle entre votre position et la Kaaba (21,4225° N, 39,8262° E), par rapport au nord vrai."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompassDial(bearing: Double, language: com.example.localization.AppLanguage) {
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val surface = MaterialTheme.colorScheme.surfaceVariant
    val gold = IslamicGoldAccent
    val kaaba = KaabaCubeDark

    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
    ) {
    Box(Modifier.size(330.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(330.dp)) {
            val radius = size.minDimension / 2f - 18f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = surface.copy(alpha = 0.55f), radius = radius)
            drawCircle(color = outline, radius = radius, style = Stroke(width = 2f))
            drawCircle(color = outline.copy(alpha = 0.5f), radius = radius * 0.74f, style = Stroke(width = 1f))

            for (i in 0 until 72) {
                val major = i % 9 == 0
                val length = if (major) 16f else 7f
                rotate(degrees = i * 5f, pivot = center) {
                    drawLine(
                        color = if (major) primary.copy(alpha = 0.7f) else outline,
                        start = Offset(center.x, center.y - radius + 4f),
                        end = Offset(center.x, center.y - radius + 4f + length),
                        strokeWidth = if (major) 2.4f else 1.2f
                    )
                }
            }

            // Qibla needle
            rotate(degrees = bearing.toFloat(), pivot = center) {
                val tip = Offset(center.x, center.y - radius * 0.78f)
                val tail = Offset(center.x, center.y + radius * 0.32f)
                drawLine(color = gold, start = center, end = tip, strokeWidth = 7f)
                val arrow = Path().apply {
                    moveTo(tip.x, tip.y)
                    lineTo(tip.x - 11f, tip.y + 22f)
                    lineTo(tip.x + 11f, tip.y + 22f)
                    close()
                }
                drawPath(arrow, color = gold)
                drawCircle(color = gold.copy(alpha = 0.35f), radius = 34f, center = tip)
                val cubeTopLeft = Offset(tip.x - 10f, tip.y - 26f)
                val cubeSize = Size(20f, 20f)
                drawRect(color = kaaba, topLeft = cubeTopLeft, size = cubeSize)
                drawRect(
                    color = Color(0xFFFFD86B),
                    topLeft = cubeTopLeft,
                    size = cubeSize,
                    style = Stroke(width = 1.8f)
                )
                drawLine(
                    color = Color(0xFFFFD86B),
                    start = Offset(cubeTopLeft.x, cubeTopLeft.y + 7f),
                    end = Offset(cubeTopLeft.x + cubeSize.width, cubeTopLeft.y + 7f),
                    strokeWidth = 2.4f
                )
                drawLine(color = gold.copy(alpha = 0.45f), start = center, end = tail, strokeWidth = 3f)
            }
            drawCircle(color = primary, radius = 8f, center = center)
            drawCircle(color = surface, radius = 3.5f, center = center)
        }
            Text(
                "N",
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "S",
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "E",
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "W",
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
    }
    }
}

@Composable
private fun StatBox(modifier: Modifier, label: String, value: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun GuideLine(text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Box(Modifier.padding(top = 7.dp).size(6.dp).background(IslamicGoldAccent, CircleShape))
        Spacer(Modifier.width(9.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
