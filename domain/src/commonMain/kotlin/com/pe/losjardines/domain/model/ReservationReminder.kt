package com.pe.losjardines.domain.model

import com.pe.losjardines.utils.dateAtLocalTimeToEpochMillis
import com.pe.losjardines.utils.getCurrentMillis
import com.pe.losjardines.utils.reminder.Reminder

/** Hora local del dia de ingreso a la que se avisa de una reserva. */
private const val REMINDER_HOUR = 8

/** Identificador del recordatorio de una reserva; estable para poder reemplazarlo o cancelarlo. */
val Reservation.reminderId: String get() = "reservation-$remoteId"

/**
 * Recordatorio del dia de ingreso de la reserva, o `null` si no aplica: sin identificador
 * remoto, con fecha invalida, ya no esta pendiente de check-in o la hora ya paso.
 */
fun Reservation.toReminder(nowMillis: Long = getCurrentMillis()): Reminder? {
    if (remoteId.isBlank() || attentionState != ReservationStatus.CHECK_IN.value) return null

    val triggerAt = dateEnter.dateAtLocalTimeToEpochMillis(REMINDER_HOUR) ?: return null
    if (triggerAt <= nowMillis) return null

    return Reminder(
        id = reminderId,
        title = "Reserva para hoy",
        message = "$userName ingresa hoy a la habitación $room ($typeRoom).",
        triggerAtMillis = triggerAt
    )
}
