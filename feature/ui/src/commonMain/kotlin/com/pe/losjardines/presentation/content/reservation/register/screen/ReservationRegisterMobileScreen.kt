package com.pe.losjardines.presentation.content.reservation.register.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pe.losjardines.components.buttom.ButtonAJ
import com.pe.losjardines.components.dialog.ResultDialog
import com.pe.losjardines.components.dropdown.DropDownAJ
import com.pe.losjardines.components.loading.LoadingAJ
import com.pe.losjardines.components.picker.NativeDatePicker
import com.pe.losjardines.components.textInput.InputType
import com.pe.losjardines.components.textInput.TextInputAJ
import com.pe.losjardines.presentation.components.HeaderComponent
import com.pe.losjardines.presentation.content.reservation.register.contract.ReservationRegisterEffect
import com.pe.losjardines.presentation.content.reservation.register.contract.ReservationRegisterEvent
import com.pe.losjardines.presentation.content.reservation.register.contract.ReservationRegisterState
import com.pe.losjardines.presentation.content.reservation.register.viewmodel.ReservationRegisterViewModel
import com.pe.losjardines.presentation.content.utils.DocumentType
import com.pe.losjardines.presentation.content.utils.FieldRegistration
import com.pe.losjardines.presentation.content.utils.ResultState
import com.pe.losjardines.presentation.content.utils.Sex
import com.pe.losjardines.utils.companions.EMPTY
import com.pe.losjardines.utils.getDayNow
import com.pe.losjardines.utils.toDateStringResult
import com.pe.losjardines.utils.toLocalDate
import com.pe.losjardines.values.AppTheme
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.LocalAppTypographyCore
import kotlinx.coroutines.flow.collectLatest
import losjardineskmp.feature.ui.generated.resources.Res
import losjardineskmp.feature.ui.generated.resources.check_in_date_input
import losjardineskmp.feature.ui.generated.resources.check_out_date_input
import losjardineskmp.feature.ui.generated.resources.country_of_residence_input
import losjardineskmp.feature.ui.generated.resources.document_number_input
import losjardineskmp.feature.ui.generated.resources.document_type_input
import losjardineskmp.feature.ui.generated.resources.fullname_input
import losjardineskmp.feature.ui.generated.resources.observation_input
import losjardineskmp.feature.ui.generated.resources.rate_input
import losjardineskmp.feature.ui.generated.resources.region_of_residence_input
import losjardineskmp.feature.ui.generated.resources.registration_personal_information_title
import losjardineskmp.feature.ui.generated.resources.room_input
import losjardineskmp.feature.ui.generated.resources.sex_input
import losjardineskmp.feature.ui.generated.resources.stay_detail_information_title
import losjardineskmp.feature.ui.generated.resources.type_room_input
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

@OptIn(KoinExperimentalAPI::class)
@Composable
fun ReservationRegisterMobileScreen(
    title: String,
    onBack: () -> Unit = {},
    viewModel: ReservationRegisterViewModel = koinViewModel()
){
    val uiState by viewModel.uiState.collectAsState()

    var showResult by rememberSaveable { mutableStateOf(Pair(ResultState.NONE, String.EMPTY)) }

    LaunchedEffect(true){
        viewModel.onEvent(ReservationRegisterEvent.GetCatalogInformation)

        viewModel.effect.collectLatest { effect ->
            showResult = when(effect){
                is ReservationRegisterEffect.ErrorSave -> {
                    Pair(ResultState.ERROR, effect.message)
                }

                is ReservationRegisterEffect.SuccessSave -> {
                    Pair(ResultState.SUCCESS, effect.message.orEmpty())
                }
            }
        }
    }

    ResultDialog(
        modifier = Modifier,
        title = "Proceso de la reserva",
        description = showResult.second,
        isSuccess = showResult.first == ResultState.SUCCESS,
        visibility = showResult.first != ResultState.NONE,
        timeVisibility = 2000,
        onDismiss = {
            showResult = Pair(ResultState.NONE, String.EMPTY)
        }
    )

    if(uiState.loading){
        LoadingAJ(
            title = "Información de la reserva",
            subtitle = "Enviando y guardando"
        )
    }

    ReservationRegisterMobileContent(
        title = title,
        uiState = uiState,
        onBack = onBack,
        dispatcherEvent = viewModel::onEvent
    )
}

