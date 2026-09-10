package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.utils.getCurrentMillis
import kotlin.coroutines.cancellation.CancellationException

class DeleteClientUseCase(
    private val clientRepository: ClientRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(id: Long, remoteId: String) {
        val deletedAt = getCurrentMillis()
        val registration = clientRepository.getById(id).getOrThrow().copy(id = id, remoteId = remoteId)

        clientRepository.delete(registration, deletedAt).getOrThrow()
    }
}
