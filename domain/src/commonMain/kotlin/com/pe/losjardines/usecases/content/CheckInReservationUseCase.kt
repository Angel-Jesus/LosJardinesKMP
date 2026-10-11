package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus
import com.pe.losjardines.domain.model.reminderId
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.utils.reminder.ReminderScheduler
import kotlin.coroutines.cancellation.CancellationException

/**
 * Realiza el check-in de una reserva: pasa su estado de atencion a [ReservationStatus.OCCUPIED].
 */
class CheckInReservationUseCase(
    private val reservationRepository: ReservationRepository,
    private val reminderScheduler: ReminderScheduler
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(reservation: Reservation) {
        reservationRepository.updateAttentionState(reservation, ReservationStatus.OCCUPIED).getOrThrow()
        reminderScheduler.cancel(reservation.reminderId)
    }
}
