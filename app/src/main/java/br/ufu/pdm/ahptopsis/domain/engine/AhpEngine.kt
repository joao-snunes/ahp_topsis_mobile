package br.ufu.pdm.ahptopsis.domain.engine

import br.ufu.pdm.ahptopsis.domain.model.AhpResult
import br.ufu.pdm.ahptopsis.domain.model.SliderSuggestion
import kotlin.math.abs
import kotlin.math.pow

/**
 * Motor do AHP. Kotlin puro: não importa nada de android.*.
 *
 * Convenção dos sliders: para o par (i, j) com i < j, a posição k positiva significa
 * que o critério i é mais importante que o j; negativa, o contrário; 0 é "igual".
 * Os pares seguem a ordem (0,1), (0,2), ..., (0,n-1), (1,2), ..., (n-2,n-1).
 */
object AhpEngine {

    private const val MIN_POSITION = -8
    private const val MAX_POSITION = 8
    private const val MIN_CRITERIA = 2
    private const val MAX_CRITERIA = 10
    private const val CONSISTENCY_LIMIT = 0.10
    private const val TOLERANCE = 1e-6

    // Índice de Consistência Aleatório de Saaty, indexado por n (0 a 10 critérios).
    private val RANDOM_INDEX =
        doubleArrayOf(0.0, 0.0, 0.0, 0.58, 0.90, 1.12, 1.24, 1.32, 1.41, 1.45, 1.49)

    /** Converte a posição do slider (-8 a +8) em um valor da escala de Saaty. */
    fun sliderToValue(k: Int): Double {
        require(k in MIN_POSITION..MAX_POSITION) {
            "Posição do slider deve estar entre $MIN_POSITION e $MAX_POSITION, mas foi $k"
        }
        return when {
            k == 0 -> 1.0
            k > 0 -> (k + 1).toDouble()
            else -> 1.0 / (-k + 1)
        }
    }

    /** Monta a matriz de comparação pareada n x n (recíproca, diagonal 1) a partir dos sliders. */
    fun buildMatrix(positions: List<Int>, n: Int): Array<DoubleArray> {
        require(n in MIN_CRITERIA..MAX_CRITERIA) {
            "Número de critérios deve estar entre $MIN_CRITERIA e $MAX_CRITERIA, mas foi $n"
        }
        val pairs = n * (n - 1) / 2
        require(positions.size == pairs) {
            "Para $n critérios são necessárias $pairs posições, mas vieram ${positions.size}"
        }

        val matrix = Array(n) { DoubleArray(n) { 1.0 } }
        var index = 0
        for (i in 0 until n) {
            for (j in i + 1 until n) {
                val value = sliderToValue(positions[index++])
                matrix[i][j] = value
                matrix[j][i] = 1.0 / value
            }
        }
        return matrix
    }

    /** Calcula pesos (média geométrica), λmax, IC, IR e RC a partir da matriz pareada. */
    fun calculate(matrix: Array<DoubleArray>): AhpResult {
        validate(matrix)
        val n = matrix.size

        // Pesos: média geométrica de cada linha, normalizada para somar 1.
        val geometricMeans = DoubleArray(n) { i ->
            matrix[i].fold(1.0) { acc, v -> acc * v }.pow(1.0 / n)
        }
        val total = geometricMeans.sum()
        val weights = DoubleArray(n) { geometricMeans[it] / total }

        // λmax: média de (A·w)_i / w_i.
        var lambdaMax = 0.0
        for (i in 0 until n) {
            var aw = 0.0
            for (j in 0 until n) aw += matrix[i][j] * weights[j]
            lambdaMax += aw / weights[i]
        }
        lambdaMax /= n

        // maxOf evita IC levemente negativo por arredondamento em matrizes consistentes.
        val ci = maxOf(0.0, (lambdaMax - n) / (n - 1))
        val ri = RANDOM_INDEX[n]
        val rc = if (ri == 0.0) 0.0 else ci / ri // n = 2 sempre é consistente

        return AhpResult(
            weights = weights,
            lambdaMax = lambdaMax,
            ci = ci,
            ri = ri,
            rc = rc,
            consistent = rc <= CONSISTENCY_LIMIT
        )
    }

    /**
     * RF21: aponta a comparação que mais contradiz as outras. Testa cada slider em cada
     * posição, mudando um de cada vez. Prefere a menor mudança que deixa o RC ≤ 0,10; se
     * nenhuma mudança sozinha resolve, sugere a que mais reduz o RC. Devolve null se o
     * conjunto atual já é consistente.
     */
    fun suggestFix(positions: List<Int>, n: Int): SliderSuggestion? {
        if (calculate(buildMatrix(positions, n)).consistent) return null

        var best: SliderSuggestion? = null
        var bestFixes = false
        var bestDistance = Int.MAX_VALUE
        for (pairIndex in positions.indices) {
            val current = positions[pairIndex]
            for (position in MIN_POSITION..MAX_POSITION) {
                if (position == current) continue
                val changed = positions.toMutableList().also { it[pairIndex] = position }
                val rc = calculate(buildMatrix(changed, n)).rc
                val fixes = rc <= CONSISTENCY_LIMIT
                val distance = abs(position - current)
                val better = when {
                    best == null -> true
                    fixes != bestFixes -> fixes
                    fixes -> distance < bestDistance || (distance == bestDistance && rc < best.rc)
                    else -> rc < best.rc
                }
                if (better) {
                    best = SliderSuggestion(pairIndex, position, rc)
                    bestFixes = fixes
                    bestDistance = distance
                }
            }
        }
        return best
    }

    private fun validate(matrix: Array<DoubleArray>) {
        val n = matrix.size
        require(n in MIN_CRITERIA..MAX_CRITERIA) {
            "Número de critérios deve estar entre $MIN_CRITERIA e $MAX_CRITERIA, mas foi $n"
        }
        require(matrix.all { it.size == n }) { "A matriz deve ser quadrada" }
        for (i in 0 until n) {
            require(abs(matrix[i][i] - 1.0) < TOLERANCE) { "A diagonal deve ser 1 (linha $i)" }
            for (j in 0 until n) {
                require(matrix[i][j] > 0.0) { "Todos os valores devem ser positivos ($i, $j)" }
                require(abs(matrix[i][j] * matrix[j][i] - 1.0) < TOLERANCE) {
                    "A matriz deve ser recíproca: a[$i][$j] * a[$j][$i] deve ser 1"
                }
            }
        }
    }
}