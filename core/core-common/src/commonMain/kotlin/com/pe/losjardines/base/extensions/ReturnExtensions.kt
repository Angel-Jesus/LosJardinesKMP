package com.pe.losjardines.base.extensions

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.error.toException

fun <T> Either<Failure, T>.getOrThrow(): T = when (this) {
    is Either.Success -> data
    is Either.Error -> throw error.toException()
}

/** Encadena dos operaciones que pueden fallar sin desanidar el `when` en cada paso. */
suspend fun <T, R> Either<Failure, T>.flatMap(
    fn: suspend (T) -> Either<Failure, R>
): Either<Failure, R> = when (this) {
    is Either.Success -> fn(data)
    is Either.Error -> Either.Error(error)
}
