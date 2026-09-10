package com.pe.losjardines.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.extensions.flatMap
import com.pe.losjardines.domain.model.FielTypeRegister
import com.pe.losjardines.domain.model.FielTypeRegister.Companion.getRegisterUpdate
import com.pe.losjardines.domain.model.FielTypeRegister.Companion.getValueByField
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.repository.source.LocalDataSource
import com.pe.losjardines.repository.source.RemoteDataSource
import com.pe.losjardines.utils.StateProcess
import com.pe.losjardines.utils.generateRemoteDocumentId

/**
 * Estrategia de escritorio: la base local es la fuente de verdad y la nube se sincroniza en
 * paralelo. Si una escritura remota no sale por falta de red, la fila local queda marcada como
 * PENDING_* para reintentarla mas tarde.
 */
internal class LocalFirstClientRepository(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) : ClientRepository {

    override suspend fun register(registration: Registration): Either<Failure, Unit> {
        val toSave = registration.copy(remoteId = generateRemoteDocumentId())

        return resolveWriteState(StateProcess.PENDING_INSERT) { remote.sendClient(toSave) }
            .flatMap { state -> local.saveCustomerInformation(toSave, state.description) }
    }

    override suspend fun getRegistered(
        dateInit: Long,
        dateLast: Long,
        searchDocument: String?
    ): Either<Failure, List<Registration>> =
        local.getClientsRegister(dateInit, dateLast, searchDocument)

    override suspend fun updateField(
        registration: Registration,
        field: FielTypeRegister,
        newValue: String
    ): Either<Failure, Unit> {
        val updated = field.getRegisterUpdate(newValue, registration)

        return resolveWriteState(StateProcess.PENDING_UPDATE) {
            remote.updateClientField(registration, field, field.getValueByField(newValue))
        }.flatMap { state -> local.updateClientInformation(state.description, updated) }
    }

    override suspend fun delete(registration: Registration, deletedAt: Long): Either<Failure, Unit> =
        // En la nube el borrado son dos pasos: copiar a la papelera y luego eliminar el documento.
        // Si el primero no llego por falta de red, el segundo no se intenta.
        resolveWriteState(StateProcess.PENDING_DELETE) { remote.sendToTrash(registration, deletedAt) }
            .flatMap { state ->
                if (state != StateProcess.SYNC) Either.Success(state)
                else resolveWriteState(StateProcess.PENDING_DELETE) { remote.deleteClient(registration) }
            }
            .flatMap { state -> local.moveToTrash(registration, deletedAt, state.description) }

    override suspend fun replaceWithRemote(collection: String): Either<Failure, Unit> =
        remote.getRegistrationsByCollection(collection)
            .flatMap { registrations ->
                local.deleteAllRegisters()
                    .flatMap { local.insertRegistrations(registrations, StateProcess.SYNC.description) }
            }
}
