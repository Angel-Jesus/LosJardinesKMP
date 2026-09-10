package com.pe.losjardines.repository.firestore.mapper

import com.pe.losjardines.firebase.firestore.model.RegistrationNetwork
import com.pe.losjardines.firebase.firestore.model.TrashNetwork
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.utils.dateToEpochMillis
import com.pe.losjardines.utils.toLocalDate

fun Registration.toData(): RegistrationNetwork = RegistrationNetwork(
    id = this.remoteId,
    country = this.country,
    dateEnter = this.dateEnter.dateToEpochMillis() ?: 0L,
    dateExit = this.dateExit.dateToEpochMillis() ?: 0L,
    fee = this.fee,
    name = this.name,
    sex = this.sex,
    typeDocument = this.typeDocument,
    numberDocument = this.numberDocument,
    observation = this.observation,
    reasonTravel = this.reasonTravel,
    region = this.region,
    room = this.room,
    typeRoom = this.typeRoom,
    companions = this.companions
)

fun RegistrationNetwork.toDomain(collection: String): Registration = Registration(
    collection = collection,
    remoteId = this.id,
    country = this.country,
    dateEnter = this.dateEnter.toLocalDate(),
    dateExit = this.dateExit.toLocalDate(),
    fee = this.fee,
    name = this.name,
    sex = this.sex,
    typeDocument = this.typeDocument,
    numberDocument = this.numberDocument,
    observation = this.observation,
    reasonTravel = this.reasonTravel,
    region = this.region,
    typeRoom = this.typeRoom,
    room = this.room,
    companions = this.companions
)

fun Registration.toTrashData(dateDeleted: Long): TrashNetwork = TrashNetwork(
    id = this.remoteId,
    country = this.country,
    dateEnter = this.dateEnter.dateToEpochMillis() ?: 0L,
    dateExit = this.dateExit.dateToEpochMillis() ?: 0L,
    fee = this.fee,
    name = this.name,
    sex = this.sex,
    typeDocument = this.typeDocument,
    numberDocument = this.numberDocument,
    observation = this.observation,
    reasonTravel = this.reasonTravel,
    region = this.region,
    room = this.room,
    companions = this.companions,
    dateDeleted = dateDeleted
)