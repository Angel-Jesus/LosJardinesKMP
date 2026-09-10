package com.pe.losjardines.presentation.content.room.contract

import com.pe.losjardines.base.ui.BaseUiState
import com.pe.losjardines.domain.model.Room

data class RoomState(
    val loading: Boolean = false,
    val rooms: List<Room> = emptyList()
): BaseUiState
