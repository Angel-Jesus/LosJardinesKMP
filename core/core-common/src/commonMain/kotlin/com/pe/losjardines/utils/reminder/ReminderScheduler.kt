package com.pe.losjardines.utils.reminder

/**
 * Notificacion local programada para un momento concreto.
 *
 * @property id identificador estable: programar dos veces el mismo [id] reemplaza el anterior.
 * @property triggerAtMillis instante (epoch millis) en el que debe mostrarse.
 */
data class Reminder(
    val id: String,
    val title: String,
    val message: String,
    val triggerAtMillis: Long
)

/**
 * Programa notificaciones locales con el mecanismo nativo de cada plataforma:
 *
 * - **Android** → WorkManager (sobrevive al cierre de la app y a reinicios del equipo).
 * - **iOS** → `UNUserNotificationCenter` (el sistema la entrega aunque la app este cerrada).
 * - **Desktop** → temporizador en proceso + bandeja del sistema (solo mientras la app esta abierta).
 *
 * Es de mejor esfuerzo: ninguna operacion lanza excepciones si la plataforma no puede notificar.
 */
interface ReminderScheduler {
    fun schedule(reminder: Reminder)
    fun cancel(id: String)

    /** Cancela todos los recordatorios programados por la app. */
    fun cancelAll()
}
