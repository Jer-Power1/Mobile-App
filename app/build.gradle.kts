plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "org.setu.movieapp"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "org.setu.movieapp"
        minSdk = 25
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // Android splash screen library
    implementation("androidx.core:core-splashscreen:1.0.1")

    implementation("com.jakewharton.timber:timber:5.0.1")

    // OpenStreetMap library for the cinema location picker
    implementation("org.osmdroid:osmdroid-android:6.1.20")

    // Gson library for saving and loading movie data
    implementation("com.google.code.gson:gson:2.13.2")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}