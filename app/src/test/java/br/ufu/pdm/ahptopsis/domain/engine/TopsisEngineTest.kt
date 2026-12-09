package br.ufu.pdm.ahptopsis.domain.engine

import br.ufu.pdm.ahptopsis.domain.model.CriterionType
import br.ufu.pdm.ahptopsis.domain.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TopsisEngineTest {

    private val delta = 0.0001

    private fun product(id: String) = Product(
        id = id,
        name = id,
        brand = "Marca",
        model = id,
        imageUrl = "",
        source = "teste",
        values = emptyMap()
    )

    // ---------- gabarito do professor (mesmo cenário usado no AhpEngineTest) ----------

    @Test
    fun calculate_professorReferenceCase_matchesExpectedValues() {
        // critérios na mesma ordem do AhpEngineTest: Preço, Desempenho, RAM, Armazenamento,
        // Bateria, Tela, Peso, Suporte
        val matrizPareada = arrayOf(
            doubleArrayOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 2.0, 3.0, 4.0),
            doubleArrayOf(3.0, 1.0, 2.0, 3.0, 4.0, 3.0, 5.0, 5.0),
            doubleArrayOf(2.0, 1.0 / 2, 1.0, 2.0, 3.0, 2.0, 4.0, 4.0),
            doubleArrayOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
            doubleArrayOf(1.0 / 2, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0, 1.0 / 2, 2.0, 2.0),
            doubleArrayOf(1.0 / 2, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
            doubleArrayOf(1.0 / 3, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0),
            doubleArrayOf(1.0 / 4, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0)
        )
        val weights = AhpEngine.calculate(matrizPareada).weights
        val types = arrayOf(
            CriterionType.COST, CriterionType.BENEFIT, CriterionType.BENEFIT, CriterionType.BENEFIT,
            CriterionType.BENEFIT, CriterionType.BENEFIT, CriterionType.COST, CriterionType.BENEFIT
        )
        val products = listOf("A", "B", "C", "D", "E").map(::product)
        val matrix = arrayOf(
            doubleArrayOf(4200.0, 8500.0, 16.0, 512.0, 9.0, 8.0, 1.4, 2.0), // A
            doubleArrayOf(3600.0, 6200.0, 8.0, 256.0, 11.0, 6.0, 1.8, 1.0), // B
            doubleArrayOf(5300.0, 9800.0, 32.0, 1024.0, 7.0, 9.0, 1.6, 3.0), // C
            doubleArrayOf(3900.0, 7000.0, 16.0, 512.0, 10.0, 7.0, 1.3, 2.0), // D
            doubleArrayOf(4800.0, 9100.0, 16.0, 512.0, 8.0, 9.0, 1.9, 3.0) // E
        )

        val result = TopsisEngine.calculate(products, matrix, weights, types)

        val byId = result.ranking.associateBy { it.product.id }

        assertEquals(0.0884, byId.getValue("A").distanceToIdeal, delta)
        assertEquals(0.0607, byId.getValue("A").distanceToAntiIdeal, delta)
        assertEquals(0.4068, byId.getValue("A").closenessCoefficient, delta)

        assertEquals(0.1419, byId.getValue("B").distanceToIdeal, delta)
        assertEquals(0.0264, byId.getValue("B").distanceToAntiIdeal, delta)
        assertEquals(0.1570, byId.getValue("B").closenessCoefficient, delta)

        assertEquals(0.0266, byId.getValue("C").distanceToIdeal, delta)
        assertEquals(0.1418, byId.getValue("C").distanceToAntiIdeal, delta)
        assertEquals(0.8419, byId.getValue("C").closenessCoefficient, delta)

        assertEquals(0.0972, byId.getValue("D").distanceToIdeal, delta)
        assertEquals(0.0506, byId.getValue("D").distanceToAntiIdeal, delta)
        assertEquals(0.3423, byId.getValue("D").closenessCoefficient, delta)

        assertEquals(0.0878, byId.getValue("E").distanceToIdeal, delta)
        assertEquals(0.0680, byId.getValue("E").distanceToAntiIdeal, delta)
        assertEquals(0.4365, byId.getValue("E").closenessCoefficient, delta)

        assertEquals("C", result.ranking[0].product.id)
        assertEquals(1, result.ranking[0].rankPosition)
        assertEquals("E", result.ranking[1].product.id)
        assertEquals("A", result.ranking[2].product.id)
        assertEquals("D", result.ranking[3].product.id)
        assertEquals("B", result.ranking[4].product.id)
        assertEquals(5, result.ranking[4].rankPosition)
        assertFalse(result.allIdentical)
    }

    // ---------- casos de borda (RN07, RF23) ----------

    @Test
    fun calculate_columnWithZeroNorm_doesNotCrashAndNormalizesToZero() {
        val products = listOf("A", "B").map(::product)
        val matrix = arrayOf(
            doubleArrayOf(10.0, 0.0),
            doubleArrayOf(20.0, 0.0) // segunda coluna toda zero -> norma zero
        )
        val weights = doubleArrayOf(0.5, 0.5)
        val types = arrayOf(CriterionType.BENEFIT, CriterionType.BENEFIT)

        val result = TopsisEngine.calculate(products, matrix, weights, types)

        assertEquals(0.0, result.normalizedMatrix[0][1], delta)
        assertEquals(0.0, result.normalizedMatrix[1][1], delta)
        assertFalse(result.allIdentical)
    }

    @Test
    fun calculate_allProductsIdentical_marksAllIdenticalAndZeroCloseness() {
        val products = listOf("A", "B", "C").map(::product)
        val matrix = arrayOf(
            doubleArrayOf(100.0, 5.0),
            doubleArrayOf(100.0, 5.0),
            doubleArrayOf(100.0, 5.0)
        )
        val weights = doubleArrayOf(0.6, 0.4)
        val types = arrayOf(CriterionType.BENEFIT, CriterionType.COST)

        val result = TopsisEngine.calculate(products, matrix, weights, types)

        assertTrue(result.allIdentical)
        result.ranking.forEach { decision ->
            assertEquals(0.0, decision.closenessCoefficient, delta)
            assertEquals(1, decision.rankPosition) // todos empatados em 1º (RF23)
            assertTrue(decision.isTie)
        }
    }

    @Test
    fun calculate_tieInCloseness_sharesPositionAndSkipsNext() {
        // B e C ficam com o mesmo CC (produtos espelhados); D fica isolado na 4ª posição,
        // pulando a 3ª posição ocupada pelo empate (RF23: 1º, 2º, 2º, 4º).
        val products = listOf("A", "B", "C", "D").map(::product)
        val matrix = arrayOf(
            doubleArrayOf(10.0, 1.0), // A: melhor em tudo
            doubleArrayOf(5.0, 5.0),  // B
            doubleArrayOf(5.0, 5.0),  // C: igual a B
            doubleArrayOf(1.0, 10.0)  // D: pior em tudo
        )
        val weights = doubleArrayOf(0.5, 0.5)
        val types = arrayOf(CriterionType.BENEFIT, CriterionType.COST)

        val result = TopsisEngine.calculate(products, matrix, weights, types)

        assertEquals(1, result.ranking[0].rankPosition)
        assertEquals(2, result.ranking[1].rankPosition)
        assertEquals(2, result.ranking[2].rankPosition)
        assertEquals(4, result.ranking[3].rankPosition)
        assertTrue(result.ranking[1].isTie)
        assertTrue(result.ranking[2].isTie)
        assertFalse(result.ranking[0].isTie)
        assertFalse(result.ranking[3].isTie)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_lessThanTwoProducts_throws() {
        val products = listOf(product("A"))
        val matrix = arrayOf(doubleArrayOf(1.0))
        TopsisEngine.calculate(products, matrix, doubleArrayOf(1.0), arrayOf(CriterionType.BENEFIT))
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_weightsCountMismatch_throws() {
        val products = listOf("A", "B").map(::product)
        val matrix = arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(3.0, 4.0))
        TopsisEngine.calculate(products, matrix, doubleArrayOf(1.0), arrayOf(CriterionType.BENEFIT, CriterionType.BENEFIT))
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_negativeValue_throws() {
        val products = listOf("A", "B").map(::product)
        val matrix = arrayOf(doubleArrayOf(-1.0, 2.0), doubleArrayOf(3.0, 4.0))
        TopsisEngine.calculate(products, matrix, doubleArrayOf(0.5, 0.5), arrayOf(CriterionType.BENEFIT, CriterionType.BENEFIT))
    }
}
