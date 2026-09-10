package com.pe.losjardines.repository.source

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.Country
import com.pe.losjardines.domain.model.TravelReason
import com.pe.losjardines.domain.model.Region
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.TypeRoom

internal interface LocalDataSource {
    suspend fun isSyncronized(): Boolean
    suspend fun syncRegions()
    suspend fun syncCountries()
    suspend fun syncReasonTravels()
    suspend fun syncTypeRooms()

    suspend fun getCountries(): Either<Failure, List<Country>>
    suspend fun getRegionsByCountry(countryId: String): Either<Failure, List<Region>>

    suspend fun getReasonTravels(): Either<Failure, List<TravelReason>>
    suspend fun getTypeRoom(): Either<Failure, List<TypeRoom>>

    suspend fun saveCustomerInformation(registration: Registration, state: String): Either<Failure, Unit>
    suspend fun getRegistrationById(id: Long): Either<Failure, Registration>
    suspend fun moveToTrash(registration: Registration, dateDeleted: Long, state: String): Either<Failure, Unit>
    suspend fun getClientsRegister(
        dateInit: Long,
        dateLast: Long,
        searchDni: String?
    ): Either<Failure, List<Registration>>
    suspend fun updateClientInformation(state: String, registration: Registration): Either<Failure, Unit>
    suspend fun deleteAllRegisters(): Either<Failure, Unit>
    suspend fun insertRegistrations(registrations: List<Registration>, state: String): Either<Failure, Unit>

    suspend fun saveReservation(reservation: Reservation, state: String): Either<Failure, Unit>
    suspend fun getReservationById(id: Long): Either<Failure, Reservation>
    suspend fun getReservationByRemoteId(remoteId: String): Either<Failure, Reservation>
    suspend fun moveReservationToTrash(reservation: Reservation, dateDeleted: Long, state: String): Either<Failure, Unit>
    suspend fun getReservations(
        state: String,
        limit: Long,
        offset: Long
    ): Either<Failure, List<Reservation>>
    suspend fun updateReservationAttentionState(id: Long, attentionState: String, state: String): Either<Failure, Unit>
    suspend fun deleteAllReservations(): Either<Failure, Unit>
    suspend fun insertReservations(reservations: List<Reservation>, state: String): Either<Failure, Unit>
}