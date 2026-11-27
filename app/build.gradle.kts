plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.theodoidiennuoc"
    compileSdk {
        version = release(35)
    }

    defaultConfig {
        applicationId = "com.example.theodoidiennuoc"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
}
