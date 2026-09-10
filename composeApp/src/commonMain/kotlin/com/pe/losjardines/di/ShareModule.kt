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

expect val networkUtilsModule: Module

private val appModules: List<Module>
    get() = listOf(
        // Presentacion
        splashScreenModules,
        uiModules,
        // Dominio
        domainModules,
        // Datos
        dataModules,
        firebaseModules,
        databaseModules,
        networkUtilsModule,
    )

fun initKoinModularization(
    config: KoinAppDeclaration? = null
) {
    startKoin {
        config?.invoke(this)
        modules(appModules)
    }
}
