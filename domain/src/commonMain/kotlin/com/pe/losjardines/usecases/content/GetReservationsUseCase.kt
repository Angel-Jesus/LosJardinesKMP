package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus
import com.pe.losjardines.domain.repository.ReservationRepository
import kotlin.coroutines.cancellation.CancellationException

class GetReservationsUseCase(
    private val reservationRepository: ReservationRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(state: ReservationStatus, page: Int): List<Reservation> {
        val limit = PAGE_SIZE.toLong()
        val offset = ((page - 1).coerceAtLeast(0) * PAGE_SIZE).toLong()

        return reservationRepository.getByStatus(state, limit, offset).getOrThrow()
    }

    companion object {
        const val PAGE_SIZE = 50
    }
}
