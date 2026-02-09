package com.example.posedetection

import android.app.Application
import com.google.android.datatransport.BuildConfig
import timber.log.Timber

class PoseDetectionApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.d("PoseDetectionApplication initialized")
    }
}
