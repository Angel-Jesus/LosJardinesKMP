package com.pe.losjardines.utils.reminder

import com.pe.losjardines.utils.getCurrentMillis
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

/**
 * Registra cada recordatorio como una notificacion local en `UNUserNotificationCenter`.
 *
 * iOS la entrega aunque la app este cerrada, sin necesidad de tareas en segundo plano. El
 * sistema admite como maximo 64 notificaciones pendientes por app.
 */
class IosReminderScheduler : ReminderScheduler {

    private val center = UNUserNotificationCenter.currentNotificationCenter()
    private var authorizationRequested = false

    override fun schedule(reminder: Reminder) {
        requestAuthorizationOnce()

        val seconds = (reminder.triggerAtMillis - getCurrentMillis()) / 1000.0
        // El disparador por intervalo exige un valor mayor que cero.
        if (seconds <= 0) return

        val content = UNMutableNotificationContent().apply {
            setTitle(reminder.title)
            setBody(reminder.message)
            setSound(UNNotificationSound.defaultSound)
        }
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(seconds, repeats = false)
        val request = UNNotificationRequest.requestWithIdentifier(reminder.id, content, trigger)

        // Mismo identificador = reemplaza la notificacion pendiente anterior.
        center.addNotificationRequest(request, withCompletionHandler = null)
    }

    override fun cancel(id: String) {
        center.removePendingNotificationRequestsWithIdentifiers(listOf(id))
    }

    override fun cancelAll() {
        center.removeAllPendingNotificationRequests()
    }

    // El sistema solo muestra el dialogo la primera vez; las siguientes llamadas no hacen nada.
    private fun requestAuthorizationOnce() {
        if (authorizationRequested) return
        authorizationRequested = true
        center.requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
        ) { _, _ -> }
    }
}
