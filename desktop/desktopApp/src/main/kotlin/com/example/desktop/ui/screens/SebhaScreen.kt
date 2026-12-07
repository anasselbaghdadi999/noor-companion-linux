package com.example.desktop.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.sebha.SebhaPhrases
import com.example.desktop.DesktopScreen
import com.example.desktop.DesktopState
import com.example.desktop.ui.components.NoorCard
import com.example.desktop.ui.components.ScreenPage
import com.example.desktop.ui.components.VerticalGap
import com.example.desktop.ui.localizeDigits
import com.example.desktop.ui.theme.AmiriFontFamily
import com.example.desktop.ui.tr
import com.example.ui.theme.IslamicGoldAccent

@Composable
fun SebhaScreen(state: DesktopState) {
    val language = state.language
    val snapshot = state.snapshot
    val phrases = SebhaPhrases.list
    val phraseIndex = snapshot.activeTasbihPhraseIndex.coerceIn(0, phrases.lastIndex)
    val phrase = phrases[phraseIndex]
    val target = snapshot.activeTasbihTarget.coerceIn(1, 999)
    val countInRound = snapshot.tasbihCount % target
    val progress = countInRound.toFloat() / target.toFloat()
    val rounds = snapshot.tasbihCount / target
    val focusRequester = remember { FocusRequester() }
    val primaryColor = MaterialTheme.colorScheme.primary

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    ScreenPage(
        title = state.t(DesktopScreen.SEBHA.titleKey),
        subtitle = tr(
            language,
            "سبحة رقمية • تنقر أو تضغط مفتاح المسافة للتسبيح",
            "Digital tasbih • click or press Space to count",
            "Chapelet numérique • cliquez ou appuyez sur Espace"
        ),
        actions = {
            TextButton(onClick = { state.resetTasbih() }) {
                Icon(Icons.Filled.Refresh, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(tr(language, "إعادة ضبط", "Reset", "Réinitialiser"))
            }
        }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            NoorCard(Modifier.weight(1.15f)) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        phrase.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 40.sp,
                        lineHeight = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        phrase.subtitle(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                    Box(
                        Modifier.size(280.dp)
                            .focusRequester(focusRequester)
                            .focusable()
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown &&
                                    (event.key == Key.Spacebar || event.key == Key.Enter)
                                ) {
                                    state.incrementTasbih()
                                    true
                                } else false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.size(280.dp)) {
                            val stroke = 14f
                            val inset = stroke / 2f + 4f
                            drawArc(
                                color = Color(0xFF000000).copy(alpha = 0.04f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2, size.height - inset * 2),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        primaryColor,
                                        IslamicGoldAccent,
                                        primaryColor
                                    )
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2, size.height - inset * 2),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Surface(
                            modifier = Modifier.size(228.dp).clickable { state.incrementTasbih() },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 10.dp
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    localizeDigits(countInRound, language),
                                    fontSize = 72.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    tr(
                                        language,
                                        "من ${localizeDigits(target, language)}",
                                        "of ${localizeDigits(target, language)}",
                                        "sur ${localizeDigits(target, language)}"
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    tr(language, "اضغط للتسبيح", "Tap to count", "Touchez pour compter"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IslamicGoldAccent
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatChip(
                            tr(language, "الدورات", "Rounds", "Tours"),
                            localizeDigits(rounds, language)
                        )
                        StatChip(
                            tr(language, "إجمالي الجلسة", "Session total", "Total session"),
                            localizeDigits(snapshot.sessionTasbihTotal, language)
                        )
                        StatChip(
                            tr(language, "الهدف", "Target", "Objectif"),
                            localizeDigits(target, language)
                        )
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            tr(language, "اختر التسبيح", "Choose a phrase", "Choisir une formule"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        VerticalGap(8)
                        phrases.forEachIndexed { index, item ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .background(
                                        if (index == phraseIndex) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                        else Color.Transparent,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { state.setTasbihPhrase(index) }
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.TouchApp,
                                    null,
                                    Modifier.size(16.dp),
                                    tint = if (index == phraseIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                )
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.arabic, fontFamily = AmiriFontFamily, fontSize = 19.sp)
                                    Text(
                                        item.subtitle(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                VerticalGap(16)
                NoorCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            tr(language, "الهدف في كل دورة", "Target per round", "Objectif par tour"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        VerticalGap(8)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(33, 99, 100).forEach { value ->
                                FilterChip(
                                    selected = target == value,
                                    onClick = { state.setTasbihTarget(value) },
                                    label = { Text(localizeDigits(value, language)) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(10, 500, 1000).forEach { value ->
                                FilterChip(
                                    selected = target == value,
                                    onClick = { state.setTasbihTarget(value) },
                                    label = { Text(localizeDigits(value, language)) }
                                )
                            }
                        }
                        VerticalGap(8)
                        Text(
                            tr(
                                language,
                                "تلميح: مفتاح المسافة يعمل بعد النقر على الدائرة أو الصفحة.",
                                "Tip: the Space key works after focusing the page or circle.",
                                "Astuce : la barre d'espace fonctionne après avoir focalisé la page."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
