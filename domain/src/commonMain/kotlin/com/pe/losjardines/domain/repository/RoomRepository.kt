package com.pe.losjardines.domain.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.Room

/** Estado de ocupacion de las habitaciones. */
interface RoomRepository {
    suspend fun getState(): Either<Failure, List<Room>>
    suspend fun updateState(room: Room): Either<Failure, Unit>
}
