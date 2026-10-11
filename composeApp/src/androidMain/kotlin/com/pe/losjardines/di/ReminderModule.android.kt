package com.pe.losjardines.di

import com.pe.losjardines.utils.reminder.AndroidReminderScheduler
import com.pe.losjardines.utils.reminder.ReminderScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val reminderModule: Module = module {
    single<ReminderScheduler> { AndroidReminderScheduler(androidContext()) }
}
