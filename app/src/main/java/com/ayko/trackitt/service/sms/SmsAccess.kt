package com.ayko.trackitt.service.sms

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/** What to tell someone whose SMS access request came back denied. */
enum class SmsAccessHelp {
    /**
     * Android 15 and later block SMS access for apps installed from a file (a WhatsApp download,
     * a browser download, a file manager) until "Allow restricted settings" is turned on in App info.
     */
    RESTRICTED_SETTINGS,

    /** Android stopped asking, so SMS access can only be turned on in App info. */
    APP_SETTINGS,
}

object SmsAccess {
    val PERMISSIONS = arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)

    fun isGranted(context: Context): Boolean = PERMISSIONS.all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Call after a request for [PERMISSIONS] comes back. Returns null when it was granted, or when
     * Android will simply ask again next time.
     */
    fun helpAfterDenial(context: Context): SmsAccessHelp? {
        if (isGranted(context)) return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM && installedFromFile(context)) {
            return SmsAccessHelp.RESTRICTED_SETTINGS
        }
        val activity = context.findActivity() ?: return SmsAccessHelp.APP_SETTINGS
        val willAskAgain = PERMISSIONS.any { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }
        return if (willAskAgain) null else SmsAccessHelp.APP_SETTINGS
    }

    fun openAppInfo(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** True when the APK was opened from a file rather than installed by an app store or adb. */
    private fun installedFromFile(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        val source = runCatching {
            context.packageManager.getInstallSourceInfo(context.packageName).packageSource
        }.getOrNull() ?: return false
        return source == PackageInstaller.PACKAGE_SOURCE_LOCAL_FILE ||
            source == PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
