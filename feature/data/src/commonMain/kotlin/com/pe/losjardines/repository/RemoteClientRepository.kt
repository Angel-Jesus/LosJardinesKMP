package com.pe.losjardines.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.extensions.flatMap
import com.pe.losjardines.domain.model.FielTypeRegister
import com.pe.losjardines.domain.model.FielTypeRegister.Companion.getValueByField
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.repository.source.RemoteDataSource
import com.pe.losjardines.utils.dateToEpochMillis
import com.pe.losjardines.utils.generateRemoteDocumentId
import com.pe.losjardines.utils.toYear

/**
 * Estrategia de movil: no hay copia local de registros, cada operacion va contra la nube.
 *
 * El filtro por rango de fechas y documento se resuelve en memoria sobre la coleccion del anio,
 * porque los registros estan particionados por anio y la consulta remota trae la coleccion
 * completa. Sin conexion, cualquier operacion falla; no hay estado pendiente que reconciliar.
 */
internal class RemoteClientRepository(
    private val remote: RemoteDataSource
) : ClientRepository {

    override suspend fun register(registration: Registration): Either<Failure, Unit> =
        remote.sendClient(registration.copy(remoteId = generateRemoteDocumentId()))

    override suspend fun getRegistered(
        dateInit: Long,
        dateLast: Long,
        searchDocument: String?
    ): Either<Failure, List<Registration>> {
        val document = searchDocument?.takeIf { it.isNotEmpty() }

        return remote.getRegistrationsByCollection(dateInit.toYear()).map { registrations ->
            registrations
                .filter { it.matches(dateInit, dateLast, document) }
                .sortedByDescending { it.dateEnter.dateToEpochMillis() ?: 0L }
        }
    }

    override suspend fun updateField(
        registration: Registration,
        field: FielTypeRegister,
        newValue: String
    ): Either<Failure, Unit> =
        remote.updateClientField(registration, field, field.getValueByField(newValue))

    override suspend fun delete(registration: Registration, deletedAt: Long): Either<Failure, Unit> =
        remote.sendToTrash(registration, deletedAt)
            .flatMap { remote.deleteClient(registration) }

    /** En movil los datos ya se leen en vivo, asi que no hay nada que repoblar. */
    override suspend fun replaceWithRemote(collection: String): Either<Failure, Unit> = Either.Success(Unit)

    private fun Registration.matches(dateInit: Long, dateLast: Long, document: String?): Boolean {
        val enter = dateEnter.dateToEpochMillis() ?: return false
        val inRange = enter in dateInit..dateLast
        val matchesDocument = document == null || numberDocument.contains(document, ignoreCase = true)
        return inRange && matchesDocument
    }
}
