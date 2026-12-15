plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "fw.masterploit.localai"
    compileSdk = 35
    defaultConfig {
        applicationId = "fw.masterploit.localai"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
