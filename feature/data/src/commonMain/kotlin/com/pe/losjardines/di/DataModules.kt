package com.pe.losjardines.di

import com.pe.losjardines.domain.repository.AuthRepository
import com.pe.losjardines.domain.repository.CatalogRepository
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.domain.repository.RoomRepository
import com.pe.losjardines.report.ExcelGenerator
import com.pe.losjardines.repository.CatalogRepositoryImpl
import com.pe.losjardines.repository.LocalFirstClientRepository
import com.pe.losjardines.repository.LocalFirstReservationRepository
import com.pe.losjardines.repository.RemoteClientRepository
import com.pe.losjardines.repository.RemoteReservationRepository
import com.pe.losjardines.repository.RoomRepositoryImpl
import com.pe.losjardines.repository.auth.AuthRepositoryImpl
import com.pe.losjardines.repository.report.ExcelEditor
import com.pe.losjardines.repository.source.DatabaseLocalDataSource
import com.pe.losjardines.repository.source.FirestoreRemoteDataSource
import com.pe.losjardines.repository.source.LocalDataSource
import com.pe.losjardines.repository.source.RemoteDataSource
import com.pe.losjardines.utils.DataStrategy
import com.pe.losjardines.utils.platformDataStrategy
import org.koin.core.module.Module
import org.koin.dsl.module

private val sourceModules = module {
    single<LocalDataSource> { DatabaseLocalDataSource(get()) }
    single<RemoteDataSource> { FirestoreRemoteDataSource(get(), get()) }
}

/**
 * Repositorios de contenido. Es el unico punto del proyecto donde se decide si la plataforma
 * trabaja contra la base local o directamente contra la nube.
 *
 * Los catalogos maestros quedan siempre en la base local: se insertan desde SQL estatico, no
 * viajan por red, y por eso no dependen de la estrategia.
 */
private val repositoryModules = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<CatalogRepository> { CatalogRepositoryImpl(get()) }
    single<RoomRepository> { RoomRepositoryImpl(get()) }
    single<ExcelGenerator> { ExcelEditor() }

    single<ClientRepository> {
        when (platformDataStrategy) {
            DataStrategy.LOCAL_FIRST -> LocalFirstClientRepository(get(), get())
            DataStrategy.REMOTE_ONLY -> RemoteClientRepository(get())
        }
    }

    single<ReservationRepository> {
        when (platformDataStrategy) {
            DataStrategy.LOCAL_FIRST -> LocalFirstReservationRepository(get(), get())
            DataStrategy.REMOTE_ONLY -> RemoteReservationRepository(get())
        }
    }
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
