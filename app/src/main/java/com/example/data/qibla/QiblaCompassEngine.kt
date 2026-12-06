package com.example.data.qibla

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.example.data.prayer.PrayerTimesCalculator
import kotlin.math.abs

private const val LOW_PASS_ALPHA = 0.15f

@Immutable
data class QiblaCompassReading(
    val hasSensor: Boolean,
    val trueHeadingDeg: Float,
    val qiblaBearingDeg: Double,
    val distanceToMeccaKm: Double,
    val declinationDeg: Float,
    val sensorAccuracy: Int,
    val pitchDeg: Float = 0f,
    val rollDeg: Float = 0f
) {
    val signedTurnDeltaDeg: Float
        get() = QiblaMath.shortestSignedAngleDelta(trueHeadingDeg, qiblaBearingDeg.toFloat())

    val isAligned: Boolean
        get() = hasSensor && abs(signedTurnDeltaDeg) <= 3.5f

    val isDeviceFlat: Boolean
        get() = !hasSensor || (abs(pitchDeg) <= 25f && abs(rollDeg) <= 25f)

    val cardinalLabel: String
        get() = QiblaMath.cardinalDirectionLabel(qiblaBearingDeg)
}

object QiblaMath {
    private val CARDINAL_LABELS = arrayOf(
        "N", "NNE", "NE", "ENE",
        "E", "ESE", "SE", "SSE",
        "S", "SSW", "SW", "WSW",
        "W", "WNW", "NW", "NNW"
    )

    fun normalizeDegrees(deg: Float): Float {
        if (!deg.isFinite()) return 0f
        val mod = deg % 360f
        return if (mod < 0f) mod + 360f else mod
    }

    /**
     * Returns the signed shortest turn angle from [fromDeg] to [toDeg] in [-180, +180].
     * Positive = turn clockwise (right); Negative = turn counter-clockwise (left).
     */
    fun shortestSignedAngleDelta(fromDeg: Float, toDeg: Float): Float {
        if (!fromDeg.isFinite() || !toDeg.isFinite()) return 0f
        val diff = ((toDeg - fromDeg + 540f) % 360f) - 180f
        return if (diff == -180f) 180f else diff
    }

    /**
     * Circular low-pass filter avoiding 359° -> 0° wraparound glitches.
     */
    fun smoothCircularAngle(currentDeg: Float?, targetDeg: Float, alpha: Float = 0.2f): Float {
        val normalizedTarget = normalizeDegrees(targetDeg)
        if (currentDeg == null || !currentDeg.isFinite()) return normalizedTarget
        val delta = shortestSignedAngleDelta(currentDeg, normalizedTarget)
        return normalizeDegrees(currentDeg + alpha * delta)
    }

    fun computeMagneticDeclination(
        latitude: Double,
        longitude: Double,
        timeMillis: Long = System.currentTimeMillis()
    ): Float {
        if (!latitude.isFinite() || !longitude.isFinite()) return 0f
        return try {
            val decl = GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                timeMillis
            ).declination
            if (decl.isFinite()) decl else 0f
        } catch (_: Exception) {
            0f
        }
    }

    fun cardinalDirectionLabel(degrees: Double): String {
        if (!degrees.isFinite()) return "N"
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        val index = (((normalized + 11.25) / 22.5).toInt()) % 16
        return CARDINAL_LABELS[index]
    }
}

