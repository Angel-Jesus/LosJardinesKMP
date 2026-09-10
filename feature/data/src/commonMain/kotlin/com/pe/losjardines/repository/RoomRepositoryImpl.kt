package com.pe.losjardines.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.Room
import com.pe.losjardines.domain.repository.RoomRepository
import com.pe.losjardines.repository.source.RemoteDataSource

/** El estado de las habitaciones se lee y escribe siempre contra la nube, sin copia local. */
internal class RoomRepositoryImpl(
    private val remote: RemoteDataSource
) : RoomRepository {
    override suspend fun getState(): Either<Failure, List<Room>> = remote.getRoomState()

    override suspend fun updateState(room: Room): Either<Failure, Unit> = remote.updateRoomState(room)
}
