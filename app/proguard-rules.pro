# Add project specific ProGuard rules here.
# Keep source file and line numbers for readable release crash traces.
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-renamesourcefileattribute SourceFile

# Kotlin reflection / metadata / coroutines
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.reflect.**
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Moshi & KotlinJsonAdapterFactory
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keep class com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory { *; }
-dontwarn com.squareup.moshi.**

# Retrofit 2 & OkHttp 4
-keepattributes Exceptions
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# App API services & Moshi DTOs
-keep class com.example.data.prayer.AladhanApiService { *; }
-keep class com.example.data.prayer.CityGeocodingService { *; }
-keep class com.example.data.quran.QuranApiService { *; }
-keep class com.example.data.prayer.*Response { *; }
-keep class com.example.data.prayer.*Data { *; }
-keep class com.example.data.prayer.*Map { *; }
-keep class com.example.data.prayer.*Meta { *; }
-keep class com.example.data.prayer.*Hijri { *; }
-keep class com.example.data.prayer.*Month { *; }
-keep class com.example.data.prayer.*Result { *; }
-keep class com.example.data.quran.Ayah { *; }
-keep class com.example.data.quran.CachedSurahPayload { *; }
-keep class com.example.data.quran.SurahEditionData { *; }
-keep class com.example.data.quran.ApiSurahAyah { *; }
-keep class com.example.data.quran.AyahEditionData { *; }
-keep class com.example.data.quran.AyahSurahMeta { *; }
-keep class com.example.data.quran.*Response { *; }
-keep class com.example.data.quran.*Data { *; }
-keep class com.example.data.quran.*Dto { *; }

# WorkManager Workers instantiated via reflection
-keep public class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep public class * extends androidx.work.CoroutineWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Media3 ExoPlayer & MediaSessionService
-keep class com.example.data.quran.QuranMediaService { *; }
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# CameraX
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# Android Manifest Components (Activities, Services, Receivers, Widgets)
-keep class com.example.MainActivity { *; }
-keep class com.example.notifications.AdhanLockScreenActivity { *; }
-keep class com.example.notifications.AdhanAudioService { *; }
-keep class com.example.notifications.PrayerAlarmReceiver { *; }
-keep class com.example.notifications.FridayReminderReceiver { *; }
-keep class com.example.notifications.PrayerBootAndTimeReceiver { *; }
-keep class com.example.data.quran.KhatmahReminderReceiver { *; }
-keep class com.example.widgets.PrayerWidgetRolloverReceiver { *; }
-keep public class * extends android.appwidget.AppWidgetProvider { *; }
