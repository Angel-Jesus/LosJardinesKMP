package com.pe.losjardines.usecases.catalog

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Region
import com.pe.losjardines.domain.repository.CatalogRepository
import kotlin.coroutines.cancellation.CancellationException

class GetRegionsUseCase(
    private val catalogRepository: CatalogRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(countryId: String): List<Region> =
        catalogRepository.getRegionsByCountry(countryId).getOrThrow()
}
