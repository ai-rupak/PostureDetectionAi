plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    id("kotlin-parcelize")
}

android {
    namespace = "com.example.posedetection"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.posedetection"
        minSdk = 26  // Changed to 26 to support adaptive icons
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=kotlin.RequiresOptIn",
            "-Xjvm-default=all"
        )
    }

    buildFeatures {
        viewBinding = true
        mlModelBinding = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/DEPENDENCIES",
                "/META-INF/LICENSE",
                "/META-INF/LICENSE.txt",
                "/META-INF/license.txt",
                "/META-INF/NOTICE",
                "/META-INF/NOTICE.txt",
                "/META-INF/notice.txt",
                "/META-INF/ASL2.0",
                "/META-INF/*.kotlin_module"
            )
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.coordinatorlayout)

    // Lifecycle & ViewModel (using bundle)
    implementation(libs.bundles.lifecycle)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)

    // CameraX (using bundle)
    implementation(libs.bundles.camerax)

    // ML Kit Pose Detection (using bundle)
    implementation(libs.bundles.mlkit)

    // TensorFlow Lite (using bundle)
    implementation(libs.bundles.tensorflow)

    // Room Database (using bundle)
    implementation(libs.bundles.room)
    ksp(libs.androidx.room.compiler)

    // Encrypted SharedPreferences
    implementation(libs.androidx.security.crypto)

    // Coroutines (using bundle)
    implementation(libs.bundles.coroutines)

    // Gson for JSON parsing
    implementation(libs.gson)

    // Timber for logging
    implementation(libs.timber)

    // UI Components (using bundle)
    implementation(libs.bundles.ui.components)

    // Testing (using bundles)
    testImplementation(libs.bundles.testing)
    androidTestImplementation(libs.bundles.android.testing)
}