@Composable
fun rememberQiblaCompassState(
    latitude: Double,
    longitude: Double,
    isUprightMode: Boolean = false
): State<QiblaCompassReading> {
    val context = LocalContext.current
    val qiblaBearing = remember(latitude, longitude) {
        PrayerTimesCalculator.computeQiblaBearing(latitude, longitude)
    }
    val distanceKm = remember(latitude, longitude) {
        PrayerTimesCalculator.computeDistanceToMeccaKm(latitude, longitude)
    }
    val declination = remember(latitude, longitude) {
        QiblaMath.computeMagneticDeclination(latitude, longitude)
    }

    val latestBearing by rememberUpdatedState(qiblaBearing)
    val latestDistance by rememberUpdatedState(distanceKm)
    val latestDeclination by rememberUpdatedState(declination)
    val latestUprightMode by rememberUpdatedState(isUprightMode)

    val readingState = remember {
        mutableStateOf(
            QiblaCompassReading(
                hasSensor = false,
                trueHeadingDeg = 0f,
                qiblaBearingDeg = qiblaBearing,
                distanceToMeccaKm = distanceKm,
                declinationDeg = declination,
                sensorAccuracy = SensorManager.SENSOR_STATUS_UNRELIABLE,
                pitchDeg = 0f,
                rollDeg = 0f
            )
        )
    }

    LaunchedEffect(qiblaBearing, distanceKm, declination) {
        readingState.value = readingState.value.copy(
            qiblaBearingDeg = qiblaBearing,
            distanceToMeccaKm = distanceKm,
            declinationDeg = declination
        )
    }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationVector = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null) {
            readingState.value = readingState.value.copy(hasSensor = false)
            return@DisposableEffect onDispose {}
        }

        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnet = false
        var hasFirstSample = false
        var smoothedHeading = readingState.value.trueHeadingDeg
        var latestPitch = readingState.value.pitchDeg
        var latestRoll = readingState.value.rollDeg
        var currentHasSensor = false
        var currentAccuracy = readingState.value.sensorAccuracy
        var lastEmitElapsedMs = 0L

        fun emitReading(force: Boolean = false) {
            val nowMs = SystemClock.elapsedRealtime()
            if (!force && nowMs - lastEmitElapsedMs < 33L) return
            lastEmitElapsedMs = nowMs
            readingState.value = QiblaCompassReading(
                hasSensor = currentHasSensor,
                trueHeadingDeg = smoothedHeading,
                qiblaBearingDeg = latestBearing,
                distanceToMeccaKm = latestDistance,
                declinationDeg = latestDeclination,
                sensorAccuracy = currentAccuracy,
                pitchDeg = latestPitch,
                rollDeg = latestRoll
            )
        }

        fun pushOrientation(ori: FloatArray) {
            val o0 = ori[0]
            val o1 = ori[1]
            val o2 = ori[2]
            if (!o0.isFinite() || !o1.isFinite() || !o2.isFinite()) return

            val magDeg = Math.toDegrees(o0.toDouble()).toFloat()
            val pitchDeg = Math.toDegrees(o1.toDouble()).toFloat()
            val rollDeg = Math.toDegrees(o2.toDouble()).toFloat()
            if (!magDeg.isFinite() || !pitchDeg.isFinite() || !rollDeg.isFinite()) return

            val trueDeg = QiblaMath.normalizeDegrees(magDeg + latestDeclination)
            smoothedHeading = if (!hasFirstSample) {
                hasFirstSample = true
                trueDeg
            } else {
                QiblaMath.smoothCircularAngle(smoothedHeading, trueDeg, alpha = 0.22f)
            }
            latestPitch = pitchDeg
            latestRoll = rollDeg
            emitReading(force = false)
        }

        fun computeAndPushOrientation() {
            val matrixToUse = if (latestUprightMode) {
                if (SensorManager.remapCoordinateSystem(
                        rotationMatrix,
                        SensorManager.AXIS_X,
                        SensorManager.AXIS_Z,
                        remappedMatrix
                    )
                ) {
                    remappedMatrix
                } else {
                    rotationMatrix
                }
            } else {
                rotationMatrix
            }
            SensorManager.getOrientation(matrixToUse, orientation)
            pushOrientation(orientation)
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val values = event.values
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        if (values.size < 3) return
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, values)
                        computeAndPushOrientation()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        if (values.size < 3) return
                        if (!values[0].isFinite() || !values[1].isFinite() || !values[2].isFinite()) return
                        if (!hasGravity) {
                            System.arraycopy(values, 0, gravity, 0, 3)
                            hasGravity = true
                        } else {
                            gravity[0] += LOW_PASS_ALPHA * (values[0] - gravity[0])
                            gravity[1] += LOW_PASS_ALPHA * (values[1] - gravity[1])
                            gravity[2] += LOW_PASS_ALPHA * (values[2] - gravity[2])
                        }
                        if (hasMagnet && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            computeAndPushOrientation()
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        if (values.size < 3) return
                        if (!values[0].isFinite() || !values[1].isFinite() || !values[2].isFinite()) return
                        if (!hasMagnet) {
                            System.arraycopy(values, 0, geomagnetic, 0, 3)
                            hasMagnet = true
                        } else {
                            geomagnetic[0] += LOW_PASS_ALPHA * (values[0] - geomagnetic[0])
                            geomagnetic[1] += LOW_PASS_ALPHA * (values[1] - geomagnetic[1])
                            geomagnetic[2] += LOW_PASS_ALPHA * (values[2] - geomagnetic[2])
                        }
                        if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            computeAndPushOrientation()
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_ROTATION_VECTOR || sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    currentAccuracy = accuracy
                    emitReading(force = true)
                }
            }
        }

        if (rotationVector != null) {
            currentHasSensor = true
            emitReading(force = true)
            sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magnetSensor != null) {
            currentHasSensor = true
            emitReading(force = true)
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            currentHasSensor = false
            emitReading(force = true)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return readingState
}
