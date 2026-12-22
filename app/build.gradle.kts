plugins {
    id("com.android.application")
}

android {
    namespace = "fr.adrien.marches"
    compileSdk = 35

    defaultConfig {
        applicationId = "fr.adrien.marches"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation("androidx.work:work-runtime:2.10.0")
}
