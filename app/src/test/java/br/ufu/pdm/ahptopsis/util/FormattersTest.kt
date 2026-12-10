package br.ufu.pdm.ahptopsis.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormattersTest {

    @Test
    fun number_dropsUnneededDecimals() {
        assertEquals("15.035", Formatters.number(15035.0))
        assertEquals("1,24", Formatters.number(1.24))
        assertEquals("14,5", Formatters.number(14.5))
    }

    @Test
    fun withUnit_putsUnitAfterValueAndPriceAsCurrency() {
        assertEquals("9 nota 1-10", Formatters.withUnit(9.0, "nota 1-10"))
        val price = Formatters.withUnit(12999.0, "R$")
        assertTrue(price, price.startsWith("R$") && price.endsWith("12.999,00"))
    }
}
