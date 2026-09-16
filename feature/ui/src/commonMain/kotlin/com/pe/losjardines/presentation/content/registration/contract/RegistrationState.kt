package com.pe.losjardines.presentation.content.registration.contract

import androidx.compose.ui.text.input.TextFieldValue
import com.pe.losjardines.base.ui.BaseUiState
import com.pe.losjardines.domain.model.Country
import com.pe.losjardines.domain.model.Region
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.TravelReason
import com.pe.losjardines.domain.model.TypeRoom
import com.pe.losjardines.presentation.content.utils.DocumentType
import com.pe.losjardines.utils.companions.EMPTY
import com.pe.losjardines.utils.getDayNow
import com.pe.losjardines.utils.toDateStringResult

data class RegistrationState(
    // Formulario
    val fullName: TextFieldValue = TextFieldValue(),
    val sex: String = String.EMPTY,
    val country: String = String.EMPTY,
    val region: String = String.EMPTY,
    val travelReason: String = String.EMPTY,
    val documentType: String = DocumentType.DNI.type,
    val documentNumber: TextFieldValue = TextFieldValue(),
    val checkInDate: String = getDayNow().toDateStringResult(),
    val checkOutDate: String = String.EMPTY,
    val typeRoom: String = String.EMPTY,
    val room: TextFieldValue = TextFieldValue(),
    val rate: TextFieldValue = TextFieldValue(),
    val observation: TextFieldValue = TextFieldValue(),
    /** Reserva de origen cuando la pantalla opera en modo check-in; `null` en registro normal. */
    val reservation: Reservation? = null,

    // Catálogos
    val countries: List<Country> = emptyList(),
    val regions: List<Region> = emptyList(),
    val travelReasons: List<TravelReason> = emptyList(),
    val typeRooms: List<TypeRoom> = emptyList(),

    val loading: Boolean = false
): BaseUiState {

    val isSaveEnabled: Boolean
        get() = fullName.text.isNotEmpty() &&
                sex.isNotEmpty() &&
                country.isNotEmpty() &&
                isRegionValid &&
                travelReason.isNotEmpty() &&
                documentType.isNotEmpty() &&
                documentNumber.text.isNotEmpty() &&
                checkInDate.isNotEmpty() &&
                room.text.isNotEmpty() &&
                rate.text.isNotEmpty() &&
                !loading

    // La región solo es obligatoria para residentes en Perú.
    private val isRegionValid: Boolean
        get() = country != COUNTRY_REGION_REQUIRED || region.isNotEmpty()

    private companion object {
        const val COUNTRY_REGION_REQUIRED = "Perú"
    }
}
