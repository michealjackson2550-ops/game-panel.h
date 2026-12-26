plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "app.gamepanel"; compileSdk = 35
    defaultConfig { applicationId = "app.gamepanel"; minSdk = 31; targetSdk = 34; versionCode = 1; versionName = "1.0" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
