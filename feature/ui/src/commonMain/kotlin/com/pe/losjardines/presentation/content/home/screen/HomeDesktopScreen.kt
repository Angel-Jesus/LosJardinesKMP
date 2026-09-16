package com.pe.losjardines.presentation.content.home.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.pe.losjardines.components.dialog.ResultActionDialog
import com.pe.losjardines.components.dialog.ResultDialog
import com.pe.losjardines.components.loading.LoadingAJ
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.occupiedDays
import com.pe.losjardines.presentation.components.HeaderDesktopComponent
import com.pe.losjardines.presentation.components.ImageDescriptionItem
import com.pe.losjardines.presentation.components.ItemCard
import com.pe.losjardines.presentation.content.home.contract.HomeEvent
import com.pe.losjardines.presentation.content.home.contract.HomeUiState
import com.pe.losjardines.presentation.content.home.viewmodel.HomeViewModel
import com.pe.losjardines.utils.constance.MonthFilter
import com.pe.losjardines.utils.getLastMonth
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.BackgroundBrandColor
import com.pe.losjardines.values.LocalAppTypographyCore
import com.pe.losjardines.values.SidebarBorderDark
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeDesktopScreen(
    title: String,
    onCheckIn: (Reservation) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
){
    val uiState by viewModel.uiState.collectAsState()

    LifecycleEventEffect(Lifecycle.Event.ON_START){
        viewModel.onEvent(HomeEvent.GetSummary)
    }

    if(uiState.isLoading){
        LoadingAJ(
            title = "Actualización",
            subtitle = "Obteniendo información de los clientes"
        )
    }

    HomeDesktopContent(
        title = title,
        dispatcher = viewModel::onEvent,
        uiState = uiState,
        onCheckIn = onCheckIn
    )

}

@Composable
internal fun HomeDesktopContent(
    uiState: HomeUiState,
    title: String,
    dispatcher: (HomeEvent) -> Unit,
    onCheckIn: (Reservation) -> Unit = {},
    typography: AppTypography = LocalAppTypographyCore.current
) {
    var showDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    val dateReport by remember(showReportDialog) { mutableStateOf(getLastMonth()) }

    ResultActionDialog(
        modifier = Modifier,
        title = "Actualizar información desde el servidor",
        description = "Esta acción eliminara toda informacion guardada localmente y cargara la que se encuentre en el servidor. ¿Deseas continuar?",
        primaryButtonText = "Actualizar",
        secondaryButtonText = "Cancelar",
        visibility = showDialog,
        onPrimaryClick = {
            dispatcher(HomeEvent.UpdateRegister)
            showDialog = false
        },
        onSecondaryClick = {
            showDialog = false
        },
        onDismiss = {
            showDialog = false
        }
    )

    ResultActionDialog(
        modifier = Modifier,
        title = "Reporte Mensual",
        description = "Esta acción genera el reporte mensual del mes de ${MonthFilter.fromNumber(dateReport.month)?.displayName.orEmpty()} ${dateReport.year}. ¿Deseas continuar?",
        primaryButtonText = "Generar reporte",
        secondaryButtonText = "Cancelar",
        visibility = showReportDialog,
        onPrimaryClick = {
            dispatcher(HomeEvent.GenerateReport())
            showReportDialog = false
        },
        onSecondaryClick = {
            showReportDialog = false
        },
        onDismiss = {
            showReportDialog = false
        }
    )

    ResultDialog(
        title = if (uiState.reportSuccess) "Reporte generado" else "Error al generar reporte",
        description = if (uiState.reportSuccess) {
            "El reporte se generó correctamente."
        } else {
            "No se pudo generar el reporte. Inténtalo nuevamente."
        },
        isSuccess = uiState.reportSuccess,
        visibility = uiState.showReportResult,
        onDismiss = { dispatcher(HomeEvent.DismissReportResult) }
    )

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderDesktopComponent(
            modifier = Modifier.fillMaxWidth(),
            title = title,
            subtitle = "Resumen operativo del mes",
            textButton = "Generar reporte",
            onClickButton = {
                showReportDialog = true
            },
            typography = typography
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp),
                text = "Resumen del mes",
                style = typography.headerSmall
            )

            Text(
                text = "Actualizar",
                style = typography.buttonMedium,
                color = BackgroundBrandColor,
                modifier = Modifier.padding(end = 16.dp).clickable {
                    showDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ItemCard(
                modifier = Modifier.weight(1f),
                text = "Reservaciones",
                value = uiState.reservation
            )

            ItemCard(
                modifier = Modifier.weight(1f),
                text = "Disponibles hoy",
                value = uiState.available
            )

            ItemCard(
                modifier = Modifier.weight(1f),
                text = "Reservas hoy",
                value = uiState.reservationNow
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = "Próximas reservas",
            style = typography.headerSmall
        )

        if(uiState.reservations.isEmpty()){
            Spacer(modifier = Modifier.height(8.dp))

            EmptyCaseReservations(
                modifier = Modifier.padding(horizontal = 16.dp),
                typography = typography
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp, horizontal = 16.dp)
            ) {
                items(uiState.reservations){ reservation ->
                    ImageDescriptionItem(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        name = reservation.userName,
                        room = reservation.room,
                        days = reservation.occupiedDays().toString(),
                        date = reservation.dateEnter,
                        onClick = {
                            onCheckIn(reservation)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun EmptyCaseReservations(
    modifier : Modifier = Modifier,
    typography: AppTypography
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(BorderStroke(1.dp, SidebarBorderDark), RoundedCornerShape(23.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CalendarMonth,
            contentDescription = null
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "No se encontraron reservas disponibles",
            style = typography.bodyMedium
        )
    }
}