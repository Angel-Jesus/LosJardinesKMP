package com.pe.losjardines.usecases.catalog

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.TypeRoom
import com.pe.losjardines.domain.repository.CatalogRepository
import kotlin.coroutines.cancellation.CancellationException

class GetTypeRoomUseCase(
    private val catalogRepository: CatalogRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(): List<TypeRoom> = catalogRepository.getTypeRooms().getOrThrow()
}
