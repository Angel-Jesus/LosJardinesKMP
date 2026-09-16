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
            // Apache
            implementation(libs.apache.poi.ooxml)
        }

        commonMain.dependencies {
            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            // Koin: se expone porque este modulo publica la lista de modulos de datos
            api(libs.koin.core)
            // Core
            implementation(project(":core:core-common"))
            implementation(project(":core:core-network"))
            implementation(project(":core:core-database"))
            // domain
            implementation(project(":domain"))
        }

        desktopMain.dependencies {
            // Coroutines
            implementation(libs.kotlinx.coroutines.swing)
            // Apache
            implementation(libs.apache.poi.ooxml)
        }

        val androidUnitTest by getting {
            dependencies {
                implementation(libs.junit)
                // Apache POI: para releer y validar el .xlsx generado
                implementation(libs.apache.poi.ooxml)
                // Dobles de prueba compartidos
                implementation(project(":core:core-testing"))
            }
        }
    }
}

android {
    namespace = "com.pe.losjardines.feature.data"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}
