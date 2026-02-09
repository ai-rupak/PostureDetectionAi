package com.example.posedetection.di

import android.content.Context
import com.example.posedetection.data.local.EncryptedPreferences
import com.example.posedetection.data.local.PoseDatabase
import com.example.posedetection.ml.FeedbackEngine
import com.example.posedetection.ml.PoseDetector
import com.example.posedetection.ml.PoseEstimator
import com.example.posedetection.ml.PostureComparator
import com.example.posedetection.repository.PoseRepository
import com.example.posedetection.repository.PoseRepositoryImpl

object AppModule {

    fun provideDatabase(context: Context): PoseDatabase {
        return PoseDatabase.getDatabase(context)
    }

    fun providePoseRepository(context: Context): PoseRepository {
        val database = provideDatabase(context)
        return PoseRepositoryImpl(database.poseDao())
    }

    fun provideEncryptedPreferences(context: Context): EncryptedPreferences {
        return EncryptedPreferences(context)
    }

    fun providePoseDetector(useAccurateModel: Boolean = true): PoseDetector {
        return PoseDetector(useAccurateModel)
    }

    fun providePostureComparator(): PostureComparator {
        return PostureComparator()
    }

    fun provideFeedbackEngine(): FeedbackEngine {
        return FeedbackEngine()
    }

    fun providePoseEstimator(useAccurateModel: Boolean = true): PoseEstimator {
        return PoseEstimator(
            poseDetector = providePoseDetector(useAccurateModel),
            postureComparator = providePostureComparator(),
            feedbackEngine = provideFeedbackEngine()
        )
    }

    fun provideViewModelFactory(context: Context): ViewModelFactory {
        return ViewModelFactory(
            poseRepository = providePoseRepository(context),
            poseEstimator = providePoseEstimator(useAccurateModel = true),
            encryptedPreferences = provideEncryptedPreferences(context)
        )
    }
}
