package com.example.data.prayer

import com.example.core.NourLog
import com.example.localization.AppLanguage
import com.example.platform.XdgPaths
import com.example.state.HighLatitudeRule
import com.example.state.NoorSettingsSnapshot
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

data class CitySearchResult(
    val name: String,
    val subtitle: String,
    val latitude: Double,
    val longitude: Double,
    val recommendedMethodId: Int,
    val timeZoneId: String = ""
)

/**
 * Offline-first prayer schedule service. Astronomical calculation stays identical to
 * the Android engine; city search is the only optional network call.
 */
object PrayerScheduleService {

    private val http: HttpClient by lazy {
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build()
    }

    fun schedule(
        settings: NoorSettingsSnapshot,
        calendar: Calendar = Calendar.getInstance()
    ): DailyPrayerSchedule {
        val tz = resolveTimeZone(settings.userTimeZoneId)
        val aligned = (calendar.clone() as Calendar).apply { this.timeZone = tz }
        return PrayerTimesCalculator.calculateSchedule(
            latitude = settings.userLatitude,
            longitude = settings.userLongitude,
            cityName = settings.userCityName,
            methodId = settings.calculationMethodId,
            asrHanafi = settings.asrHanafi,
            language = settings.language,
            calendar = aligned,
            timeZone = tz,
            hijriDayOffset = settings.hijriDayOffset,
            highLatitudeRule = settings.highLatitudeRule,
            manualOffsets = settings.manualPrayerOffsets
        )
    }

    fun tomorrowSchedule(settings: NoorSettingsSnapshot): DailyPrayerSchedule {
        val cal = Calendar.getInstance(resolveTimeZone(settings.userTimeZoneId)).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return schedule(settings, cal)
    }

    fun nextPrayer(settings: NoorSettingsSnapshot, now: Calendar = Calendar.getInstance()): NextPrayerInfo {
        val schedule = schedule(settings, now)
        return PrayerTimesCalculator.calculateNextPrayer(schedule.prayers, now)
    }

    fun resolveTimeZone(id: String): TimeZone {
        if (id.isBlank()) return TimeZone.getDefault()
        return runCatching { TimeZone.getTimeZone(id) }.getOrDefault(TimeZone.getDefault())
    }

    fun formattedDate(language: AppLanguage, calendar: Calendar = Calendar.getInstance()): String {
        val result = HijriCalendarConverter.gregorianToHijri(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        return result.formattedGregorian(language)
    }

    fun hijriDate(language: AppLanguage, offsetDays: Int = 0): HijriDateResult {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offsetDays) }
        return HijriCalendarConverter.gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun localCities(query: String, language: AppLanguage): List<CitySearchResult> {
        val q = query.trim()
        val source = if (q.isEmpty()) OfflineCitiesData.cities else OfflineCitiesData.cities.filter { city ->
            city.arabicName.contains(q) ||
                city.englishName.contains(q, ignoreCase = true) ||
                city.frenchName.contains(q, ignoreCase = true) ||
                city.countryArabic.contains(q) ||
                city.countryEnglish.contains(q, ignoreCase = true)
        }
        return source.map {
            CitySearchResult(
                name = it.displayName(language),
                subtitle = it.countryEnglish,
                latitude = it.latitude,
                longitude = it.longitude,
                recommendedMethodId = it.recommendedMethodId,
                timeZoneId = OfflineCitiesData.timeZoneIdFor(it.id)
            )
        }
    }

    suspend fun searchCities(query: String, language: AppLanguage): List<CitySearchResult> {
        val trimmed = query.trim()
        val local = localCities(trimmed, language)
        if (trimmed.length < 2) return local
        val remote = withContext(Dispatchers.IO) {
            runCatching { fetchGeocoding(trimmed, language) }
                .onFailure { NourLog.warn("PrayerScheduleService.citySearch(\"$trimmed\")", it) }
                .getOrDefault(emptyList())
        }
        val combined = local.toMutableList()
        for (result in remote) {
            if (combined.none { abs(it.latitude - result.latitude) < 0.15 && abs(it.longitude - result.longitude) < 0.15 }) {
                combined.add(result)
            }
        }
        return combined
    }

    private fun fetchGeocoding(query: String, language: AppLanguage): List<CitySearchResult> {
        val lang = when (language) {
            AppLanguage.ARABIC -> "ar"
            AppLanguage.ENGLISH -> "en"
            AppLanguage.FRENCH -> "fr"
        }
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=" +
            URLEncoder.encode(query, Charsets.UTF_8) +
            "&count=8&language=$lang&format=json"
        val request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(5))
            .header("User-Agent", "Nour-Companion (Linux)")
            .GET()
            .build()
        val response = http.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() !in 200..299) return emptyList()
        val root = JsonParser.parseString(response.body()).asJsonObject
        val results = root.getAsJsonArray("results") ?: return emptyList()
        return results.mapNotNull { el ->
            runCatching {
                val obj = el.asJsonObject
                val name = obj.get("name")?.asString ?: return@runCatching null
                val country = obj.get("country")?.asString.orEmpty()
                val admin = obj.get("admin1")?.asString.orEmpty()
                val lat = obj.get("latitude").asDouble
                val lon = obj.get("longitude").asDouble
                val tz = obj.get("timezone")?.asString.orEmpty()
                CitySearchResult(
                    name = name,
                    subtitle = listOf(admin, country).filter { it.isNotBlank() }.joinToString(" • "),
                    latitude = lat,
                    longitude = lon,
                    recommendedMethodId = PrayerCalculationMethods.recommendMethodForCoordinates(lat, lon, country),
                    timeZoneId = tz
                )
            }.getOrNull()
        }
    }

    fun defaultSettingsForCity(city: CityPreset, base: NoorSettingsSnapshot): NoorSettingsSnapshot =
        base.copy(
            userLatitude = city.latitude,
            userLongitude = city.longitude,
            userCityName = city.arabicName,
            userTimeZoneId = OfflineCitiesData.timeZoneIdFor(city.id),
            calculationMethodId = city.recommendedMethodId,
            isManualLocationMode = false,
            isGpsLocation = false,
            hasUserSetLocation = true
        )

    fun defaultSettingsForCitySearch(city: CitySearchResult, base: NoorSettingsSnapshot): NoorSettingsSnapshot =
        base.copy(
            userLatitude = city.latitude,
            userLongitude = city.longitude,
            userCityName = city.name,
            userTimeZoneId = city.timeZoneId,
            calculationMethodId = city.recommendedMethodId,
            isManualLocationMode = true,
            isGpsLocation = false,
            hasUserSetLocation = true
        )
}
