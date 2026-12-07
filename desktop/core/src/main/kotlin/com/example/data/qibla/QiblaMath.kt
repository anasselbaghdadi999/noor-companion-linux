package com.example.data.qibla

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Desktop qibla helpers. The bearing itself comes from PrayerTimesCalculator
 * (great-circle initial bearing); no sensors or camera are required.
 */
object QiblaMath {
    private const val MAKKAH_LAT = 21.4225
    private const val MAKKAH_LON = 39.8262

    fun bearingFromNorth(latitude: Double, longitude: Double): Double {
        val phi1 = latitude * PI / 180.0
        val phi2 = MAKKAH_LAT * PI / 180.0
        val deltaLambda = (MAKKAH_LON - longitude) * PI / 180.0
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        return ((atan2(y, x) * 180.0 / PI) + 360.0) % 360.0
    }

    fun distanceToMakkahKm(latitude: Double, longitude: Double): Double {
        val r = 6371.0
        val phi1 = latitude * PI / 180.0
        val phi2 = MAKKAH_LAT * PI / 180.0
        val dPhi = (MAKKAH_LAT - latitude) * PI / 180.0
        val dLambda = (MAKKAH_LON - longitude) * PI / 180.0
        val a = sin(dPhi / 2) * sin(dPhi / 2) + cos(phi1) * cos(phi2) * sin(dLambda / 2) * sin(dLambda / 2)
        return 2 * r * kotlin.math.atan2(sqrt(a), sqrt(1 - a))
    }

    /** Clockwise rotation of the qibla needle for a user heading in degrees from north. */
    fun needleRotation(qiblaBearing: Double, heading: Double): Float =
        (((qiblaBearing - heading) % 360.0 + 360.0) % 360.0).toFloat()

    fun normalizeHeading(heading: Double): Double = ((heading % 360.0) + 360.0) % 360.0
}
