plugins {
    id("losjardines.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            // Los dobles implementan los puertos del dominio, por eso se exponen
            api(project(":domain"))
            api(project(":core:core-common"))
        }
    }
}

android {
    namespace = "com.pe.losjardines.core.coreTesting"
}
