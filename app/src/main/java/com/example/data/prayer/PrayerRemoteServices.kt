package com.example.data.prayer

import android.content.SharedPreferences
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.di.AppContainer
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.state.HighLatitudeRule
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class AladhanTimingsResponse(
    val code: Int? = null,
    val data: AladhanTimingsData? = null
)

data class AladhanTimingsData(
    val timings: AladhanTimingsMap? = null,
    val date: AladhanDateMeta? = null
)

data class AladhanTimingsMap(
    val Fajr: String? = null,
    val Sunrise: String? = null,
    val Dhuhr: String? = null,
    val Asr: String? = null,
    val Maghrib: String? = null,
    val Isha: String? = null,
    val Midnight: String? = null,
    val Lastthird: String? = null
)

data class AladhanDateMeta(
    val hijri: AladhanHijri? = null
)

data class AladhanHijri(
    val day: String? = null,
    val year: String? = null,
    val month: AladhanHijriMonth? = null
)

data class AladhanHijriMonth(
    val en: String? = null,
    val ar: String? = null,
    val number: Int? = null
)

data class OpenMeteoGeocodingResponse(
    val results: List<OpenMeteoGeoResult>? = null
)

data class OpenMeteoGeoResult(
    val name: String? = null,
    val country: String? = null,
    val admin1: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null
)

interface AladhanApiService {
    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @Path("date") dateDDMMYYYY: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("school") school: Int,
        @Query("latitudeAdjustmentMethod") latitudeAdjustmentMethod: Int? = null,
        @Query("timezonestring") timeZoneString: String? = null
    ): AladhanTimingsResponse
}

interface CityGeocodingService {
    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") query: String,
        @Query("count") count: Int = 8,
        @Query("language") language: String = "en"
    ): OpenMeteoGeocodingResponse
}

internal object PrayerRemoteClient {

    val moshi: Moshi
        get() = AppContainer.sharedMoshi

    private val okHttpClient: OkHttpClient by lazy {
        AppContainer.sharedOkHttpClient.newBuilder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .writeTimeout(4, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    val aladhanApi: AladhanApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AladhanApiService::class.java)
    }

