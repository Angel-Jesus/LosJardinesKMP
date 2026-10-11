package com.pe.losjardines.di

import org.koin.core.module.Module

/** Provee el [com.pe.losjardines.utils.reminder.ReminderScheduler] nativo de cada plataforma. */
expect val reminderModule: Module
