package com.pe.losjardines.presentation.content.registration.contract

import com.pe.losjardines.base.ui.BaseEvent
import com.pe.losjardines.presentation.content.utils.FieldRegistration

sealed interface RegistrationEvent: BaseEvent {
    data object GetCatalogInformation: RegistrationEvent
    data class ValueChanged(val value: Any, val field: FieldRegistration): RegistrationEvent
    data object SaveData: RegistrationEvent
    /** Carga una reserva por su id remoto y precarga el formulario en modo check-in. */
    data class LoadReservation(val remoteId: String): RegistrationEvent
}