package com.pe.losjardines.utils.files.xlsx

/** Valor a escribir en una celda (fila y columna en base 0, como en Apache POI). */
class XlsxCell(
    val sheet: String,
    val row: Int,
    val column: Int,
    val value: Any
)

/**
 * Edita una plantilla .xlsx en iOS, donde no existe Apache POI. Sigue los mismos pasos que
 * ExcelEditor en Android/Desktop: fuerza el recálculo de fórmulas, escribe las celdas (ignorando
 * las de hojas inexistentes) y renombra la hoja. A diferencia de Android/Desktop, también guarda el
 * resultado de las fórmulas para que la vista previa de iOS muestre los totales correctos.
 */
object XlsxTemplateEditor {

    fun edit(
        template: ByteArray,
        cells: List<XlsxCell>,
        renameSheet: Pair<String, String>? = null
    ): ByteArray {
        val workbook = XlsxWorkbook(template)

        workbook.setForceFormulaRecalculation()

        cells.forEach { cell ->
            if (workbook.hasSheet(cell.sheet)) {
                workbook.setCellValue(cell.sheet, cell.row, cell.column, cell.value)
            }
        }

        workbook.recalculateFormulas()

        renameSheet?.let { (currentName, newName) ->
            if (workbook.hasSheet(currentName)) workbook.setSheetName(currentName, newName)
        }

        return workbook.toByteArray()
    }
}
