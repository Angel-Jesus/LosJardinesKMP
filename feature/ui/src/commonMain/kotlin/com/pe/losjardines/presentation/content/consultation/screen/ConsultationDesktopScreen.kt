package com.pe.losjardines.presentation.content.consultation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.pe.losjardines.components.dialog.FieldUpdateDialog
import com.pe.losjardines.components.dialog.ResultActionDialog
import com.pe.losjardines.components.dialog.ResultDialog
import com.pe.losjardines.components.dialog.TypeField
import com.pe.losjardines.components.dropdown.CardSelectorDropDown
import com.pe.losjardines.components.empty_state.EmptyStateAJ
import com.pe.losjardines.components.loading.LoadingAJ
import com.pe.losjardines.components.textInput.InputType
import com.pe.losjardines.components.textInput.TextInputAJ
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.presentation.components.HeaderDesktopComponent
import com.pe.losjardines.presentation.components.table.TableColumn
import com.pe.losjardines.presentation.components.table.UpdateFieldParams
import com.pe.losjardines.presentation.components.table.registrationColumn
import com.pe.losjardines.presentation.components.table.tableSection
import com.pe.losjardines.presentation.components.table.updateFieldParamsOf
import com.pe.losjardines.presentation.content.consultation.contract.ConsultationEvent
import com.pe.losjardines.presentation.content.consultation.contract.ConsultationState
import com.pe.losjardines.presentation.content.consultation.viewmodel.ConsultationViewModel
import com.pe.losjardines.presentation.content.utils.DocumentType
import com.pe.losjardines.presentation.content.utils.FieldFilter
import com.pe.losjardines.presentation.content.utils.FieldRegistration
import com.pe.losjardines.presentation.content.utils.Sex
import com.pe.losjardines.utils.constance.MonthFilter
import com.pe.losjardines.utils.getCurrentYear
import com.pe.losjardines.utils.getListYears
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.BackgroundBrandColor
import com.pe.losjardines.values.LocalAppTypographyCore
import losjardineskmp.feature.ui.generated.resources.Res
import losjardineskmp.feature.ui.generated.resources.description_not_register_found
import losjardineskmp.feature.ui.generated.resources.ic_month
import losjardineskmp.feature.ui.generated.resources.ic_not_found
import losjardineskmp.feature.ui.generated.resources.ic_year
import losjardineskmp.feature.ui.generated.resources.search_dni_input
import losjardineskmp.feature.ui.generated.resources.title_not_register_found
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ConsultationDesktopScreen(
    title: String,
    viewModel: ConsultationViewModel = koinViewModel()
){
    val uiState by viewModel.uiState.collectAsState()
    val catalog by viewModel.catalogState.collectAsState()

    LifecycleEventEffect(Lifecycle.Event.ON_START){
        viewModel.onEvent(ConsultationEvent.ClearFilter)
    }

    if(uiState.loading){
        LoadingAJ(
            title = "Información del cliente",
            subtitle = "Obteniendo información"
        )
    }

    ResultDialog(
        modifier = Modifier,
        title = "Sucedió un inconveniente",
        description = uiState.errorMessage,
        isSuccess = false,
        visibility = uiState.errorMessage != null,
        onDismiss = {
            viewModel.hideErrorMessage()
        }
    )

    ConsultationContent(
        dispatcherEvent = viewModel::onEvent,
        title = title,
        uiState = uiState,
        catalog = catalog
    )
}

