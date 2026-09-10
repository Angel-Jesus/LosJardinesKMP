package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.repository.ReservationRepository
import kotlin.coroutines.cancellation.CancellationException

class GetReservationByIdUseCase(
    private val reservationRepository: ReservationRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(remoteId: String): Reservation = reservationRepository.getById(remoteId).getOrThrow()
}
