package com.example.di

import android.content.Context
import com.example.state.NoorSettingsRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Unified intent extra constants shared across notifications, widgets, receivers, and MainActivity.
 */
object AppIntentExtras {
    const val EXTRA_TARGET_SCREEN = "extra_target_screen"
    const val EXTRA_OPEN_SURAH_NUMBER = "extra_open_surah_number"
}

/**
 * Application-scoped dependency container holding shared networking, serialization,
 * and single-source-of-truth persistence instances without heavy DI frameworks or KSP.
 */
class AppContainer private constructor(appContext: Context) {

    val moshi: Moshi = sharedMoshi

    val okHttpClient: OkHttpClient = sharedOkHttpClient

    val settingsRepository: NoorSettingsRepository =
        NoorSettingsRepository.getInstance(appContext)

    companion object {
        @Volatile
        private var cachedContext: Context? = null

        @Volatile
        private var instance: AppContainer? = null

        private val lock = Any()

        /**
         * Single shared Moshi instance configured with KotlinJsonAdapterFactory (no KSP).
         */
        val sharedMoshi: Moshi by lazy {
            Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
        }

        /**
         * Single shared base OkHttpClient sharing dispatcher and connection pool.
         * Consumers needing custom timeouts derive from this via `.newBuilder()`.
         */
        val sharedOkHttpClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }

        fun initialize(context: Context): AppContainer = getInstance(context)

        fun getInstance(context: Context): AppContainer {
            val appCtx = context.applicationContext
            val current = instance
            if (current != null && cachedContext === appCtx) {
                return current
            }
            return synchronized(lock) {
                val existing = instance
                if (existing != null && cachedContext === appCtx) {
                    existing
                } else {
                    AppContainer(appCtx).also {
                        cachedContext = appCtx
                        instance = it
                    }
                }
            }
        }
    }
}
