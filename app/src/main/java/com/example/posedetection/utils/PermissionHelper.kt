package com.example.posedetection.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Helper class for handling runtime permissions in the application.
 * Provides utility methods for checking, requesting, and managing permissions.
 */
object PermissionHelper {

    /**
     * Required permissions for the app
     */
    object Permissions {
        const val CAMERA = Manifest.permission.CAMERA

        // Add more permissions as needed
        val REQUIRED_PERMISSIONS = arrayOf(
            CAMERA
        )
    }

    /**
     * Request codes for permission requests
     */
    object RequestCodes {
        const val CAMERA_PERMISSION = 100
        const val ALL_PERMISSIONS = 101
    }

    /**
     * Check if camera permission is granted
     */
    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Permissions.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Check if all required permissions are granted
     */
    fun hasAllRequiredPermissions(context: Context): Boolean {
        return Permissions.REQUIRED_PERMISSIONS.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    /**
     * Check if a specific permission is granted
     */
    fun hasPermission(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Request camera permission
     */
    fun requestCameraPermission(activity: Activity, requestCode: Int = RequestCodes.CAMERA_PERMISSION) {
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Permissions.CAMERA),
            requestCode
        )
    }

    /**
     * Request all required permissions
     */
    fun requestAllPermissions(activity: Activity, requestCode: Int = RequestCodes.ALL_PERMISSIONS) {
        ActivityCompat.requestPermissions(
            activity,
            Permissions.REQUIRED_PERMISSIONS,
            requestCode
        )
    }

    /**
     * Request specific permissions
     */
    fun requestPermissions(
        activity: Activity,
        permissions: Array<String>,
        requestCode: Int
    ) {
        ActivityCompat.requestPermissions(
            activity,
            permissions,
            requestCode
        )
    }

