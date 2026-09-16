package com.pe.losjardines.repository.report

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.error.toFailure
import com.pe.losjardines.report.ExcelCellUpdate
import com.pe.losjardines.report.ExcelGenerator
import com.pe.losjardines.utils.files.PlatformFile
import com.pe.losjardines.utils.files.PlatformInputStream
import com.pe.losjardines.utils.files.xlsx.XlsxCell
import com.pe.losjardines.utils.files.xlsx.XlsxTemplateEditor

actual class ExcelEditor actual constructor() : ExcelGenerator {
    actual override fun generarDesdeTemplate(
        templateStream: PlatformInputStream,
        outputFile: PlatformFile,
        updates: List<ExcelCellUpdate>,
        sheetName: String
    ): Either<Failure, PlatformFile> = runCatching {
        val cells = listOf(XlsxCell(TEMPLATE_SHEET, row = 3, column = 0, value = "MES DE: $sheetName")) +
                updates.map { XlsxCell(it.sheet, it.row, it.col, it.value) }

        val report = XlsxTemplateEditor.edit(
            template = templateStream.readBytes(),
            cells = cells,
            renameSheet = TEMPLATE_SHEET to sheetName
        )

        outputFile.writeBytes(report)
        Either.Success(outputFile)
    }.getOrElse { error ->
        Either.Error(error.toFailure())
    }

    private companion object {
        const val TEMPLATE_SHEET = "REPORTE MENSUAL"
    }
}
