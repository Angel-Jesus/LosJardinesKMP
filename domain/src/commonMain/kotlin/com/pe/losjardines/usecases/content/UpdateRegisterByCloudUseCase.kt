package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.utils.getCurrentYear
import kotlin.coroutines.cancellation.CancellationException

/** Descarta los registros guardados y los repuebla con los del anio en curso. */
class UpdateRegisterByCloudUseCase(
    private val clientRepository: ClientRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run() {
        clientRepository.replaceWithRemote(getCurrentYear()).getOrThrow()
    }
}
