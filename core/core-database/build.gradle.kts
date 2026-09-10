plugins {
    id("losjardines.kmp.library")
    alias(libs.plugins.sqldelight)
}

kotlin {
    sourceSets {
        val desktopMain by getting

        androidMain.dependencies {
            // SQLDelight
            implementation(libs.sqldelight.android.driver)
            // Koin
            implementation(libs.koin.android)
        }

        commonMain.dependencies {
            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            // SQLDelight
            implementation(libs.sqldelight.coroutines.extensions)
            // Koin
            implementation(libs.koin.core)
        }

        iosMain.dependencies {
            // SQLDelight
            implementation(libs.sqldelight.ios.driver)
        }

        desktopMain.dependencies {
            // SQLDelight
            implementation(libs.sqldelight.desktop.driver)
        }
    }
}

android {
    namespace = "com.pe.losjardines.core.coreDatabase"
}

sqldelight {
    databases {
        create("Database") {
            packageName.set("com.pe.losjardines.cache")
            schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
            verifyMigrations.set(true)
            version = 1
        }
    }
}
