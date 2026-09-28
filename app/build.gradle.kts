plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    // TODO: The google-services plugin requires app/google-services.json from your
    // Firebase project (see README "Firebase setup"). It is applied below so Firebase
    // AI Logic can authenticate. If you have not added google-services.json yet, comment
    // out the next line to let the project sync, then restore it after adding the file.
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.anandgaur.mindmateassistant"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.anandgaur.mindmateassistant"
        // Min SDK 26 as required: Gemini Nano / ML Kit GenAI and modern APIs need a recent baseline.
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Core + lifecycle
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    // Hilt DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)
    // await() for Guava ListenableFuture (ML Kit GenAI)
    implementation(libs.kotlinx.coroutines.guava)

    // kotlinx.serialization JSON runtime (required transitively by firebase-ai's public API)
    implementation(libs.kotlinx.serialization.json)

    // Firebase AI Logic (Gemini 2.0 Flash, cloud). Version pinned in the catalog (not via BOM)
    // so it can never resolve to an empty version.
    implementation(libs.firebase.ai)

    // The BOM only versions the App Check artifacts below (firebase-ai stays pinned above).
    implementation(platform(libs.firebase.bom))
    // Firebase App Check — Firebase AI Logic requires an App Check token.
    // Debug build: DebugAppCheckProviderFactory (prints a debug token to Logcat to allowlist).
    // Release build: Play Integrity.
    implementation(libs.firebase.appcheck.debug)
    implementation(libs.firebase.appcheck.playintegrity)

    // ML Kit GenAI (Gemini Nano, on-device fallback)
    implementation(libs.mlkit.genai.summarization)
    implementation(libs.mlkit.genai.image.description)
    implementation(libs.mlkit.genai.proofreading)

    // WorkManager
    implementation(libs.androidx.work.runtime.ktx)

    // Coil image loading
    implementation(libs.coil.compose)

    // JSON
    implementation(libs.org.json)

    // Test
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.android)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
