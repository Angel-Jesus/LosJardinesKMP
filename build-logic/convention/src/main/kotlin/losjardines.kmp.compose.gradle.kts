/**
 * Se aplica encima de `losjardines.kmp.library` en los modulos que declaran UI Compose.
 *
 * No fija `composeOptions.kotlinCompilerExtensionVersion`: desde Kotlin 2.0 la version del
 * compilador de Compose la gobierna el plugin `org.jetbrains.kotlin.plugin.compose`.
 */
plugins {
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}
