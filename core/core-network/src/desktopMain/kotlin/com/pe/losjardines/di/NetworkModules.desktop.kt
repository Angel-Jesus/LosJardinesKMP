package com.pe.losjardines.di

import com.pe.losjardines.utils.DesktopNetworkChecker
import com.pe.losjardines.utils.NetworkChecker
import org.koin.core.module.Module
import org.koin.dsl.module

actual val networkCheckerModule: Module = module {
    single<NetworkChecker> { DesktopNetworkChecker() }
}