@Composable
private fun ConsultationContent(
    dispatcherEvent: (ConsultationEvent) -> Unit,
    title: String,
    uiState: ConsultationState,
    catalog: ConsultationViewModel.CatalogState,
    typography: AppTypography = LocalAppTypographyCore.current
){
    val sharedScrollState = rememberScrollState()
    var updateFieldParams by remember { mutableStateOf(UpdateFieldParams()) }
    var clientToDelete by remember { mutableStateOf<Registration?>(null) }

    ResultActionDialog(
        modifier = Modifier,
        title = "Eliminar registro",
        description = "Esta por eliminar el registro. ¿Desea continuar?",
        primaryButtonText = "Eliminar",
        secondaryButtonText = "Cancelar",
        visibility = clientToDelete != null,
        onPrimaryClick = {
            clientToDelete?.let { client ->
                dispatcherEvent(ConsultationEvent.DeleteClientInformation(client))
            }
            clientToDelete = null
        },
        onSecondaryClick = {
            clientToDelete = null
        },
        onDismiss = {
            clientToDelete = null
        }
    )

    if (updateFieldParams.show) {
        FieldUpdateDialog(
            title = updateFieldParams.title,
            descriptiion = updateFieldParams.description,
            value = updateFieldParams.value,
            typeField = updateFieldParams.typeField,
            listOption = updateFieldParams.listOption,
            aceptedEmpty = updateFieldParams.field == FieldRegistration.OBSERVATION,
            onDismiss = {
                updateFieldParams = UpdateFieldParams()
            },
            onConfirm = { value ->
                dispatcherEvent(
                    ConsultationEvent.UpdateClientInformation(
                        value,
                        updateFieldParams
                    )
                )
                updateFieldParams = UpdateFieldParams()
            }
        )
    }

    val columns = registrationColumns(catalog)

    Column(modifier = Modifier.fillMaxWidth()) {
        HeaderDesktopComponent(
            modifier = Modifier.fillMaxWidth(),
            title = title,
            subtitle = "Huéspedes registrados - ${MonthFilter.getMonthNow()?.displayName.orEmpty()} ${getCurrentYear()}",
            typography = typography
        )

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                FilterSectionComponent(
                    dispatcherEvent = dispatcherEvent,
                    uiState = uiState
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            tableSection(
                columns = columns,
                rows = uiState.clientsRegister,
                rowKey = { it.remoteId },
                scrollState = sharedScrollState,
                actionWidth = ACTION_COLUMN_WIDTH,
                onUpdateClick = { updateFieldParams = it },
                emptyContent = {
                    EmptyStateAJ(
                        modifier = Modifier.fillMaxWidth(),
                        image = Res.drawable.ic_not_found,
                        title = stringResource(Res.string.title_not_register_found),
                        description = stringResource(Res.string.description_not_register_found)
                    )
                },
                rowAction = { client ->
                    Icon(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable(
                                onClick = { clientToDelete = client }
                            ),
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = BackgroundBrandColor
                    )
                }
            )
        }
    }
}

@Composable
private fun FilterSectionComponent(
    uiState: ConsultationState,
    dispatcherEvent: (ConsultationEvent) -> Unit
) {
    val currentFilter = uiState.currentFilter

    LaunchedEffect(currentFilter) {
        if (currentFilter == uiState.appliedFilter) return@LaunchedEffect

        delay(FILTER_DEBOUNCE_MILLIS.milliseconds)

        dispatcherEvent(ConsultationEvent.Filter)
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextInputAJ(
            modifier = Modifier.width(300.dp),
            value = uiState.searchDni,
            onValueChange = {
                dispatcherEvent(ConsultationEvent.ValueChanged(it, FieldFilter.SEARCH_DNI_FILTER))
            },
            leadingIcon = Icons.Default.Search,
            inputType = InputType.NUMBER,
            placeholder = stringResource(Res.string.search_dni_input)
        )

        Spacer(modifier = Modifier.weight(1f))

        CardSelectorDropDown(
            options = MonthFilter.getMonthsByYear(uiState.yearFilter),
            icon = Res.drawable.ic_month,
            selectedOption = uiState.monthFilter,
            onOptionSelected = {
                dispatcherEvent(ConsultationEvent.ValueChanged(it, FieldFilter.MONTH_FILTER))
            }
        )

        Spacer(modifier = Modifier.width(8.dp))

        CardSelectorDropDown(
            options = getListYears(),
            icon = Res.drawable.ic_year,
            selectedOption = uiState.yearFilter,
            onOptionSelected = {
                dispatcherEvent(ConsultationEvent.ValueChanged(it, FieldFilter.YEAR_FILTER))
            }
        )
    }
}

private const val FILTER_DEBOUNCE_MILLIS = 1_000L

private val ACTION_COLUMN_WIDTH = 64.dp

