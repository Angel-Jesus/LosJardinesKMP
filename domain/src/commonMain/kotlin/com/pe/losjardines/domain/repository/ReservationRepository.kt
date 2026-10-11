package com.pe.losjardines.domain.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus

interface ReservationRepository {
    /** Registra la reserva y la devuelve con el `remoteId` que se le asigno. */
    suspend fun register(reservation: Reservation): Either<Failure, Reservation>
    suspend fun getById(remoteId: String): Either<Failure, Reservation>
    suspend fun getByStatus(
        status: ReservationStatus,
        limit: Long,
        offset: Long
    ): Either<Failure, List<Reservation>>

    suspend fun updateAttentionState(
        reservation: Reservation,
        status: ReservationStatus
    ): Either<Failure, Unit>

    suspend fun delete(reservation: Reservation, deletedAt: Long): Either<Failure, Unit>

    suspend fun replaceWithRemote(): Either<Failure, Unit>
}
