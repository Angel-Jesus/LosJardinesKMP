package com.pe.losjardines.di

import com.pe.losjardines.report.ExcelGenerator
import com.pe.losjardines.repository.AuthRepository
import com.pe.losjardines.repository.DatabaseRepository
import com.pe.losjardines.repository.FirestoreRepository
import com.pe.losjardines.repository.auth.AuthRepositoryImpl
import com.pe.losjardines.repository.db.DatabaseRepositoryImpl
import com.pe.losjardines.repository.firestore.FirestoreRepositoryImpl
import com.pe.losjardines.repository.report.ExcelEditor
import org.koin.core.module.Module
import org.koin.dsl.module

private val repositoryModules = module {
    single<AuthRepository>{ AuthRepositoryImpl(get(), get()) }
    single<FirestoreRepository>{ FirestoreRepositoryImpl(get(), get()) }
    single<DatabaseRepository> { DatabaseRepositoryImpl(get()) }
    single<ExcelGenerator> { ExcelEditor() }
}

/**
 * Fachada de la capa de datos: los modulos de Koin que necesita el grafo de la aplicacion.
 *
 * El modulo de aplicacion solo declara esta lista, sin dependender de core-network ni de
 * core-database.
 */
val dataModules: List<Module> = listOf(
    repositoryModules,
    firebaseModules,
    databaseModules
)
