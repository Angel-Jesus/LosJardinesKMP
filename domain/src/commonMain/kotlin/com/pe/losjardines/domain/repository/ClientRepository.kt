package com.pe.losjardines.domain.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.FielTypeRegister
import com.pe.losjardines.domain.model.Registration

/**
 * Registros de huespedes.
 *
 * Tiene dos implementaciones que la inyeccion elige segun [com.pe.losjardines.utils.platformDataStrategy]:
 * local-first en escritorio y remote-only en movil.
 *
 * En la estrategia local-first, toda escritura queda persistida cuando devuelve [Either.Success],
 * haya o no conexion en ese momento. Reconciliar lo pendiente es responsabilidad de la
 * implementacion, no de quien la llama. En remote-only una escritura sin red falla.
 */
interface ClientRepository {
    suspend fun register(registration: Registration): Either<Failure, Unit>
    suspend fun getRegistered(
        dateInit: Long,
        dateLast: Long,
        searchDocument: String?
    ): Either<Failure, List<Registration>>

    suspend fun updateField(
        registration: Registration,
        field: FielTypeRegister,
        newValue: String
    ): Either<Failure, Unit>

    suspend fun delete(registration: Registration, deletedAt: Long): Either<Failure, Unit>

    /** Reemplaza los registros guardados por los de la coleccion remota indicada. */
    suspend fun replaceWithRemote(collection: String): Either<Failure, Unit>
}
