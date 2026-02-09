package com.example.posedetection.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.posedetection.data.model.CalibrationData
import com.google.gson.Gson

class EncryptedPreferences(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val gson = Gson()

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_CALIBRATION_DATA = "calibration_data"
        private const val KEY_SELECTED_POSE_ID = "selected_pose_id"
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_CAMERA_PERMISSION_REQUESTED = "camera_permission_requested"
    }

    var userId: String
        get() = sharedPreferences.getString(KEY_USER_ID, "") ?: ""
        set(value) = sharedPreferences.edit().putString(KEY_USER_ID, value).apply()

    var calibrationData: CalibrationData?
        get() {
            val json = sharedPreferences.getString(KEY_CALIBRATION_DATA, null)
            return json?.let { gson.fromJson(it, CalibrationData::class.java) }
        }
        set(value) {
            val json = value?.let { gson.toJson(it) }
            sharedPreferences.edit().putString(KEY_CALIBRATION_DATA, json).apply()
        }

    var selectedPoseId: String
        get() = sharedPreferences.getString(KEY_SELECTED_POSE_ID, "") ?: ""
        set(value) = sharedPreferences.edit().putString(KEY_SELECTED_POSE_ID, value).apply()

    var isFirstLaunch: Boolean
        get() = sharedPreferences.getBoolean(KEY_FIRST_LAUNCH, true)
        set(value) = sharedPreferences.edit().putBoolean(KEY_FIRST_LAUNCH, value).apply()

    var cameraPermissionRequested: Boolean
        get() = sharedPreferences.getBoolean(KEY_CAMERA_PERMISSION_REQUESTED, false)
        set(value) = sharedPreferences.edit().putBoolean(KEY_CAMERA_PERMISSION_REQUESTED, value).apply()

    fun clear() {
        sharedPreferences.edit().clear().apply()
    }
}
