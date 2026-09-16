package com.pe.losjardines.presentation.login.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pe.losjardines.components.buttom.ButtonAJ
import com.pe.losjardines.components.dialog.ResultDialog
import com.pe.losjardines.components.loading.LoadingAJ
import com.pe.losjardines.components.textInput.InputType
import com.pe.losjardines.components.textInput.TextInputAJ
import com.pe.losjardines.presentation.login.contract.LoginEffect
import com.pe.losjardines.presentation.login.contract.LoginEvent
import com.pe.losjardines.presentation.login.contract.LoginState
import com.pe.losjardines.presentation.login.viewmodel.FieldType
import com.pe.losjardines.presentation.login.viewmodel.LoginViewModel
import com.pe.losjardines.values.AppTheme
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.BrandTextColor
import com.pe.losjardines.values.LocalAppTypographyCore
import com.pe.losjardines.values.SoftTextColor
import kotlinx.coroutines.flow.collectLatest
import losjardineskmp.feature.ui.generated.resources.Res
import losjardineskmp.feature.ui.generated.resources.logoaj
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

@OptIn(KoinExperimentalAPI::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = koinViewModel(),
    isMobile: Boolean,
    onPrincipalScreen: () -> Unit
){
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(true){
        viewModel.onEvent(LoginEvent.CheckSession)

        viewModel.effect.collectLatest { effect ->
            when(effect){
                LoginEffect.LoginSuccess -> onPrincipalScreen()
            }
        }
    }

    ResultDialog(
        modifier = Modifier,
        title = "Error en el inicio de sesión",
        description = uiState.messageError,
        isSuccess = false,
        visibility = uiState.messageError.isNotEmpty(),
        onDismiss = { viewModel.hideErrorDialog() }
    )

    if(uiState.loading){
        LoadingAJ(
            title = "Iniciar sesión",
            subtitle = "Validando..."
        )
    }

    LoginContent(
        isMobile = isMobile,
        uiState = uiState,
        dispatcherEvent = viewModel::onEvent
    )

}

@Composable
internal fun LoginContent(
    isMobile: Boolean,
    uiState: LoginState,
    dispatcherEvent: (LoginEvent) -> Unit,
    typography: AppTypography = LocalAppTypographyCore.current,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .offset(y = (-24).dp)
            .then(
                if (isMobile) {
                    Modifier
                } else {
                    Modifier.onPreviewKeyEvent { event ->
                        val isEnter = event.type == KeyEventType.KeyDown &&
                                (event.key == Key.Enter || event.key == Key.NumPadEnter)
                        if (isEnter && uiState.canLogin) dispatcherEvent(LoginEvent.EnterLogin)
                        isEnter
                    }
                }
            ),
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            modifier = Modifier.size(200.dp).align(Alignment.CenterHorizontally),
            painter = painterResource(resource = Res.drawable.logoaj),
            contentDescription = null
        )

        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Bienvenido a Los Jardines",
            textAlign = TextAlign.Center,
            style = typography.headerLarge,
            color = BrandTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Inicie sesión para continuar",
            textAlign = TextAlign.Center,
            style = typography.titleMedium,
            color = SoftTextColor
        )

        Spacer(modifier = Modifier.height(24.dp))

        TextInputAJ(
            modifier = Modifier.fillMaxWidth(1f.takeIf { isMobile } ?: 0.7f).align(Alignment.CenterHorizontally),
            value = uiState.email,
            label = "Nombre de usuario",
            inputType = InputType.EMAIL,
            onValueChange = { dispatcherEvent(LoginEvent.UpdateValue(it, FieldType.EMAIL)) }
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextInputAJ(
            modifier = Modifier.fillMaxWidth(1f.takeIf { isMobile } ?: 0.7f).align(Alignment.CenterHorizontally),
            value = uiState.password,
            label = "Contraseña",
            onValueChange = { dispatcherEvent(LoginEvent.UpdateValue(it, FieldType.PASSWORD)) },
            isTypePassword = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        ButtonAJ(
            modifier = Modifier.fillMaxWidth(1f.takeIf { isMobile } ?: 0.5f).align(Alignment.CenterHorizontally),
            text = "Iniciar sesión",
            onClick = {
                dispatcherEvent(LoginEvent.EnterLogin)
            },
            enabled = uiState.canLogin
        )
    }
}

@Preview
@Composable
private fun LoginMobilePreview(){
    AppTheme {
        Box(modifier = Modifier.background(Color.White)){
            LoginContent(
                isMobile = true,
                uiState = LoginState(
                    email = "",
                    password = ""
                ),
                dispatcherEvent = {}
            )
        }
    }
}