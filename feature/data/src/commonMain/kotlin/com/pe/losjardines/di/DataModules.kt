package com.pe.losjardines.di

import com.pe.losjardines.domain.repository.AuthRepository
import com.pe.losjardines.domain.repository.CatalogRepository
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.domain.repository.RoomRepository
import com.pe.losjardines.report.ExcelGenerator
import com.pe.losjardines.repository.CatalogRepositoryImpl
import com.pe.losjardines.repository.ClientRepositoryImpl
import com.pe.losjardines.repository.ReservationRepositoryImpl
import com.pe.losjardines.repository.RoomRepositoryImpl
import com.pe.losjardines.repository.auth.AuthRepositoryImpl
import com.pe.losjardines.repository.report.ExcelEditor
import com.pe.losjardines.repository.source.DatabaseLocalDataSource
import com.pe.losjardines.repository.source.FirestoreRemoteDataSource
import com.pe.losjardines.repository.source.LocalDataSource
import com.pe.losjardines.repository.source.RemoteDataSource
import org.koin.core.module.Module
import org.koin.dsl.module

private val sourceModules = module {
    single<LocalDataSource> { DatabaseLocalDataSource(get()) }
    single<RemoteDataSource> { FirestoreRemoteDataSource(get(), get()) }
}

private val repositoryModules = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<CatalogRepository> { CatalogRepositoryImpl(get()) }
    single<ClientRepository> { ClientRepositoryImpl(get(), get()) }
    single<ReservationRepository> { ReservationRepositoryImpl(get(), get()) }
    single<RoomRepository> { RoomRepositoryImpl(get()) }
    single<ExcelGenerator> { ExcelEditor() }
}

/**
 * Fachada de la capa de datos: los modulos de Koin que necesita el grafo de la aplicacion.
 *
 * El modulo de aplicacion declara solo esta lista, sin depender de core-network ni de
 * core-database.
 */
val dataModules: List<Module> = listOf(
    sourceModules,
    repositoryModules,
    firebaseModules,
    databaseModules
)
