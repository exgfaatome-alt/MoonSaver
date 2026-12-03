plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.moonsaver.app"
    compileSdk = 34

    // Valeurs injectées par GitHub Actions (voir .github/workflows/build.yml)
    val msRepo = (project.findProperty("msRepo") as String?) ?: ""
    val msVersionName = (project.findProperty("msVersionName") as String?) ?: "1.1.0"
    val msVersionCode = (project.findProperty("msVersionCode") as String?)?.toIntOrNull() ?: 2

    defaultConfig {
        applicationId = "com.moonsaver.app"
        minSdk = 26          // fonctionne sur Android 8 à 14, optimisé pour Android 10
        targetSdk = 34
        versionCode = msVersionCode
        versionName = msVersionName
        buildConfigField("String", "GITHUB_REPO", "\"$msRepo\"")
    }

    // Clé fixe : les APK construits par GitHub s'installent par-dessus les précédents.
    signingConfigs {
        create("moon") {
            storeFile = file("moonsaver.keystore")
            storePassword = "moonsaver"
            keyAlias = "moonsaver"
            keyPassword = "moonsaver"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("moon")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("moon")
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
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
