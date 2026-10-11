package com.pe.losjardines.usecases.content

import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus
import com.pe.losjardines.domain.model.toReminder
import com.pe.losjardines.utils.dateAtLocalTimeToEpochMillis
import com.pe.losjardines.utils.reminder.Reminder
import com.pe.losjardines.utils.reminder.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Valida que los recordatorios se programen solo para reservas pendientes de check-in con fecha
 * futura, a las 8:00 del dia de ingreso, y que la sincronizacion reemplace los anteriores.
 */
class SyncReservationRemindersUseCaseTest {

    private val now = "01/07/2026".dateAtLocalTimeToEpochMillis(12)!!

    @Test
    fun `el recordatorio se dispara a las 8 del dia de ingreso`() {
        val reminder = reservation(remoteId = "r1", dateEnter = "10/07/2026").toReminder(now)!!

        assertEquals("reservation-r1", reminder.id)
        assertEquals("10/07/2026".dateAtLocalTimeToEpochMillis(8), reminder.triggerAtMillis)
    }

    @Test
    fun `no hay recordatorio si la hora ya paso, ya se hizo check-in o falta el id`() {
        assertNull(reservation(remoteId = "r1", dateEnter = "01/07/2026").toReminder(now))
        assertNull(
            reservation(remoteId = "r1", dateEnter = "10/07/2026", attentionState = ReservationStatus.OCCUPIED.value)
                .toReminder(now)
        )
        assertNull(reservation(remoteId = "", dateEnter = "10/07/2026").toReminder(now))
        assertNull(reservation(remoteId = "r1", dateEnter = "fecha").toReminder(now))
    }

    @Test
    fun `la sincronizacion descarta los anteriores y programa solo los validos`() {
        val scheduler = RecordingScheduler()
        val future = "10/07/2099"

        SyncReservationRemindersUseCase(scheduler).run(
            listOf(
                reservation(remoteId = "a", dateEnter = future),
                reservation(remoteId = "b", dateEnter = "01/01/2020"),
                reservation(remoteId = "c", dateEnter = future, attentionState = ReservationStatus.OCCUPIED.value)
            )
        )

        assertTrue(scheduler.cancelledAll)
        assertEquals(listOf("reservation-a"), scheduler.scheduled.map { it.id })
    }

    private class RecordingScheduler : ReminderScheduler {
        val scheduled = mutableListOf<Reminder>()
        var cancelledAll = false

        override fun schedule(reminder: Reminder) {
            scheduled += reminder
        }

        override fun cancel(id: String) {
            scheduled.removeAll { it.id == id }
        }

        override fun cancelAll() {
            cancelledAll = true
            scheduled.clear()
        }
    }

    private fun reservation(
        remoteId: String,
        dateEnter: String,
        attentionState: String = ReservationStatus.CHECK_IN.value
    ) = Reservation(
        collection = "2026",
        remoteId = remoteId,
        userName = "Ana Pérez",
        dateEnter = dateEnter,
        dateExit = dateEnter,
        fee = "100",
        sex = "F",
        typeDocument = "DNI",
        numberDocument = "12345678",
        country = "Perú",
        region = "Lima",
        typeRoom = "Doble",
        room = "101",
        observation = "",
        attentionState = attentionState
    )
}
