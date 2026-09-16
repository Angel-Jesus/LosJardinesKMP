import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.nativeCocoapods)
    alias(libs.plugins.buildkonfig)
    alias(libs.plugins.google.services)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    cocoapods {
        summary = "Módulo compartido para iOS"
        homepage = "https://tuprojecto.dev"
        version = "1.0"
        ios.deploymentTarget = "15.4"
        podfile = project.file("../iosApp/Podfile")

        framework {
            baseName = "composeApp"
            isStatic = true
        }
    }

    
    jvm("desktop")
    
    sourceSets {
        val desktopMain by getting
        
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            // Koin
            implementation(libs.koin.android)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.materialIconsExtended)
            implementation(compose.components.resources)
            implementation(libs.androidx.lifecycle.viewmodel.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            // Koin
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            // Coroutines
            implementation(libs.kotlinx.coroutines.core)
            // Library Navigation
            implementation(libs.jetbrains.compose.navigation)
            // Firebase Auth
            implementation(libs.gitlive.firebase.auth.common)
            // Firestore
            implementation(libs.gitlive.firebase.firestore.common)
            //Domain
            implementation(project(":domain"))
            // Feature Login UI
            implementation(project(":feature:ui"))
            // Data: publica su propia lista de modulos de Koin, incluida la infraestructura
            implementation(project(":feature:data"))
            // Core
            implementation(project(":core:core-ui"))
            implementation(project(":core:core-common"))
        }

        iosMain.dependencies {

        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            // Coroutines
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

android {
    namespace = "com.pe.losjardines"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.pe.losjardines"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    // Clave de subida a Play Store. Los datos viven en `keystore.properties` (fuera de git);
    // si el archivo no existe, el release se genera sin firmar.
    val keystoreProperties = Properties().apply {
        val file = rootProject.file("keystore.properties")
        if (file.exists()) file.inputStream().use { load(it) }
    }

    signingConfigs {
        if (keystoreProperties.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        getByName("release") {
            // R8: reduce, optimiza y ofusca el código; también elimina recursos no usados.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

compose.desktop {
    application {
        mainClass = "com.pe.losjardines.MainKt"

        // ProGuard viene activo en los builds release y elimina clases que Firebase, Koin y la
        // serialización cargan por reflexión: el ejecutable compila pero falla al abrirse.
        buildTypes.release.proguard {
            isEnabled.set(false)
        }

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb)
            // Nombre visible del programa instalado (LosJardines.exe, carpeta y acceso directo).
            packageName = "LosJardines"
            // En Windows debe tener el formato MAYOR.MENOR.BUILD, con MAYOR mayor que 0.
            packageVersion = "1.0.0"
            description = "Registro de huéspedes y reservas de Los Jardines"
            vendor = "Los Jardines"

            // Módulos del JDK que se empaquetan con la app (obtenidos con `suggestRuntimeModules`).
            // Si falta alguno, la app funciona desde el IDE pero falla ya instalada.
            // `jdk.crypto.ec` no lo detecta la herramienta, pero sin él fallan las conexiones TLS
            // con los servidores de Google en JDK 17/21.
            modules(
                "java.compiler",
                "java.instrument",
                "java.management",
                "java.naming",
                "java.sql",
                "jdk.unsupported",
                "jdk.crypto.ec"
            )

            windows {
                menuGroup = "Los Jardines"
                shortcut = true
                dirChooser = true
                // Instala en la cuenta del usuario, sin pedir permisos de administrador.
                perUserInstall = true
                // No cambiar: Windows lo usa para reconocer una versión nueva como actualización
                // de la instalada en lugar de instalarla en paralelo.
                upgradeUuid = "3BBF4451-DB4A-4215-87A3-9404A18E8A78"
            }

            macOS {
                bundleID = "com.pe.losjardines"
            }
        }
    }
}

buildkonfig {
    packageName = "com.pe.losjardines"

    val localProperties = Properties().apply {
        val propsFile = rootProject.file("local.properties")
        if(propsFile.exists()) load(propsFile.inputStream())
    }

    defaultConfigs {
        // Firebase Config
        buildConfigField(
            com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING,
            "PROJECT_ID",
            localProperties["PROJECT_ID"]?.toString() ?: ""
        )

        buildConfigField(
            com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING,
            "APPLICATION_ID",
            localProperties["APPLICATION_ID"]?.toString() ?: ""
        )

        buildConfigField(
            com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING,
            "API_KEY",
            localProperties["API_KEY"]?.toString() ?: ""
        )

    }
}
