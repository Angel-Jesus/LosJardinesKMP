package com.pe.losjardines.presentation.content.home.contract

import com.pe.losjardines.base.ui.BaseUiState
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.utils.companions.EMPTY

data class HomeUiState(
    val isLoading: Boolean = false,
    val reservation: String = String.EMPTY,
    val available: String = String.EMPTY,
    val reservationNow: String = String.EMPTY,
    val reservations: List<Reservation> = emptyList(),
    val showReportResult: Boolean = false,
    val reportSuccess: Boolean = true
): BaseUiState
