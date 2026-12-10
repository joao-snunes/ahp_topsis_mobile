package br.ufu.pdm.ahptopsis.domain.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AhpEngineTest {

    private val delta = 0.0001

    // ---------- sliderToValue ----------

    @Test
    fun sliderToValue_convertsPositionToSaatyScale() {
        assertEquals(1.0, AhpEngine.sliderToValue(0), delta)
        assertEquals(2.0, AhpEngine.sliderToValue(1), delta)
        assertEquals(9.0, AhpEngine.sliderToValue(8), delta)
        assertEquals(0.5, AhpEngine.sliderToValue(-1), delta)
        assertEquals(1.0 / 9.0, AhpEngine.sliderToValue(-8), delta)
    }

    @Test(expected = IllegalArgumentException::class)
    fun sliderToValue_positionOutOfRange_throws() {
        AhpEngine.sliderToValue(9)
    }

    // ---------- buildMatrix ----------

    @Test
    fun buildMatrix_buildsReciprocalMatrix() {
        // pares: (0,1)=+2 -> 3 ; (0,2)=0 -> 1 ; (1,2)=-1 -> 1/2
        val matrix = AhpEngine.buildMatrix(listOf(2, 0, -1), 3)

        assertEquals(1.0, matrix[0][0], delta)
        assertEquals(3.0, matrix[0][1], delta)
        assertEquals(1.0 / 3.0, matrix[1][0], delta)
        assertEquals(1.0, matrix[0][2], delta)
        assertEquals(0.5, matrix[1][2], delta)
        assertEquals(2.0, matrix[2][1], delta)
    }

    @Test(expected = IllegalArgumentException::class)
    fun buildMatrix_wrongNumberOfPositions_throws() {
        AhpEngine.buildMatrix(listOf(0, 0), 3) // 3 critérios exigem 3 posições
    }

    // ---------- calculate ----------

    @Test
    fun calculate_twoCriteria_returnsWeights75And25WithZeroRc() {
        val matrix = AhpEngine.buildMatrix(listOf(2), 2) // critério 0 é 3x mais importante

        val result = AhpEngine.calculate(matrix)

        assertArrayEquals(doubleArrayOf(0.75, 0.25), result.weights, delta)
        assertEquals(2.0, result.lambdaMax, delta)
        assertEquals(0.0, result.ci, delta)
        assertEquals(0.0, result.rc, delta) // n = 2 tem IR = 0, então RC = 0
        assertTrue(result.consistent)
    }

    @Test
    fun calculate_allOnesMatrix_returnsEqualWeights() {
        val matrix = AhpEngine.buildMatrix(listOf(0, 0, 0), 3)

        val result = AhpEngine.calculate(matrix)

        assertArrayEquals(doubleArrayOf(1.0 / 3, 1.0 / 3, 1.0 / 3), result.weights, delta)
        assertEquals(3.0, result.lambdaMax, delta)
        assertEquals(0.0, result.rc, delta)
        assertTrue(result.consistent)
    }

    @Test
    fun calculate_consistentMatrix_recoversOriginalWeights() {
        // montada a partir dos pesos 0,6 / 0,3 / 0,1  (a_ij = w_i / w_j)
        val matrix = arrayOf(
            doubleArrayOf(1.0, 2.0, 6.0),
            doubleArrayOf(1.0 / 2.0, 1.0, 3.0),
            doubleArrayOf(1.0 / 6.0, 1.0 / 3.0, 1.0)
        )

        val result = AhpEngine.calculate(matrix)

        assertArrayEquals(doubleArrayOf(0.6, 0.3, 0.1), result.weights, delta)
        assertEquals(3.0, result.lambdaMax, delta)
        assertEquals(0.0, result.ci, delta)
        assertEquals(0.58, result.ri, delta)
        assertTrue(result.consistent)
    }

    @Test
    fun calculate_anyMatrix_weightsSumToOne() {
        val matrix = AhpEngine.buildMatrix(listOf(3, -2, 5, 1, 0, -4), 4)

        val result = AhpEngine.calculate(matrix)

        assertEquals(1.0, result.weights.sum(), delta)
    }

    @Test
    fun calculate_inconsistentMatrix_rcAboveLimit() {
        // A > B por 9, B > C por 9 e C > A por 9: contradição total
        val matrix = arrayOf(
            doubleArrayOf(1.0, 9.0, 1.0 / 9.0),
            doubleArrayOf(1.0 / 9.0, 1.0, 9.0),
            doubleArrayOf(9.0, 1.0 / 9.0, 1.0)
        )

        val result = AhpEngine.calculate(matrix)

        assertEquals(10.1111, result.lambdaMax, delta)
        assertEquals(3.5556, result.ci, delta)
        assertTrue(result.rc > 0.10)
        assertFalse(result.consistent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_nonReciprocalMatrix_throws() {
        val matrix = arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(2.0, 1.0) // deveria ser 1/2
        )

        AhpEngine.calculate(matrix)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_nonSquareMatrix_throws() {
        val matrix = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(0.5, 1.0, 3.0)
        )

        AhpEngine.calculate(matrix)
    }

    // ---------- gabarito do professor (seção 10 do CLAUDE.md) ----------

    @Test
    fun calculate_professorReferenceCase_matchesExpectedValues() {
        // 8 critérios: Preço, Desempenho, RAM, Armazenamento, Bateria, Tela, Peso, Suporte
        val matrix = arrayOf(
            doubleArrayOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 2.0, 3.0, 4.0),
            doubleArrayOf(3.0, 1.0, 2.0, 3.0, 4.0, 3.0, 5.0, 5.0),
            doubleArrayOf(2.0, 1.0 / 2, 1.0, 2.0, 3.0, 2.0, 4.0, 4.0),
            doubleArrayOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
            doubleArrayOf(1.0 / 2, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0, 1.0 / 2, 2.0, 2.0),
            doubleArrayOf(1.0 / 2, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
            doubleArrayOf(1.0 / 3, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0),
            doubleArrayOf(1.0 / 4, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0)
        )
        val expectedWeights = doubleArrayOf(
            0.1317, 0.2974, 0.1960, 0.1165, 0.0683, 0.1068, 0.0424, 0.0409
        )

        val result = AhpEngine.calculate(matrix)

        assertArrayEquals(expectedWeights, result.weights, delta)
        assertEquals(8.1467, result.lambdaMax, delta)
        assertEquals(0.0210, result.ci, delta)
        assertEquals(1.41, result.ri, delta)
        assertEquals(0.0149, result.rc, delta)
        assertTrue(result.consistent)
    }

    // ---------- suggestFix (RF21) ----------

    @Test
    fun suggestFix_consistentSliders_returnsNull() {
        assertNull(AhpEngine.suggestFix(List(10) { 0 }, 5))
    }

    @Test
    fun suggestFix_oneExtremeSlider_suggestsChangeThatMakesItConsistent() {
        // Caso visto no emulador: só o último par no 9 já dá RC = 0,142.
        val positions = List(9) { 0 } + 8
        assertFalse(AhpEngine.calculate(AhpEngine.buildMatrix(positions, 5)).consistent)

        val suggestion = AhpEngine.suggestFix(positions, 5)!!
        val fixed = positions.toMutableList().also { it[suggestion.pairIndex] = suggestion.position }
        val result = AhpEngine.calculate(AhpEngine.buildMatrix(fixed, 5))

        assertTrue(result.consistent)
        assertEquals(result.rc, suggestion.rc, delta)
    }

    @Test
    fun suggestFix_contradictoryTriangle_pointsToOneOfThePairs() {
        // A 9× B, B 9× C, mas C 9× A: nenhuma mudança sozinha deixa consistente,
        // então sugere a que mais reduz o RC.
        val positions = listOf(8, -8, 8)
        val before = AhpEngine.calculate(AhpEngine.buildMatrix(positions, 3)).rc

        val suggestion = AhpEngine.suggestFix(positions, 3)!!

        assertTrue(suggestion.pairIndex in 0..2)
        assertTrue(suggestion.rc < before)
    }
}
