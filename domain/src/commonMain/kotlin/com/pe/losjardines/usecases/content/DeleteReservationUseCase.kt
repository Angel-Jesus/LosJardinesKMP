package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.utils.getCurrentMillis
import kotlin.coroutines.cancellation.CancellationException

class DeleteReservationUseCase(
    private val reservationRepository: ReservationRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(reservation: Reservation) {
        reservationRepository.delete(reservation, getCurrentMillis()).getOrThrow()
    }
}
