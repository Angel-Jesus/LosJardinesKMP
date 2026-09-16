package com.pe.losjardines.utils.files.xlsx

import kotlin.math.abs
import kotlin.math.floor

/** Valor de una celda tal como lo trata Excel al calcular. */
internal sealed interface XlsxValue {
    data class Number(val value: Double) : XlsxValue
    data class Text(val value: String) : XlsxValue
    data class Bool(val value: Boolean) : XlsxValue
    data class Error(val code: String) : XlsxValue
    data object Blank : XlsxValue
}

/**
 * Contenido de una celda para el evaluador. En una fórmula compartida, [formula] es el texto de
 * la celda maestra y los desplazamientos indican cuánto se mueven sus referencias relativas.
 */
internal class XlsxCellContent(
    val value: XlsxValue,
    val formula: String? = null,
    val formulaRowOffset: Int = 0,
    val formulaColumnOffset: Int = 0
)

/** La fórmula usa algo que el evaluador no implementa; el libro queda sin recalcular. */
internal class UnsupportedFormulaException(message: String) : Exception(message)

/**
 * Calcula las fórmulas de una hoja para guardar su resultado en el archivo, de modo que los visores
 * que no recalculan (vista previa de iOS, WhatsApp, correo) muestren los totales correctos.
 *
 * Implementa solo lo que usa la plantilla del reporte: números, referencias, rangos, `+ - * /`,
 * paréntesis, `SUM` e `IFERROR`, siguiendo las reglas de Excel para celdas vacías, textos y errores.
 */
internal class XlsxFormulaEvaluator(private val cells: Map<String, XlsxCellContent>) {

    private val results = mutableMapOf<String, XlsxValue>()
    private val inProgress = mutableSetOf<String>()

    /** Resultado de cada celda con fórmula, por referencia (por ejemplo "J34"). */
    fun evaluateAll(): Map<String, XlsxValue> {
        cells.filterValues { it.formula != null }.keys.forEach { valueOf(it) }
        return results.toMap()
    }

    private fun valueOf(reference: String): XlsxValue {
        val cell = cells[reference] ?: return XlsxValue.Blank
        val formula = cell.formula ?: return cell.value
        results[reference]?.let { return it }

        if (!inProgress.add(reference)) throw UnsupportedFormulaException("Referencia circular en $reference")
        val expression = FormulaParser(formula).parse()
            .shifted(cell.formulaRowOffset, cell.formulaColumnOffset)
        // Una fórmula que apunta a una celda vacía muestra 0.
        val value = evaluate(expression).let { if (it == XlsxValue.Blank) XlsxValue.Number(0.0) else it }
        inProgress.remove(reference)

        results[reference] = value
        return value
    }

    private fun evaluate(node: Node): XlsxValue = when (node) {
        is Node.Number -> XlsxValue.Number(node.value)
        is Node.Reference -> valueOf(node.name)
        is Node.Range -> throw UnsupportedFormulaException("Rango fuera de una función: ${node.from.name}:${node.to.name}")
        is Node.Unary -> when (val operand = toNumber(evaluate(node.operand))) {
            is XlsxValue.Number -> XlsxValue.Number(if (node.operator == '-') -operand.value else operand.value)
            else -> operand
        }
        is Node.Binary -> binary(node)
        is Node.Call -> call(node)
    }

    private fun binary(node: Node.Binary): XlsxValue {
        val left = toNumber(evaluate(node.left))
        if (left is XlsxValue.Error) return left
        val right = toNumber(evaluate(node.right))
        if (right is XlsxValue.Error) return right

        val a = (left as XlsxValue.Number).value
        val b = (right as XlsxValue.Number).value
        return when (node.operator) {
            '+' -> XlsxValue.Number(a + b)
            '-' -> XlsxValue.Number(a - b)
            '*' -> XlsxValue.Number(a * b)
            '/' -> if (b == 0.0) XlsxValue.Error("#DIV/0!") else XlsxValue.Number(a / b)
            else -> throw UnsupportedFormulaException("Operador no soportado: ${node.operator}")
        }
    }

    private fun call(node: Node.Call): XlsxValue = when (node.name) {
        "SUM" -> sum(node.arguments)
        "IFERROR" -> {
            if (node.arguments.size != 2) throw UnsupportedFormulaException("IFERROR requiere 2 argumentos")
            val value = evaluate(node.arguments[0])
            if (value is XlsxValue.Error) evaluate(node.arguments[1]) else value
        }
        else -> throw UnsupportedFormulaException("Función no soportada: ${node.name}")
    }

    private fun sum(arguments: List<Node>): XlsxValue {
        var total = 0.0
        arguments.forEach { argument ->
            when (argument) {
                // En rangos y referencias, SUM ignora textos, lógicos y vacíos, pero propaga errores.
                is Node.Range, is Node.Reference -> referencesOf(argument).forEach { reference ->
                    when (val value = valueOf(reference)) {
                        is XlsxValue.Number -> total += value.value
                        is XlsxValue.Error -> return value
                        else -> Unit
                    }
                }
                // Los valores escritos directamente sí se convierten a número.
                else -> when (val value = toNumber(evaluate(argument))) {
                    is XlsxValue.Number -> total += value.value
                    else -> return value
                }
            }
        }
        return XlsxValue.Number(total)
    }

    private fun referencesOf(node: Node): List<String> = when (node) {
        is Node.Reference -> listOf(node.name)
        is Node.Range -> {
            val rows = minOf(node.from.row, node.to.row)..maxOf(node.from.row, node.to.row)
            val columns = minOf(node.from.column, node.to.column)..maxOf(node.from.column, node.to.column)
            rows.flatMap { row -> columns.map { column -> referenceName(column, row) } }
        }
        else -> emptyList()
    }

