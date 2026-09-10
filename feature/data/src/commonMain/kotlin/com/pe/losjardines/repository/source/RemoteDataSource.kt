package com.pe.losjardines.repository.source

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.FielTypeRegister
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.Room

internal interface RemoteDataSource {
    suspend fun sendClient(registration: Registration): Either<Failure, Unit>
    suspend fun sendToTrash(registration: Registration, dateDeleted: Long): Either<Failure, Unit>
    suspend fun deleteClient(registration: Registration): Either<Failure, Unit>

    suspend fun sendReservation(reservation: Reservation): Either<Failure, Unit>
    suspend fun updateReservationAttentionState(reservation: Reservation, attentionState: String): Either<Failure, Unit>
    suspend fun sendReservationToTrash(reservation: Reservation, dateDeleted: Long): Either<Failure, Unit>
    suspend fun deleteReservation(reservation: Reservation): Either<Failure, Unit>
    suspend fun updateClientField(registration: Registration, field: FielTypeRegister, value: Any): Either<Failure, Unit>
    suspend fun updateRoomState(room: Room): Either<Failure, Unit>
    suspend fun getRoomState(): Either<Failure, List<Room>>
    suspend fun getRegistrationsByCollection(
        collection: String,
        dateInit: Long? = null,
        dateLast: Long? = null
    ): Either<Failure, List<Registration>>
    suspend fun getReservations(): Either<Failure, List<Reservation>>
    suspend fun getReservationsByStatus(
        status: String,
        limit: Long
    ): Either<Failure, List<Reservation>>

    suspend fun getReservationById(
        remoteId: String
    ): Either<Failure, Reservation>
}