package com.pe.losjardines.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.utils.StateProcess

/**
 * Politica offline-first de escritura, comun a todos los repositorios de este modulo.
 *
 * Intenta primero la escritura remota y devuelve con que estado debe quedar la fila local:
 * [StateProcess.SYNC] si la nube acepto, o [pending] si el dispositivo estaba sin conexion.
 * Cualquier otro fallo se propaga tal cual, porque no es reintentable mas tarde.
 *
 * Vive aqui y no en los casos de uso a proposito: decidir que hacer ante una perdida de red es
 * una regla de persistencia, no de negocio.
 */
internal suspend fun resolveWriteState(
    pending: StateProcess,
    remoteCall: suspend () -> Either<Failure, Unit>
): Either<Failure, StateProcess> = when (val result = remoteCall()) {
    is Either.Success -> Either.Success(StateProcess.SYNC)
    is Either.Error -> when (result.error) {
        is Failure.InternetConnection -> Either.Success(pending)
        else -> Either.Error(result.error)
    }
}
