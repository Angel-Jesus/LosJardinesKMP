package com.pe.losjardines.utils.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.pe.losjardines.utils.getCurrentMillis
import java.util.concurrent.TimeUnit

/**
 * Programa cada recordatorio como un trabajo unico de WorkManager con retraso inicial.
 *
 * WorkManager persiste el trabajo, asi que se ejecuta aunque la app se cierre o el equipo se
 * reinicie. La hora no es exacta: en modo Doze el sistema puede diferirlo algunos minutos.
 */
class AndroidReminderScheduler(context: Context) : ReminderScheduler {

    private val workManager = WorkManager.getInstance(context)

    override fun schedule(reminder: Reminder) {
        val delay = (reminder.triggerAtMillis - getCurrentMillis()).coerceAtLeast(0)

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ReminderWorker.KEY_ID to reminder.id,
                    ReminderWorker.KEY_TITLE to reminder.title,
                    ReminderWorker.KEY_MESSAGE to reminder.message
                )
            )
            .addTag(TAG)
            .build()

        workManager.enqueueUniqueWork(workName(reminder.id), ExistingWorkPolicy.REPLACE, request)
    }

    override fun cancel(id: String) {
        workManager.cancelUniqueWork(workName(id))
    }

    override fun cancelAll() {
        workManager.cancelAllWorkByTag(TAG)
    }

    private fun workName(id: String) = "$TAG-$id"

    private companion object {
        const val TAG = "reminder"
    }
}
