package com.pe.losjardines.repository.source

import com.pe.losjardines.base.database.BaseDatabase
import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.db.DatabaseManager

import com.pe.losjardines.repository.db.mapper.toData
import com.pe.losjardines.repository.db.mapper.toDomain
import com.pe.losjardines.repository.db.mapper.toTrashData
import com.pe.losjardines.domain.model.Country
import com.pe.losjardines.domain.model.Region
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.TravelReason
import com.pe.losjardines.domain.model.TypeRoom

internal class DatabaseLocalDataSource(
    private val databaseManager: DatabaseManager
): BaseDatabase(), LocalDataSource {
    override suspend fun isSyncronized(): Boolean = databaseManager.isSyncronized()

    override suspend fun syncRegions() = databaseManager.syncRegion()

    override suspend fun syncCountries() = databaseManager.syncCountry()

    override suspend fun syncReasonTravels() = databaseManager.syncReasonTravels()
    override suspend fun syncTypeRooms() = databaseManager.syncTypeRooms()


    override suspend fun getCountries(): Either<Failure, List<Country>> {
        return callDatabase {
            databaseManager.getCountries().map { it.toDomain() }
        }
    }

    override suspend fun getRegionsByCountry(countryId: String): Either<Failure, List<Region>> {
        return callDatabase {
            databaseManager.getRegionsByCountry(countryId).map { it.toDomain() }
        }
    }

    override suspend fun getReasonTravels(): Either<Failure, List<TravelReason>> {
        return callDatabase {
            databaseManager.getReasonTravels().map { it.toDomain() }
        }
    }

    override suspend fun getTypeRoom(): Either<Failure, List<TypeRoom>> {
        return callDatabase {
            databaseManager.getTypeRoom().map { it.toDomain() }
        }
    }

    override suspend fun saveCustomerInformation(registration: Registration, state: String): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.saveCustomerInformation(registration.toData(state))
        }
    }

    override suspend fun getRegistrationById(id: Long): Either<Failure, Registration> {
        return callDatabase {
            databaseManager.getRegistrationById(id)?.toDomain()
        }
    }

    override suspend fun moveToTrash(
        registration: Registration,
        dateDeleted: Long,
        state: String
    ): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.moveToTrash(
                registration.toTrashData(dateDeleted, state),
                registration.id ?: 0L
            )
        }
    }

    override suspend fun getClientsRegister(
        dateInit: Long,
        dateLast: Long,
        searchDni: String?
    ): Either<Failure, List<Registration>> {
        return callDatabase {
            databaseManager.getClientsRegister(dateInit, dateLast, searchDni.orEmpty()).map { it.toDomain() }
        }
    }

    override suspend fun updateClientInformation(state: String, registration: Registration): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.updateClientInformation(registration.toData(state))
        }
    }

    override suspend fun deleteAllRegisters(): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.deleteAllRegistration()
        }
    }

    override suspend fun insertRegistrations(registrations: List<Registration>, state: String): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.insertRegistrations(registrations.map { it.toData(state) })
        }
    }

    override suspend fun saveReservation(reservation: Reservation, state: String): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.saveReservation(reservation.toData(state))
        }
    }

    override suspend fun getReservationById(id: Long): Either<Failure, Reservation> {
        return callDatabase {
            databaseManager.getReservationById(id)?.toDomain()
        }
    }

    override suspend fun getReservationByRemoteId(remoteId: String): Either<Failure, Reservation> {
        return callDatabase {
            databaseManager.getReservationByRemoteId(remoteId)?.toDomain()
        }
    }

    override suspend fun moveReservationToTrash(
        reservation: Reservation,
        dateDeleted: Long,
        state: String
    ): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.moveReservationToTrash(
                reservation.toTrashData(dateDeleted, state),
                reservation.id ?: 0L
            )
        }
    }

    override suspend fun getReservations(
        state: String,
        limit: Long,
        offset: Long
    ): Either<Failure, List<Reservation>> {
        return callDatabase {
            databaseManager.getReservations(state, limit, offset).map { it.toDomain() }
        }
    }

    override suspend fun updateReservationAttentionState(id: Long, attentionState: String, state: String): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.updateReservationAttentionState(id, attentionState, state)
        }
    }

    override suspend fun deleteAllReservations(): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.deleteAllReservations()
        }
    }

    override suspend fun insertReservations(reservations: List<Reservation>, state: String): Either<Failure, Unit> {
        return callDatabase {
            databaseManager.insertReservations(reservations.map { it.toData(state) })
        }
    }
}