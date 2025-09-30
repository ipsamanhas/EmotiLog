plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.imanhas_emotilog"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.imanhas_emotilog"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    // ✅ needed for ActivityMainBinding, etc.
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.recyclerview:recyclerview:1.3.2")


    // ✅ we use GridLayout in activity_main.xml
    implementation("androidx.gridlayout:gridlayout:1.0.0")

    // ✅ for persistence (EmotionRepository with SharedPreferences + Gson)
    implementation("com.google.code.gson:gson:2.11.0")

    // ✅ we’ll use this in the History/Events list next
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
