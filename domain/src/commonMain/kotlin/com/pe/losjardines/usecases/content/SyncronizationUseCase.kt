package com.pe.losjardines.usecases.content

import com.pe.losjardines.domain.repository.CatalogRepository

/** Deja listos los catalogos maestros antes de abrir el formulario de registro. */
class SyncronizationUseCase(
    private val catalogRepository: CatalogRepository
) {
    suspend fun invoke() = catalogRepository.ensureAvailable()
}
