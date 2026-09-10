package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.utils.getCurrentMillis
import kotlin.coroutines.cancellation.CancellationException

class DeleteReservationUseCase(
    private val reservationRepository: ReservationRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(id: Long, remoteId: String) {
        val deletedAt = getCurrentMillis()
        val reservation = reservationRepository.getById(id).getOrThrow().copy(id = id, remoteId = remoteId)

        reservationRepository.delete(reservation, deletedAt).getOrThrow()
    }
}
