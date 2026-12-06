package com.example.notifications

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.localization.AppLanguage
import com.example.localization.StringKey
import com.example.localization.resolve
import java.util.Locale

object BatteryOptimizationHelper {

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return try {
            pm.isIgnoringBatteryOptimizations(context.packageName)
        } catch (_: Exception) {
            true
        }
    }

    @SuppressLint("BatteryLife")
    fun buildBatteryOptimizationIntent(context: Context): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            if (direct.resolveActivity(context.packageManager) != null) {
                return direct
            }
            return Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    fun openBatteryOptimizationSettings(context: Context): Boolean {
        return try {
            context.startActivity(buildBatteryOptimizationIntent(context))
            true
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                )
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun getOemAutoStartTip(
        language: AppLanguage,
        manufacturer: String = Build.MANUFACTURER.orEmpty()
    ): String {
        val brand = manufacturer.lowercase(Locale.ROOT)
        return when {
            "xiaomi" in brand || "redmi" in brand || "poco" in brand -> when (language) {
                AppLanguage.ARABIC -> "أجهزة شاومي (MIUI/HyperOS): فعّل «التشغيل التلقائي» (Autostart) واختر «بلا قيود» في إعدادات البطارية."
                AppLanguage.ENGLISH -> "Xiaomi / Redmi / POCO: Enable Autostart and set Battery Saver to 'No restrictions'."
                AppLanguage.FRENCH -> "Xiaomi / Redmi / POCO : Activez le démarrage automatique et réglez la batterie sur « Aucune restriction »."
            }
            "samsung" in brand -> when (language) {
                AppLanguage.ARABIC -> "أجهزة سامسونج (One UI): أضف «نور» إلى قائمة «التطبيقات التي لا تدخل في وضع السكون أبداً» (Never sleeping apps)."
                AppLanguage.ENGLISH -> "Samsung (One UI): Set Battery to 'Unrestricted' and add Nour to 'Never sleeping apps'."
                AppLanguage.FRENCH -> "Samsung (One UI) : Réglez la batterie sur « Non restreinte » et ajoutez Nour aux applications jamais en veille."
            }
            "huawei" in brand || "honor" in brand -> when (language) {
                AppLanguage.ARABIC -> "أجهزة هواوي وهونر: انتقل إلى مدير البطارية > تشغيل التطبيقات واجعل الإدارة «يدوية»."
                AppLanguage.ENGLISH -> "Huawei / Honor: Under Battery > App launch, switch Nour to 'Manage manually'."
                AppLanguage.FRENCH -> "Huawei / Honor : Dans Batterie > Lancement d'applications, activez la gestion manuelle."
            }
            "oppo" in brand || "realme" in brand || "oneplus" in brand -> when (language) {
                AppLanguage.ARABIC -> "أجهزة أوبو وون بلس وريلمي: اسمح بالتشغيل في الخلفية والتشغيل التلقائي من معلومات التطبيق."
                AppLanguage.ENGLISH -> "OPPO / OnePlus / Realme: Allow 'Auto-launch' and 'Allow background activity' in App Info."
                AppLanguage.FRENCH -> "OPPO / OnePlus / Realme : Autorisez le lancement automatique et l'activité en arrière-plan."
            }
            "vivo" in brand -> when (language) {
                AppLanguage.ARABIC -> "أجهزة فيفو: فعّل «استهلاك الطاقة العالي في الخلفية» لضمان عمل منبه الأذان."
                AppLanguage.ENGLISH -> "Vivo: Enable 'Allow high background power consumption' in Battery settings."
                AppLanguage.FRENCH -> "Vivo : Autorisez l'exécution en arrière-plan à consommation élevée."
            }
            else -> when (language) {
                AppLanguage.ARABIC -> "تأكد من ضبط وضع البطارية للتطبيق على «غير مقيد» (Unrestricted) لضمان دقة تنبيهات الأذان."
                AppLanguage.ENGLISH -> "Set battery usage to 'Unrestricted' in App Info so Adhan alarms never miss a prayer."
                AppLanguage.FRENCH -> "Réglez l'utilisation de la batterie sur « Non restreinte » pour garantir les alertes d'Adhan."
            }
        }
    }
}

@Composable
fun BatteryOptimizationDialog(
    language: AppLanguage,
    manufacturerTip: String,
    onDismiss: () -> Unit,
    onConfirmOpenSettings: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = StringKey.BATTERY_OPT_DIALOG_TITLE.resolve(language))
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = "${StringKey.BATTERY_OPT_DIALOG_BODY.resolve(language)}\n\n$manufacturerTip"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmOpenSettings,
                modifier = Modifier.testTag("battery_opt_confirm_btn")
            ) {
                Text(text = StringKey.BATTERY_OPT_CONFIRM.resolve(language))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("battery_opt_cancel_btn")
            ) {
                Text(text = StringKey.CANCEL_ACTION.resolve(language))
            }
        }
    )
}
