plugins {
    id("com.android.application")
}

android {
    namespace = "dev.thegreat.greatsys"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.thegreat.greatsys"
        // 33+: a foreground service's notification stays hidden unless the app is granted POST_NOTIFICATIONS.
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
