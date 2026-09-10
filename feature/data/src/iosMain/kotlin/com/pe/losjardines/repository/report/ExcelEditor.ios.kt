package com.pe.losjardines.repository.report

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.error.toFailure
import com.pe.losjardines.report.ExcelCellUpdate
import com.pe.losjardines.report.ExcelGenerator
import com.pe.losjardines.utils.files.PlatformFile
import com.pe.losjardines.utils.files.PlatformInputStream

actual class ExcelEditor actual constructor() : ExcelGenerator {
    actual override fun generarDesdeTemplate(
        templateStream: PlatformInputStream,
        outputFile: PlatformFile,
        updates: List<ExcelCellUpdate>,
        sheetName: String
    ): Either<Failure, PlatformFile> = Either.Error(Throwable("Not supported").toFailure())
}