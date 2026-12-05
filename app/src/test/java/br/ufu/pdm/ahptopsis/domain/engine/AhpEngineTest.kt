package br.ufu.pdm.ahptopsis.domain.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AhpEngineTest {

    private val delta = 0.0001

    // ---------- sliderToValue ----------

    @Test
    fun sliderToValue_converteEscalaDeSaaty() {
        assertEquals(1.0, AhpEngine.sliderToValue(0), delta)
        assertEquals(2.0, AhpEngine.sliderToValue(1), delta)
        assertEquals(9.0, AhpEngine.sliderToValue(8), delta)
        assertEquals(0.5, AhpEngine.sliderToValue(-1), delta)
        assertEquals(1.0 / 9.0, AhpEngine.sliderToValue(-8), delta)
    }

    @Test(expected = IllegalArgumentException::class)
    fun sliderToValue_foraDaEscala_lancaErro() {
        AhpEngine.sliderToValue(9)
    }

    // ---------- buildMatrix ----------

    @Test
    fun buildMatrix_montaMatrizReciproca() {
        // pares: (0,1)=+2 -> 3 ; (0,2)=0 -> 1 ; (1,2)=-1 -> 1/2
        val m = AhpEngine.buildMatrix(listOf(2, 0, -1), 3)

        assertEquals(1.0, m[0][0], delta)
        assertEquals(3.0, m[0][1], delta)
        assertEquals(1.0 / 3.0, m[1][0], delta)
        assertEquals(1.0, m[0][2], delta)
        assertEquals(0.5, m[1][2], delta)
        assertEquals(2.0, m[2][1], delta)
    }

    @Test(expected = IllegalArgumentException::class)
    fun buildMatrix_quantidadeErradaDePosicoes_lancaErro() {
        AhpEngine.buildMatrix(listOf(0, 0), 3) // 3 critérios exigem 3 posições
    }

    // ---------- calculate ----------

    @Test
    fun calculate_doisCriterios_pesos75e25() {
        val m = AhpEngine.buildMatrix(listOf(2), 2) // critério 0 é 3x mais importante

        val r = AhpEngine.calculate(m)

        assertArrayEquals(doubleArrayOf(0.75, 0.25), r.weights, delta)
        assertEquals(2.0, r.lambdaMax, delta)
        assertEquals(0.0, r.ci, delta)
        assertEquals(0.0, r.rc, delta) // n = 2 não tem RC
        assertTrue(r.consistent)
    }

    @Test
    fun calculate_matrizToda1_pesosIguais() {
        val m = AhpEngine.buildMatrix(listOf(0, 0, 0), 3)

        val r = AhpEngine.calculate(m)

        assertArrayEquals(doubleArrayOf(1.0 / 3, 1.0 / 3, 1.0 / 3), r.weights, delta)
        assertEquals(3.0, r.lambdaMax, delta)
        assertEquals(0.0, r.rc, delta)
        assertTrue(r.consistent)
    }

    @Test
    fun calculate_matrizConsistente_recuperaOsPesos() {
        // montada a partir dos pesos 0,6 / 0,3 / 0,1  (a_ij = w_i / w_j)
        val m = arrayOf(
            doubleArrayOf(1.0, 2.0, 6.0),
            doubleArrayOf(1.0 / 2.0, 1.0, 3.0),
            doubleArrayOf(1.0 / 6.0, 1.0 / 3.0, 1.0)
        )

        val r = AhpEngine.calculate(m)

        assertArrayEquals(doubleArrayOf(0.6, 0.3, 0.1), r.weights, delta)
        assertEquals(3.0, r.lambdaMax, delta)
        assertEquals(0.0, r.ci, delta)
        assertEquals(0.58, r.ri, delta)
        assertTrue(r.consistent)
    }

    @Test
    fun calculate_pesosSomamUm() {
        val m = AhpEngine.buildMatrix(listOf(3, -2, 5, 1, 0, -4), 4)

        val r = AhpEngine.calculate(m)

        assertEquals(1.0, r.weights.sum(), delta)
    }

    @Test
    fun calculate_matrizInconsistente_rcMaiorQue010() {
        // A > B por 9, B > C por 9 e C > A por 9: contradição total
        val m = arrayOf(
            doubleArrayOf(1.0, 9.0, 1.0 / 9.0),
            doubleArrayOf(1.0 / 9.0, 1.0, 9.0),
            doubleArrayOf(9.0, 1.0 / 9.0, 1.0)
        )

        val r = AhpEngine.calculate(m)

        assertEquals(10.1111, r.lambdaMax, delta)
        assertEquals(3.5556, r.ci, delta)
        assertTrue(r.rc > 0.10)
        assertFalse(r.consistent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_matrizNaoReciproca_lancaErro() {
        val m = arrayOf(
            doubleArrayOf(1.0, 2.0),
            doubleArrayOf(2.0, 1.0) // deveria ser 1/2
        )
        AhpEngine.calculate(m)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_matrizNaoQuadrada_lancaErro() {
        val m = arrayOf(
            doubleArrayOf(1.0, 2.0, 3.0),
            doubleArrayOf(0.5, 1.0, 3.0)
        )
        AhpEngine.calculate(m)
    }
}