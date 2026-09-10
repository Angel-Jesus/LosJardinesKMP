package com.pe.losjardines.testing

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.FielTypeRegister
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.model.Reservation
import com.pe.losjardines.domain.model.ReservationStatus
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.domain.repository.ReservationRepository
import com.pe.losjardines.report.ExcelCellUpdate
import com.pe.losjardines.report.ExcelGenerator
import com.pe.losjardines.utils.files.PlatformFile
import com.pe.losjardines.utils.files.PlatformInputStream

/**
 * Fake de [ClientRepository]. Devuelve los registros provistos y captura el rango de fechas y el
 * documento con que fue consultado.
 */
class FakeClientRepository(
    private val registrations: List<Registration>
) : ClientRepository {

    var lastDateInit: Long? = null
        private set
    var lastDateLast: Long? = null
        private set
    var lastSearchDocument: String? = null
        private set

    override suspend fun getRegistered(
        dateInit: Long,
        dateLast: Long,
        searchDocument: String?
    ): Either<Failure, List<Registration>> {
        lastDateInit = dateInit
        lastDateLast = dateLast
        lastSearchDocument = searchDocument
        return Either.Success(registrations)
    }

    // --- metodos no usados por este flujo ---
    override suspend fun register(registration: Registration): Either<Failure, Unit> = Either.Success(Unit)
    override suspend fun getById(id: Long): Either<Failure, Registration> = Either.Error(Failure.UnknownFailure("fake"))
    override suspend fun updateField(
        registration: Registration,
        field: FielTypeRegister,
        newValue: String
    ): Either<Failure, Unit> = Either.Success(Unit)
    override suspend fun delete(registration: Registration, deletedAt: Long): Either<Failure, Unit> = Either.Success(Unit)
    override suspend fun replaceWithRemote(collection: String): Either<Failure, Unit> = Either.Success(Unit)
}

/**
 * Fake de [ReservationRepository]. Responde [getByStatus] filtrando por estado de atencion y
 * respetando la paginacion, como lo haria la consulta real.
 */
class FakeReservationRepository(
    private val reservationsByStatus: Map<ReservationStatus, List<Reservation>> = emptyMap()
) : ReservationRepository {

    override suspend fun getByStatus(
        status: ReservationStatus,
        limit: Long,
        offset: Long
    ): Either<Failure, List<Reservation>> {
        val page = reservationsByStatus[status].orEmpty()
            .drop(offset.toInt())
            .take(limit.toInt())
        return Either.Success(page)
    }

    // --- metodos no usados por este flujo ---
    override suspend fun register(reservation: Reservation): Either<Failure, Unit> = Either.Success(Unit)
    override suspend fun getById(id: Long): Either<Failure, Reservation> = Either.Error(Failure.UnknownFailure("fake"))
    override suspend fun updateAttentionState(
        reservation: Reservation,
        status: ReservationStatus
    ): Either<Failure, Unit> = Either.Success(Unit)
    override suspend fun delete(reservation: Reservation, deletedAt: Long): Either<Failure, Unit> = Either.Success(Unit)
    override suspend fun replaceWithRemote(): Either<Failure, Unit> = Either.Success(Unit)
}

/**
 * Fake del generador de Excel: en vez de escribir el archivo, captura las celdas calculadas para
 * poder verificar las agregaciones del reporte.
 */
class FakeExcelGenerator : ExcelGenerator {
    var capturedUpdates: List<ExcelCellUpdate> = emptyList()
        private set

    override fun generarDesdeTemplate(
        templateStream: PlatformInputStream,
        outputFile: PlatformFile,
        updates: List<ExcelCellUpdate>,
        sheetName: String
    ): Either<Failure, PlatformFile> {
        capturedUpdates = updates
        return Either.Success(outputFile)
    }
}
