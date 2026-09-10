package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.utils.getCurrentMillis
import kotlin.coroutines.cancellation.CancellationException

class DeleteClientUseCase(
    private val clientRepository: ClientRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(registration: Registration) {
        clientRepository.delete(registration, getCurrentMillis()).getOrThrow()
    }
}
