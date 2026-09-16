package com.pe.losjardines.presentation.content.reservation.register.viewmodel

import androidx.compose.ui.text.input.TextFieldValue
import com.pe.losjardines.base.error.getMessage
import com.pe.losjardines.base.ui.BaseViewModel
import com.pe.losjardines.presentation.content.reservation.register.contract.ReservationRegisterEffect
import com.pe.losjardines.presentation.content.reservation.register.contract.ReservationRegisterEvent
import com.pe.losjardines.presentation.content.reservation.register.contract.ReservationRegisterState
import com.pe.losjardines.presentation.content.utils.FieldRegistration
import com.pe.losjardines.usecases.catalog.GetCountriesUseCase
import com.pe.losjardines.usecases.catalog.GetRegionsUseCase
import com.pe.losjardines.usecases.catalog.GetTypeRoomUseCase
import com.pe.losjardines.usecases.content.SaveReservationUseCase
import com.pe.losjardines.usecases.content.ValidateRoomAvailabilityUseCase
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.RoomAvailability
import com.pe.losjardines.utils.companions.EMPTY
import com.pe.losjardines.utils.getDateNow

class ReservationRegisterViewModel(
    private val getCountriesUseCase: GetCountriesUseCase,
    private val getRegionsUseCase: GetRegionsUseCase,
    private val getTypeRoomUseCase: GetTypeRoomUseCase,
    private val saveReservationUseCase: SaveReservationUseCase,
    private val validateRoomAvailabilityUseCase: ValidateRoomAvailabilityUseCase
): BaseViewModel<ReservationRegisterState, ReservationRegisterEvent, ReservationRegisterEffect>(ReservationRegisterState()) {

    override fun onEvent(event: ReservationRegisterEvent) {
        when(event){
            is ReservationRegisterEvent.GetCatalogInformation -> getCatalogInformation()
            is ReservationRegisterEvent.ValueChanged -> valueChanged(event.value, event.field)
            is ReservationRegisterEvent.SaveData -> saveData()
        }
    }

    private fun saveData() {
        val state = uiState.value
        if (!state.isSaveEnabled) return

        val reservation = Reservation(
            collection = getDateNow().year.toString(),
            remoteId = String.EMPTY,
            userName = state.fullName.text,
            dateEnter = state.checkInDate,
            dateExit = state.checkOutDate,
            fee = state.rate.text,
            sex = state.sex,
            typeDocument = state.documentType,
            numberDocument = state.documentNumber.text,
            country = state.country,
            region = state.region,
            typeRoom = state.typeRoom,
            room = state.room.text,
            observation = state.observation.text
        )

        updateState { copy(loading = true) }

        executeTask(
            task = {
                // Se valida que la habitación no tenga otra reserva activa que choque con las
                // fechas solicitadas, para evitar reservar la misma habitación a dos clientes.
                val availability = validateRoomAvailabilityUseCase.run(
                    ValidateRoomAvailabilityUseCase.Params(
                        room = reservation.room,
                        dateEnter = reservation.dateEnter,
                        dateExit = reservation.dateExit
                    )
                )

                when (availability) {
                    is RoomAvailability.Conflict -> availability
                    is RoomAvailability.Available -> {
                        saveReservationUseCase.run(reservation)
                        availability
                    }
                }
            },
            onSuccess = { availability ->
                when (availability) {
                    is RoomAvailability.Conflict -> {
                        updateState { copy(loading = false) }
                        sendEffect(ReservationRegisterEffect.ErrorSave(roomConflictMessage(availability.reservation)))
                    }
                    is RoomAvailability.Available -> {
                        resetForm()
                        sendEffect(ReservationRegisterEffect.SuccessSave("Reserva registrada correctamente"))
                    }
                }
            },
            onError = {
                updateState { copy(loading = false) }
                sendEffect(ReservationRegisterEffect.ErrorSave(it.getMessage().orEmpty()))
            }
        )
    }

    private fun roomConflictMessage(reservation: Reservation): String =
        "La habitación ${reservation.room} ya tiene una reserva (${reservation.dateEnter} - ${reservation.dateExit}) que se cruza con las fechas seleccionadas."

    private fun valueChanged(value: Any, field: FieldRegistration){
        when(field){
            FieldRegistration.FULL_NAME -> updateState { copy(fullName = value as TextFieldValue) }
            FieldRegistration.SEX -> updateState { copy(sex = value as String) }
            FieldRegistration.COUNTRY_OF_RESIDENCE -> {
                updateState { copy(country = value as String) }

                uiState.value.countries
                    .find { it.name == value }
                    ?.let { getRegions(it.id) }
            }
            FieldRegistration.REGION_OF_RESIDENCE -> updateState { copy(region = value as String) }
            FieldRegistration.DOCUMENT_TYPE -> updateState { copy(documentType = value as String) }
            FieldRegistration.DOCUMENT_NUMBER -> updateState { copy(documentNumber = value as TextFieldValue) }
            FieldRegistration.CHECK_IN_DATE -> updateState { copy(checkInDate = value as String) }
            FieldRegistration.CHECK_OUT_DATE -> updateState { copy(checkOutDate = value as String) }
            FieldRegistration.TYPE_ROOM -> updateState { copy(typeRoom = value as String) }
            FieldRegistration.ROOM -> updateState { copy(room = value as TextFieldValue) }
            FieldRegistration.RATE -> updateState { copy(rate = value as TextFieldValue) }
            FieldRegistration.OBSERVATION -> updateState { copy(observation = value as TextFieldValue) }
            FieldRegistration.TRAVEL_REASON -> Unit
        }
    }

    private fun getCatalogInformation(){
        executeTask(
            task = { getCountriesUseCase.run() to getTypeRoomUseCase.run() },
            onSuccess = { (countries, typeRooms) ->
                updateState { copy(countries = countries, typeRooms = typeRooms) }
            },
            onError = {
                println("Error: $it")
            }
        )
    }

    private fun getRegions(countryId: String){
        executeTask(
            task = { getRegionsUseCase.run(countryId) },
            onSuccess = { regions ->
                updateState {
                    copy(
                        regions = regions,
                        region = if (regions.isEmpty()) String.EMPTY else region
                    )
                }
            }
        )
    }

    // Limpia el formulario conservando los catálogos ya cargados.
    private fun resetForm(){
        updateState {
            ReservationRegisterState(
                countries = countries,
                typeRooms = typeRooms
            )
        }
    }
}
