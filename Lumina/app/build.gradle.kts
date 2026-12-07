plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.eyagassab.lumina"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.eyagassab.lumina"
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        val apiBaseUrl = (project.findProperty("LUMINA_BASE_URL") as String?) ?: "http://10.0.2.2:8000/"
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.viewpager2)

    // Réseau (Retrofit + Gson)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)

    // Base de données locale (Room - Java)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // Synchronisation en arrière-plan (WorkManager - Java)
    implementation(libs.work.runtime)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}