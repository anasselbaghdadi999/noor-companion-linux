package com.example.ui.screens

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.qibla.QiblaCompassReading
import com.example.data.qibla.QiblaMath
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.ui.theme.IslamicGoldAccent
import com.example.ui.theme.KaabaCubeDark
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.noorFloatSpec
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun ArQiblaCameraViewport(
    compass: QiblaCompassReading,
    language: AppLanguage,
    onCameraUnavailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(context, lifecycleOwner, previewView) {
        var disposed = false
        var boundProvider: ProcessCameraProvider? = null
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener(
            {
                if (disposed) return@addListener
                try {
                    val provider = providerFuture.get()
                    boundProvider = provider
                    val preview = Preview.Builder().build().apply {
                        surfaceProvider = previewView.surfaceProvider
                    }
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview
                    )
                } catch (_: Exception) {
                    onCameraUnavailable()
                }
            },
            ContextCompat.getMainExecutor(context)
        )
        onDispose {
            disposed = true
            runCatching { boundProvider?.unbindAll() }
        }
    }

    val animationsEnabled = LocalAnimationsEnabled.current
    val normalizedTurn = (compass.signedTurnDeltaDeg / 45f).coerceIn(-1f, 1f)
    val animatedBias by animateFloatAsState(
        targetValue = normalizedTurn,
        animationSpec = noorFloatSpec(animationsEnabled, dampingRatio = 0.85f, stiffness = 240f),
        label = "ar_qibla_bias"
    )
    val reticleColor = if (compass.isAligned) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    ElevatedCard(
        modifier = modifier
            .height(340.dp)
            .testTag("qibla_ar_viewport"),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .border(
                        width = if (compass.isAligned) 3.dp else 2.dp,
                        color = reticleColor.copy(alpha = if (compass.isAligned) 0.95f else 0.7f),
                        shape = CircleShape
                    )
            )

            val maxShiftPx = with(LocalDensity.current) {
                ((maxWidth - 110.dp) / 2f).coerceAtLeast(24.dp).toPx()
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset {
                        IntOffset(
                            x = (animatedBias * maxShiftPx).roundToInt(),
                            y = 0
                        )
                    },
                shape = RoundedCornerShape(18.dp),
                color = if (compass.isAligned) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                },
                border = BorderStroke(
                    width = 2.dp,
                    color = reticleColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (compass.isAligned) Icons.Default.CheckCircle else Icons.Default.Explore,
                        contentDescription = StringKey.TITLE_QIBLA.resolve(language),
                        tint = if (compass.isAligned) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "${compass.qiblaBearingDeg.roundToInt()}° ${compass.cardinalLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (compass.isAligned) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
            ) {
                val delta = compass.signedTurnDeltaDeg
                val hudLabel = when {
                    compass.isAligned -> StringKey.QIBLA_ALIGNED_STATUS.resolve(language)
                    delta > 0f -> "${StringKey.QIBLA_TURN_RIGHT.resolve(language)} ${abs(delta).roundToInt()}°"
                    else -> "${StringKey.QIBLA_TURN_LEFT.resolve(language)} ${abs(delta).roundToInt()}°"
                }
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (compass.isAligned) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = hudLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (compass.isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
internal fun FullQiblaCompassDial(
    compass: QiblaCompassReading,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val textMeasurer: TextMeasurer = rememberTextMeasurer()

    val dialTargetRotation = if (compass.hasSensor) -compass.trueHeadingDeg else 0f
    var continuousDialAngle by remember { mutableFloatStateOf(dialTargetRotation) }
    LaunchedEffect(dialTargetRotation) {
        val delta = QiblaMath.shortestSignedAngleDelta(continuousDialAngle, dialTargetRotation)
        continuousDialAngle += delta
    }
    val animatedDialRotation by animateFloatAsState(
        targetValue = continuousDialAngle,
        animationSpec = noorFloatSpec(animationsEnabled, dampingRatio = 0.85f, stiffness = 180f),
        label = "full_compass_dial"
    )

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val northLabel = StringKey.QIBLA_NORTH_SHORT.resolve(language)
    val eastLabel = StringKey.QIBLA_EAST_SHORT.resolve(language)
    val southLabel = StringKey.QIBLA_SOUTH_SHORT.resolve(language)
    val westLabel = StringKey.QIBLA_WEST_SHORT.resolve(language)

    ElevatedCard(
        modifier = modifier.testTag("qibla_compass_dial_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = surfaceColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val pointerColor = if (compass.isAligned) primary else secondary
            Canvas(
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .size(width = 16.dp, height = 10.dp)
            ) {
                val pointerPath = Path().apply {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path = pointerPath, color = pointerColor)
            }

            val measuredCardinals = remember(
                northLabel,
                eastLabel,
                southLabel,
                westLabel,
                secondary,
                onSurface
            ) {
                val styleNorth = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = secondary
                )
                val styleOther = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                )
                listOf(
                    0.0 to textMeasurer.measure(northLabel, styleNorth),
                    90.0 to textMeasurer.measure(eastLabel, styleOther),
                    180.0 to textMeasurer.measure(southLabel, styleOther),
                    270.0 to textMeasurer.measure(westLabel, styleOther)
                )
            }

            Box(
                modifier = Modifier
                    .size(280.dp)
                    .drawWithCache {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerRadius = size.minDimension / 2f - 10.dp.toPx()
                        val haloRadius = outerRadius + 8.dp.toPx()
                        val haloBrush = Brush.radialGradient(
                            colors = listOf(primary.copy(alpha = 0.25f), Color.Transparent),
                            center = center,
                            radius = haloRadius
                        )
                        val alignedStroke = Stroke(width = 5.dp.toPx())
                        val normalStroke = Stroke(width = 3.dp.toPx())
                        val innerDiscRadius = outerRadius - 8.dp.toPx()
                        val innerDiscColor = surfaceVariant.copy(alpha = 0.35f)

                        val majorTickLen = 12.dp.toPx()
                        val minorTickLen = 6.dp.toPx()
                        val majorTickStroke = 2.dp.toPx()
                        val minorTickStroke = 1.dp.toPx()
                        val majorColor = onSurfaceVariant.copy(alpha = 0.7f)
                        val minorColor = onSurfaceVariant.copy(alpha = 0.3f)

                        val tickLines = (0 until 360 step 5).map { deg ->
                            val isMajor = deg % 30 == 0
                            val tickLen = if (isMajor) majorTickLen else minorTickLen
                            val rad = Math.toRadians(deg.toDouble() - 90.0)
                            val cosRad = cos(rad).toFloat()
                            val sinRad = sin(rad).toFloat()
                            CachedTickLine(
                                start = Offset(
                                    center.x + (outerRadius - tickLen) * cosRad,
                                    center.y + (outerRadius - tickLen) * sinRad
                                ),
                                end = Offset(
                                    center.x + outerRadius * cosRad,
                                    center.y + outerRadius * sinRad
                                ),
                                color = when {
                                    deg == 0 -> secondary
                                    isMajor -> majorColor
                                    else -> minorColor
                                },
                                strokeWidth = if (isMajor) majorTickStroke else minorTickStroke
                            )
                        }

                        val labelRadius = outerRadius - 28.dp.toPx()
                        val cardinalDraws = measuredCardinals.map { (deg, layout) ->
                            val rad = Math.toRadians(deg - 90.0)
                            val x = center.x + labelRadius * cos(rad).toFloat() - layout.size.width / 2f
                            val y = center.y + labelRadius * sin(rad).toFloat() - layout.size.height / 2f
                            layout to Offset(x, y)
                        }

                        val needleTipY = center.y - (outerRadius - 14.dp.toPx())
                        val needlePath = Path().apply {
                            moveTo(center.x, needleTipY)
                            lineTo(center.x - 11.dp.toPx(), center.y + 10.dp.toPx())
                            lineTo(center.x, center.y - 6.dp.toPx())
                            lineTo(center.x + 11.dp.toPx(), center.y + 10.dp.toPx())
                            close()
                        }
                        val tailColor = tertiary.copy(alpha = 0.6f)
                        val tailEnd = Offset(center.x, center.y + outerRadius * 0.45f)
                        val tailStroke = 2.5.dp.toPx()
                        val cubeSize = 16.dp.toPx()
                        val cubeTopLeft = Offset(center.x - cubeSize / 2f, needleTipY + 12.dp.toPx())
                        val cubeSizeObj = Size(cubeSize, cubeSize)
                        val kaabaBandY = needleTipY + 17.dp.toPx()
                        val kaabaBandStart = Offset(center.x - cubeSize / 2f, kaabaBandY)
                        val kaabaBandEnd = Offset(center.x + cubeSize / 2f, kaabaBandY)
                        val hubOuterRadius = 12.dp.toPx()
                        val hubInnerRadius = 7.dp.toPx()

                        onDrawBehind {
                            if (compass.isAligned) {
                                drawCircle(brush = haloBrush, radius = haloRadius, center = center)
                            }
                            drawCircle(
                                color = if (compass.isAligned) primary else surfaceVariant,
                                radius = outerRadius,
                                center = center,
                                style = if (compass.isAligned) alignedStroke else normalStroke
                            )
                            drawCircle(color = innerDiscColor, radius = innerDiscRadius, center = center)

                            rotate(degrees = animatedDialRotation, pivot = center) {
                                for (i in tickLines.indices) {
                                    val tick = tickLines[i]
                                    drawLine(
                                        color = tick.color,
                                        start = tick.start,
                                        end = tick.end,
                                        strokeWidth = tick.strokeWidth,
                                        cap = StrokeCap.Round
                                    )
                                }
                                for (i in cardinalDraws.indices) {
                                    val (layout, topLeft) = cardinalDraws[i]
                                    drawText(textLayoutResult = layout, topLeft = topLeft)
                                }
                                rotate(degrees = compass.qiblaBearingDeg.toFloat(), pivot = center) {
                                    drawPath(path = needlePath, color = primary)
                                    drawLine(
                                        color = tailColor,
                                        start = center,
                                        end = tailEnd,
                                        strokeWidth = tailStroke,
                                        cap = StrokeCap.Round
                                    )
                                    drawRect(color = KaabaCubeDark, topLeft = cubeTopLeft, size = cubeSizeObj)
                                    drawLine(
                                        color = IslamicGoldAccent,
                                        start = kaabaBandStart,
                                        end = kaabaBandEnd,
                                        strokeWidth = tailStroke
                                    )
                                }
                            }

                            drawCircle(color = surfaceColor, radius = hubOuterRadius, center = center)
                            drawCircle(color = primary, radius = hubInnerRadius, center = center)
                        }
                    },
                contentAlignment = Alignment.Center
            ) { }

            Spacer(modifier = Modifier.height(10.dp))

            if (compass.hasSensor) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${StringKey.QIBLA_DEVICE_HEADING.resolve(language)}: ${compass.trueHeadingDeg.roundToInt()}°",
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private data class CachedTickLine(
    val start: Offset,
    val end: Offset,
    val color: Color,
    val strokeWidth: Float
)
