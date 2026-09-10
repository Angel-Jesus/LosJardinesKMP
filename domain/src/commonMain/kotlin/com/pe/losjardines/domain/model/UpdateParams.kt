package com.pe.losjardines.domain.model

import com.pe.losjardines.utils.dateToEpochMillis

data class UpdateParams(
    val registration: Registration?,
    val newValue: String,
    val fieldTypeRegister: FielTypeRegister?
)

enum class FielTypeRegister {
    FULL_NAME,
    SEX,
    COUNTRY_OF_RESIDENCE,
    REGION_OF_RESIDENCE,
    DOCUMENT_TYPE,
    DOCUMENT_NUMBER,
    TRAVEL_REASON,
    CHECK_IN_DATE,
    CHECK_OUT_DATE,
    TYPE_ROOMS,
    ROOM,
    RATE,
    OBSERVATION;

    companion object {
        fun FielTypeRegister.getValueByField(newValue: String): Any {
            return when (this) {
                CHECK_IN_DATE -> newValue.dateToEpochMillis() ?: 0L
                CHECK_OUT_DATE -> newValue.dateToEpochMillis() ?: 0L
                else -> newValue
            }
        }

        fun FielTypeRegister.getRegisterUpdate(newValue: String, registration: Registration): Registration {
            return when (this) {
                FULL_NAME -> registration.copy(name = newValue)
                SEX -> registration.copy(sex = newValue)
                COUNTRY_OF_RESIDENCE -> registration.copy(country = newValue)
                REGION_OF_RESIDENCE -> registration.copy(region = newValue)
                DOCUMENT_TYPE -> registration.copy(typeDocument = newValue)
                DOCUMENT_NUMBER -> registration.copy(numberDocument =  newValue)
                TRAVEL_REASON -> registration.copy(reasonTravel = newValue)
                CHECK_IN_DATE -> registration.copy(dateEnter = newValue)
                CHECK_OUT_DATE -> registration.copy(dateExit = newValue)
                TYPE_ROOMS -> registration.copy(typeRoom = newValue)
                ROOM -> registration.copy(room = newValue)
                RATE -> registration.copy(fee = newValue)
                OBSERVATION -> registration.copy(observation = newValue)
            }
        }
    }
}
