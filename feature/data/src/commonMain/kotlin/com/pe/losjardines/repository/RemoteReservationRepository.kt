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

    override suspend fun register(reservation: Reservation): Either<Failure, Reservation> {
        val toSave = reservation.copy(remoteId = generateRemoteDocumentId())
        return remote.sendReservation(toSave).flatMap { Either.Success(toSave) }
    }

    override suspend fun getById(remoteId: String): Either<Failure, Reservation> = remote.getReservationById(remoteId)

    override suspend fun getByStatus(
        status: ReservationStatus,
        limit: Long,
        offset: Long
    ): Either<Failure, List<Reservation>> = remote.getReservationsByStatus(status.value, limit)

    override suspend fun updateAttentionState(
        reservation: Reservation,
        status: ReservationStatus
    ): Either<Failure, Unit> =
        remote.updateReservationAttentionState(reservation, status.value)

    override suspend fun delete(reservation: Reservation, deletedAt: Long): Either<Failure, Unit> =
        remote.sendReservationToTrash(reservation, deletedAt)
            .flatMap { remote.deleteReservation(reservation) }

    override suspend fun replaceWithRemote(): Either<Failure, Unit> = Either.Success(Unit)
}
