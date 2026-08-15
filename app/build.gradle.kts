plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("kotlin-parcelize")
}

android {
    namespace = "com.smartai.assistant"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.smartai.assistant"
        minSdk = 24
        targetSdk = 35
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    // ──────────────────────────────────────────────
    // 1. AndroidX Core & Lifecycle
    // ──────────────────────────────────────────────
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    // activity-ktx -> Activity.viewModels{} delegate (dipakai ListActivity, lihat ListViewModelFactory)
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")

    // ──────────────────────────────────────────────
    // 2. Material Design 3
    // ──────────────────────────────────────────────
    implementation("com.google.android.material:material:1.12.0")

    // ──────────────────────────────────────────────
    // 3. ConstraintLayout & RecyclerView
    // ──────────────────────────────────────────────
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")

    // ──────────────────────────────────────────────
    // 3b. Loader (AsyncTaskLoader + LoaderManager)
    // ──────────────────────────────────────────────
    // Dipakai materi background task klasik: androidx.loader.content.AsyncTaskLoader
    // (lihat com.smartai.assistant.task.HistoryAsyncTaskLoader). Sudah deprecated sejak
    // API 30 — pada kode produksi gunakan ViewModel + Coroutine/Flow.
    implementation("androidx.loader:loader:1.1.0")

    // ──────────────────────────────────────────────
    // 4. Jetpack Navigation
    // ──────────────────────────────────────────────
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.9")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.9")

    // ──────────────────────────────────────────────
    // 5. Room Database
    // ──────────────────────────────────────────────
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // ──────────────────────────────────────────────
    // 6. Retrofit2 + OkHttp + Gson Converter
    // ──────────────────────────────────────────────
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.google.code.gson:gson:2.11.0")

    // ──────────────────────────────────────────────
    // 7. Glide (Image Loading)
    // ──────────────────────────────────────────────
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    // ──────────────────────────────────────────────
    // 8. Kotlin Coroutines
    // ──────────────────────────────────────────────
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // ──────────────────────────────────────────────
    // 9. Timber (Logging)
    // ──────────────────────────────────────────────
    implementation("com.jakewharton.timber:timber:5.0.1")

    // ──────────────────────────────────────────────
    // 10. Testing
    // ──────────────────────────────────────────────
    // Unit Tests
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.4.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")

    // Android Instrumented Tests
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
}