    private fun toNumber(value: XlsxValue): XlsxValue = when (value) {
        is XlsxValue.Number, is XlsxValue.Error -> value
        is XlsxValue.Blank -> XlsxValue.Number(0.0)
        is XlsxValue.Bool -> XlsxValue.Number(if (value.value) 1.0 else 0.0)
        is XlsxValue.Text -> value.value.trim().toDoubleOrNull()?.let { XlsxValue.Number(it) } ?: XlsxValue.Error("#VALUE!")
    }

    private sealed interface Node {
        data class Number(val value: Double) : Node
        data class Reference(val column: Int, val row: Int, val absoluteColumn: Boolean, val absoluteRow: Boolean) : Node {
            val name: String get() = referenceName(column, row)
        }
        data class Range(val from: Reference, val to: Reference) : Node
        data class Unary(val operator: Char, val operand: Node) : Node
        data class Binary(val operator: Char, val left: Node, val right: Node) : Node
        data class Call(val name: String, val arguments: List<Node>) : Node

        /** Mueve las referencias relativas, como hace Excel al copiar una fórmula compartida. */
        fun shifted(rows: Int, columns: Int): Node {
            if (rows == 0 && columns == 0) return this
            return when (this) {
                is Number -> this
                is Reference -> copy(
                    column = if (absoluteColumn) column else column + columns,
                    row = if (absoluteRow) row else row + rows
                )
                is Range -> Range(from.shifted(rows, columns) as Reference, to.shifted(rows, columns) as Reference)
                is Unary -> copy(operand = operand.shifted(rows, columns))
                is Binary -> copy(left = left.shifted(rows, columns), right = right.shifted(rows, columns))
                is Call -> copy(arguments = arguments.map { it.shifted(rows, columns) })
            }
        }
    }

    /** Analizador descendente: expresión → término (+ -) → factor (* /) → unario → primario. */
    private class FormulaParser(private val text: String) {
        private var position = 0

        fun parse(): Node {
            val node = expression()
            skipSpaces()
            if (position != text.length) throw unsupported()
            return node
        }

        private fun expression(): Node {
            var node = term()
            while (true) {
                val operator = peek()
                if (operator != '+' && operator != '-') return node
                position++
                node = Node.Binary(operator, node, term())
            }
        }

        private fun term(): Node {
            var node = unary()
            while (true) {
                val operator = peek()
                if (operator != '*' && operator != '/') return node
                position++
                node = Node.Binary(operator, node, unary())
            }
        }

        private fun unary(): Node {
            val operator = peek()
            if (operator == '+' || operator == '-') {
                position++
                return Node.Unary(operator, unary())
            }
            return primary()
        }

        private fun primary(): Node {
            val next = peek() ?: throw unsupported()
            return when {
                next == '(' -> {
                    position++
                    expression().also { expect(')') }
                }
                next.isDigit() || next == '.' -> number()
                next.isLetter() || next == '$' -> referenceOrCall()
                else -> throw unsupported()
            }
        }

        private fun number(): Node {
            val match = NUMBER.matchAt(text, position) ?: throw unsupported()
            position = match.range.last + 1
            return Node.Number(match.value.toDouble())
        }

        private fun referenceOrCall(): Node {
            val start = position
            while (position < text.length && (text[position].isLetterOrDigit() || text[position] in "\$_.")) position++
            val word = text.substring(start, position)

            if (peek() == '(') {
                position++
                val arguments = mutableListOf<Node>()
                if (peek() == ')') {
                    position++
                } else {
                    do {
                        arguments += expression()
                    } while (consume(','))
                    expect(')')
                }
                return Node.Call(word.uppercase(), arguments)
            }

            val from = reference(word)
            if (!consume(':')) return from
            skipSpaces()
            val secondStart = position
            while (position < text.length && (text[position].isLetterOrDigit() || text[position] == '$')) position++
            return Node.Range(from, reference(text.substring(secondStart, position)))
        }

        private fun reference(word: String): Node.Reference {
            val match = REFERENCE.matchEntire(word) ?: throw unsupported()
            val (absoluteColumn, letters, absoluteRow, digits) = match.destructured
            return Node.Reference(
                column = letters.fold(0) { acc, letter -> acc * 26 + (letter - 'A' + 1) } - 1,
                row = digits.toInt() - 1,
                absoluteColumn = absoluteColumn.isNotEmpty(),
                absoluteRow = absoluteRow.isNotEmpty()
            )
        }

        private fun peek(): Char? {
            skipSpaces()
            return text.getOrNull(position)
        }

        private fun consume(char: Char): Boolean {
            if (peek() != char) return false
            position++
            return true
        }

        private fun expect(char: Char) {
            if (!consume(char)) throw unsupported()
        }

        private fun skipSpaces() {
            while (position < text.length && text[position] == ' ') position++
        }

        private fun unsupported() = UnsupportedFormulaException("Fórmula no soportada: $text")

        private companion object {
            val NUMBER = Regex("""\d*\.?\d+(?:[eE][+-]?\d+)?""")
            val REFERENCE = Regex("""(\$?)([A-Z]{1,3})(\$?)(\d+)""")
        }
    }

    companion object {
        fun referenceName(column: Int, row: Int): String {
            var number = column + 1
            val letters = StringBuilder()
            while (number > 0) {
                letters.insert(0, 'A' + (number - 1) % 26)
                number = (number - 1) / 26
            }
            return "$letters${row + 1}"
        }

        /** Texto que Excel guarda en `<v>` para un número. */
        fun formatNumber(value: Double): String =
            if (value == floor(value) && abs(value) < 1e15) value.toLong().toString() else value.toString()
    }
}