private fun registrationColumns(
    catalog: ConsultationViewModel.CatalogState
): List<TableColumn<Registration>> = listOf(
    registrationColumn(
        field = FieldRegistration.ROOM,
        value = { it.room },
        update = {
            updateFieldParamsOf(FieldRegistration.ROOM, it.id ?: 0L, it.collection, it.remoteId, it.room, TypeField.NUMBER)
        }
    ),
    registrationColumn(
        field = FieldRegistration.FULL_NAME,
        value = { it.name },
        update = {
            updateFieldParamsOf(FieldRegistration.FULL_NAME, it.id ?: 0L, it.collection, it.remoteId, it.name, TypeField.TEXT_SPECIAL)
        }
    ),
    registrationColumn(
        field = FieldRegistration.SEX,
        value = { Sex.getAbbreviations(it.sex) },
        update = {
            updateFieldParamsOf(FieldRegistration.SEX, it.id ?: 0L, it.collection, it.remoteId, it.sex, TypeField.DROP_DOWN, Sex.options)
        }
    ),
    registrationColumn(
        field = FieldRegistration.CHECK_IN_DATE,
        value = { it.dateEnter },
        update = {
            updateFieldParamsOf(FieldRegistration.CHECK_IN_DATE, it.id ?: 0L, it.collection, it.remoteId, it.dateEnter, TypeField.DATE_PICKER)
        }
    ),
    registrationColumn(
        field = FieldRegistration.CHECK_OUT_DATE,
        value = { it.dateExit },
        update = {
            updateFieldParamsOf(FieldRegistration.CHECK_OUT_DATE, it.id ?: 0L, it.collection, it.remoteId, it.dateExit, TypeField.DATE_PICKER)
        }
    ),
    registrationColumn(
        field = FieldRegistration.DOCUMENT_TYPE,
        value = { it.typeDocument },
        update = {
            updateFieldParamsOf(FieldRegistration.DOCUMENT_TYPE, it.id ?: 0L, it.collection, it.remoteId, it.typeDocument, TypeField.DROP_DOWN, DocumentType.options)
        }
    ),
    registrationColumn(
        field = FieldRegistration.DOCUMENT_NUMBER,
        value = { it.numberDocument },
        update = {
            updateFieldParamsOf(FieldRegistration.DOCUMENT_NUMBER, it.id ?: 0L, it.collection, it.remoteId, it.numberDocument, TypeField.DOCUMENT)
        }
    ),
    registrationColumn(
        field = FieldRegistration.COUNTRY_OF_RESIDENCE,
        value = { it.country },
        update = {
            updateFieldParamsOf(FieldRegistration.COUNTRY_OF_RESIDENCE, it.id ?: 0L, it.collection, it.remoteId, it.country, TypeField.DROP_DOWN, catalog.countries.map { country -> country.name })
        }
    ),
    registrationColumn(
        field = FieldRegistration.REGION_OF_RESIDENCE,
        value = { it.region },
        enabled = { it.region.isNotEmpty() },
        update = {
            updateFieldParamsOf(FieldRegistration.REGION_OF_RESIDENCE, it.id ?: 0L, it.collection, it.remoteId, it.region, TypeField.DROP_DOWN, catalog.regions.map { region -> region.name })
        }
    ),
    registrationColumn(
        field = FieldRegistration.TRAVEL_REASON,
        value = { it.reasonTravel },
        update = {
            updateFieldParamsOf(FieldRegistration.TRAVEL_REASON, it.id ?: 0L, it.collection, it.remoteId, it.reasonTravel, TypeField.DROP_DOWN, catalog.travelReasons.map { reason -> reason.description })
        }
    ),
    registrationColumn(
        field = FieldRegistration.RATE,
        value = { "S/ ${it.fee}" },
        update = {
            updateFieldParamsOf(FieldRegistration.RATE, it.id ?: 0L, it.collection, it.remoteId, it.fee, TypeField.NUMBER)
        }
    ),
    registrationColumn(
        field = FieldRegistration.OBSERVATION,
        value = { it.observation },
        update = {
            updateFieldParamsOf(FieldRegistration.OBSERVATION, it.id ?: 0L, it.collection, it.remoteId, it.observation, TypeField.TEXT)
        }
    )
)