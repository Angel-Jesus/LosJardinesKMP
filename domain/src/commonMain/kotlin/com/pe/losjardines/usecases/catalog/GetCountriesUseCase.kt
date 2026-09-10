package com.pe.losjardines.usecases.catalog

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Country
import com.pe.losjardines.domain.repository.CatalogRepository
import kotlin.coroutines.cancellation.CancellationException

class GetCountriesUseCase(
    private val catalogRepository: CatalogRepository
){
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(): List<Country> = catalogRepository.getCountries().getOrThrow()
}
