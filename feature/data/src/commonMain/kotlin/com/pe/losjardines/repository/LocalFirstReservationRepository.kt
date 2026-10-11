package com.pe.losjardines.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.extensions.flatMap
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.repository.source.LocalDataSource
import com.pe.losjardines.repository.source.RemoteDataSource
import com.pe.losjardines.utils.StateProcess
import com.pe.losjardines.utils.generateRemoteDocumentId

/**
 * Estrategia de escritorio para reservas: base local como fuente de verdad y sincronizacion
 * hacia la nube, degradando a PENDING_* cuando no hay conexion.
 */
internal class LocalFirstReservationRepository(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) : ReservationRepository {

    override suspend fun register(reservation: Reservation): Either<Failure, Reservation> {
        val toSave = reservation.copy(remoteId = generateRemoteDocumentId())

        return resolveWriteState(StateProcess.PENDING_INSERT) { remote.sendReservation(toSave) }
            .flatMap { state -> local.saveReservation(toSave, state.description) }
            .flatMap { Either.Success(toSave) }
    }

    override suspend fun getById(remoteId: String): Either<Failure, Reservation> =
        local.getReservationByRemoteId(remoteId)

    override suspend fun getByStatus(
        status: ReservationStatus,
        limit: Long,
        offset: Long
    ): Either<Failure, List<Reservation>> =
        local.getReservations(status.value, limit, offset)

    override suspend fun updateAttentionState(
        reservation: Reservation,
        status: ReservationStatus
    ): Either<Failure, Unit> {
        // Sin fila local no hay nada que actualizar; se mantiene el comportamiento previo de
        // terminar sin error en lugar de fallar.
        val id = reservation.id ?: return Either.Success(Unit)

        return resolveWriteState(StateProcess.PENDING_UPDATE) {
            remote.updateReservationAttentionState(reservation, status.value)
        }.flatMap { state -> local.updateReservationAttentionState(id, status.value, state.description) }
    }

    override suspend fun delete(reservation: Reservation, deletedAt: Long): Either<Failure, Unit> =
        resolveWriteState(StateProcess.PENDING_DELETE) { remote.sendReservationToTrash(reservation, deletedAt) }
            .flatMap { state ->
                if (state != StateProcess.SYNC) Either.Success(state)
                else resolveWriteState(StateProcess.PENDING_DELETE) { remote.deleteReservation(reservation) }
            }
            .flatMap { state -> local.moveReservationToTrash(reservation, deletedAt, state.description) }

    override suspend fun replaceWithRemote(): Either<Failure, Unit> =
        remote.getReservations()
            .flatMap { reservations ->
                local.deleteAllReservations()
                    .flatMap { local.insertReservations(reservations, StateProcess.SYNC.description) }
            }
}
