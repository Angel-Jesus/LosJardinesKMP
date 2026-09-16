plugins {
    id("losjardines.kmp.library")
    alias(libs.plugins.kotlinx.serialization)
}

kotlin {
    sourceSets {
        val desktopMain by getting

        androidMain.dependencies {
            // Koin
            implementation(libs.koin.android)
        }

        commonMain.dependencies {
            // Firebase Auth
            implementation(libs.gitlive.firebase.auth.common)
            // Firestore
            implementation(libs.gitlive.firebase.firestore.common)
            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            // Serialization
            implementation(libs.kotlinx.serialization.json)
            // Date Time
            implementation(libs.kotlinx.datetime)
            // Koin
            implementation(libs.koin.core)
            // Core
            implementation(project(":core:core-common"))
        }

        desktopMain.dependencies {
            // Coroutines
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

android {
    namespace = "com.pe.losjardines.core.coreNetwork"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}
