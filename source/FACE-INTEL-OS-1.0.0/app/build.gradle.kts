plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.faceintel.os"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.faceintel.os"
        minSdk = 24
        targetSdk = 35
        versionCode = 100
        versionName = "1.0.0"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
