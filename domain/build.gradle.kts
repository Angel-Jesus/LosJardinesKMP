plugins {
    id("losjardines.kmp.library")
    id("losjardines.kmp.test")
}

kotlin {
    sourceSets {
        val desktopMain by getting

        androidMain.dependencies {
            // Koin
            implementation(libs.koin.android)
        }

        commonMain.dependencies {
            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            // Koin
            implementation(libs.koin.core)
            // Core
            implementation(project(":core:core-common"))
        }

        desktopMain.dependencies {
            // Coroutines
            implementation(libs.kotlinx.coroutines.swing)
        }

        val androidUnitTest by getting {
            dependencies {
                implementation(libs.junit)
                // Dobles de prueba compartidos
                implementation(project(":core:core-testing"))
            }
        }
    }
}

android {
    namespace = "com.pe.losjardines.domain"
}
