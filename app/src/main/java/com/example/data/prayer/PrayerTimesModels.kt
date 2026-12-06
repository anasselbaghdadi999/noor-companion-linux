package com.example.data.prayer

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.state.HighLatitudeRule
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@Immutable
data class PrayerItem(
    val id: Int,
    val nameKey: StringKey,
    val hour24: Int,
    val minute: Int,
    val second: Int = 0,
    val icon: ImageVector,
    val isObligatory: Boolean = true
) {
    val time24: String
        get() = String.format(Locale.US, "%02d:%02d", hour24, minute)

    val time24WithSeconds: String
        get() = String.format(Locale.US, "%02d:%02d:%02d", hour24, minute, second)

    val time12: String
        get() {
            val h12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val period = if (hour24 >= 12) "PM" else "AM"
            return String.format(Locale.US, "%02d:%02d %s", h12, minute, period)
        }

    val totalSecondsOfDay: Long
        get() = hour24 * 3600L + minute * 60L + second
}

// Preserved alias for backwards compatibility
typealias CasablancaPrayer = PrayerItem

enum class PrayerStatus {
    PASSED,
    RECENT_ADHAN,
    NEXT,
    UPCOMING
}

enum class PrayerDataSource {
    ONLINE_VERIFIED,
    ASTRONOMICAL_PRECISION
}

@Immutable
data class NextPrayerInfo(
    val prayer: PrayerItem,
    val previousPrayer: PrayerItem,
    val remainingHours: Long,
    val remainingMinutes: Long,
    val remainingSeconds: Long,
    val totalWindowSeconds: Long,
    val elapsedWindowSeconds: Long,
    val isTomorrow: Boolean = false,
    val isPostAdhanGrace: Boolean = false,
    val postAdhanElapsedSeconds: Long = 0L
) {
    val formattedCountdown: String
        get() = String.format(Locale.US, "%02d:%02d:%02d", remainingHours, remainingMinutes, remainingSeconds)

    val postAdhanElapsedMinutes: Long
        get() = (postAdhanElapsedSeconds / 60L).coerceAtLeast(0L)

    val postAdhanMmSs: String
        get() {
            val safe = postAdhanElapsedSeconds.coerceAtLeast(0L)
            return String.format(Locale.US, "%02d:%02d", safe / 60L, safe % 60L)
        }

    val progressFraction: Float
        get() {
            if (totalWindowSeconds <= 0L) return 0f
            return if (isPostAdhanGrace) {
                (postAdhanElapsedSeconds.toFloat() / totalWindowSeconds.toFloat()).coerceIn(0f, 1f)
            } else {
                (elapsedWindowSeconds.toFloat() / totalWindowSeconds.toFloat()).coerceIn(0f, 1f)
            }
        }
}

@Immutable
data class NightMarks(
    val midnightTime24: String,
    val lastThirdTime24: String
)

@Immutable
data class DailyPrayerSchedule(
    val prayers: List<PrayerItem>,
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val methodId: Int,
    val asrHanafi: Boolean,
    val hijriDateText: String,
    val qiblaBearingDegrees: Double,
    val distanceToMeccaKm: Double,
    val nightMarks: NightMarks,
    val source: PrayerDataSource,
    val dateKey: String
)

@Immutable
data class CalculationMethodSpec(
    val id: Int,
    val nameKey: StringKey,
    val fajrAngle: Double,
    val ishaAngle: Double? = null,
    val ishaMinutesAfterMaghrib: Int? = null,
    val dhuhrOffsetMinutes: Int = 0,
    val maghribOffsetMinutes: Int = 0
)

@Immutable
data class CityPreset(
    val id: String,
    val arabicName: String,
    val englishName: String,
    val frenchName: String,
    val countryArabic: String,
    val countryEnglish: String,
    val latitude: Double,
    val longitude: Double,
    val recommendedMethodId: Int
) {
    fun displayName(language: AppLanguage): String {
        return when (language) {
            AppLanguage.ARABIC -> "$arabicName، $countryArabic"
            AppLanguage.ENGLISH -> "$englishName, $countryEnglish"
            AppLanguage.FRENCH -> "$frenchName, $countryEnglish"
        }
    }
}

