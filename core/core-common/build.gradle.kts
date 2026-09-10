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
        commonMain.dependencies {
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            // Date Time
            implementation(libs.kotlinx.datetime)
        }
    }
}

android {
    namespace = "com.pe.losjardines.core.coreCommon"
}
