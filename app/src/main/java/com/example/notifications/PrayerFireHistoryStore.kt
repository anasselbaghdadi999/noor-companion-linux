package com.example.notifications

import android.content.Context
import android.content.SharedPreferences

/**
 * Thread-safe fire-history store preventing duplicate Adhan, Pre-Prayer, Iqamah,
 * Pre-Fajr, and Early-Jumu'ah alarms on the same calendar day while pruning stale date keys.
 */
internal object PrayerFireHistoryStore {
    private const val PREFS_NAME = "noor_prayer_notif_prefs"
    private const val KEY_FIRED_PREFIX = "prayer_fired_"
    private const val KEY_PRE_FIRED_PREFIX = "pre_prayer_fired_"
    private const val KEY_IQAMAH_FIRED_PREFIX = "iqamah_fired_"
    private const val KEY_PRE_FAJR_FIRED_PREFIX = "pre_fajr_fired_"
    private const val KEY_JUMUAH_EARLY_FIRED_PREFIX = "jumuah_early_fired_"

    private val lock = Any()

    private fun prefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private fun markScopedEntry(
        context: Context,
        prefixToSweep: String,
        retainPrefix: String,
        keyToSet: String
    ) {
        synchronized(lock) {
            val p = prefs(context)
            val editor = p.edit()
            p.all.keys
                .filter { it.startsWith(prefixToSweep) && !it.startsWith(retainPrefix) }
                .forEach { editor.remove(it) }
            editor.putBoolean(keyToSet, true).apply()
        }
    }

    private fun markSingleDayEntry(
        context: Context,
        prefixToSweep: String,
        keyToSet: String
    ) {
        synchronized(lock) {
            val p = prefs(context)
            val editor = p.edit()
            p.all.keys
                .filter { it.startsWith(prefixToSweep) && it != keyToSet }
                .forEach { editor.remove(it) }
            editor.putBoolean(keyToSet, true).apply()
        }
    }

    private fun prayerFiredKey(dateKey: String, prayerId: Int, formattedTime24: String): String {
        return "${KEY_FIRED_PREFIX}${dateKey}_${prayerId}_$formattedTime24"
    }

    private fun preFiredKey(
        dateKey: String,
        prayerId: Int,
        formattedTime24: String,
        leadMinutes: Int
    ): String {
        return "${KEY_PRE_FIRED_PREFIX}${dateKey}_${prayerId}_${formattedTime24}_$leadMinutes"
    }

    private fun iqamahFiredKey(dateKey: String, prayerId: Int, formattedTime24: String): String {
        return "${KEY_IQAMAH_FIRED_PREFIX}${dateKey}_${prayerId}_$formattedTime24"
    }

    fun wasPrayerFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String
    ): Boolean {
        return prefs(context).getBoolean(prayerFiredKey(dateKey, prayerId, formattedTime24), false)
    }

    fun markPrayerFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String
    ) {
        markScopedEntry(
            context = context,
            prefixToSweep = KEY_FIRED_PREFIX,
            retainPrefix = "${KEY_FIRED_PREFIX}$dateKey",
            keyToSet = prayerFiredKey(dateKey, prayerId, formattedTime24)
        )
    }

    fun wasPrePrayerFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String,
        leadMinutes: Int
    ): Boolean {
        return prefs(context).getBoolean(
            preFiredKey(dateKey, prayerId, formattedTime24, leadMinutes),
            false
        )
    }

    fun markPrePrayerFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String,
        leadMinutes: Int
    ) {
        markScopedEntry(
            context = context,
            prefixToSweep = KEY_PRE_FIRED_PREFIX,
            retainPrefix = "${KEY_PRE_FIRED_PREFIX}$dateKey",
            keyToSet = preFiredKey(dateKey, prayerId, formattedTime24, leadMinutes)
        )
    }

    fun wasIqamahFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String
    ): Boolean {
        return prefs(context).getBoolean(iqamahFiredKey(dateKey, prayerId, formattedTime24), false)
    }

    fun markIqamahFired(
        context: Context,
        dateKey: String,
        prayerId: Int,
        formattedTime24: String
    ) {
        markScopedEntry(
            context = context,
            prefixToSweep = KEY_IQAMAH_FIRED_PREFIX,
            retainPrefix = "${KEY_IQAMAH_FIRED_PREFIX}$dateKey",
            keyToSet = iqamahFiredKey(dateKey, prayerId, formattedTime24)
        )
    }

    fun wasPreFajrFired(context: Context, dateKey: String): Boolean {
        return prefs(context).getBoolean("${KEY_PRE_FAJR_FIRED_PREFIX}$dateKey", false)
    }

    fun markPreFajrFired(context: Context, dateKey: String) {
        markSingleDayEntry(
            context = context,
            prefixToSweep = KEY_PRE_FAJR_FIRED_PREFIX,
            keyToSet = "${KEY_PRE_FAJR_FIRED_PREFIX}$dateKey"
        )
    }

    fun wasJumuahEarlyFired(context: Context, dateKey: String): Boolean {
        return prefs(context).getBoolean("${KEY_JUMUAH_EARLY_FIRED_PREFIX}$dateKey", false)
    }

    fun markJumuahEarlyFired(context: Context, dateKey: String) {
        markSingleDayEntry(
            context = context,
            prefixToSweep = KEY_JUMUAH_EARLY_FIRED_PREFIX,
            keyToSet = "${KEY_JUMUAH_EARLY_FIRED_PREFIX}$dateKey"
        )
    }
}
