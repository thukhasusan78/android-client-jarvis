plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.tonystark.jarvis"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.tonystark.jarvis"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // ====================================================
    // 🛠️ JARVIS ARSENAL (LIBRARIES)
    // ====================================================

    // 1. BRAIN CONNECTION (Network)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")      // WebSocket & HTTP Client
    implementation("com.google.code.gson:gson:2.10.1")
    implementation(libs.appcompat)        // JSON Parsing (စကားပြန်)

    // 2. VISION (CameraX - Eyes)
    val cameraxVersion = "1.3.1"
    implementation("androidx.camera:camera-core:$cameraxVersion")
    implementation("androidx.camera:camera-camera2:$cameraxVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
    implementation("androidx.camera:camera-view:$cameraxVersion")

    // 3. VOICE & VIDEO BRIDGE (WebRTC)
    // WebRTC (Updated Source for 2025)
    implementation("io.github.webrtc-sdk:android:114.5735.02")      // Real-time Communication
    // Material Design 3 (UI ဒီဇိုင်းအတွက် မရှိမဖြစ်ပါ)
    implementation("com.google.android.material:material:1.12.0")

    // 4. MULTITASKING (Coroutines)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // 5. SECURITY (Encrypted Storage)
    implementation("androidx.security:security-crypto:1.1.0-alpha06") // Token သိမ်းဖို့

    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.multidex:multidex:2.0.1")
}