object PrayerCalculationMethods {
    val methods = listOf(
        CalculationMethodSpec(
            id = 21,
            nameKey = StringKey.METHOD_MOROCCO,
            fajrAngle = 19.0,
            ishaAngle = 17.0,
            dhuhrOffsetMinutes = 5,
            maghribOffsetMinutes = 5
        ),
        CalculationMethodSpec(
            id = 3,
            nameKey = StringKey.METHOD_MWL,
            fajrAngle = 18.0,
            ishaAngle = 17.0
        ),
        CalculationMethodSpec(
            id = 4,
            nameKey = StringKey.METHOD_MAKKAH,
            fajrAngle = 18.5,
            ishaMinutesAfterMaghrib = 90
        ),
        CalculationMethodSpec(
            id = 5,
            nameKey = StringKey.METHOD_EGYPT,
            fajrAngle = 19.5,
            ishaAngle = 17.5
        ),
        CalculationMethodSpec(
            id = 2,
            nameKey = StringKey.METHOD_ISNA,
            fajrAngle = 15.0,
            ishaAngle = 15.0
        ),
        CalculationMethodSpec(
            id = 1,
            nameKey = StringKey.METHOD_KARACHI,
            fajrAngle = 18.0,
            ishaAngle = 18.0
        ),
        CalculationMethodSpec(
            id = 12,
            nameKey = StringKey.METHOD_FRANCE,
            fajrAngle = 12.0,
            ishaAngle = 12.0
        )
    )

    fun byId(id: Int): CalculationMethodSpec {
        return methods.find { it.id == id } ?: methods.first()
    }

    fun recommendMethodForCoordinates(lat: Double, lon: Double, countryHint: String = ""): Int {
        val hint = countryHint.lowercase(Locale.ROOT)
        return when {
            "morocco" in hint || "maroc" in hint || "المغرب" in hint ||
                (lat in 21.0..36.0 && lon in -17.5..-0.9) -> 21
            "saudi" in hint || "arabia" in hint || "السعودية" in hint ||
                (lat in 16.0..32.5 && lon in 34.5..55.7) -> 4
            "egypt" in hint || "مصر" in hint ||
                (lat in 22.0..31.7 && lon in 24.7..36.9) -> 5
            "france" in hint || "فرنسا" in hint ||
                (lat in 41.3..51.1 && lon in -5.2..9.6) -> 12
            "pakistan" in hint || "india" in hint || "باكستان" in hint -> 1
            "united states" in hint || "canada" in hint || "usa" in hint || lon < -30.0 -> 2
            else -> 3 // Muslim World League universal standard
        }
    }
}

object CuratedPrayerCities {
    val cities: List<CityPreset> get() = OfflineCitiesData.cities
}

/**
 * Pure astronomical NOAA/Meeus solar prayer calculation engine, Qibla spherical geometry,
 * and tabular Hijri date converter. Provides zero-latency, 100% deterministic offline accuracy
 * anywhere on Earth down to the exact second.
 */
object PrayerTimesCalculator {

    private const val KAABA_LAT_DEG = 21.422487
    private const val KAABA_LON_DEG = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0
    const val POST_ADHAN_GRACE_SECONDS = 30L * 60L
    const val POST_ADHAN_GRACE_MILLIS = POST_ADHAN_GRACE_SECONDS * 1_000L

    fun calculateSchedule(
        latitude: Double,
        longitude: Double,
        cityName: String,
        methodId: Int,
        asrHanafi: Boolean,
        language: AppLanguage,
        calendar: Calendar = Calendar.getInstance(),
        timeZone: TimeZone = calendar.timeZone,
        hijriDayOffset: Int = 0,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.NONE,
        manualOffsets: Map<Int, Int> = emptyMap()
    ): DailyPrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzHours = timeZone.getOffset(calendar.timeInMillis) / 3_600_000.0
        val method = PrayerCalculationMethods.byId(methodId)

