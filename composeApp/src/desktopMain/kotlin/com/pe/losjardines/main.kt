package com.pe.losjardines

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.google.firebase.FirebasePlatform
import com.pe.losjardines.BuildKonfig.API_KEY
import com.pe.losjardines.BuildKonfig.APPLICATION_ID
import com.pe.losjardines.BuildKonfig.PROJECT_ID
import dev.gitlive.firebase.FirebaseOptions
import com.pe.losjardines.di.initKoinModularization
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize
import java.awt.Dimension
private val WindowMinSize = DpSize(1000.dp, 600.dp)


fun main() {
    FirebasePlatform.initializeFirebasePlatform(FileFirebasePlatform())

    val options = FirebaseOptions(
        projectId = PROJECT_ID,
        applicationId = APPLICATION_ID,
        apiKey = API_KEY
    )

    Firebase.initialize(Application(), options)

    initKoinModularization()

    application { AppWindow() }
}

@Composable
private fun ApplicationScope.AppWindow() {
    val windowState = rememberWindowState(size = WindowMinSize)

    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        alwaysOnTop = true,
        title = "LosJardinesKMP",
    ) {
        LaunchedEffect(Unit) {
            window.minimumSize = Dimension(
                WindowMinSize.width.value.toInt(),
                WindowMinSize.height.value.toInt()
            )
            window.background = java.awt.Color.WHITE
            window.contentPane.background = java.awt.Color.WHITE
        }

        App()
    }
}