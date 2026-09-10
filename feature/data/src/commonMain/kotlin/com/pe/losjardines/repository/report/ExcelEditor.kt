package com.pe.losjardines.repository.report

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.report.ExcelCellUpdate
import com.pe.losjardines.report.ExcelGenerator
import com.pe.losjardines.utils.files.PlatformFile
import com.pe.losjardines.utils.files.PlatformInputStream

/**
 * Implementacion del puerto [ExcelGenerator] declarado por el dominio.
 * Es el unico lugar del proyecto que conoce Apache POI.
 */
expect class ExcelEditor() : ExcelGenerator {
    override fun generarDesdeTemplate(
        templateStream: PlatformInputStream,
        outputFile: PlatformFile,
        updates: List<ExcelCellUpdate>,
        sheetName: String
    ): Either<Failure, PlatformFile>
}