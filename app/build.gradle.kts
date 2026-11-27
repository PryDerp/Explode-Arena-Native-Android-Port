plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "it.pryder.explodearena"
    compileSdk = 34

    defaultConfig {
        applicationId = "it.pryder.explodearena"
        minSdk = 24
        targetSdk = 34
        versionCode = 43
        versionName = "0.43"
    }
    buildTypes {
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    // i file audio devono restare non compressi per SoundPool/MediaPlayer
    androidResources { noCompress.addAll(listOf("wav", "ogg", "m4a")) }
}
