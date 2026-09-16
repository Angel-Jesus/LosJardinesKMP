package com.pe.losjardines.presentation.content.room.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.pe.losjardines.components.loading.LoadingAJ
import com.pe.losjardines.presentation.components.HeaderComponent
import com.pe.losjardines.presentation.components.HeaderDesktopComponent
import com.pe.losjardines.presentation.content.room.contract.RoomEvent
import com.pe.losjardines.presentation.content.room.viewmodel.RoomViewModel
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.LocalAppTypographyCore
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RoomDesktopScreen(
    title: String,
    viewModel: RoomViewModel = koinViewModel()
){
    val uiState by viewModel.uiState.collectAsState()

    LifecycleEventEffect(Lifecycle.Event.ON_START){
        viewModel.onEvent(RoomEvent.GetRoomState)
    }

    if(uiState.loading){
        LoadingAJ(
            title = "Información de Habitaciones",
            subtitle = "Obteniendo información"
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderDesktopComponent(
            modifier = Modifier.fillMaxWidth(),
            title = title,
            subtitle = "Información de habitaciones"
        )

        Spacer(modifier = Modifier.size(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = uiState.rooms,
                key = { it.room }
            ) { item ->
                RoomCard(
                    data = item,
                    onClick = {
                        viewModel.onEvent(RoomEvent.UpdateStateRoom(item.copy(state = !item.state)))
                    }
                )
            }
        }
    }
}

