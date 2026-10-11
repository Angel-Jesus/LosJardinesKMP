package com.pe.losjardines.di

import com.pe.losjardines.navigation.NavigationViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val splashScreenModules = module{
    singleOf(::NavigationViewModel)
}

private val appModules: List<Module>
    get() = buildList {
        // Presentacion
        add(splashScreenModules)
        add(uiModules)
        // Dominio
        add(domainModules)
        // Datos e infraestructura
        addAll(dataModules)
        // Plataforma
        add(reminderModule)
    }

fun initKoinModularization(
    config: KoinAppDeclaration? = null
) {
    startKoin {
        config?.invoke(this)
        modules(appModules)
    }
}
