package com.pe.losjardines.utils.files.xlsx

/**
 * Edición mínima de un .xlsx existente: escribe valores en celdas, renombra hojas y fuerza el
 * recálculo de fórmulas, conservando todo lo demás (estilos, celdas combinadas, fórmulas).
 *
 * Replica lo que hace Apache POI en Android/Desktop con la plantilla del reporte:
 * - Un valor numérico sobre una celda con fórmula conserva la fórmula y actualiza el valor en caché.
 * - Las celdas conservan su estilo (`s`); si no existen se crean sin estilo.
 * - El recálculo se marca con `fullCalcOnLoad`, igual que `setForceFormulaRecalculation(true)`.
 *
 * Además calcula las fórmulas y guarda sus resultados, para que los visores que no recalculan
 * (vista previa de iOS, WhatsApp, correo) muestren los totales correctos.
 */
internal class XlsxWorkbook(archive: ByteArray) {

    private val entries = ZipArchive.read(archive).associateTo(LinkedHashMap()) { it.name to it.data }
    private val sheets = mutableMapOf<String, SheetData>()

    fun hasSheet(name: String): Boolean = sheetNames().contains(name)

    fun setCellValue(sheetName: String, row: Int, column: Int, value: Any) {
        sheet(sheetName).setCell(row, column, value)
    }

