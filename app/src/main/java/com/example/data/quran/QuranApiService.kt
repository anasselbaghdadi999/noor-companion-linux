package com.example.data.quran

import com.example.di.AppContainer
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface QuranApiService {

    @GET("surah/{number}/editions/quran-uthmani,ar.muyassar")
    suspend fun getSurahWithTafsir(
        @Path("number") surahNumber: Int
    ): SurahEditionsResponse

    @GET("ayah/{number}/editions/quran-uthmani,ar.muyassar")
    suspend fun getAyahArabic(
        @Path("number") ayahNumber: Int
    ): AyahEditionsResponse

    @GET("ayah/{reference}/ar.muyassar")
    suspend fun getAyahTafsir(
        @Path("reference") reference: String
    ): SingleAyahTafsirResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/v1/"

        val moshi: Moshi
            get() = AppContainer.sharedMoshi

        private val okHttpClient: OkHttpClient by lazy {
            AppContainer.sharedOkHttpClient.newBuilder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
        }

        val instance: QuranApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(QuranApiService::class.java)
        }
    }
}
