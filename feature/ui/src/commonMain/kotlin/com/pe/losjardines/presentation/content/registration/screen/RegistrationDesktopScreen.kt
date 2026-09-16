package com.pe.losjardines.presentation.content.registration.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.pe.losjardines.presentation.components.HeaderDesktopComponent
import com.pe.losjardines.presentation.content.registration.contract.RegistrationEffect
import com.pe.losjardines.presentation.content.registration.contract.RegistrationEvent
import com.pe.losjardines.presentation.content.registration.contract.RegistrationState
import com.pe.losjardines.presentation.content.registration.viewmodel.RegistrationViewModel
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
import losjardineskmp.feature.ui.generated.resources.travel_reason_input
import losjardineskmp.feature.ui.generated.resources.type_room_input
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegistrationDesktopScreen(
    title: String,
    reservationRemoteId: String? = null,
    onCompleted: () -> Unit = {},
    viewModel: RegistrationViewModel = koinViewModel()
){
    val uiState by viewModel.uiState.collectAsState()

    var showResult by rememberSaveable { mutableStateOf(Pair(ResultState.NONE, String.EMPTY)) }

    LaunchedEffect(true){
        viewModel.onEvent(RegistrationEvent.GetCatalogInformation)
        reservationRemoteId?.takeIf { it.isNotEmpty() }
            ?.let { viewModel.onEvent(RegistrationEvent.LoadReservation(it)) }

        viewModel.effect.collectLatest { effect ->
            when(effect){
                is RegistrationEffect.ErrorSave -> {
                    showResult = Pair(ResultState.ERROR, effect.message)
                }

                is RegistrationEffect.SuccessSave -> {
                    showResult = Pair(ResultState.SUCCESS, effect.message.orEmpty())
                }

                is RegistrationEffect.CheckInCompleted -> onCompleted()
            }
        }
    }

    ResultDialog(
        modifier = Modifier,
        title = "Proceso del registro",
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
            title = "Información del cliente",
            subtitle = "Enviando y guardando"
        )
    }

    RegistrationDesktopContent(
        title = title,
        uiState = uiState,
        dispatcherEvent = viewModel::onEvent
    )
}