    fun setSheetName(currentName: String, newName: String) {
        validateSheetName(newName)
        val names = sheetNames()
        require(currentName in names) { "La hoja '$currentName' no existe" }
        require(newName == currentName || names.none { it.equals(newName, ignoreCase = true) }) {
            "Ya existe una hoja llamada '$newName'"
        }

        sheets.remove(currentName)?.let { sheets[newName] = it }
        val workbook = text(WORKBOOK)
        val sheetTag = SHEET_TAG.findAll(workbook).first { attribute(it.value, "name")?.unescapeXml() == currentName }
        val renamed = sheetTag.value.replace(
            Regex("""\bname="[^"]*""""),
            "name=\"${newName.escapeXml()}\""
        )
        setText(WORKBOOK, workbook.replaceRange(sheetTag.range, renamed))
    }

    fun setForceFormulaRecalculation() {
        val workbook = text(WORKBOOK)
        val calcPr = CALC_PR_TAG.find(workbook)
        val updated = if (calcPr != null) {
            val tag = calcPr.value
            val withFlag = if (attribute(tag, "fullCalcOnLoad") != null) {
                tag.replace(Regex("""\bfullCalcOnLoad="[^"]*""""), "fullCalcOnLoad=\"1\"")
            } else {
                tag.replaceFirst("<calcPr", "<calcPr fullCalcOnLoad=\"1\"")
            }
            workbook.replaceRange(calcPr.range, withFlag)
        } else {
            // calcPr va después de las hojas (y de los nombres definidos, si existen).
            val anchor = listOf("</definedNames>", "</sheets>").firstNotNullOf { tag ->
                workbook.indexOf(tag).takeIf { it >= 0 }?.let { it + tag.length }
            }
            workbook.substring(0, anchor) + "<calcPr fullCalcOnLoad=\"1\"/>" + workbook.substring(anchor)
        }
        setText(WORKBOOK, updated)
    }

    /**
     * Calcula las fórmulas de cada hoja y guarda sus resultados. Si una hoja usa algo que el
     * evaluador no soporta, esa hoja queda como estaba y Excel la recalcula al abrir el archivo.
     */
    fun recalculateFormulas() {
        val sharedStrings = sharedStrings()
        sheetNames().forEach { name ->
            try {
                sheet(name).recalculateFormulas(sharedStrings)
            } catch (_: UnsupportedFormulaException) {
                Unit
            }
        }
    }

    fun toByteArray(): ByteArray {
        sheets.values.forEach { it.flush() }
        return ZipArchive.write(entries.map { (name, data) -> ZipEntry(name, data) })
    }

    private fun sheetNames(): List<String> =
        SHEET_TAG.findAll(text(WORKBOOK)).mapNotNull { attribute(it.value, "name")?.unescapeXml() }.toList()

    private fun sheet(name: String): SheetData = sheets.getOrPut(name) {
        val sheetTag = SHEET_TAG.findAll(text(WORKBOOK))
            .firstOrNull { attribute(it.value, "name")?.unescapeXml() == name }
            ?: error("La hoja '$name' no existe")
        val relationId = attribute(sheetTag.value, "r:id") ?: error("La hoja '$name' no tiene relación")

        val relationship = RELATIONSHIP_TAG.findAll(text(WORKBOOK_RELATIONSHIPS))
            .firstOrNull { attribute(it.value, "Id") == relationId }
            ?: error("No se encontró la relación $relationId")
        val target = attribute(relationship.value, "Target") ?: error("Relación $relationId sin destino")
        val path = if (target.startsWith("/")) target.removePrefix("/") else "xl/$target"

        SheetData(path)
    }

    /** Textos compartidos del libro, en orden; las celdas con `t="s"` guardan su índice. */
    private fun sharedStrings(): List<String> {
        val xml = entries[SHARED_STRINGS]?.decodeToString() ?: return emptyList()
        return SHARED_STRING_ITEM.findAll(xml).map { item ->
            TEXT_RUN.findAll(item.groupValues[1].replace(PHONETIC_RUN, ""))
                .joinToString(separator = "") { it.groupValues[1].unescapeXml() }
        }.toList()
    }

    private fun text(path: String): String =
        entries[path]?.decodeToString() ?: error("El libro no contiene $path")

    private fun setText(path: String, value: String) {
        entries[path] = value.encodeToByteArray()
    }

    /** Contenido de `<sheetData>` de una hoja, editado en memoria y escrito al final. */
    private inner class SheetData(private val path: String) {
        private val xml = text(path)
        private val start: Int
        private val end: Int
        private val rows: MutableList<Row>
        private var modified = false

        init {
            val open = SHEET_DATA_OPEN.find(xml) ?: error("La hoja $path no tiene sheetData")
            if (open.value.endsWith("/>")) {
                start = open.range.first
                end = open.range.last + 1
                rows = mutableListOf()
            } else {
                start = open.range.last + 1
                end = xml.indexOf("</sheetData>", start)
                rows = ROW.findAll(xml.substring(start, end)).map { Row.parse(it.value) }.toMutableList()
            }
        }

        fun setCell(row: Int, column: Int, value: Any) {
            val rowNumber = row + 1
            val targetRow = rows.firstOrNull { it.number == rowNumber } ?: Row.create(rowNumber).also { newRow ->
                val index = rows.indexOfFirst { it.number > rowNumber }.takeIf { it >= 0 } ?: rows.size
                rows.add(index, newRow)
            }
            targetRow.setCell(column, value)
            modified = true
        }

        fun recalculateFormulas(sharedStrings: List<String>) {
            val located = rows.flatMap { row -> row.cells.map { cell -> LocatedCell(row.number - 1, cell) } }
                .associateBy { XlsxFormulaEvaluator.referenceName(it.cell.column, it.row) }

            // Las fórmulas compartidas guardan el texto solo en la celda maestra.
            val sharedFormulas = mutableMapOf<String, LocatedFormula>()
            located.values.forEach { item ->
                val formula = FORMULA.find(item.cell.xml)?.value ?: return@forEach
                val sharedIndex = attribute(formula, "si")
                val formulaText = formulaText(formula)
                if (attribute(formula, "t") == "shared" && sharedIndex != null && formulaText != null) {
                    sharedFormulas[sharedIndex] = LocatedFormula(formulaText, item.row, item.cell.column)
                }
            }

            val contents = located.mapValues { (_, item) -> cellContent(item, sharedFormulas, sharedStrings) }
            val results = XlsxFormulaEvaluator(contents).evaluateAll()
            if (results.isEmpty()) return

            results.forEach { (reference, value) ->
                val cell = located.getValue(reference).cell
                cell.xml = cachedResultXml(cell.xml, value)
            }
            modified = true
        }

        fun flush() {
            if (!modified) return
            val body = rows.joinToString(separator = "") { it.toXml() }
            val isSelfClosing = xml.substring(start, end).startsWith("<sheetData") && xml.substring(start, end).endsWith("/>")
            val updated = if (isSelfClosing) {
                xml.substring(0, start) + "<sheetData>$body</sheetData>" + xml.substring(end)
            } else {
                xml.substring(0, start) + body + xml.substring(end)
            }
            setText(path, updated)
            modified = false
        }
    }

    private class Row(val number: Int, private val openTag: String, val cells: MutableList<Cell>) {

        fun setCell(column: Int, value: Any) {
            val reference = columnName(column) + number
            val cell = cells.firstOrNull { it.column == column } ?: Cell(column, "<c r=\"$reference\"/>").also { newCell ->
                val index = cells.indexOfFirst { it.column > column }.takeIf { it >= 0 } ?: cells.size
                cells.add(index, newCell)
            }
            cell.xml = cellXml(cell.xml, value)
        }

        fun toXml(): String =
            if (cells.isEmpty()) "${openTag.removeSuffix(">").removeSuffix("/")}/>"
            else "${openTag.removeSuffix("/>").removeSuffix(">")}>${cells.joinToString("") { it.xml }}</row>"

        companion object {
            fun parse(xml: String): Row {
                val openTag = ROW_OPEN.find(xml)!!.value
                val number = attribute(openTag, "r")?.toInt() ?: error("Fila sin número: $openTag")
                val cells = CELL.findAll(xml).map { match ->
                    val reference = attribute(match.value, "r") ?: error("Celda sin referencia en la fila $number")
                    Cell(columnIndex(reference), match.value)
                }.toMutableList()
                return Row(number, openTag, cells)
            }

            fun create(number: Int) = Row(number, "<row r=\"$number\">", mutableListOf())
        }
    }

    private class Cell(val column: Int, var xml: String)

    private class LocatedCell(val row: Int, val cell: Cell)

    private class LocatedFormula(val text: String, val row: Int, val column: Int)

    companion object {
        private const val WORKBOOK = "xl/workbook.xml"
        private const val WORKBOOK_RELATIONSHIPS = "xl/_rels/workbook.xml.rels"
        private const val SHARED_STRINGS = "xl/sharedStrings.xml"

        private val SHEET_TAG = Regex("""<sheet\b[^>]*/?>""")
        private val RELATIONSHIP_TAG = Regex("""<Relationship\b[^>]*/?>""")
        private val CALC_PR_TAG = Regex("""<calcPr\b[^>]*/?>""")
        private val SHEET_DATA_OPEN = Regex("""<sheetData\b[^>]*/?>""")
        private val ROW = Regex("""<row\b[^>]*?(?:/>|>[\s\S]*?</row>)""")
        private val ROW_OPEN = Regex("""<row\b[^>]*>""")
        private val CELL = Regex("""<c\b[^>]*?(?:/>|>[\s\S]*?</c>)""")
        private val CELL_OPEN = Regex("""<c\b[^>]*?/?>""")
        private val FORMULA = Regex("""<f\b[^>]*?(?:/>|>[\s\S]*?</f>)""")
        private val FORMULA_TEXT = Regex("""<f\b[^>]*>([\s\S]*?)</f>""")
        private val VALUE = Regex("""<v>([\s\S]*?)</v>""")
        private val SHARED_STRING_ITEM = Regex("""<si>([\s\S]*?)</si>""")
        private val TEXT_RUN = Regex("""<t\b[^>]*>([\s\S]*?)</t>""")
        private val PHONETIC_RUN = Regex("""<rPh\b[\s\S]*?</rPh>""")

        private val INVALID_SHEET_NAME_CHARS = charArrayOf('/', '\\', '?', '*', ']', '[', ':')

        /** Mismas reglas que valida Excel (y POI) para el nombre de una hoja. */
        private fun validateSheetName(name: String) {
            require(name.isNotBlank()) { "El nombre de la hoja no puede estar vacío" }
            require(name.length <= 31) { "El nombre de la hoja '$name' supera los 31 caracteres" }
            require(name.none { it in INVALID_SHEET_NAME_CHARS }) { "El nombre de la hoja '$name' tiene caracteres inválidos" }
            require(!name.startsWith('\'') && !name.endsWith('\'')) { "El nombre de la hoja no puede empezar ni terminar con apóstrofo" }
        }

        /** Atributos de la celda (referencia, estilo, etc.) sin el tipo, que depende del nuevo valor. */
        private fun cellAttributes(cellXml: String): String =
            CELL_OPEN.find(cellXml)!!.value
                .removePrefix("<c").removeSuffix("/>").removeSuffix(">")
                .replace(Regex("""\s+t="[^"]*""""), "")
                .trimEnd()

        private fun formulaText(formula: String): String? =
            FORMULA_TEXT.find(formula)?.groupValues?.get(1)?.unescapeXml()?.takeIf { it.isNotBlank() }

        /** Qué ve el evaluador en una celda: su valor guardado y, si tiene, su fórmula. */
        private fun cellContent(
            item: LocatedCell,
            sharedFormulas: Map<String, LocatedFormula>,
            sharedStrings: List<String>
        ): XlsxCellContent {
            val xml = item.cell.xml
            val formula = FORMULA.find(xml)?.value
                ?: return XlsxCellContent(value = cachedValue(xml, sharedStrings))

            return when (attribute(formula, "t")) {
                null, "normal" -> XlsxCellContent(
                    value = XlsxValue.Blank,
                    formula = formulaText(formula) ?: throw UnsupportedFormulaException("Fórmula vacía")
                )
                "shared" -> {
                    val master = sharedFormulas[attribute(formula, "si")]
                        ?: throw UnsupportedFormulaException("Fórmula compartida sin celda maestra")
                    XlsxCellContent(
                        value = XlsxValue.Blank,
                        formula = master.text,
                        formulaRowOffset = item.row - master.row,
                        formulaColumnOffset = item.cell.column - master.column
                    )
                }
                else -> throw UnsupportedFormulaException("Tipo de fórmula no soportado")
            }
        }

        private fun cachedValue(cellXml: String, sharedStrings: List<String>): XlsxValue {
            val value = VALUE.find(cellXml)?.groupValues?.get(1)?.unescapeXml()
            return when (attribute(CELL_OPEN.find(cellXml)!!.value, "t")) {
                "s" -> value?.toIntOrNull()?.let { sharedStrings.getOrNull(it) }?.let { XlsxValue.Text(it) }
                    ?: XlsxValue.Blank
                "inlineStr" -> XlsxValue.Text(TEXT_RUN.findAll(cellXml).joinToString("") { it.groupValues[1].unescapeXml() })
                "str" -> XlsxValue.Text(value.orEmpty())
                "b" -> XlsxValue.Bool(value == "1")
                "e" -> XlsxValue.Error(value ?: "#N/A")
                else -> value?.toDoubleOrNull()?.let { XlsxValue.Number(it) } ?: XlsxValue.Blank
            }
        }

        /** Guarda el resultado calculado junto a la fórmula, con el tipo que usa Excel para cada valor. */
        private fun cachedResultXml(cellXml: String, value: XlsxValue): String {
            val attributes = cellAttributes(cellXml)
            val formula = FORMULA.find(cellXml)!!.value
            return when (value) {
                is XlsxValue.Number -> "<c$attributes>$formula<v>${XlsxFormulaEvaluator.formatNumber(value.value)}</v></c>"
                is XlsxValue.Text -> "<c$attributes t=\"str\">$formula<v>${value.value.escapeXml()}</v></c>"
                is XlsxValue.Bool -> "<c$attributes t=\"b\">$formula<v>${if (value.value) 1 else 0}</v></c>"
                is XlsxValue.Error -> "<c$attributes t=\"e\">$formula<v>${value.code.escapeXml()}</v></c>"
                XlsxValue.Blank -> "<c$attributes>$formula<v>0</v></c>"
            }
        }

        /** Reescribe una celda con el nuevo valor conservando su referencia, estilo y fórmula. */
        private fun cellXml(currentXml: String, value: Any): String {
            val attributes = cellAttributes(currentXml)
            val formula = FORMULA.find(currentXml)?.value.orEmpty()

            return when (value) {
                is Int, is Long, is Short, is Byte -> "<c$attributes>$formula<v>$value</v></c>"
                is Double, is Float -> "<c$attributes>$formula<v>$value</v></c>"
                is Boolean -> "<c$attributes t=\"b\">$formula<v>${if (value) 1 else 0}</v></c>"
                is String -> if (formula.isNotEmpty()) {
                    "<c$attributes t=\"str\">$formula<v>${value.escapeXml()}</v></c>"
                } else {
                    "<c$attributes t=\"inlineStr\"><is><t xml:space=\"preserve\">${value.escapeXml()}</t></is></c>"
                }
                else -> throw IllegalArgumentException("Tipo de valor no soportado: ${value::class.simpleName}")
            }
        }

        private fun attribute(tag: String, name: String): String? =
            Regex("""\s${Regex.escape(name)}="([^"]*)"""").find(tag)?.groupValues?.get(1)

        private fun columnName(index: Int): String {
            var number = index + 1
            val builder = StringBuilder()
            while (number > 0) {
                val remainder = (number - 1) % 26
                builder.insert(0, 'A' + remainder)
                number = (number - 1) / 26
            }
            return builder.toString()
        }

        private fun columnIndex(reference: String): Int =
            reference.takeWhile { it.isLetter() }.fold(0) { acc, letter -> acc * 26 + (letter - 'A' + 1) } - 1

        private fun String.escapeXml(): String = this
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

        private fun String.unescapeXml(): String = this
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&")
    }
}
