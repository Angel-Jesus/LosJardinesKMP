package com.pe.losjardines.repository.db.mapper

import com.pe.losjardines.model.RegistrationDb
import com.pe.losjardines.model.TrashDb
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.utils.dateToEpochMillis
import com.pe.losjardines.utils.toLocalDate
import com.pe.losjardines.utils.toSmartString
import compelosjardinescache.Registration as RegistrationEntity

fun Registration.toData(state: String): RegistrationDb = RegistrationDb(
    id = this.id,
    collection = this.collection,
    idFirebase = this.remoteId,
    country = this.country,
    dateEnter = this.dateEnter.dateToEpochMillis(),
    dateExit = this.dateExit.dateToEpochMillis(),
    fee = this.fee.toDoubleOrNull(),
    name = this.name,
    sex = this.sex,
    typeDocument = this.typeDocument,
    numberDocument = this.numberDocument,
    observation = this.observation,
    reasonTravel = this.reasonTravel,
    region = this.region,
    typeRoom = this.typeRoom,
    room = this.room,
    companions = "",
    state = state
)

fun Registration.toTrashData(dateDeleted: Long, state: String): TrashDb = TrashDb(
    id = this.id,
    collection = this.collection,
    idFirebase = this.remoteId,
    country = this.country,
    dateEnter = this.dateEnter.dateToEpochMillis(),
    dateExit = this.dateExit.dateToEpochMillis(),
    fee = this.fee.toDoubleOrNull(),
    name = this.name,
    sex = this.sex,
    typeDocument = this.typeDocument,
    numberDocument = this.numberDocument,
    observation = this.observation,
    reasonTravel = this.reasonTravel,
    region = this.region,
    typeRoom = this.typeRoom,
    room = this.room,
    companions = "",
    dateDeleted = dateDeleted,
    state = state
)

fun RegistrationEntity.toDomain(): Registration = Registration(
    id = this.id,
    collection = this.collection,
    remoteId = this.idFirebase,
    country = this.country.orEmpty(),
    dateEnter = this.dateEnter.toLocalDate(),
    dateExit = this.dateExit.toLocalDate(),
    fee = this.fee.toSmartString(),
    name = this.name.orEmpty(),
    sex = this.sex.orEmpty(),
    typeDocument = this.typeDocument.orEmpty(),
    numberDocument = this.numberDocument.orEmpty(),
    observation = this.observation.orEmpty(),
    reasonTravel = this.reasonTravel.orEmpty(),
    region = this.region.orEmpty(),
    typeRoom = this.typeRoom.orEmpty(),
    room = this.room.orEmpty(),
    companions = emptyList() //this.companions
)