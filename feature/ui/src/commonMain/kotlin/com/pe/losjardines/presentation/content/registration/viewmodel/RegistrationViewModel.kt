package com.pe.losjardines.presentation.content.registration.viewmodel

import androidx.compose.ui.text.input.TextFieldValue
import com.pe.losjardines.base.error.getMessage
import com.pe.losjardines.base.ui.BaseViewModel
import com.pe.losjardines.presentation.content.registration.contract.RegistrationEffect
import com.pe.losjardines.presentation.content.registration.contract.RegistrationEvent
import com.pe.losjardines.presentation.content.registration.contract.RegistrationState
import com.pe.losjardines.presentation.content.utils.FieldRegistration
import com.pe.losjardines.usecases.catalog.GetCountriesUseCase
import com.pe.losjardines.usecases.catalog.GetReasonTravelsUseCase
import com.pe.losjardines.usecases.catalog.GetRegionsUseCase
import com.pe.losjardines.usecases.catalog.GetTypeRoomUseCase
import com.pe.losjardines.usecases.content.CheckInReservationUseCase
import com.pe.losjardines.usecases.content.GetReservationByIdUseCase
import com.pe.losjardines.usecases.content.SaveCustomerRegistrationUseCase
import com.pe.losjardines.usecases.content.ValidateRoomAvailabilityUseCase
import com.pe.losjardines.domain.model.Country
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.RoomAvailability
import com.pe.losjardines.utils.companions.EMPTY
import com.pe.losjardines.utils.getDateNow

