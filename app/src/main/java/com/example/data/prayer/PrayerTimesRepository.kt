package com.example.data.prayer

import android.content.Context
import android.content.SharedPreferences
import android.location.Address
import android.location.Geocoder
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.compose.runtime.Immutable
import com.example.core.CoreUtils
import com.example.localization.AppLanguage
import com.example.state.HighLatitudeRule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlin.math.abs

@Immutable
data class DetectedLocationResult(
    val latitude: Double,
    val longitude: Double,
    val displayName: String,
    val recommendedMethodId: Int
)

@Immutable
data class CitySearchResult(
    val name: String,
    val subtitle: String,
    val latitude: Double,
    val longitude: Double,
    val recommendedMethodId: Int,
    val timeZoneId: String = ""
)

object PrayerTimesRepository {

    private const val PREFS_NAME = "noor_prayer_cache_v1"
    private val cacheLock = Any()

    fun isNetworkAvailable(context: Context): Boolean {
        return try {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    fun resolveTimeZone(timeZoneId: String?): TimeZone {
        val clean = timeZoneId?.trim().orEmpty()
        return if (clean.isEmpty()) TimeZone.getDefault() else TimeZone.getTimeZone(clean)
    }

    private fun formatDateDDMMYYYY(cal: Calendar): String {
        return String.format(
            Locale.US,
            "%02d-%02d-%04d",
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR)
        )
    }

    private fun buildCacheKey(
        dateDDMMYYYY: String,
        latitude: Double,
        longitude: Double,
        methodId: Int,
        asrHanafi: Boolean,
        timeZoneId: String,
        highLatitudeRule: HighLatitudeRule
    ): String {
        val safeLat = if (abs(latitude) < 0.005) 0.0 else latitude
        val safeLon = if (abs(longitude) < 0.005) 0.0 else longitude
        val base = String.format(
            Locale.US,
            "%s_%.2f_%.2f_%d_%d",
            dateDDMMYYYY,
            safeLat,
            safeLon,
            methodId,
            if (asrHanafi) 1 else 0
        )
        val cleanTz = timeZoneId.trim()
        return if (cleanTz.isEmpty() && highLatitudeRule == HighLatitudeRule.NONE) {
            base
        } else {
            "${base}_${cleanTz.ifEmpty { "SYS" }}_${highLatitudeRule.name}"
        }
    }

    /**
     * Immediately returns 100% deterministic astronomical timings for any coordinate on Earth.
     */
    fun getInstantAstronomicalSchedule(
        latitude: Double,
        longitude: Double,
        cityName: String,
        methodId: Int,
        asrHanafi: Boolean,
        language: AppLanguage,
        calendar: Calendar = Calendar.getInstance(),
        hijriDayOffset: Int = 0,
        timeZoneId: String = "",
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.NONE,
        manualOffsets: Map<Int, Int> = emptyMap()
    ): DailyPrayerSchedule {
        val resolvedTz = if (timeZoneId.isNotBlank()) resolveTimeZone(timeZoneId) else calendar.timeZone
        val alignedCal = (calendar.clone() as Calendar).apply { timeZone = resolvedTz }
        return PrayerTimesCalculator.calculateSchedule(
            latitude = latitude,
            longitude = longitude,
            cityName = cityName,
            methodId = methodId,
            asrHanafi = asrHanafi,
            language = language,
            calendar = alignedCal,
            timeZone = resolvedTz,
            hijriDayOffset = hijriDayOffset,
            highLatitudeRule = highLatitudeRule,
            manualOffsets = manualOffsets
        )
    }

    /**
     * Synchronous lookup of cached verified Aladhan timings for any date/location/method,
     * allowing background notification schedulers to stay aligned with verified authority times offline.
     */
    fun getCachedVerifiedScheduleForDate(
        context: Context,
        latitude: Double,
        longitude: Double,
        cityName: String,
        methodId: Int,
        asrHanafi: Boolean,
        language: AppLanguage,
        calendar: Calendar = Calendar.getInstance(),
        hijriDayOffset: Int = 0,
        timeZoneId: String = "",
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.NONE,
        manualOffsets: Map<Int, Int> = emptyMap()
    ): DailyPrayerSchedule? {
        val resolvedTz = if (timeZoneId.isNotBlank()) resolveTimeZone(timeZoneId) else calendar.timeZone
        val alignedCal = (calendar.clone() as Calendar).apply { timeZone = resolvedTz }
        val astroFallback = PrayerTimesCalculator.calculateSchedule(
            latitude = latitude,
            longitude = longitude,
            cityName = cityName,
            methodId = methodId,
            asrHanafi = asrHanafi,
            language = language,
            calendar = alignedCal,
            timeZone = resolvedTz,
            hijriDayOffset = hijriDayOffset,
            highLatitudeRule = highLatitudeRule,
            manualOffsets = manualOffsets
        )
        val dateDDMMYYYY = formatDateDDMMYYYY(alignedCal)
        val cacheKey = buildCacheKey(
            dateDDMMYYYY = dateDDMMYYYY,
            latitude = latitude,
            longitude = longitude,
            methodId = methodId,
            asrHanafi = asrHanafi,
            timeZoneId = timeZoneId,
            highLatitudeRule = highLatitudeRule
        )
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cachedJson = synchronized(cacheLock) { prefs.getString(cacheKey, null) } ?: return null
        return PrayerRemoteClient.parseCachedResponse(
            cachedJson, astroFallback, language, hijriDayOffset, manualOffsets
        )
    }

    /**
     * Attempts to load cached or live Aladhan official authority timings for the exact date,
     * location, calculation method, Asr school, IANA timezone, and high-latitude rule;
     * seamlessly keeps astronomical precision if offline.
     */
    suspend fun fetchVerifiedSchedule(
        context: Context,
        latitude: Double,
        longitude: Double,
        cityName: String,
        methodId: Int,
        asrHanafi: Boolean,
        language: AppLanguage,
        forceRefresh: Boolean = false,
        hijriDayOffset: Int = 0,
        timeZoneId: String = "",
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.NONE,
        manualOffsets: Map<Int, Int> = emptyMap()
    ): DailyPrayerSchedule = withContext(Dispatchers.IO) {
        val resolvedTz = resolveTimeZone(timeZoneId)
        val now = Calendar.getInstance(resolvedTz)
        val astroFallback = PrayerTimesCalculator.calculateSchedule(
            latitude = latitude,
            longitude = longitude,
            cityName = cityName,
            methodId = methodId,
            asrHanafi = asrHanafi,
            language = language,
            calendar = now,
            timeZone = resolvedTz,
            hijriDayOffset = hijriDayOffset,
            highLatitudeRule = highLatitudeRule,
            manualOffsets = manualOffsets
        )

        val dateDDMMYYYY = formatDateDDMMYYYY(now)
        val cacheKey = buildCacheKey(
            dateDDMMYYYY = dateDDMMYYYY,
            latitude = latitude,
            longitude = longitude,
            methodId = methodId,
            asrHanafi = asrHanafi,
            timeZoneId = timeZoneId,
            highLatitudeRule = highLatitudeRule
        )

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!forceRefresh) {
            val cachedJson = synchronized(cacheLock) { prefs.getString(cacheKey, null) }
            if (!cachedJson.isNullOrBlank()) {
                PrayerRemoteClient.parseCachedResponse(
                    cachedJson, astroFallback, language, hijriDayOffset, manualOffsets
                )?.let { return@withContext it }
            }
        }

        if (!isNetworkAvailable(context)) {
            return@withContext astroFallback
        }

        try {
            val tzQuery = timeZoneId.trim().takeIf { it.isNotEmpty() }
            val response = PrayerRemoteClient.aladhanApi.getTimings(
                dateDDMMYYYY = dateDDMMYYYY,
                latitude = latitude,
                longitude = longitude,
                method = methodId,
                school = if (asrHanafi) 1 else 0,
                latitudeAdjustmentMethod = PrayerRemoteClient.aladhanHighLatParam(highLatitudeRule),
                timeZoneString = tzQuery
            )
            val data = response.data
            if (response.code == 200 && data?.timings != null) {
                val json = PrayerRemoteClient.moshi.adapter(AladhanTimingsResponse::class.java).toJson(response)
                synchronized(cacheLock) {
                    PrayerRemoteClient.pruneExpiredCacheEntries(prefs, now)
                    prefs.edit().putString(cacheKey, json).apply()
                }
                return@withContext PrayerRemoteClient.mapAladhanToSchedule(
                    data, astroFallback, language, hijriDayOffset, manualOffsets
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            // Keep astronomical precision fallback silently when offline
        }

        astroFallback
    }

    /**
     * Prefetches up to 7 days of verified Aladhan timings into local cache for offline resilience.
     */
    suspend fun prefetchWeekSchedule(
        context: Context,
        latitude: Double,
        longitude: Double,
        methodId: Int,
        asrHanafi: Boolean,
        timeZoneId: String = "",
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.NONE,
        days: Int = 7
    ) = withContext(Dispatchers.IO) {
        if (!isNetworkAvailable(context)) return@withContext
        val resolvedTz = resolveTimeZone(timeZoneId)
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val adapter = PrayerRemoteClient.moshi.adapter(AladhanTimingsResponse::class.java)
        val tzQuery = timeZoneId.trim().takeIf { it.isNotEmpty() }
        val baseCal = Calendar.getInstance(resolvedTz)
        synchronized(cacheLock) {
            PrayerRemoteClient.pruneExpiredCacheEntries(prefs, baseCal)
        }

        for (offset in 0 until days.coerceIn(1, 14)) {
            if (!isActive || !isNetworkAvailable(context)) break
            val dayCal = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val dateDDMMYYYY = formatDateDDMMYYYY(dayCal)
            val cacheKey = buildCacheKey(
                dateDDMMYYYY = dateDDMMYYYY,
                latitude = latitude,
                longitude = longitude,
                methodId = methodId,
                asrHanafi = asrHanafi,
                timeZoneId = timeZoneId,
                highLatitudeRule = highLatitudeRule
            )
            val alreadyCached = synchronized(cacheLock) {
                !prefs.getString(cacheKey, null).isNullOrBlank()
            }
            if (alreadyCached) continue
            try {
                val response = PrayerRemoteClient.aladhanApi.getTimings(
                    dateDDMMYYYY = dateDDMMYYYY,
                    latitude = latitude,
                    longitude = longitude,
                    method = methodId,
                    school = if (asrHanafi) 1 else 0,
                    latitudeAdjustmentMethod = PrayerRemoteClient.aladhanHighLatParam(highLatitudeRule),
                    timeZoneString = tzQuery
                )
                if (response.code == 200 && response.data?.timings != null) {
                    val json = adapter.toJson(response)
                    synchronized(cacheLock) {
                        prefs.edit().putString(cacheKey, json).apply()
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                break
            }
        }
    }

    internal fun pruneExpiredCacheEntries(
        prefs: SharedPreferences,
        referenceCalendar: Calendar = Calendar.getInstance(),
        retentionDays: Int = 7
    ) = PrayerRemoteClient.pruneExpiredCacheEntries(prefs, referenceCalendar, retentionDays)

    /**
     * Detects the user's current coordinates via Google Play Services FusedLocationProviderClient
     * (with LocationManager fallback) and reverse-geocodes into city/country name cleanly.
     */
    suspend fun detectCurrentLocation(
        context: Context,
        language: AppLanguage
    ): DetectedLocationResult? = withContext(Dispatchers.IO) {
        val resolvedLoc = PlayServicesLocationHelper.fetchCoordinates(context) ?: return@withContext null
        val (cityLabel, countryHint) = reverseGeocodeLabel(
            context = context,
            latitude = resolvedLoc.latitude,
            longitude = resolvedLoc.longitude,
            language = language
        )
        val methodId = PrayerCalculationMethods.recommendMethodForCoordinates(
            lat = resolvedLoc.latitude,
            lon = resolvedLoc.longitude,
            countryHint = countryHint
        )

        DetectedLocationResult(
            latitude = resolvedLoc.latitude,
            longitude = resolvedLoc.longitude,
            displayName = cityLabel,
            recommendedMethodId = methodId
        )
    }

    private suspend fun reverseGeocodeLabel(
        context: Context,
        latitude: Double,
        longitude: Double,
        language: AppLanguage
    ): Pair<String, String> {
        val locale = when (language) {
            AppLanguage.ARABIC -> Locale.forLanguageTag("ar")
            AppLanguage.ENGLISH -> Locale.ENGLISH
            AppLanguage.FRENCH -> Locale.FRENCH
        }
        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, locale)
                val addresses: List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    withTimeoutOrNull(3000L) {
                        suspendCancellableCoroutine { cont ->
                            try {
                                geocoder.getFromLocation(
                                    latitude,
                                    longitude,
                                    1,
                                    object : Geocoder.GeocodeListener {
                                        override fun onGeocode(addresses: MutableList<Address>) {
                                            if (cont.isActive) cont.resume(addresses)
                                        }

                                        override fun onError(errorMessage: String?) {
                                            if (cont.isActive) cont.resume(emptyList())
                                        }
                                    }
                                )
                            } catch (_: Exception) {
                                if (cont.isActive) cont.resume(emptyList())
                            }
                        }
                    }.orEmpty()
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1).orEmpty()
                }
                val addr = addresses.firstOrNull()
                if (addr != null) {
                    val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                    val country = addr.countryName ?: ""
                    val label = listOfNotNull(
                        locality?.takeIf { it.isNotBlank() },
                        country.takeIf { it.isNotBlank() }
                    ).joinToString(CoreUtils.listSeparator(language))
                    if (label.isNotBlank()) {
                        return label to country
                    }
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            // Fall through to nearest city or coordinate display
        }

        val nearest = CuratedPrayerCities.cities.minByOrNull { preset ->
            abs(preset.latitude - latitude) + abs(preset.longitude - longitude)
        }
        if (nearest != null && abs(nearest.latitude - latitude) < 0.4 && abs(nearest.longitude - longitude) < 0.4) {
            return nearest.displayName(language) to nearest.countryEnglish
        }

        return String.format(Locale.US, "%.3f°, %.3f°", latitude, longitude) to ""
    }

    suspend fun searchCities(
        query: String,
        language: AppLanguage,
        context: Context? = null
    ): List<CitySearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        val localMatches = CuratedPrayerCities.cities.filter { city ->
            trimmed.isEmpty() ||
                CoreUtils.matchesNormalizedArabic(city.arabicName, trimmed) ||
                city.englishName.contains(trimmed, ignoreCase = true) ||
                city.frenchName.contains(trimmed, ignoreCase = true) ||
                CoreUtils.matchesNormalizedArabic(city.countryArabic, trimmed) ||
                city.countryEnglish.contains(trimmed, ignoreCase = true)
        }.map { city ->
            CitySearchResult(
                name = when (language) {
                    AppLanguage.ARABIC -> city.arabicName
                    AppLanguage.ENGLISH -> city.englishName
                    AppLanguage.FRENCH -> city.frenchName
                },
                subtitle = when (language) {
                    AppLanguage.ARABIC -> city.countryArabic
                    else -> city.countryEnglish
                },
                latitude = city.latitude,
                longitude = city.longitude,
                recommendedMethodId = city.recommendedMethodId,
                timeZoneId = OfflineCitiesData.timeZoneIdFor(city.id)
            )
        }

        if (trimmed.length < 2) {
            return@withContext localMatches
        }

        if (context != null && !isNetworkAvailable(context)) {
            return@withContext localMatches
        }

        val remoteResults = try {
            val langParam = when (language) {
                AppLanguage.ARABIC -> "ar"
                AppLanguage.FRENCH -> "fr"
                AppLanguage.ENGLISH -> "en"
            }
            val response = PrayerRemoteClient.geocodingApi.searchCity(query = trimmed, count = 8, language = langParam)
            response.results.orEmpty().mapNotNull { res ->
                val lat = res.latitude ?: return@mapNotNull null
                val lon = res.longitude ?: return@mapNotNull null
                val name = res.name ?: return@mapNotNull null
                val country = res.country.orEmpty()
                val admin = res.admin1.orEmpty()
                val subtitle = listOf(admin, country).filter { it.isNotBlank() }.joinToString(" • ")
                CitySearchResult(
                    name = name,
                    subtitle = subtitle,
                    latitude = lat,
                    longitude = lon,
                    recommendedMethodId = PrayerCalculationMethods.recommendMethodForCoordinates(lat, lon, country),
                    timeZoneId = res.timezone.orEmpty()
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Exception) {
            emptyList()
        }

        val combined = localMatches.toMutableList()
        for (remote in remoteResults) {
            val exists = combined.any {
                abs(it.latitude - remote.latitude) < 0.15 && abs(it.longitude - remote.longitude) < 0.15
            }
            if (!exists) {
                combined.add(remote)
            }
        }
        combined
    }
}
