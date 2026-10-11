package com.pe.losjardines.utils.reminder

import com.pe.losjardines.utils.getCurrentMillis
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.awt.Color
import java.awt.GraphicsEnvironment
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.milliseconds

/**
 * En escritorio no hay un planificador del sistema accesible desde la JVM: cada recordatorio es
 * una corrutina que espera hasta su hora y lo muestra en la bandeja del sistema.
 *
 * Solo funciona mientras la app esta abierta. Al iniciarla, los recordatorios se vuelven a
 * programar desde las reservas guardadas.
 */
class DesktopReminderScheduler : ReminderScheduler {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val jobs = ConcurrentHashMap<String, Job>()

    private val trayIcon: TrayIcon? by lazy { createTrayIcon() }

    override fun schedule(reminder: Reminder) {
        val delayMillis = reminder.triggerAtMillis - getCurrentMillis()
        if (delayMillis <= 0) return

        jobs.remove(reminder.id)?.cancel()
        jobs[reminder.id] = scope.launch {
            delay(delayMillis.milliseconds)
            show(reminder)
            jobs.remove(reminder.id)
        }
    }

    override fun cancel(id: String) {
        jobs.remove(id)?.cancel()
    }

    override fun cancelAll() {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
    }

    private fun show(reminder: Reminder) {
        val icon = trayIcon
        if (icon == null) {
            println("Recordatorio: ${reminder.title} - ${reminder.message}")
            return
        }
        icon.displayMessage(reminder.title, reminder.message, TrayIcon.MessageType.INFO)
    }

    private fun createTrayIcon(): TrayIcon? {
        if (GraphicsEnvironment.isHeadless() || !SystemTray.isSupported()) return null
        return try {
            TrayIcon(placeholderImage(), "Los Jardines").apply {
                isImageAutoSize = true
                SystemTray.getSystemTray().add(this)
            }
        } catch (_: Exception) {
            null
        }
    }

    // La bandeja exige una imagen; se dibuja un circulo simple para no depender de recursos.
    private fun placeholderImage(): BufferedImage {
        val size = 16
        return BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB).apply {
            createGraphics().run {
                color = Color(0x2E, 0x7D, 0x32)
                fillOval(0, 0, size, size)
                dispose()
            }
        }
    }
}
