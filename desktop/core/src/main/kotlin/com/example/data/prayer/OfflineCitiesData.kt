package com.example.data.prayer

/**
 * Curated offline database of 32 Islamic & global cities with coordinates,
 * IANA timezone IDs, and recommended regional calculation authorities.
 */
object OfflineCitiesData {
    val cities: List<CityPreset> = listOf(
        // Morocco
        CityPreset("casablanca", "الدار البيضاء", "Casablanca", "Casablanca", "المغرب", "Morocco", 33.5731, -7.5898, 21),
        CityPreset("rabat", "الرباط", "Rabat", "Rabat", "المغرب", "Morocco", 34.0209, -6.8416, 21),
        CityPreset("marrakech", "مراكش", "Marrakech", "Marrakech", "المغرب", "Morocco", 31.6295, -7.9811, 21),
        CityPreset("fes", "فاس", "Fes", "Fès", "المغرب", "Morocco", 34.0181, -5.0078, 21),
        CityPreset("tangier", "طنجة", "Tangier", "Tanger", "المغرب", "Morocco", 35.7595, -5.8340, 21),
        CityPreset("agadir", "أكادير", "Agadir", "Agadir", "المغرب", "Morocco", 30.4278, -9.5981, 21),
        CityPreset("meknes", "مكناس", "Meknes", "Meknès", "المغرب", "Morocco", 33.8935, -5.5473, 21),
        CityPreset("oujda", "وجدة", "Oujda", "Oujda", "المغرب", "Morocco", 34.6814, -1.9086, 21),
        CityPreset("tetouan", "تطوان", "Tetouan", "Tétouan", "المغرب", "Morocco", 35.5889, -5.3626, 21),
        CityPreset("laayoune", "العيون", "Laayoune", "Laâyoune", "المغرب", "Morocco", 27.1253, -13.1625, 21),

        // Arabian Peninsula & Gulf
        CityPreset("makkah", "مكة المكرمة", "Makkah", "La Mecque", "السعودية", "Saudi Arabia", 21.4225, 39.8262, 4),
        CityPreset("madinah", "المدينة المنورة", "Madinah", "Médine", "السعودية", "Saudi Arabia", 24.4672, 39.6111, 4),
        CityPreset("riyadh", "الرياض", "Riyadh", "Riyad", "السعودية", "Saudi Arabia", 24.7136, 46.6753, 4),
        CityPreset("jeddah", "جدة", "Jeddah", "Djeddah", "السعودية", "Saudi Arabia", 21.4858, 39.1925, 4),
        CityPreset("dubai", "دبي", "Dubai", "Dubaï", "الإمارات", "UAE", 25.2048, 55.2708, 3),
        CityPreset("abu_dhabi", "أبو ظبي", "Abu Dhabi", "Abou Dabi", "الإمارات", "UAE", 24.4539, 54.3773, 3),
        CityPreset("doha", "الدوحة", "Doha", "Doha", "قطر", "Qatar", 25.2854, 51.5310, 4),
        CityPreset("kuwait", "الكويت", "Kuwait City", "Koweït", "الكويت", "Kuwait", 29.3759, 47.9774, 4),

        // Levant & North Africa
        CityPreset("cairo", "القاهرة", "Cairo", "Le Caire", "مصر", "Egypt", 30.0444, 31.2357, 5),
        CityPreset("alexandria", "الإسكندرية", "Alexandria", "Alexandrie", "مصر", "Egypt", 31.2001, 29.9187, 5),
        CityPreset("amman", "عمّان", "Amman", "Amman", "الأردن", "Jordan", 31.9454, 35.9284, 3),
        CityPreset("jerusalem", "القدس", "Jerusalem", "Jérusalem", "فلسطين", "Palestine", 31.7683, 35.2137, 3),
        CityPreset("baghdad", "بغداد", "Baghdad", "Bagdad", "العراق", "Iraq", 33.3152, 44.3661, 3),
        CityPreset("algiers", "الجزائر", "Algiers", "Alger", "الجزائر", "Algeria", 36.7538, 3.0588, 3),
        CityPreset("tunis", "تونس", "Tunis", "Tunis", "تونس", "Tunisia", 36.8065, 10.1815, 3),

        // Turkey, Southeast Asia, Europe & Americas
        CityPreset("istanbul", "إسطنبول", "Istanbul", "Istanbul", "تركيا", "Turkey", 41.0082, 28.9784, 3),
        CityPreset("ankara", "أنقرة", "Ankara", "Ankara", "تركيا", "Turkey", 39.9334, 32.8597, 3),
        CityPreset("jakarta", "جاكرتا", "Jakarta", "Jakarta", "إندونيسيا", "Indonesia", -6.2088, 106.8456, 3),
        CityPreset("kuala_lumpur", "كوالالمبور", "Kuala Lumpur", "Kuala Lumpur", "ماليزيا", "Malaysia", 3.1390, 101.6869, 3),
        CityPreset("singapore", "سنغافورة", "Singapore", "Singapour", "سنغافورة", "Singapore", 1.3521, 103.8198, 3),
        CityPreset("paris", "باريس", "Paris", "Paris", "فرنسا", "France", 48.8566, 2.3522, 12),
        CityPreset("london", "لندن", "London", "Londres", "بريطانيا", "UK", 51.5074, -0.1278, 3),
        CityPreset("berlin", "برلين", "Berlin", "Berlin", "ألمانيا", "Germany", 52.5200, 13.4050, 3),
        CityPreset("madrid", "مدريد", "Madrid", "Madrid", "إسبانيا", "Spain", 40.4168, -3.7038, 3),
        CityPreset("brussels", "بروكسل", "Brussels", "Bruxelles", "بلجيكا", "Belgium", 50.8503, 4.3517, 3),
        CityPreset("new_york", "نيويورك", "New York", "New York", "أمريكا", "USA", 40.7128, -74.0060, 2),
        CityPreset("toronto", "تورونتو", "Toronto", "Toronto", "كندا", "Canada", 43.6532, -79.3832, 2),
        CityPreset("montreal", "مونتريال", "Montreal", "Montréal", "كندا", "Canada", 45.5017, -73.5673, 2)
    )