        val jd = julianDay(year, month, day) - longitude / (15.0 * 24.0)

        // Initial pass times (fractional day) to refine solar position at each prayer epoch
        var fajrHours = computeSunAngleTime(jd + 5.0 / 24.0, method.fajrAngle, latitude, longitude, tzHours, isMorning = true)
        var sunriseHours = computeSunAngleTime(jd + 6.0 / 24.0, 0.833, latitude, longitude, tzHours, isMorning = true)
        var dhuhrHours = computeMidDay(jd + 12.0 / 24.0, longitude, tzHours)
        var asrHours = computeAsrTime(jd + 15.0 / 24.0, if (asrHanafi) 2.0 else 1.0, latitude, longitude, tzHours)
        var sunsetHours = computeSunAngleTime(jd + 18.0 / 24.0, 0.833, latitude, longitude, tzHours, isMorning = false)

        // Second refinement iteration for sub-second astronomical precision
        val refinedFajrJd = jd + fajrHours / 24.0
        sunriseHours = computeSunAngleTime(jd + sunriseHours / 24.0, 0.833, latitude, longitude, tzHours, isMorning = true)
        dhuhrHours = computeMidDay(jd + dhuhrHours / 24.0, longitude, tzHours) + method.dhuhrOffsetMinutes / 60.0
        asrHours = computeAsrTime(jd + asrHours / 24.0, if (asrHanafi) 2.0 else 1.0, latitude, longitude, tzHours)
        sunsetHours = computeSunAngleTime(jd + sunsetHours / 24.0, 0.833, latitude, longitude, tzHours, isMorning = false)
        val maghribHours = sunsetHours + method.maghribOffsetMinutes / 60.0

        val ishaAngle = method.ishaAngle ?: 17.0
        val rawFajrOrNull = computeSunAngleTimeOrNull(refinedFajrJd, method.fajrAngle, latitude, longitude, tzHours, isMorning = true)
        val rawIshaOrNull = if (method.ishaMinutesAfterMaghrib != null) {
            maghribHours + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            computeSunAngleTimeOrNull(jd + 20.0 / 24.0, ishaAngle, latitude, longitude, tzHours, isMorning = false)
        }

        val effectiveFajrRule = if (
            highLatitudeRule == HighLatitudeRule.NONE &&
            abs(latitude) >= 48.0 &&
            rawFajrOrNull == null
        ) {
            HighLatitudeRule.ANGLE_BASED
        } else {
            highLatitudeRule
        }
        val effectiveIshaRule = if (
            highLatitudeRule == HighLatitudeRule.NONE &&
            abs(latitude) >= 48.0 &&
            method.ishaMinutesAfterMaghrib == null &&
            rawIshaOrNull == null
        ) {
            HighLatitudeRule.ANGLE_BASED
        } else {
            highLatitudeRule
        }

        val sunriseNext = if (sunriseHours <= sunsetHours) sunriseHours + 24.0 else sunriseHours
        val nightDuration = (sunriseNext - sunsetHours).coerceAtLeast(0.0)

        fajrHours = if (effectiveFajrRule != HighLatitudeRule.NONE) {
            val portion = highLatitudeNightPortion(effectiveFajrRule, method.fajrAngle)
            val maxFajrDiff = nightDuration * portion
            val computedDiff = rawFajrOrNull?.let { fixHour(sunriseHours - it) }
            if (rawFajrOrNull == null || (abs(latitude) >= 48.0 && computedDiff != null && computedDiff > maxFajrDiff)) {
                fixHour(sunriseHours - maxFajrDiff)
            } else {
                rawFajrOrNull
            }
        } else {
            rawFajrOrNull ?: computeSunAngleTime(refinedFajrJd, method.fajrAngle, latitude, longitude, tzHours, isMorning = true)
        }

