package com.pe.losjardines.presentation.content.reservation.contract

import com.pe.losjardines.base.ui.BaseUiState
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus

data class ReservationState(
    val loading: Boolean = false,
    val showClearFilter: Boolean = false,
    val reservationStatus: ReservationStatus = ReservationStatus.CHECK_IN,
    val reservations: List<Reservation> = emptyList(),
    val errorMessage: String? = null
): BaseUiState
