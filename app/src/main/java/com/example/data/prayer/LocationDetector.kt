package com.example.data.prayer

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.localization.AppLanguage
import com.example.state.AppState
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

enum class LocationPermissionState {
    GRANTED,
    RATIONALE_REQUIRED,
    DENIED_PERMANENTLY,
    NOT_REQUESTED
}

object PlayServicesLocationHelper {

    fun hasFineLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = hasFineLocationPermission(context)
        return coarse || fine
    }

    fun findActivity(context: Context): Activity? {
        var current = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            // Ignore if settings activity cannot be resolved in headless test contexts
        }
    }

    /**
     * Retrieves coordinates primarily through Google Play Services FusedLocationProviderClient
     * (balanced power/coarse accuracy), with automatic fallback to Fused lastLocation and native
     * Android LocationManager if GMS is unavailable.
     */
    @SuppressLint("MissingPermission")
    suspend fun fetchCoordinates(context: Context): Location? = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) return@withContext null

        val fusedClient: FusedLocationProviderClient? = try {
            LocationServices.getFusedLocationProviderClient(context.applicationContext)
        } catch (_: Exception) {
            null
        }

        if (fusedClient != null) {
            val freshFused = awaitFusedCurrentLocation(fusedClient)
            if (freshFused != null) return@withContext freshFused

            val lastFused = awaitTaskOrNull(fusedClient.lastLocation, timeoutMs = 2500L)
            if (lastFused != null) return@withContext lastFused
        }

        fetchViaPlatformLocationManager(context)
    }

    @SuppressLint("MissingPermission")
    private suspend fun awaitFusedCurrentLocation(
        fusedClient: FusedLocationProviderClient
    ): Location? {
        val cts = CancellationTokenSource()
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setMaxUpdateAgeMillis(60_000L)
            .setDurationMillis(4_500L)
            .build()

        return try {
            withTimeoutOrNull(5_000L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    cont.invokeOnCancellation { cts.cancel() }
                    try {
                        fusedClient.getCurrentLocation(request, cts.token)
                            .addOnSuccessListener { loc ->
                                if (cont.isActive) cont.resume(loc)
                            }
                            .addOnFailureListener {
                                if (cont.isActive) cont.resume(null)
                            }
                            .addOnCanceledListener {
                                if (cont.isActive) cont.resume(null)
                            }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } finally {
            cts.cancel()
        }
    }

    private suspend fun <T> awaitTaskOrNull(task: Task<T>, timeoutMs: Long): T? {
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine<T?> { cont ->
                try {
                    task.addOnSuccessListener { result ->
                        if (cont.isActive) cont.resume(result)
                    }.addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }.addOnCanceledListener {
                        if (cont.isActive) cont.resume(null)
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchViaPlatformLocationManager(context: Context): Location? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val candidateProviders = buildList {
            add(LocationManager.NETWORK_PROVIDER)
            if (hasFineLocationPermission(context)) {
                add(LocationManager.GPS_PROVIDER)
            }
            add(LocationManager.PASSIVE_PROVIDER)
        }
        val providers = candidateProviders.filter { provider ->
            try {
                locationManager.isProviderEnabled(provider)
            } catch (_: Exception) {
                false
            }
        }

        for (provider in providers) {
            val loc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                withTimeoutOrNull(3500L) {
                    suspendCancellableCoroutine<Location?> { cont ->
                        val cancellationSignal = CancellationSignal()
                        cont.invokeOnCancellation { cancellationSignal.cancel() }
                        try {
                            locationManager.getCurrentLocation(
                                provider,
                                cancellationSignal,
                                context.mainExecutor
                            ) { res ->
                                if (cont.isActive) cont.resume(res)
                            }
                        } catch (_: Exception) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
            } else {
                withTimeoutOrNull(3500L) {
                    suspendCancellableCoroutine<Location?> { cont ->
                        val listener = object : LocationListener {
                            override fun onLocationChanged(loc: Location) {
                                locationManager.removeUpdates(this)
                                if (cont.isActive) cont.resume(loc)
                            }
                            @Deprecated("Deprecated in API 29")
                            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                            override fun onProviderEnabled(provider: String) {}
                            override fun onProviderDisabled(provider: String) {}
                        }
                        try {
                            @Suppress("DEPRECATION")
                            locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                            cont.invokeOnCancellation { locationManager.removeUpdates(listener) }
                        } catch (_: Exception) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                }
            }
            if (loc != null) return loc
        }

        return candidateProviders.mapNotNull { provider ->
            try {
                locationManager.getLastKnownLocation(provider)
            } catch (_: Exception) {
                null
            }
        }.maxByOrNull { it.time }
    }
}

@Stable
class LocationCoordinator(
    private val context: Context,
    private val appState: AppState,
    private val scope: CoroutineScope,
    private val onLaunchPermissionRequest: () -> Unit,
    private val onNoSignalFallback: () -> Unit
) {
    var isDetecting by mutableStateOf(false)
        internal set

    var permissionState by mutableStateOf(
        if (PlayServicesLocationHelper.hasLocationPermission(context)) {
            LocationPermissionState.GRANTED
        } else {
            LocationPermissionState.NOT_REQUESTED
        }
    )
        internal set

    fun requestDetectLocation() {
        if (PlayServicesLocationHelper.hasLocationPermission(context)) {
            permissionState = LocationPermissionState.GRANTED
            runDetection()
        } else {
            val activity = PlayServicesLocationHelper.findActivity(context)
            val shouldShowRationale = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            if (shouldShowRationale) {
                permissionState = LocationPermissionState.RATIONALE_REQUIRED
            }
            onLaunchPermissionRequest()
        }
    }

    fun autoDetectIfPermitted() {
        if (PlayServicesLocationHelper.hasLocationPermission(context)) {
            permissionState = LocationPermissionState.GRANTED
            if (!appState.hasUserSetLocation && !appState.isManualLocationMode && !isDetecting) {
                runDetection()
            }
        }
    }

    internal fun onPermissionResult(granted: Boolean, language: AppLanguage) {
        if (granted || PlayServicesLocationHelper.hasLocationPermission(context)) {
            permissionState = LocationPermissionState.GRANTED
            runDetection(languageOverride = language)
        } else {
            val activity = PlayServicesLocationHelper.findActivity(context)
            val canAskAgain = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            permissionState = if (canAskAgain) {
                LocationPermissionState.RATIONALE_REQUIRED
            } else {
                LocationPermissionState.DENIED_PERMANENTLY
            }
        }
    }

    private fun runDetection(languageOverride: AppLanguage = appState.language) {
        if (isDetecting) return
        scope.launch {
            isDetecting = true
            try {
                val detected = PrayerTimesRepository.detectCurrentLocation(context, languageOverride)
                if (detected != null) {
                    appState.setUserLocation(
                        latitude = detected.latitude,
                        longitude = detected.longitude,
                        cityName = detected.displayName,
                        isGps = true,
                        recommendedMethodId = detected.recommendedMethodId
                    )
                    appState.setUserTimeZoneId("")
                } else {
                    onNoSignalFallback()
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                onNoSignalFallback()
            } finally {
                isDetecting = false
            }
        }
    }

    fun openAppSettings() {
        PlayServicesLocationHelper.openAppSettings(context)
    }
}

@Composable
fun rememberLocationCoordinator(
    appState: AppState,
    onNoSignalFallback: () -> Unit
): LocationCoordinator {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestFallback by rememberUpdatedState(onNoSignalFallback)
    val coordinatorRef = remember { arrayOfNulls<LocationCoordinator>(1) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val anyGranted = results.values.any { it }
        coordinatorRef[0]?.onPermissionResult(anyGranted, appState.language)
    }

    val coordinator = remember(context, appState) {
        LocationCoordinator(
            context = context,
            appState = appState,
            scope = scope,
            onLaunchPermissionRequest = {
                launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onNoSignalFallback = { latestFallback() }
        )
    }
    coordinatorRef[0] = coordinator
    return coordinator
}