    /**
     * Check if should show permission rationale for camera
     */
    fun shouldShowCameraPermissionRationale(activity: Activity): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Permissions.CAMERA
        )
    }

    /**
     * Check if should show permission rationale for any permission
     */
    fun shouldShowPermissionRationale(activity: Activity, permission: String): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            permission
        )
    }

    /**
     * Check if should show rationale for any of the required permissions
     */
    fun shouldShowAnyPermissionRationale(activity: Activity): Boolean {
        return Permissions.REQUIRED_PERMISSIONS.any { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        }
    }

    /**
     * Handle permission request result
     */
    fun handlePermissionResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
        onGranted: () -> Unit,
        onDenied: (List<String>) -> Unit,
        onPermanentlyDenied: (List<String>) -> Unit = {}
    ) {
        if (grantResults.isEmpty()) {
            return
        }

        val deniedPermissions = mutableListOf<String>()
        val permanentlyDeniedPermissions = mutableListOf<String>()

        permissions.forEachIndexed { index, permission ->
            if (grantResults[index] != PackageManager.PERMISSION_GRANTED) {
                deniedPermissions.add(permission)
            }
        }

        if (deniedPermissions.isEmpty()) {
            onGranted()
        } else {
            onDenied(deniedPermissions)

            // Check for permanently denied permissions
            deniedPermissions.forEach { permission ->
                // Note: This check requires the activity context
                // permanentlyDeniedPermissions will be handled by the caller
            }
        }
    }

    /**
     * Check if permission is permanently denied
     */
    fun isPermissionPermanentlyDenied(activity: Activity, permission: String): Boolean {
        return !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission) &&
                !hasPermission(activity, permission)
    }

    /**
     * Get list of denied permissions
     */
    fun getDeniedPermissions(context: Context, permissions: Array<String>): List<String> {
        return permissions.filter { permission ->
            !hasPermission(context, permission)
        }
    }

    /**
     * Get list of permanently denied permissions
     */
    fun getPermanentlyDeniedPermissions(
        activity: Activity,
        permissions: Array<String>
    ): List<String> {
        return permissions.filter { permission ->
            isPermissionPermanentlyDenied(activity, permission)
        }
    }

    /**
     * Show permission rationale dialog
     */
    fun showPermissionRationaleDialog(
        activity: Activity,
        title: String = "Permission Required",
        message: String,
        positiveButtonText: String = "Grant Permission",
        negativeButtonText: String = "Cancel",
        onPositive: () -> Unit,
        onNegative: (() -> Unit)? = null
    ) {
        MaterialAlertDialogBuilder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(positiveButtonText) { dialog, _ ->
                dialog.dismiss()
                onPositive()
            }
            .setNegativeButton(negativeButtonText) { dialog, _ ->
                dialog.dismiss()
                onNegative?.invoke()
            }
            .setCancelable(false)
            .show()
    }

    /**
     * Show camera permission rationale dialog
     */
    fun showCameraPermissionRationaleDialog(
        activity: Activity,
        onPositive: () -> Unit,
        onNegative: (() -> Unit)? = null
    ) {
        showPermissionRationaleDialog(
            activity = activity,
            title = "Camera Permission Required",
            message = "This app needs camera access to detect your pose and provide real-time feedback. " +
                    "Without camera permission, the pose detection feature will not work.",
            positiveButtonText = "Grant Permission",
            negativeButtonText = "Not Now",
            onPositive = onPositive,
            onNegative = onNegative
        )
    }

    /**
     * Show settings dialog for permanently denied permissions
     */
    fun showPermissionSettingsDialog(
        activity: Activity,
        title: String = "Permission Required",
        message: String = "This permission is required for the app to function properly. " +
                "Please grant the permission in app settings.",
        positiveButtonText: String = "Open Settings",
        negativeButtonText: String = "Cancel"
    ) {
        MaterialAlertDialogBuilder(activity)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(positiveButtonText) { dialog, _ ->
                dialog.dismiss()
                openAppSettings(activity)
            }
            .setNegativeButton(negativeButtonText) { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    /**
     * Show camera permission settings dialog
     */
    fun showCameraPermissionSettingsDialog(activity: Activity) {
        showPermissionSettingsDialog(
            activity = activity,
            title = "Camera Permission Denied",
            message = "Camera permission is permanently denied. Please enable it in app settings to use pose detection features.",
            positiveButtonText = "Open Settings",
            negativeButtonText = "Cancel"
        )
    }

    /**
     * Open app settings page
     */
    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }

    /**
     * Get permission name in readable format
     */
    fun getPermissionName(permission: String): String {
        return when (permission) {
            Manifest.permission.CAMERA -> "Camera"
            Manifest.permission.WRITE_EXTERNAL_STORAGE -> "Storage"
            Manifest.permission.READ_EXTERNAL_STORAGE -> "Storage"
            Manifest.permission.RECORD_AUDIO -> "Microphone"
            Manifest.permission.ACCESS_FINE_LOCATION -> "Location"
            Manifest.permission.ACCESS_COARSE_LOCATION -> "Location"
            else -> permission.substringAfterLast(".")
        }
    }

    /**
     * Get permission description
     */
    fun getPermissionDescription(permission: String): String {
        return when (permission) {
            Manifest.permission.CAMERA ->
                "Required to capture video for pose detection and provide real-time feedback"
            Manifest.permission.WRITE_EXTERNAL_STORAGE ->
                "Required to save session data and progress"
            Manifest.permission.READ_EXTERNAL_STORAGE ->
                "Required to access saved session data"
            else -> "Required for app functionality"
        }
    }

    /**
     * Check if app can request permissions (not permanently denied)
     */
    fun canRequestPermissions(activity: Activity, permissions: Array<String>): Boolean {
        return permissions.any { permission ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission) ||
                    !hasPermission(activity, permission)
        }
    }

    /**
     * Permission state enum
     */
    enum class PermissionState {
        GRANTED,
        DENIED,
        PERMANENTLY_DENIED
    }

    /**
     * Get permission state
     */
    fun getPermissionState(activity: Activity, permission: String): PermissionState {
        return when {
            hasPermission(activity, permission) -> PermissionState.GRANTED
            shouldShowPermissionRationale(activity, permission) -> PermissionState.DENIED
            else -> PermissionState.PERMANENTLY_DENIED
        }
    }

    /**
     * Get camera permission state
     */
    fun getCameraPermissionState(activity: Activity): PermissionState {
        return getPermissionState(activity, Permissions.CAMERA)
    }

    /**
     * Handle permission state and execute appropriate action
     */
    fun handlePermissionState(
        activity: Activity,
        permission: String,
        onGranted: () -> Unit,
        onDenied: () -> Unit,
        onPermanentlyDenied: () -> Unit
    ) {
        when (getPermissionState(activity, permission)) {
            PermissionState.GRANTED -> onGranted()
            PermissionState.DENIED -> onDenied()
            PermissionState.PERMANENTLY_DENIED -> onPermanentlyDenied()
        }
    }

    /**
     * Request camera permission with proper handling
     */
    fun requestCameraPermissionWithHandling(
        activity: Activity,
        onGranted: () -> Unit,
        onShowRationale: (() -> Unit)? = null,
        onPermanentlyDenied: (() -> Unit)? = null
    ) {
        when (getCameraPermissionState(activity)) {
            PermissionState.GRANTED -> {
                onGranted()
            }
            PermissionState.DENIED -> {
                if (onShowRationale != null) {
                    showCameraPermissionRationaleDialog(
                        activity = activity,
                        onPositive = {
                            requestCameraPermission(activity)
                        },
                        onNegative = onShowRationale
                    )
                } else {
                    requestCameraPermission(activity)
                }
            }
            PermissionState.PERMANENTLY_DENIED -> {
                if (onPermanentlyDenied != null) {
                    showCameraPermissionSettingsDialog(activity)
                    onPermanentlyDenied()
                } else {
                    showCameraPermissionSettingsDialog(activity)
                }
            }
        }
    }

    /**
     * Check if running on Android M or higher (runtime permissions required)
     */
    fun isRuntimePermissionsRequired(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
    }

    /**
     * Simplified permission check that handles pre-M devices
     */
    fun checkPermission(context: Context, permission: String): Boolean {
        return if (isRuntimePermissionsRequired()) {
            hasPermission(context, permission)
        } else {
            true // Permissions granted at install time on pre-M devices
        }
    }
}

/**
 * Extension function for Activity to check camera permission
 */
fun Activity.hasCameraPermission(): Boolean {
    return PermissionHelper.hasCameraPermission(this)
}

/**
 * Extension function for Activity to request camera permission
 */
fun Activity.requestCameraPermission(requestCode: Int = PermissionHelper.RequestCodes.CAMERA_PERMISSION) {
    PermissionHelper.requestCameraPermission(this, requestCode)
}

/**
 * Extension function for Activity to show camera rationale
 */
fun Activity.shouldShowCameraRationale(): Boolean {
    return PermissionHelper.shouldShowCameraPermissionRationale(this)
}