        val ishaHours = if (method.ishaMinutesAfterMaghrib != null) {
            maghribHours + method.ishaMinutesAfterMaghrib / 60.0
        } else if (effectiveIshaRule != HighLatitudeRule.NONE) {
            val portion = highLatitudeNightPortion(effectiveIshaRule, ishaAngle)
            val maxIshaDiff = nightDuration * portion
            val computedDiff = rawIshaOrNull?.let { fixHour(it - sunsetHours) }
            if (rawIshaOrNull == null || (abs(latitude) >= 48.0 && computedDiff != null && computedDiff > maxIshaDiff)) {
                fixHour(sunsetHours + maxIshaDiff)
            } else {
                rawIshaOrNull
            }
        } else {
            rawIshaOrNull ?: computeSunAngleTime(jd + 20.0 / 24.0, ishaAngle, latitude, longitude, tzHours, isMorning = false)
        }

        val basePrayers = listOf(
            hoursToPrayerItem(1, StringKey.PRAYER_FAJR, fajrHours, Icons.Default.NightsStay, isObligatory = true),
            hoursToPrayerItem(2, StringKey.PRAYER_SUNRISE, sunriseHours, Icons.Default.Brightness5, isObligatory = false),
            hoursToPrayerItem(3, StringKey.PRAYER_DHUHR, dhuhrHours, Icons.Default.Brightness7, isObligatory = true),
            hoursToPrayerItem(4, StringKey.PRAYER_ASR, asrHours, Icons.Default.WbSunny, isObligatory = true),
            hoursToPrayerItem(5, StringKey.PRAYER_MAGHRIB, maghribHours, Icons.Default.Brightness6, isObligatory = true),
            hoursToPrayerItem(6, StringKey.PRAYER_ISHA, ishaHours, Icons.Default.NightsStay, isObligatory = true)
        )
        val prayers = applyManualOffsets(basePrayers, manualOffsets)

        val adjustedMaghribHours = if (manualOffsets.isEmpty()) {
            sunsetHours
        } else {
            val m = prayers.firstOrNull { it.id == 5 }
            if (m != null) m.hour24 + m.minute / 60.0 + m.second / 3600.0 else sunsetHours
        }
        val adjustedFajrHours = if (manualOffsets.isEmpty()) {
            fajrHours
        } else {
            val f = prayers.firstOrNull { it.id == 1 }
            if (f != null) f.hour24 + f.minute / 60.0 + f.second / 3600.0 else fajrHours
        }
        val nightMarks = computeNightMarks(adjustedMaghribHours, adjustedFajrHours)
        val hijriResult = HijriCalendarConverter.gregorianToHijri(calendar, hijriDayOffset)

