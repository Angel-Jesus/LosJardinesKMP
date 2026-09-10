package com.pe.losjardines.domain.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus

/**
 * Reservas de habitacion.
 *
 * Igual que [ClientRepository], las escrituras se dan por hechas cuando devuelven
 * [Either.Success] aunque el dispositivo este sin red.
 */
interface ReservationRepository {
    suspend fun register(reservation: Reservation): Either<Failure, Unit>
    suspend fun getById(id: Long): Either<Failure, Reservation>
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

    /** Reemplaza las reservas guardadas por las de la nube. */
    suspend fun replaceWithRemote(): Either<Failure, Unit>
}