class RegistrationViewModel(
    private val getCountriesUseCase: GetCountriesUseCase,
    private val getRegionsUseCase: GetRegionsUseCase,
    private val getReasonTravelsUseCase: GetReasonTravelsUseCase,
    private val getTypeRoomUseCase: GetTypeRoomUseCase,
    private val saveCustomerRegistrationUseCase: SaveCustomerRegistrationUseCase,
    private val checkInReservationUseCase: CheckInReservationUseCase,
    private val getReservationByIdUseCase: GetReservationByIdUseCase,
    private val validateRoomAvailabilityUseCase: ValidateRoomAvailabilityUseCase
): BaseViewModel<RegistrationState, RegistrationEvent, RegistrationEffect>(RegistrationState()) {

    override fun onEvent(event: RegistrationEvent) {
        when(event){
            is RegistrationEvent.GetCatalogInformation -> getCatalogInformation()
            is RegistrationEvent.ValueChanged -> valueChanged(event.value, event.field)
            is RegistrationEvent.SaveData -> saveData()
            is RegistrationEvent.LoadReservation -> loadReservation(event.remoteId)
        }
    }

    private fun saveData() {
        val state = uiState.value
        if (!state.isSaveEnabled) return

        val reservation = state.reservation

        val customerInformation = Registration(
            collection = getDateNow().year.toString(),
            country = state.country,
            dateEnter = state.checkInDate,
            dateExit = state.checkOutDate,
            fee = state.rate.text,
            sex = state.sex,
            name = state.fullName.text,
            typeDocument = state.documentType,
            numberDocument = state.documentNumber.text,
            observation = state.observation.text,
            reasonTravel = state.travelReason,
            region = state.region,
            typeRoom = state.typeRoom,
            room = state.room.text
        )

        updateState { copy(loading = true) }

        executeTask(
            task = {
                // Antes de guardar se valida que la habitación no tenga otra reserva activa que
                // choque con las fechas, para evitar la doble ocupación. En modo check-in se
                // excluye la propia reserva que se está atendiendo para no auto-bloquearse.
                val availability = validateRoomAvailabilityUseCase.run(
                    ValidateRoomAvailabilityUseCase.Params(
                        room = customerInformation.room,
                        dateEnter = customerInformation.dateEnter,
                        dateExit = customerInformation.dateExit,
                        excludeReservationId = reservation?.id,
                        excludeRemoteId = reservation?.remoteId
                    )
                )

                when (availability) {
                    is RoomAvailability.Conflict -> availability
                    is RoomAvailability.Available -> {
                        // Modo check-in: primero se actualiza el estado de la reserva (Firebase + local),
                        // luego se registra al cliente. Cada paso degrada a "pendiente" si no hay conexión.
                        if (reservation != null) checkInReservationUseCase.run(reservation)
                        saveCustomerRegistrationUseCase.run(customerInformation)
                        availability
                    }
                }
            },
            onSuccess = { availability ->
                when (availability) {
                    is RoomAvailability.Conflict -> {
                        updateState { copy(loading = false) }
                        sendEffect(RegistrationEffect.ErrorSave(roomConflictMessage(availability.reservation)))
                    }
                    is RoomAvailability.Available -> {
                        resetForm()
                        if (reservation != null) {
                            sendEffect(RegistrationEffect.CheckInCompleted)
                        } else {
                            sendEffect(RegistrationEffect.SuccessSave("Información del cliente guardado correctamente"))
                        }
                    }
                }
            },
            onError = {
                updateState { copy(loading = false) }
                sendEffect(RegistrationEffect.ErrorSave(it.getMessage().orEmpty()))
            }
        )
    }

    private fun roomConflictMessage(reservation: Reservation): String =
        "La habitación ${reservation.room} ya tiene una reserva (${reservation.dateEnter} - ${reservation.dateExit}) que se cruza con las fechas seleccionadas."

    private fun loadReservation(remoteId: String) {
        executeTask(
            task = { getReservationByIdUseCase.run(remoteId) },
            onSuccess = { reservation ->
                updateState {
                    copy(
                        fullName = TextFieldValue(reservation.userName),
                        sex = reservation.sex,
                        country = reservation.country,
                        region = reservation.region,
                        documentType = reservation.typeDocument,
                        documentNumber = TextFieldValue(reservation.numberDocument),
                        checkInDate = reservation.dateEnter,
                        checkOutDate = reservation.dateExit,
                        typeRoom = reservation.typeRoom,
                        room = TextFieldValue(reservation.room),
                        rate = TextFieldValue(reservation.fee),
                        observation = TextFieldValue(reservation.observation),
                        reservation = reservation
                    )
                }
                loadRegionsForSelectedCountry(reservation.country)
            },
            onError = {
                sendEffect(RegistrationEffect.ErrorSave(it.getMessage().orEmpty()))
            }
        )
    }

    private fun loadRegionsForSelectedCountry(
        countryName: String,
        countries: List<Country> = uiState.value.countries
    ) {
        if (countryName.isEmpty()) return
        val country = countries.find { it.name == countryName } ?: return
        getRegions(country.id)
    }

    private fun valueChanged(value: Any, field: FieldRegistration){
        when(field){
            FieldRegistration.FULL_NAME -> updateState { copy(fullName = value as TextFieldValue) }
            FieldRegistration.SEX -> updateState { copy(sex = value as String) }
            FieldRegistration.COUNTRY_OF_RESIDENCE -> {
                updateState { copy(country = value as String) }
                loadRegionsForSelectedCountry(value as String)
            }
            FieldRegistration.REGION_OF_RESIDENCE -> updateState { copy(region = value as String) }
            FieldRegistration.DOCUMENT_TYPE -> updateState { copy(documentType = value as String) }
            FieldRegistration.DOCUMENT_NUMBER -> updateState { copy(documentNumber = value as TextFieldValue) }
            FieldRegistration.TRAVEL_REASON -> updateState { copy(travelReason = value as String) }
            FieldRegistration.CHECK_IN_DATE -> updateState { copy(checkInDate = value as String) }
            FieldRegistration.CHECK_OUT_DATE -> updateState { copy(checkOutDate = value as String) }
            FieldRegistration.TYPE_ROOM -> updateState { copy(typeRoom = value as String) }
            FieldRegistration.ROOM -> updateState { copy(room = value as TextFieldValue) }
            FieldRegistration.RATE -> updateState { copy(rate = value as TextFieldValue) }
            FieldRegistration.OBSERVATION -> updateState { copy(observation = value as TextFieldValue) }
        }
    }

    private fun getCatalogInformation(){
        executeThirdParallel(
            first = { getCountriesUseCase.run() },
            second = { getReasonTravelsUseCase.run() },
            third = { getTypeRoomUseCase.run() },
            onSuccess = { countries, reasons, typeRooms ->
                updateState {
                    copy(
                        countries = countries,
                        travelReasons = reasons,
                        typeRooms = typeRooms
                    )
                }
                // Si el formulario ya fue precargado (modo check-in), aseguramos las regiones del país.
                loadRegionsForSelectedCountry(uiState.value.country, countries)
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
            RegistrationState(
                countries = countries,
                travelReasons = travelReasons,
                typeRooms = typeRooms
            )
        }
    }
}
