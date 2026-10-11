package com.pe.losjardines.usecases.content

import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.toReminder
import com.pe.losjardines.utils.reminder.ReminderScheduler

/**
 * Reprograma los recordatorios a partir de las reservas pendientes de check-in.
 *
 * Cubre las reservas creadas en otro dispositivo, las borradas desde otro lado y, en escritorio,
 * los recordatorios perdidos al cerrar la app. Se descartan los anteriores y se programan solo
 * los proximos [MAX_REMINDERS], por el limite de notificaciones pendientes de iOS.
 */
class SyncReservationRemindersUseCase(
    private val reminderScheduler: ReminderScheduler
) {
    fun run(reservations: List<Reservation>) {
        reminderScheduler.cancelAll()
        reservations
            .mapNotNull { it.toReminder() }
            .sortedBy { it.triggerAtMillis }
            .take(MAX_REMINDERS)
            .forEach(reminderScheduler::schedule)
    }

    private companion object {
        const val MAX_REMINDERS = 60
    }
}
