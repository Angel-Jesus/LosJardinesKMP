plugins {
    id("losjardines.kmp.library")
}

kotlin {
    // El NetworkChecker de iOS usa SCNetworkReachability
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.all {
            linkerOpts("-framework", "SystemConfiguration")
        }
    }

    sourceSets {
        androidMain.dependencies {
            // Recordatorios: WorkManager programa la tarea y NotificationCompat la muestra
            implementation(libs.androidx.work.runtime)
            implementation(libs.androidx.core.ktx)
        }

        commonMain.dependencies {
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            // Date Time
            implementation(libs.kotlinx.datetime)
        }

        iosTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.pe.losjardines.core.coreCommon"
}

// Los tests de iOS usan la misma plantilla del reporte que se empaqueta en la app. simctl solo
// pasa al simulador las variables de entorno con el prefijo SIMCTL_CHILD_.
tasks.withType<org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest>().configureEach {
    environment(
        "SIMCTL_CHILD_LJ_REPORT_TEMPLATE",
        rootProject.file("iosApp/iosApp/reporte_mensual_v1.xlsx").absolutePath
    )
}