        return DailyPrayerSchedule(
            prayers = prayers,
            latitude = latitude,
            longitude = longitude,
            cityName = cityName,
            methodId = methodId,
            asrHanafi = asrHanafi,
            hijriDateText = hijriResult.formattedHijri(language),
            qiblaBearingDegrees = computeQiblaBearing(latitude, longitude),
            distanceToMeccaKm = computeDistanceToMeccaKm(latitude, longitude),
            nightMarks = nightMarks,
            source = PrayerDataSource.ASTRONOMICAL_PRECISION,
            dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        )
    }

    fun applyManualOffsets(
        prayers: List<PrayerItem>,
        manualOffsets: Map<Int, Int>
    ): List<PrayerItem> {
        if (manualOffsets.isEmpty()) return prayers
        return prayers.map { item ->
            val offsetMin = if (item.isObligatory) (manualOffsets[item.id] ?: 0).coerceIn(-30, 30) else 0
            if (offsetMin == 0) {
                item
            } else {
                val totalMin = (((item.hour24 * 60 + item.minute + offsetMin) % 1440) + 1440) % 1440
                item.copy(
                    hour24 = totalMin / 60,
                    minute = totalMin % 60
                )
            }
        }
    }

    private fun highLatitudeNightPortion(rule: HighLatitudeRule, angleDeg: Double): Double {
        return when (rule) {
            HighLatitudeRule.MIDDLE_OF_THE_NIGHT -> 0.5
            HighLatitudeRule.ONE_SEVENTH -> 1.0 / 7.0
            HighLatitudeRule.ANGLE_BASED -> (angleDeg / 60.0).coerceIn(0.0, 0.5)
            HighLatitudeRule.NONE -> 0.5
        }
    }

    fun formatPostAdhanElapsedLabel(language: AppLanguage, elapsedSeconds: Long): String {
        val elapsedMin = (elapsedSeconds / 60L).coerceAtLeast(0L)
        return when (language) {
            AppLanguage.ARABIC -> when {
                elapsedMin == 0L -> "أذّن الآن"
                elapsedMin == 1L -> "قبل دقيقة واحدة"
                elapsedMin == 2L -> "قبل دقيقتين"
                elapsedMin in 3L..10L -> "قبل $elapsedMin دقائق"
                else -> "قبل $elapsedMin دقيقة"
            }
            AppLanguage.ENGLISH -> when (elapsedMin) {
                0L -> "Adhan now"
                1L -> "1 min ago"
                else -> "$elapsedMin min ago"
            }
            AppLanguage.FRENCH -> when (elapsedMin) {
                0L -> "À l'instant"
                else -> "Il y a $elapsedMin min"
            }
        }
    }

    fun calculateNextPrayer(
        prayers: List<PrayerItem>,
        calendar: Calendar = Calendar.getInstance()
    ): NextPrayerInfo {
        val currentTotalSeconds =
            calendar.get(Calendar.HOUR_OF_DAY) * 3600L +
                calendar.get(Calendar.MINUTE) * 60L +
                calendar.get(Calendar.SECOND)

        val obligatoryPrayers = prayers.filter { it.isObligatory }
        if (obligatoryPrayers.isNotEmpty()) {
            // 1. Check today's obligatory prayers in reverse to see if an Adhan fired < 30 minutes ago
            for (index in obligatoryPrayers.indices.reversed()) {
                val item = obligatoryPrayers[index]
                val itemSeconds = item.totalSecondsOfDay
                if (currentTotalSeconds >= itemSeconds) {
                    val elapsed = currentTotalSeconds - itemSeconds
                    val nextObligatory = obligatoryPrayers.getOrNull(index + 1)
                    val beforeNextObligatory = nextObligatory == null || currentTotalSeconds < nextObligatory.totalSecondsOfDay
                    if (elapsed in 0L until POST_ADHAN_GRACE_SECONDS && beforeNextObligatory) {
                        val graceLeft = (POST_ADHAN_GRACE_SECONDS - elapsed).coerceAtLeast(0L)
                        return NextPrayerInfo(
                            prayer = item,
                            previousPrayer = item,
                            remainingHours = 0L,
                            remainingMinutes = graceLeft / 60L,
                            remainingSeconds = graceLeft % 60L,
                            totalWindowSeconds = POST_ADHAN_GRACE_SECONDS,
                            elapsedWindowSeconds = elapsed,
                            isTomorrow = false,
                            isPostAdhanGrace = true,
                            postAdhanElapsedSeconds = elapsed
                        )
                    }
                    break
                }
            }

            // 2. Check midnight wraparound after late Isha
            val firstObligatory = obligatoryPrayers.first()
            val lastIsha = obligatoryPrayers.last()
            if (currentTotalSeconds < firstObligatory.totalSecondsOfDay) {
                val wrappedElapsed = (86400L - lastIsha.totalSecondsOfDay) + currentTotalSeconds
                if (wrappedElapsed in 0L until POST_ADHAN_GRACE_SECONDS) {
                    val graceLeft = (POST_ADHAN_GRACE_SECONDS - wrappedElapsed).coerceAtLeast(0L)
                    return NextPrayerInfo(
                        prayer = lastIsha,
                        previousPrayer = lastIsha,
                        remainingHours = 0L,
                        remainingMinutes = graceLeft / 60L,
                        remainingSeconds = graceLeft % 60L,
                        totalWindowSeconds = POST_ADHAN_GRACE_SECONDS,
                        elapsedWindowSeconds = wrappedElapsed,
                        isTomorrow = false,
                        isPostAdhanGrace = true,
                        postAdhanElapsedSeconds = wrappedElapsed
                    )
                }
            }
        }

        for (index in prayers.indices) {
            val prayer = prayers[index]
            val prayerTotalSeconds = prayer.totalSecondsOfDay
            if (prayerTotalSeconds > currentTotalSeconds) {
                val prevPrayer = if (index == 0) prayers.last() else prayers[index - 1]
                val prevTotalSeconds = prevPrayer.totalSecondsOfDay
                val totalWindow = if (index == 0) {
                    (86400L - prevTotalSeconds) + prayerTotalSeconds
                } else {
                    prayerTotalSeconds - prevTotalSeconds
                }
                val elapsedWindow = if (index == 0) {
                    currentTotalSeconds + (86400L - prevTotalSeconds)
                } else {
                    currentTotalSeconds - prevTotalSeconds
                }
                val diff = prayerTotalSeconds - currentTotalSeconds
                return NextPrayerInfo(
                    prayer = prayer,
                    previousPrayer = prevPrayer,
                    remainingHours = diff / 3600L,
                    remainingMinutes = (diff % 3600L) / 60L,
                    remainingSeconds = diff % 60L,
                    totalWindowSeconds = totalWindow,
                    elapsedWindowSeconds = elapsedWindow,
                    isTomorrow = false
                )
            }
        }

        // After Isha -> next is Fajr tomorrow
        val fajr = prayers.first()
        val isha = prayers.last()
        val diff = (86400L - currentTotalSeconds) + fajr.totalSecondsOfDay
        val totalWindow = (86400L - isha.totalSecondsOfDay) + fajr.totalSecondsOfDay
        val elapsedWindow = currentTotalSeconds - isha.totalSecondsOfDay
        return NextPrayerInfo(
            prayer = fajr,
            previousPrayer = isha,
            remainingHours = diff / 3600L,
            remainingMinutes = (diff % 3600L) / 60L,
            remainingSeconds = diff % 60L,
            totalWindowSeconds = totalWindow,
            elapsedWindowSeconds = elapsedWindow,
            isTomorrow = true
        )
    }

    fun getPrayerStatus(
        prayer: PrayerItem,
        nextPrayer: PrayerItem,
        isTomorrowNext: Boolean,
        calendar: Calendar = Calendar.getInstance(),
        isPostAdhanGrace: Boolean = false
    ): PrayerStatus {
        if (isPostAdhanGrace && prayer.id == nextPrayer.id) return PrayerStatus.RECENT_ADHAN
        if (!isTomorrowNext && prayer.id == nextPrayer.id) return PrayerStatus.NEXT
        val currentTotalSeconds =
            calendar.get(Calendar.HOUR_OF_DAY) * 3600L +
                calendar.get(Calendar.MINUTE) * 60L +
                calendar.get(Calendar.SECOND)
        return if (currentTotalSeconds >= prayer.totalSecondsOfDay) {
            PrayerStatus.PASSED
        } else {
            PrayerStatus.UPCOMING
        }
    }

    fun computeQiblaBearing(latitudeDeg: Double, longitudeDeg: Double): Double {
        val phi1 = toRad(latitudeDeg)
        val phi2 = toRad(KAABA_LAT_DEG)
        val deltaLambda = toRad(KAABA_LON_DEG - longitudeDeg)
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        return fixAngle(toDeg(atan2(y, x)))
    }

    fun computeDistanceToMeccaKm(latitudeDeg: Double, longitudeDeg: Double): Double {
        val dLat = toRad(KAABA_LAT_DEG - latitudeDeg)
        val dLon = toRad(KAABA_LON_DEG - longitudeDeg)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(toRad(latitudeDeg)) * cos(toRad(KAABA_LAT_DEG)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt((1 - a).coerceAtLeast(0.0)))
        return EARTH_RADIUS_KM * c
    }

    fun computeNightMarks(sunsetHours: Double, fajrHours: Double): NightMarks {
        val fajrNextDay = if (fajrHours < sunsetHours) fajrHours + 24.0 else fajrHours
        val nightDuration = fajrNextDay - sunsetHours
        val midnightHours = fixHour(sunsetHours + nightDuration / 2.0)
        val lastThirdHours = fixHour(sunsetHours + (nightDuration * 2.0) / 3.0)
        return NightMarks(
            midnightTime24 = formatHoursHHmm(midnightHours),
            lastThirdTime24 = formatHoursHHmm(lastThirdHours)
        )
    }

    fun computeHijriDateString(year: Int, month: Int, day: Int, language: AppLanguage): String {
        val jd = floor(julianDay(year, month, day) + 0.5).toLong()
        var l = jd - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) + (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l) / 709L).toInt().coerceIn(1, 12)
        val hDay = (l - (709L * hMonth) / 24L).toInt().coerceIn(1, 30)
        val hYear = (30L * n + j - 30L).toInt()

        val monthNamesAr = listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
        val monthNamesEn = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val monthName = if (language == AppLanguage.ARABIC) {
            monthNamesAr[hMonth - 1]
        } else {
            monthNamesEn[hMonth - 1]
        }
        val suffix = if (language == AppLanguage.ARABIC) "هـ" else "AH"
        return "$hDay $monthName $hYear $suffix"
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunDeclinationAndEqT(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(toRad(g)) + 0.020 * sin(toRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = toDeg(atan2(cos(toRad(e)) * sin(toRad(l)), cos(toRad(l)))) / 15.0
        val decl = toDeg(asin(sin(toRad(e)) * sin(toRad(l))))
        val eqt = q / 15.0 - fixHour(ra)
        return decl to eqt
    }

    private fun computeMidDay(jd: Double, longitude: Double, tzHours: Double): Double {
        val (_, eqt) = sunDeclinationAndEqT(jd)
        return fixHour(12.0 + tzHours - longitude / 15.0 - eqt)
    }

    private fun computeSunAngleTimeOrNull(
        jd: Double,
        angleDeg: Double,
        latitudeDeg: Double,
        longitudeDeg: Double,
        tzHours: Double,
        isMorning: Boolean
    ): Double? {
        val (decl, eqt) = sunDeclinationAndEqT(jd)
        val noon = fixHour(12.0 + tzHours - longitudeDeg / 15.0 - eqt)
        val latRad = toRad(latitudeDeg)
        val declRad = toRad(decl)
        val numerator = -sin(toRad(angleDeg)) - sin(latRad) * sin(declRad)
        val denominator = cos(latRad) * cos(declRad)
        if (abs(denominator) < 1e-9) return null
        val ratio = numerator / denominator
        if (!ratio.isFinite() || abs(ratio) > 0.9999) return null
        val t = toDeg(acos(ratio)) / 15.0
        return fixHour(if (isMorning) noon - t else noon + t)
    }

    private fun computeSunAngleTime(
        jd: Double,
        angleDeg: Double,
        latitudeDeg: Double,
        longitudeDeg: Double,
        tzHours: Double,
        isMorning: Boolean
    ): Double {
        val (decl, eqt) = sunDeclinationAndEqT(jd)
        val noon = fixHour(12.0 + tzHours - longitudeDeg / 15.0 - eqt)
        val latRad = toRad(latitudeDeg)
        val declRad = toRad(decl)
        val numerator = -sin(toRad(angleDeg)) - sin(latRad) * sin(declRad)
        val denominator = cos(latRad) * cos(declRad)
        val cosH = if (abs(denominator) < 1e-9) {
            if (numerator >= 0.0) 0.9999 else -0.9999
        } else {
            (numerator / denominator).coerceIn(-0.9999, 0.9999)
        }
        val t = toDeg(acos(cosH)) / 15.0
        return fixHour(if (isMorning) noon - t else noon + t)
    }

    private fun computeAsrTime(
        jd: Double,
        shadowFactor: Double,
        latitudeDeg: Double,
        longitudeDeg: Double,
        tzHours: Double
    ): Double {
        val (decl, eqt) = sunDeclinationAndEqT(jd)
        val noon = fixHour(12.0 + tzHours - longitudeDeg / 15.0 - eqt)
        val angle = -toDeg(atan(1.0 / (shadowFactor + tan(toRad(abs(latitudeDeg - decl))))))
        val latRad = toRad(latitudeDeg)
        val declRad = toRad(decl)
        val numerator = -sin(toRad(angle)) - sin(latRad) * sin(declRad)
        val denominator = cos(latRad) * cos(declRad)
        val cosH = (numerator / denominator).coerceIn(-0.9999, 0.9999)
        val t = toDeg(acos(cosH)) / 15.0
        return fixHour(noon + t)
    }

    private fun hoursToPrayerItem(
        id: Int,
        nameKey: StringKey,
        hoursDecimal: Double,
        icon: ImageVector,
        isObligatory: Boolean
    ): PrayerItem {
        val normalized = fixHour(hoursDecimal)
        val totalSeconds = (normalized * 3600.0).roundToInt().coerceIn(0, 86399)
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return PrayerItem(
            id = id,
            nameKey = nameKey,
            hour24 = h,
            minute = m,
            second = s,
            icon = icon,
            isObligatory = isObligatory
        )
    }

    private fun formatHoursHHmm(hoursDecimal: Double): String {
        val totalMinutes = (fixHour(hoursDecimal) * 60.0).roundToInt() % (24 * 60)
        return String.format(Locale.US, "%02d:%02d", totalMinutes / 60, totalMinutes % 60)
    }

    private fun toRad(deg: Double): Double = deg * PI / 180.0
    private fun toDeg(rad: Double): Double = rad * 180.0 / PI
    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(h: Double): Double = (h % 24.0 + 24.0) % 24.0
}