@Composable
private fun RegistrationDesktopContent(
    title: String,
    uiState: RegistrationState,
    dispatcherEvent: (RegistrationEvent) -> Unit,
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
            // Si el campo ya tiene una fecha, el picker se abre posicionado en ella.
            initialDate = currentDate.toLocalDate() ?: getDayNow(),
            onDismiss = {
                showDatePicker = Pair(null, false)
            },
            onDateSelected = {
                when (showDatePicker.first) {
                    FieldRegistration.CHECK_IN_DATE -> {
                        dispatcherEvent(RegistrationEvent.ValueChanged(it.toDateStringResult(), FieldRegistration.CHECK_IN_DATE))
                    }
                    FieldRegistration.CHECK_OUT_DATE -> {
                        dispatcherEvent(RegistrationEvent.ValueChanged(it.toDateStringResult(), FieldRegistration.CHECK_OUT_DATE))
                    }
                    else -> {
                        println("Error: Field not found")
                    }
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HeaderDesktopComponent(
            modifier = Modifier.fillMaxWidth(),
            title = title,
            subtitle = "Completa los datos del huésped"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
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
                        dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.FULL_NAME))
                    },
                    inputType = InputType.TEXT_SPECIAL,
                    label = stringResource(Res.string.fullname_input)
                )
            }

            item{
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DropDownAJ(
                        modifier = Modifier.weight(0.5f),
                        label = stringResource(Res.string.sex_input),
                        options = Sex.options,
                        selectedOption = uiState.sex,
                        onOptionSelected = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.SEX))
                        }
                    )

                    DropDownAJ(
                        modifier = Modifier.weight(0.5f),
                        label = stringResource(Res.string.country_of_residence_input),
                        options = uiState.countries.map { it.name },
                        selectedOption = uiState.country,
                        onOptionSelected = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.COUNTRY_OF_RESIDENCE))
                        },
                        enabled = uiState.countries.isNotEmpty()
                    )
                }
            }

            item{
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DropDownAJ(
                        modifier = Modifier.weight(0.5f),
                        label = stringResource(Res.string.region_of_residence_input),
                        options = uiState.regions.map { it.name },
                        selectedOption = uiState.region,
                        onOptionSelected = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.REGION_OF_RESIDENCE))
                        },
                        enabled = uiState.regions.isNotEmpty()
                    )

                    DropDownAJ(
                        modifier = Modifier.weight(0.5f),
                        label = stringResource(Res.string.travel_reason_input),
                        options = uiState.travelReasons.map { it.description },
                        selectedOption = uiState.travelReason,
                        onOptionSelected = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.TRAVEL_REASON))
                        },
                        enabled = uiState.travelReasons.isNotEmpty()
                    )
                }
            }

            item{
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DropDownAJ(
                        modifier = Modifier.weight(0.5f),
                        label = stringResource(Res.string.document_type_input),
                        options = DocumentType.options,
                        selectedOption = uiState.documentType,
                        onOptionSelected = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.DOCUMENT_TYPE))
                        }
                    )

                    TextInputAJ(
                        modifier = Modifier.weight(0.5f),
                        value = uiState.documentNumber,
                        onValueChange = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.DOCUMENT_NUMBER))
                        },
                        inputType = InputType.DOCUMENT,
                        label = stringResource(Res.string.document_number_input)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.stay_detail_information_title),
                    style = typography.headerSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            item{
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TextInputAJ(
                        modifier = Modifier.weight(0.5f),
                        value = uiState.checkInDate,
                        readOnly = true,
                        enableClickable = true,
                        onClick = {
                            showDatePicker = Pair(FieldRegistration.CHECK_IN_DATE, true)
                        },
                        label = stringResource(Res.string.check_in_date_input)
                    )

                    TextInputAJ(
                        modifier = Modifier.weight(0.5f),
                        value = uiState.checkOutDate,
                        readOnly = true,
                        enableClickable = true,
                        onClick = {
                            showDatePicker = Pair(FieldRegistration.CHECK_OUT_DATE, true)
                        },
                        label = stringResource(Res.string.check_out_date_input)
                    )
                }
            }

            item{
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DropDownAJ(
                        modifier = Modifier.weight(0.5f),
                        label = stringResource(Res.string.type_room_input),
                        options = uiState.typeRooms.map { it.description },
                        selectedOption = uiState.typeRoom,
                        onOptionSelected = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.TYPE_ROOM))
                        }
                    )

                    TextInputAJ(
                        modifier = Modifier.weight(0.5f),
                        value = uiState.room,
                        onValueChange = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.ROOM))
                        },
                        inputType = InputType.NUMBER,
                        label = stringResource(Res.string.room_input)
                    )
                }
            }

            item{
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TextInputAJ(
                        modifier = Modifier.weight(0.2f),
                        value = uiState.rate,
                        onValueChange = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.RATE))
                        },
                        inputType = InputType.DECIMAL,
                        label = stringResource(Res.string.rate_input)
                    )

                    TextInputAJ(
                        modifier = Modifier.weight(0.8f),
                        value = uiState.observation,
                        onValueChange = {
                            dispatcherEvent(RegistrationEvent.ValueChanged(it, FieldRegistration.OBSERVATION))
                        },
                        label = stringResource(Res.string.observation_input)
                    )
                }
            }

            item{
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                    ){
                    ButtonAJ(
                        modifier = Modifier.width(250.dp),
                        text = "Guardar",
                        enabled = uiState.isSaveEnabled,
                        onClick = {
                            dispatcherEvent(RegistrationEvent.SaveData)
                        }
                    )
                }
            }

        }
    }

}

@Preview
@Composable
fun RegistrationDesktopContentPreview() {
    AppTheme {
        Box(modifier = Modifier.background(Color.White)){
            RegistrationDesktopContent(
                title = "Registro",
                uiState = RegistrationState(),
                dispatcherEvent = {}
            )
        }
    }
}
