package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.toReminder
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.utils.reminder.ReminderScheduler
import kotlin.coroutines.cancellation.CancellationException

class SaveReservationUseCase(
    private val reservationRepository: ReservationRepository,
    private val reminderScheduler: ReminderScheduler
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(reservation: Reservation) {
        val saved = reservationRepository.register(reservation).getOrThrow()
        saved.toReminder()?.let(reminderScheduler::schedule)
    }
}
