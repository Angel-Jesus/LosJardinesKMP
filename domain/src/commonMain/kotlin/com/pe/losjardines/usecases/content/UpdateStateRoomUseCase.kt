package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.Room
import com.pe.losjardines.domain.repository.RoomRepository
import kotlin.coroutines.cancellation.CancellationException

class UpdateStateRoomUseCase(
    private val roomRepository: RoomRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(room: Room) {
        roomRepository.updateState(room).getOrThrow()
    }
}
