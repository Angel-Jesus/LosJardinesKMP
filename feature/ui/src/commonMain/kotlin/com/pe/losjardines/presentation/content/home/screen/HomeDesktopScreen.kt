package com.pe.losjardines.presentation.content.home.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.pe.losjardines.components.loading.LoadingAJ
import com.pe.losjardines.presentation.components.HeaderDesktopComponent
import com.pe.losjardines.presentation.components.ImageDescriptionItem
import com.pe.losjardines.presentation.components.ItemCard
import com.pe.losjardines.presentation.content.home.contract.HomeEvent
import com.pe.losjardines.presentation.content.home.contract.HomeUiState
import com.pe.losjardines.presentation.content.home.viewmodel.HomeViewModel
import com.pe.losjardines.usecases.model.ReservationDto
import com.pe.losjardines.usecases.model.occupiedDays
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.LocalAppTypographyCore
import com.pe.losjardines.values.SidebarBorderDark
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeDesktopScreen(
    title: String,
    onCheckIn: (ReservationDto) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
){
    val uiState by viewModel.uiState.collectAsState()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME){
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
    onCheckIn: (ReservationDto) -> Unit = {},
    typography: AppTypography = LocalAppTypographyCore.current
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        HeaderDesktopComponent(
            modifier = Modifier.fillMaxWidth(),
            title = title,
            subtitle = "Resumen operativo del mes",
            textButton = "Actualizar",
            onClickButton = {

            },
            typography = typography
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Resumen del mes",
            style = typography.headerSmall
        )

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
            text = "Próximas reservas",
            style = typography.headerSmall
        )

        if(uiState.reservations.isEmpty()){
            EmptyCaseReservations(typography)
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp, horizontal = 16.dp)
            ) {
                items(uiState.reservations){ reservation ->
                    ImageDescriptionItem(
                        modifier = Modifier.fillMaxWidth(),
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


    }
}

@Composable
private fun EmptyCaseReservations(typography: AppTypography) {
    Column(
        modifier = Modifier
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