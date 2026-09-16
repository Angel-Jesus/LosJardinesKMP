package com.pe.losjardines.utils.files.xlsx

import com.pe.losjardines.utils.files.PlatformFile
import com.pe.losjardines.utils.files.PlatformInputStream
import com.pe.losjardines.utils.files.model.CellPosition
import com.pe.losjardines.utils.files.model.ExcelCellSection
import platform.Foundation.NSData
import platform.Foundation.NSProcessInfo
import platform.Foundation.dataWithContentsOfFile
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Llena la plantilla real del reporte (la que se empaqueta en la app de iOS) con todas las celdas
 * del reporte y valida, leyendo el .xlsx resultante, que se escribieron sin alterar el resto.
 */
class XlsxTemplateEditorTest {

    private val template: ByteArray by lazy {
        val path = NSProcessInfo.processInfo.environment["LJ_REPORT_TEMPLATE"] as? String
            ?: error("Falta la variable LJ_REPORT_TEMPLATE con la ruta de la plantilla")
        PlatformInputStream(NSData.dataWithContentsOfFile(path) ?: error("No se pudo leer $path")).readBytes()
    }

    /** Las mismas celdas que escribe ExcelEditor: el título y cada celda del reporte con un valor distinto. */
    private fun reportCells(sheetName: String): List<XlsxCell> {
        val section = ExcelCellSection()
        val positions = buildList<CellPosition> {
            section.chapterII.forEach { addAll(it.cells.values) }
            section.chapterIII.forEach { add(it.cell) }
            section.chapterIV.foreignResidence.forEach { addAll(it.cells.values) }
            section.chapterIV.peruResidence.forEach { addAll(it.cells.values) }
            section.chapterV.forEach { addAll(it.cells.values) }
        }.distinct()

        return listOf(XlsxCell(TEMPLATE_SHEET, row = 3, column = 0, value = "MES DE: $sheetName")) +
                positions.mapIndexed { index, cell -> XlsxCell(TEMPLATE_SHEET, cell.row, cell.column, index + 1) }
    }

    @Test
    fun zipSinCambiosConservaTodasLasEntradas() {
        val original = ZipArchive.read(template)
        val roundTrip = ZipArchive.read(ZipArchive.write(original))

        assertEquals(original.map { it.name }, roundTrip.map { it.name })
        original.zip(roundTrip).forEach { (before, after) ->
            assertContentEquals(before.data, after.data, "Contenido distinto en ${before.name}")
        }
    }

