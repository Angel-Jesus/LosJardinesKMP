plugins {
    id("losjardines.kmp.library")
    id("losjardines.kmp.compose")
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            // Preview en Android Studio
            implementation(libs.androidx.compose.ui.tooling.preview)
            implementation(libs.androidx.compose.ui.tooling)
        }

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.materialIconsExtended)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            // Date time
            implementation(libs.kotlinx.datetime)
            implementation(project(":core:core-common"))
        }
    }
}

android {
    namespace = "com.pe.losjardines.core.coreUi"
}
