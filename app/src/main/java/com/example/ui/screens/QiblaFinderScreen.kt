package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.CoreUtils
import com.example.data.prayer.rememberLocationCoordinator
import com.example.data.qibla.rememberQiblaCompassState
import com.example.localization.StringKey
import com.example.localization.resolve
import com.example.state.AppState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun QiblaFinderScreen(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val lang = appState.language
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    val effectiveCityName = appState.userCityName.ifBlank {
        StringKey.DEFAULT_CITY_CASABLANCA.resolve(lang)
    }

    val hasCameraHardware = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var isArMode by remember { mutableStateOf(false) }
    var arPermissionDenied by remember { mutableStateOf(false) }
    var showCameraUnavailableNotice by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted && hasCameraHardware) {
            arPermissionDenied = false
            isArMode = true
        } else {
            arPermissionDenied = !granted
            isArMode = false
        }
    }

    val compass by rememberQiblaCompassState(
        latitude = appState.userLatitude,
        longitude = appState.userLongitude,
        isUprightMode = isArMode
    )

    var showCityPicker by remember { mutableStateOf(false) }
    var wasAligned by remember { mutableStateOf(false) }
    val locationCoordinator = rememberLocationCoordinator(
        appState = appState,
        onNoSignalFallback = { showCityPicker = true }
    )

    LaunchedEffect(compass.isAligned) {
        if (compass.isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = compass.isAligned
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
                .testTag("qibla_finder_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QiblaLocationStripCard(
                cityName = effectiveCityName,
                latitude = appState.userLatitude,
                longitude = appState.userLongitude,
                isGpsLocation = appState.isGpsLocation,
                isDetecting = locationCoordinator.isDetecting,
                language = lang,
                onDetectGps = { locationCoordinator.requestDetectLocation() },
                onOpenCityPicker = { showCityPicker = true }
            )

            QiblaAlignmentBanner(
                compass = compass,
                language = lang
            )

            if (!isArMode && compass.hasSensor && !compass.isDeviceFlat) {
                QiblaTiltWarningCard(language = lang)
            }

            if (compass.hasSensor && compass.sensorAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                QiblaFigure8CalibrationBanner(language = lang)
            }

            QiblaModeToggleAndNotices(
                isArMode = isArMode,
                showCameraUnavailableNotice = showCameraUnavailableNotice,
                showArPermissionPrompt = arPermissionDenied && !hasCameraPermission,
                language = lang,
                onSelectCompassMode = {
                    isArMode = false
                    showCameraUnavailableNotice = false
                },
                onSelectArMode = {
                    if (isArMode) {
                        isArMode = false
                    } else if (!hasCameraHardware) {
                        showCameraUnavailableNotice = true
                        isArMode = false
                    } else if (!hasCameraPermission) {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    } else {
                        arPermissionDenied = false
                        showCameraUnavailableNotice = false
                        isArMode = true
                    }
                },
                onRetryCameraPermission = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            )

            if (isArMode && hasCameraHardware && hasCameraPermission) {
                ArQiblaCameraViewport(
                    compass = compass,
                    language = lang,
                    onCameraUnavailable = {
                        isArMode = false
                        showCameraUnavailableNotice = true
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                FullQiblaCompassDial(
                    compass = compass,
                    language = lang,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryMiniCard(
                    label = StringKey.QIBLA_DEGREES_LABEL.resolve(lang),
                    value = "${String.format(Locale.US, "%.1f°", compass.qiblaBearingDeg)} ${compass.cardinalLabel}",
                    modifier = Modifier.weight(1f)
                )
                TelemetryMiniCard(
                    label = StringKey.DISTANCE_TO_MECCA.resolve(lang),
                    value = "${compass.distanceToMeccaKm.roundToInt()} ${StringKey.KM_UNIT.resolve(lang)}",
                    modifier = Modifier.weight(1f)
                )
                TelemetryMiniCard(
                    label = StringKey.QIBLA_MAGNETIC_DECLINATION.resolve(lang),
                    value = String.format(Locale.US, "%+.1f°", compass.declinationDeg),
                    modifier = Modifier.weight(1f)
                )
            }

            if (!compass.hasSensor || compass.sensorAccuracy > SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                QiblaSensorNoticeCard(
                    hasSensor = compass.hasSensor,
                    sensorAccuracy = compass.sensorAccuracy,
                    language = lang
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showCityPicker) {
        CityPickerBottomSheet(
            language = lang,
            isDetectingGps = locationCoordinator.isDetecting,
            onRequestGps = { locationCoordinator.requestDetectLocation() },
            onCitySelected = { chosen ->
                val fullLabel = CoreUtils.joinLocalized(lang, listOf(chosen.name, chosen.subtitle))
                appState.setUserLocation(
                    latitude = chosen.latitude,
                    longitude = chosen.longitude,
                    cityName = fullLabel,
                    isGps = false,
                    recommendedMethodId = chosen.recommendedMethodId
                )
                appState.setUserTimeZoneId(chosen.timeZoneId)
            },
            onDismiss = { showCityPicker = false }
        )
    }
}
