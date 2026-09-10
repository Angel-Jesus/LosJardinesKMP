/**
 * Convencion de pruebas: unifica el reporte de los tests unitarios de Android.
 */
plugins {
    id("com.android.library")
}

android {
    testOptions {
        unitTests.all {
            it.testLogging {
                events("passed", "failed", "skipped")
                showStandardStreams = true
            }
        }
    }
}
