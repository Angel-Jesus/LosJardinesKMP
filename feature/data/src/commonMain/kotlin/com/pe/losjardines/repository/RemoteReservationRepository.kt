package com.pe.losjardines.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.extensions.flatMap
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.repository.source.RemoteDataSource
import com.pe.losjardines.utils.generateRemoteDocumentId

/**
 * Estrategia de movil para reservas: sin base local, todo se consume de la nube.
 *
 * El filtrado por estado y la paginacion se resuelven en memoria sobre la coleccion remota, que
 * se lee entera en cada consulta.
 */
internal class RemoteReservationRepository(
    private val remote: RemoteDataSource
) : ReservationRepository {

    override suspend fun register(reservation: Reservation): Either<Failure, Unit> =
        remote.sendReservation(reservation.copy(remoteId = generateRemoteDocumentId()))

    override suspend fun getById(remoteId: String): Either<Failure, Reservation> =
        remote.getReservationsByCollection().flatMap { reservations ->
            reservations.firstOrNull { it.remoteId == remoteId }
                ?.let { Either.Success(it) }
                ?: Either.Error(Failure.UnknownFailure("Reserva no encontrada en la nube: $remoteId"))
        }

    override suspend fun getByStatus(
        status: ReservationStatus,
        limit: Long,
        offset: Long
    ): Either<Failure, List<Reservation>> =
        remote.getReservationsByCollection().map { reservations ->
            reservations
                .filter { it.attentionState == status.value }
                .drop(offset.toInt())
                .take(limit.toInt())
        }

    override suspend fun updateAttentionState(
        reservation: Reservation,
        status: ReservationStatus
    ): Either<Failure, Unit> =
        remote.updateReservationAttentionState(reservation, status.value)

    override suspend fun delete(reservation: Reservation, deletedAt: Long): Either<Failure, Unit> =
        remote.sendReservationToTrash(reservation, deletedAt)
            .flatMap { remote.deleteReservation(reservation) }

    /** En movil los datos ya se leen en vivo, asi que no hay nada que repoblar. */
    override suspend fun replaceWithRemote(): Either<Failure, Unit> = Either.Success(Unit)
}
