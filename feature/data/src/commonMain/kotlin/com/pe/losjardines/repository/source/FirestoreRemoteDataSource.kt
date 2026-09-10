package com.pe.losjardines.repository.source

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.firebase.base.BaseClient
import com.pe.losjardines.firebase.firestore.FirestoreConstance
import com.pe.losjardines.firebase.firestore.FirestoreManager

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
    private val firebaseManager: FirestoreManager,
    networkChecker: NetworkChecker
): BaseClient(networkChecker), RemoteDataSource {
    override suspend fun sendClient(registration: Registration): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.send(registration.collection, registration.toData())
        }
    }

    override suspend fun sendToTrash(registration: Registration, dateDeleted: Long): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.sendTrash(registration.toTrashData(dateDeleted))
        }
    }

    override suspend fun deleteClient(registration: Registration): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.delete(registration.collection, registration.remoteId)
        }
    }

    override suspend fun updateClientField(
        registration: Registration,
        field: FielTypeRegister,
        value: Any
    ): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.update(
                registration.collection,
                registration.remoteId,
                mapOf(field.toFirestoreField() to value)
            )
        }
    }

    override suspend fun updateRoomState(room: Room): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.update(
                FirestoreConstance.ROOMS_COLLECTION,
                room.room,
                mapOf(FirestoreConstance.STATE_FIELD to room.state)
            )
        }
    }

    override suspend fun getRoomState(): Either<Failure, List<Room>> {
        return callFirestore {
            firebaseManager.getRoomState().map { it.toData() }
        }
    }

    override suspend fun getRegistrationsByCollection(collection: String): Either<Failure, List<Registration>> {
        return callFirestore {
            firebaseManager.getRegistrations(collection).map { it.toDomain(collection) }
        }
    }

    override suspend fun getReservationsByCollection(): Either<Failure, List<Reservation>> {
        return callFirestore {
            firebaseManager.getReservations().map { it.toDomain() }
        }
    }

    override suspend fun sendReservation(reservation: Reservation): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.sendReservation(reservation.toData())
        }
    }

    override suspend fun updateReservationAttentionState(
        reservation: Reservation,
        attentionState: String
    ): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.update(
                FirestoreConstance.RESERVATION_COLLECTION,
                reservation.remoteId,
                mapOf(FirestoreConstance.ATTENTION_STATE_FIELD to attentionState)
            )
        }
    }

    override suspend fun sendReservationToTrash(reservation: Reservation, dateDeleted: Long): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.sendTrash(reservation.toTrashData(dateDeleted))
        }
    }

    override suspend fun deleteReservation(reservation: Reservation): Either<Failure, Unit> {
        return callFirestore {
            firebaseManager.delete(FirestoreConstance.RESERVATION_COLLECTION, reservation.remoteId)
        }
    }
}