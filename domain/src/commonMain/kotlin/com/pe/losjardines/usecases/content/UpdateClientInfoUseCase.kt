package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.error.toException
import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.UpdateParams
import com.pe.losjardines.domain.repository.ClientRepository
import kotlin.coroutines.cancellation.CancellationException

class UpdateClientInfoUseCase(
    private val clientRepository: ClientRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(fieldParams: UpdateParams) {
        val registration = fieldParams.registration
            ?: throw Failure.UnknownFailure("Not found client").toException()
        val field = fieldParams.fieldTypeRegister
            ?: throw Failure.UnknownFailure("Not found field type").toException()

        clientRepository.updateField(registration, field, fieldParams.newValue).getOrThrow()
    }
}