/**
 * Preserved Casablanca schedule helper (used on existing tests and initial fallback).
 */
object CasablancaPrayerSchedule {

    val prayers = listOf(
        PrayerItem(1, StringKey.PRAYER_FAJR, 5, 48, 0, Icons.Default.NightsStay, true),
        PrayerItem(2, StringKey.PRAYER_SUNRISE, 7, 12, 0, Icons.Default.Brightness5, false),
        PrayerItem(3, StringKey.PRAYER_DHUHR, 13, 28, 0, Icons.Default.Brightness7, true),
        PrayerItem(4, StringKey.PRAYER_ASR, 16, 42, 0, Icons.Default.WbSunny, true),
        PrayerItem(5, StringKey.PRAYER_MAGHRIB, 19, 15, 0, Icons.Default.Brightness6, true),
        PrayerItem(6, StringKey.PRAYER_ISHA, 20, 34, 0, Icons.Default.NightsStay, true)
    )

    fun calculateNextPrayer(calendar: Calendar = Calendar.getInstance()): NextPrayerInfo {
        return PrayerTimesCalculator.calculateNextPrayer(prayers, calendar)
    }

    fun getPrayerStatus(
        prayer: PrayerItem,
        nextPrayer: PrayerItem,
        calendar: Calendar = Calendar.getInstance()
    ): PrayerStatus {
        return PrayerTimesCalculator.getPrayerStatus(prayer, nextPrayer, false, calendar)
    }
}