@Composable
private fun ReservationRegisterMobileContent(
    title: String,
    uiState: ReservationRegisterState,
    onBack: () -> Unit,
    dispatcherEvent: (ReservationRegisterEvent) -> Unit,
    typography: AppTypography = LocalAppTypographyCore.current
){
    var showDatePicker by rememberSaveable { mutableStateOf<Pair<FieldRegistration?, Boolean>>(Pair(null, false)) }

    if(showDatePicker.second){
        val currentDate = when (showDatePicker.first) {
            FieldRegistration.CHECK_IN_DATE -> uiState.checkInDate
            FieldRegistration.CHECK_OUT_DATE -> uiState.checkOutDate
            else -> String.EMPTY
        }

        NativeDatePicker(
            initialDate = currentDate.toLocalDate() ?: getDayNow(),
            onDismiss = {
                showDatePicker = Pair(null, false)
            },
            onDateSelected = {
                when (showDatePicker.first) {
                    FieldRegistration.CHECK_IN_DATE -> {
                        dispatcherEvent(ReservationRegisterEvent.ValueChanged(it.toDateStringResult(), FieldRegistration.CHECK_IN_DATE))
                    }
                    FieldRegistration.CHECK_OUT_DATE -> {
                        dispatcherEvent(ReservationRegisterEvent.ValueChanged(it.toDateStringResult(), FieldRegistration.CHECK_OUT_DATE))
                    }
                    else -> {
                        println("Error: Field not found")
                    }
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            HeaderComponent(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                title = title,
                backEnabled = true,
                onBack = onBack
            )
        }

        item {
            Text(
                text = stringResource(Res.string.registration_personal_information_title),
                style = typography.headerSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            TextInputAJ(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.fullName,
                onValueChange = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.FULL_NAME))
                },
                inputType = InputType.TEXT_SPECIAL,
                label = stringResource(Res.string.fullname_input)
            )
        }

        item {
            DropDownAJ(
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(Res.string.sex_input),
                options = Sex.options,
                selectedOption = uiState.sex,
                onOptionSelected = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.SEX))
                }
            )
        }

        item {
            DropDownAJ(
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(Res.string.country_of_residence_input),
                options = uiState.countries.map { it.name },
                selectedOption = uiState.country,
                onOptionSelected = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.COUNTRY_OF_RESIDENCE))
                },
                enabled = uiState.countries.isNotEmpty()
            )
        }

        item {
            DropDownAJ(
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(Res.string.region_of_residence_input),
                options = uiState.regions.map { it.name },
                selectedOption = uiState.region,
                onOptionSelected = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.REGION_OF_RESIDENCE))
                },
                enabled = uiState.regions.isNotEmpty()
            )
        }

        item {
            DropDownAJ(
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(Res.string.document_type_input),
                options = DocumentType.options,
                selectedOption = uiState.documentType,
                onOptionSelected = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.DOCUMENT_TYPE))
                }
            )
        }

        item {
            TextInputAJ(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.documentNumber,
                onValueChange = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.DOCUMENT_NUMBER))
                },
                inputType = InputType.DOCUMENT,
                label = stringResource(Res.string.document_number_input)
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.stay_detail_information_title),
                style = typography.headerSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            TextInputAJ(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.checkInDate,
                readOnly = true,
                enableClickable = true,
                onClick = {
                    showDatePicker = Pair(FieldRegistration.CHECK_IN_DATE, true)
                },
                label = stringResource(Res.string.check_in_date_input)
            )
        }

        item {
            TextInputAJ(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.checkOutDate,
                readOnly = true,
                enableClickable = true,
                onClick = {
                    showDatePicker = Pair(FieldRegistration.CHECK_OUT_DATE, true)
                },
                label = stringResource(Res.string.check_out_date_input)
            )
        }

        item {
            DropDownAJ(
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(Res.string.type_room_input),
                options = uiState.typeRooms.map { it.description },
                selectedOption = uiState.typeRoom,
                onOptionSelected = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.TYPE_ROOM))
                }
            )
        }

        item {
            TextInputAJ(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.room,
                onValueChange = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.ROOM))
                },
                inputType = InputType.NUMBER,
                label = stringResource(Res.string.room_input)
            )
        }

        item {
            TextInputAJ(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.rate,
                onValueChange = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.RATE))
                },
                inputType = InputType.DECIMAL,
                label = stringResource(Res.string.rate_input)
            )
        }

        item {
            TextInputAJ(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.observation,
                onValueChange = {
                    dispatcherEvent(ReservationRegisterEvent.ValueChanged(it, FieldRegistration.OBSERVATION))
                },
                label = stringResource(Res.string.observation_input)
            )
        }

        item{
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)){
                ButtonAJ(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Guardar",
                    enabled = uiState.isSaveEnabled,
                    onClick = {
                        dispatcherEvent(ReservationRegisterEvent.SaveData)
                    }
                )
            }
        }
    }
}

@Preview
@Composable
fun ReservationRegisterMobileScreenPreview() {
    AppTheme {
        Box(modifier = Modifier.background(Color.White)){
            ReservationRegisterMobileContent(
                title = "Registrar reserva",
                uiState = ReservationRegisterState(),
                onBack = {},
                dispatcherEvent = {}
            )
        }
    }
}
