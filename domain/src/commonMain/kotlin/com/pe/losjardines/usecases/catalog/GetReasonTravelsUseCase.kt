package com.pe.losjardines.usecases.catalog

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.TravelReason
import com.pe.losjardines.domain.repository.CatalogRepository
import kotlin.coroutines.cancellation.CancellationException

class GetReasonTravelsUseCase(
    private val catalogRepository: CatalogRepository
){
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(): List<TravelReason> = catalogRepository.getTravelReasons().getOrThrow()
}