    val geocodingApi: CityGeocodingService by lazy {
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CityGeocodingService::class.java)
    }

    fun aladhanHighLatParam(rule: HighLatitudeRule): Int? {
        return when (rule) {
            HighLatitudeRule.NONE -> null
            HighLatitudeRule.MIDDLE_OF_THE_NIGHT -> 1
            HighLatitudeRule.ONE_SEVENTH -> 2
            HighLatitudeRule.ANGLE_BASED -> 3
        }
    }

    fun parseCachedResponse(
        rawJson: String,
        astroFallback: DailyPrayerSchedule,
        language: AppLanguage,
        hijriDayOffset: Int = 0,
        manualOffsets: Map<Int, Int> = emptyMap()
    ): DailyPrayerSchedule? {
        return try {
            val adapter = moshi.adapter(AladhanTimingsResponse::class.java)
            val data = adapter.fromJson(rawJson)?.data ?: return null
            mapAladhanToSchedule(data, astroFallback, language, hijriDayOffset, manualOffsets)
        } catch (_: Exception) {
            null
        }
    }

    fun mapAladhanToSchedule(
        data: AladhanTimingsData,
        astroFallback: DailyPrayerSchedule,
        language: AppLanguage,
        hijriDayOffset: Int = 0,
        manualOffsets: Map<Int, Int> = emptyMap()
    ): DailyPrayerSchedule {
        val timings = data.timings ?: return astroFallback
        val astroById = astroFallback.prayers.associateBy { it.id }

        fun buildItem(
            id: Int,
            nameKey: StringKey,
            rawTime: String?,
            icon: ImageVector,
            isObligatory: Boolean
        ): PrayerItem {
            val astro = astroById[id]
            val parsed = parseHHmm(rawTime) ?: return astro ?: PrayerItem(id, nameKey, 0, 0, 0, icon, isObligatory)
            val sec = if (astro != null && astro.hour24 == parsed.first && astro.minute == parsed.second) {
                astro.second
            } else {
                0
            }
            return PrayerItem(
                id = id,
                nameKey = nameKey,
                hour24 = parsed.first,
                minute = parsed.second,
                second = sec,
                icon = icon,
                isObligatory = isObligatory
            )
        }

        val basePrayers = listOf(
            buildItem(1, StringKey.PRAYER_FAJR, timings.Fajr, Icons.Default.NightsStay, true),
            buildItem(2, StringKey.PRAYER_SUNRISE, timings.Sunrise, Icons.Default.Brightness5, false),
            buildItem(3, StringKey.PRAYER_DHUHR, timings.Dhuhr, Icons.Default.Brightness7, true),
            buildItem(4, StringKey.PRAYER_ASR, timings.Asr, Icons.Default.WbSunny, true),
            buildItem(5, StringKey.PRAYER_MAGHRIB, timings.Maghrib, Icons.Default.Brightness6, true),
            buildItem(6, StringKey.PRAYER_ISHA, timings.Isha, Icons.Default.NightsStay, true)
        )
        val prayers = PrayerTimesCalculator.applyManualOffsets(basePrayers, manualOffsets)

        val hijri = data.date?.hijri
        val hijriFormatted = if (hijri != null && !hijri.day.isNullOrBlank() && !hijri.year.isNullOrBlank()) {
            formatApiHijriWithOffset(
                hijri = hijri,
                offsetDays = hijriDayOffset,
                language = language
            ) ?: astroFallback.hijriDateText
        } else {
            astroFallback.hijriDateText
        }

        val midnight = parseHHmm(timings.Midnight)?.let {
            String.format(Locale.US, "%02d:%02d", it.first, it.second)
        } ?: astroFallback.nightMarks.midnightTime24
        val lastThird = parseHHmm(timings.Lastthird)?.let {
            String.format(Locale.US, "%02d:%02d", it.first, it.second)
        } ?: astroFallback.nightMarks.lastThirdTime24

        return astroFallback.copy(
            prayers = prayers,
            hijriDateText = hijriFormatted,
            nightMarks = NightMarks(midnightTime24 = midnight, lastThirdTime24 = lastThird),
            source = PrayerDataSource.ONLINE_VERIFIED
        )
    }

    fun pruneExpiredCacheEntries(
        prefs: SharedPreferences,
        referenceCalendar: Calendar = Calendar.getInstance(),
        retentionDays: Int = 7
    ) {
        val cutoffCal = (referenceCalendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -retentionDays.coerceAtLeast(1))
        }
        val cutoffMillis = cutoffCal.timeInMillis
        val probeCal = (cutoffCal.clone() as Calendar).apply { isLenient = false }
        val keysToRemove = prefs.all.keys.filter { key ->
            val datePrefix = key.substringBefore('_')
            if (datePrefix.length != 10 || datePrefix[2] != '-' || datePrefix[5] != '-') {
                return@filter false
            }
            val dd = datePrefix.substring(0, 2).toIntOrNull() ?: return@filter false
            val mm = datePrefix.substring(3, 5).toIntOrNull() ?: return@filter false
            val yyyy = datePrefix.substring(6, 10).toIntOrNull() ?: return@filter false
            val parsedTime = try {
                probeCal.clear()
                probeCal.set(yyyy, mm - 1, dd, 0, 0, 0)
                probeCal.timeInMillis
            } catch (_: Exception) {
                null
            }
            parsedTime != null && parsedTime < cutoffMillis
        }
        if (keysToRemove.isNotEmpty()) {
            val editor = prefs.edit()
            keysToRemove.forEach { editor.remove(it) }
            editor.apply()
        }
    }

    private fun formatApiHijriWithOffset(
        hijri: AladhanHijri,
        offsetDays: Int,
        language: AppLanguage
    ): String? {
        val rawDay = hijri.day?.trim()?.toIntOrNull()
        val rawYear = hijri.year?.trim()?.toIntOrNull()
        val suffix = if (language == AppLanguage.ARABIC) "هـ" else "AH"

        if (offsetDays == 0) {
            val monthName = if (language == AppLanguage.ARABIC) {
                hijri.month?.ar ?: hijri.month?.en ?: ""
            } else {
                hijri.month?.en ?: hijri.month?.ar ?: ""
            }
            return if (rawDay != null && rawYear != null && monthName.isNotBlank()) {
                "$rawDay $monthName $rawYear $suffix"
            } else {
                null
            }
        }

        if (rawDay == null || rawYear == null) return null
        val monthNum = resolveApiHijriMonthNumber(hijri.month) ?: return null
        val clampedOffset = offsetDays.coerceIn(-2, 2)
        var d = rawDay + clampedOffset
        var m = monthNum
        var y = rawYear

        val currentLen = hijriMonthLength(y, m)
        if (d > currentLen) {
            d -= currentLen
            m += 1
            if (m > 12) {
                m = 1
                y += 1
            }
        } else if (d < 1) {
            m -= 1
            if (m < 1) {
                m = 12
                y -= 1
            }
            d += hijriMonthLength(y, m)
        }
        val localizedMonth = HijriCalendarConverter.hijriMonthName(m, language)
        return "$d $localizedMonth $y $suffix"
    }

    private fun resolveApiHijriMonthNumber(month: AladhanHijriMonth?): Int? {
        month?.number?.takeIf { it in 1..12 }?.let { return it }
        val ar = month?.ar?.trim().orEmpty()
        val en = month?.en?.trim()?.lowercase(Locale.ROOT).orEmpty()
        if (ar.isNotEmpty()) {
            for (m in 1..12) {
                if (HijriCalendarConverter.hijriMonthName(m, AppLanguage.ARABIC) == ar) return m
            }
        }
        if (en.isNotEmpty()) {
            for (m in 1..12) {
                val candidate = HijriCalendarConverter.hijriMonthName(m, AppLanguage.ENGLISH).lowercase(Locale.ROOT)
                if (candidate == en || en.contains(candidate.take(5))) return m
            }
        }
        return null
    }

    private fun hijriMonthLength(hijriYear: Int, hijriMonth: Int): Int {
        return when {
            hijriMonth % 2 == 1 -> 30
            hijriMonth < 12 -> 29
            ((11 * hijriYear + 14).mod(30)) < 11 -> 30
            else -> 29
        }
    }

    private fun parseHHmm(raw: String?): Pair<Int, Int>? {
        if (raw.isNullOrBlank()) return null
        val clean = raw.trim().substringBefore(" ")
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull()?.coerceIn(0, 23) ?: return null
        val m = parts[1].toIntOrNull()?.coerceIn(0, 59) ?: return null
        return h to m
    }
}
