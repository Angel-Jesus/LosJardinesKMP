package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.repository.ReservationRepository
import kotlin.coroutines.cancellation.CancellationException

/** Descarta las reservas guardadas y las repuebla con las de la nube. */
class UpdateReservationByCloudUseCase(
    private val reservationRepository: ReservationRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run() {
        reservationRepository.replaceWithRemote().getOrThrow()
    }
}
