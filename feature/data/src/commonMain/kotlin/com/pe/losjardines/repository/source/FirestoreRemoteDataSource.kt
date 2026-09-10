package com.pe.losjardines.repository.source

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.firebase.base.BaseClient
import com.pe.losjardines.firebase.firestore.FirestoreConstance
import com.pe.losjardines.firebase.firestore.FirestoreService

import com.pe.losjardines.repository.firestore.mapper.toData
import com.pe.losjardines.repository.firestore.mapper.toDomain
import com.pe.losjardines.repository.firestore.mapper.toFirestoreField
import com.pe.losjardines.repository.firestore.mapper.toTrashData
import com.pe.losjardines.domain.model.FielTypeRegister
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.Room
import com.pe.losjardines.utils.NetworkChecker

internal class FirestoreRemoteDataSource(
    private val firestoreService: FirestoreService,
    networkChecker: NetworkChecker
): BaseClient(networkChecker), RemoteDataSource {
    override suspend fun sendClient(registration: Registration): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.send(registration.collection, registration.toData())
        }
    }

    override suspend fun sendToTrash(registration: Registration, dateDeleted: Long): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.sendTrash(registration.toTrashData(dateDeleted))
        }
    }

    override suspend fun deleteClient(registration: Registration): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.delete(registration.collection, registration.remoteId)
        }
    }

    override suspend fun updateClientField(
        registration: Registration,
        field: FielTypeRegister,
        value: Any
    ): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.update(
                registration.collection,
                registration.remoteId,
                mapOf(field.toFirestoreField() to value)
            )
        }
    }

    override suspend fun updateRoomState(room: Room): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.update(
                FirestoreConstance.ROOMS_COLLECTION,
                room.room,
                mapOf(FirestoreConstance.STATE_FIELD to room.state)
            )
        }
    }

    override suspend fun getRoomState(): Either<Failure, List<Room>> {
        return callFirestore {
            firestoreService.getRoomState().map { it.toData() }
        }
    }

    override suspend fun getRegistrationsByCollection(
        collection: String,
        dateInit: Long?,
        dateLast: Long?
    ): Either<Failure, List<Registration>> {
        return callFirestore {
            firestoreService.getRegistrations(collection, dateInit, dateLast).map { it.toDomain(collection) }
        }
    }

    override suspend fun getReservations(): Either<Failure, List<Reservation>> {
        return callFirestore {
            firestoreService.getReservations().map { it.toDomain() }
        }
    }

    override suspend fun getReservationsByStatus(
        status: String,
        limit: Long
    ): Either<Failure, List<Reservation>> {
        return callFirestore {
            firestoreService.getReservationsByStatus(status, limit).map { it.toDomain() }
        }
    }

    override suspend fun getReservationById(remoteId: String): Either<Failure, Reservation> {
        return callFirestore {
            firestoreService.getReservation(remoteId).toDomain()
        }
    }

    override suspend fun sendReservation(reservation: Reservation): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.sendReservation(reservation.toData())
        }
    }

    override suspend fun updateReservationAttentionState(
        reservation: Reservation,
        attentionState: String
    ): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.update(
                FirestoreConstance.RESERVATION_COLLECTION,
                reservation.remoteId,
                mapOf(FirestoreConstance.ATTENTION_STATE_FIELD to attentionState)
            )
        }
    }

    override suspend fun sendReservationToTrash(reservation: Reservation, dateDeleted: Long): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.sendTrash(reservation.toTrashData(dateDeleted))
        }
    }

    override suspend fun deleteReservation(reservation: Reservation): Either<Failure, Unit> {
        return callFirestore {
            firestoreService.delete(FirestoreConstance.RESERVATION_COLLECTION, reservation.remoteId)
        }
    }
}