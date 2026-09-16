package com.pe.losjardines.utils.files.xlsx

import com.pe.losjardines.utils.files.xlsx.XlsxValue.Blank
import com.pe.losjardines.utils.files.xlsx.XlsxValue.Number
import com.pe.losjardines.utils.files.xlsx.XlsxValue.Text
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class XlsxFormulaEvaluatorTest {

    private fun number(value: Double) = XlsxCellContent(Number(value))
    private fun formula(text: String, rowOffset: Int = 0, columnOffset: Int = 0) =
        XlsxCellContent(Blank, text, rowOffset, columnOffset)

    @Test
    fun sumaRangosIgnorandoTextosYVacios() {
        val results = XlsxFormulaEvaluator(
            mapOf(
                "A1" to number(2.0),
                "A2" to XlsxCellContent(Text("hola")),
                "B1" to number(3.0),
                "C1" to formula("+SUM(A1:B2)*2")
            )
        ).evaluateAll()

        assertEquals(Number(10.0), results["C1"])
    }

    @Test
    fun sumaVariosRangosYEncadenaFormulas() {
        val results = XlsxFormulaEvaluator(
            mapOf(
                "A1" to number(1.0),
                "A2" to number(2.0),
                "B1" to number(4.0),
                "C1" to formula("SUM(A1:A2,B1:B1)"),
                "D1" to formula("+C1+A2")
            )
        ).evaluateAll()

        assertEquals(Number(7.0), results["C1"])
        assertEquals(Number(9.0), results["D1"])
    }

    @Test
    fun iferrorDevuelveElAlternativoAlDividirEntreCero() {
        val results = XlsxFormulaEvaluator(
            mapOf(
                "A1" to number(10.0),
                "B1" to formula("IFERROR(A1/(SUM(C1:C3)*A1)*100,0)"),
                "B2" to formula("A1/Z9")
            )
        ).evaluateAll()

        assertEquals(Number(0.0), results["B1"])
        assertEquals(XlsxValue.Error("#DIV/0!"), results["B2"])
    }

    @Test
    fun formulaCompartidaDesplazaReferenciasRelativas() {
        val results = XlsxFormulaEvaluator(
            mapOf(
                "G96" to number(1.0), "H96" to number(2.0),
                "G97" to number(5.0), "H97" to number(6.0),
                "E96" to formula("+SUM(G96:T96)"),
                "E97" to formula("+SUM(G96:T96)", rowOffset = 1)
            )
        ).evaluateAll()

        assertEquals(Number(3.0), results["E96"])
        assertEquals(Number(11.0), results["E97"])
    }

    @Test
    fun formulaNoSoportadaSeRechaza() {
        assertFailsWith<UnsupportedFormulaException> {
            XlsxFormulaEvaluator(mapOf("A1" to formula("VLOOKUP(B1,C1:D9,2,0)"))).evaluateAll()
        }
    }

    @Test
    fun formatoDeNumerosComoExcel() {
        assertEquals("31", XlsxFormulaEvaluator.formatNumber(31.0))
        assertEquals("0", XlsxFormulaEvaluator.formatNumber(-0.0))
        assertEquals("2.5", XlsxFormulaEvaluator.formatNumber(2.5))
    }
}