    @Test
    fun llenaLaPlantillaDelReporte() {
        val sheetName = "SETIEMBRE 2026"
        val cells = reportCells(sheetName)

        val report = XlsxTemplateEditor.edit(template, cells, renameSheet = TEMPLATE_SHEET to sheetName)

        // Si se define LJ_REPORT_OUTPUT_DIR, el reporte queda ahí para abrirlo o compararlo.
        (NSProcessInfo.processInfo.environment["LJ_REPORT_OUTPUT_DIR"] as? String)?.let { directory ->
            PlatformFile("$directory/reporte_ios_validacion.xlsx").writeBytes(report)
            val emptyCells = cells.map { XlsxCell(it.sheet, it.row, it.column, if (it.value is String) it.value else 0) }
            PlatformFile("$directory/reporte_ios_sin_datos.xlsx")
                .writeBytes(XlsxTemplateEditor.edit(template, emptyCells, renameSheet = TEMPLATE_SHEET to sheetName))
        }

        val before = ZipArchive.read(template).associate { it.name to it.data }
        val after = ZipArchive.read(report).associate { it.name to it.data }

        // Solo cambian el libro y la hoja; estilos, textos compartidos y demás quedan idénticos.
        assertEquals(before.keys, after.keys)
        (before.keys - setOf(WORKBOOK, SHEET)).forEach { name ->
            assertContentEquals(before.getValue(name), after.getValue(name), "Se modificó $name")
        }

        val workbook = after.getValue(WORKBOOK).decodeToString()
        assertTrue(workbook.contains("""name="$sheetName""""), "La hoja no se renombró")
        assertTrue(workbook.contains("""fullCalcOnLoad="1""""), "No se forzó el recálculo de fórmulas")

        val sheetBefore = before.getValue(SHEET).decodeToString()
        val sheetAfter = after.getValue(SHEET).decodeToString()

        assertEquals(formulas(sheetBefore), formulas(sheetAfter), "Cambiaron las fórmulas de la plantilla")
        assertEquals(cellCount(sheetBefore), cellCount(sheetAfter), "Cambió la cantidad de celdas")
        assertEquals(sheetBefore.substringBefore("<sheetData>"), sheetAfter.substringBefore("<sheetData>"))
        assertEquals(sheetBefore.substringAfter("</sheetData>"), sheetAfter.substringAfter("</sheetData>"))

        // Los totales quedan calculados (antes mostraban el valor que traía la plantilla).
        val j34 = (28..33).sumOf { numberAt(sheetAfter, "J$it") + numberAt(sheetAfter, "K$it") }
        val n34 = (28..33).sumOf { numberAt(sheetAfter, "N$it") + numberAt(sheetAfter, "O$it") }
        assertTrue(j34 > 0.0, "El reporte de prueba debería tener llegadas en el capítulo II")
        assertEquals(j34, numberAt(sheetAfter, "J34"), "Total J34 mal calculado")
        assertEquals(n34, numberAt(sheetAfter, "N34"), "Total N34 mal calculado")
        assertEquals(n34 / j34, numberAt(sheetAfter, "U34"), "Tasa U34 mal calculada")
        assertEquals((6..19).sumOf { numberAt(sheetAfter, reference(96, it)) }, numberAt(sheetAfter, "E97"), "Fórmula compartida E97 mal calculada")

        cells.forEach { cell ->
            val reference = reference(cell.row, cell.column)
            val written = cell(sheetAfter, reference)
            val expected = if (cell.value is String) "<t xml:space=\"preserve\">${cell.value}</t>" else "<v>${cell.value}</v>"
            assertTrue(written.contains(expected), "Valor incorrecto en $reference: $written")
            assertEquals(style(cell(sheetBefore, reference)), style(written), "La celda $reference perdió su estilo")
        }
    }

    @Test
    fun nombreDeHojaInvalidoFalla() {
        assertFailsWith<IllegalArgumentException> {
            XlsxTemplateEditor.edit(template, emptyList(), renameSheet = TEMPLATE_SHEET to "SETIEMBRE/2026")
        }
    }

    private fun cell(sheet: String, reference: String): String =
        Regex("""<c r="$reference"[^>]*?(?:/>|>[\s\S]*?</c>)""").find(sheet)?.value
            ?: error("No existe la celda $reference")

    private fun numberAt(sheet: String, reference: String): Double =
        Regex("""<c r="$reference"[^>]*>[\s\S]*?<v>([^<]*)</v>""").find(cell(sheet, reference))?.groupValues?.get(1)?.toDouble() ?: 0.0

    private fun style(cell: String): String? = Regex("""\ss="(\d+)"""").find(cell)?.groupValues?.get(1)

    private fun formulas(sheet: String): List<String> =
        Regex("""<c r="[A-Z]+\d+"[^>]*><f>[^<]*</f>""").findAll(sheet).map { Regex("""r="[A-Z]+\d+"|<f>[^<]*</f>""").findAll(it.value).joinToString { m -> m.value } }.toList()

    private fun cellCount(sheet: String): Int = Regex("""<c r=""").findAll(sheet).count()

    private fun reference(row: Int, column: Int): String {
        var number = column + 1
        var letters = ""
        while (number > 0) {
            letters = ('A' + (number - 1) % 26) + letters
            number = (number - 1) / 26
        }
        return "$letters${row + 1}"
    }

    private companion object {
        const val TEMPLATE_SHEET = "REPORTE MENSUAL"
        const val WORKBOOK = "xl/workbook.xml"
        const val SHEET = "xl/worksheets/sheet1.xml"
    }
}