    private val timeZoneMap: Map<String, String> = mapOf(
        "casablanca" to "Africa/Casablanca",
        "rabat" to "Africa/Casablanca",
        "marrakech" to "Africa/Casablanca",
        "fes" to "Africa/Casablanca",
        "tangier" to "Africa/Casablanca",
        "agadir" to "Africa/Casablanca",
        "meknes" to "Africa/Casablanca",
        "oujda" to "Africa/Casablanca",
        "tetouan" to "Africa/Casablanca",
        "laayoune" to "Africa/Casablanca",
        "makkah" to "Asia/Riyadh",
        "madinah" to "Asia/Riyadh",
        "riyadh" to "Asia/Riyadh",
        "jeddah" to "Asia/Riyadh",
        "dubai" to "Asia/Dubai",
        "abu_dhabi" to "Asia/Dubai",
        "doha" to "Asia/Qatar",
        "kuwait" to "Asia/Kuwait",
        "cairo" to "Africa/Cairo",
        "alexandria" to "Africa/Cairo",
        "amman" to "Asia/Amman",
        "jerusalem" to "Asia/Jerusalem",
        "baghdad" to "Asia/Baghdad",
        "algiers" to "Africa/Algiers",
        "tunis" to "Africa/Tunis",
        "istanbul" to "Europe/Istanbul",
        "ankara" to "Europe/Istanbul",
        "jakarta" to "Asia/Jakarta",
        "kuala_lumpur" to "Asia/Kuala_Lumpur",
        "singapore" to "Asia/Singapore",
        "paris" to "Europe/Paris",
        "london" to "Europe/London",
        "berlin" to "Europe/Berlin",
        "madrid" to "Europe/Madrid",
        "brussels" to "Europe/Brussels",
        "new_york" to "America/New_York",
        "toronto" to "America/Toronto",
        "montreal" to "America/Toronto"
    )

    fun timeZoneIdFor(cityId: String): String = timeZoneMap[cityId] ?: "UTC"
}
