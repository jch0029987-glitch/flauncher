plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // This is the essential fix for the "Mutation" error
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" 
}

android {
    namespace = "com.jeremy.flauncher2"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.jeremy.flauncher2"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // We replace the "libs.xxx" with direct strings so it doesn't fail on Line 1
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.tv:tv-foundation:1.0.0-alpha11")
    implementation("androidx.tv:tv-material:1.0.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    // Painter for TV icons
    implementation("com.google.accompanist:accompanist-drawablepainter:0.34.0")

    // Core Compose libraries
    implementation("androidx.compose.ui:ui:1.6.0")
    implementation("androidx.compose.material3:material3:1.2.0")
    implementation("androidx.compose.ui:ui-tooling-preview:1.6.0")
}
