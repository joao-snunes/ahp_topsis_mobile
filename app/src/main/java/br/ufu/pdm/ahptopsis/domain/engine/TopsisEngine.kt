package br.ufu.pdm.ahptopsis.domain.engine

import br.ufu.pdm.ahptopsis.domain.model.CriterionType
import br.ufu.pdm.ahptopsis.domain.model.DecisionResult
import br.ufu.pdm.ahptopsis.domain.model.Product
import br.ufu.pdm.ahptopsis.domain.model.TopsisResult
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sqrt

/**
 * Motor do TOPSIS. Kotlin puro: não importa nada de android.*.
 *
 * Recebe a matriz de decisão (m produtos x n critérios, mesma ordem de colunas dos pesos
 * e dos tipos) e devolve o ranking por Coeficiente de Proximidade (CC), junto com os
 * valores intermediários que a tela de Detalhes do cálculo precisa mostrar.
 */
object TopsisEngine {

    private const val TIE_DECIMALS = 4

    fun calculate(
        products: List<Product>,
        matrix: Array<DoubleArray>,
        weights: DoubleArray,
        types: Array<CriterionType>
    ): TopsisResult {
        val m = matrix.size
        val n = if (m > 0) matrix[0].size else 0
        validate(products, matrix, weights, types, m, n)

        // Passo 1: normalização vetorial de cada coluna (critério).
        val norms = DoubleArray(n) { j ->
            sqrt((0 until m).sumOf { i -> matrix[i][j].pow(2) })
        }
        val normalizedMatrix = Array(m) { i ->
            DoubleArray(n) { j -> if (norms[j] == 0.0) 0.0 else matrix[i][j] / norms[j] } // RN07
        }

        // Passo 2: matriz normalizada ponderada.
        val weightedMatrix = Array(m) { i ->
            DoubleArray(n) { j -> normalizedMatrix[i][j] * weights[j] }
        }

        // Passo 3: soluções ideal positiva (A+) e ideal negativa (A-) por critério.
        val idealSolution = DoubleArray(n) { j -> bestOfColumn(weightedMatrix, types[j], j, m) }
        val antiIdealSolution = DoubleArray(n) { j -> worstOfColumn(weightedMatrix, types[j], j, m) }

        // Passo 4: distâncias euclidianas às soluções ideais.
        val distanceToIdeal = DoubleArray(m) { i -> euclideanDistance(weightedMatrix[i], idealSolution) }
        val distanceToAntiIdeal = DoubleArray(m) { i -> euclideanDistance(weightedMatrix[i], antiIdealSolution) }

        // Passo 5: coeficiente de proximidade relativa (CC). Se d+ e d- forem 0 (produto
        // idêntico às soluções ideais, caso de todos os produtos iguais), CC = 0 (RN07).
        val closeness = DoubleArray(m) { i ->
            val total = distanceToIdeal[i] + distanceToAntiIdeal[i]
            if (total == 0.0) 0.0 else distanceToAntiIdeal[i] / total
        }

        val allIdentical = (0 until m).all { i -> distanceToIdeal[i] + distanceToAntiIdeal[i] == 0.0 }

        // Passo 6: ranking decrescente por CC, com empate na mesma posição (RF23).
        val ranking = buildRanking(products, closeness, distanceToIdeal, distanceToAntiIdeal)

        return TopsisResult(
            normalizedMatrix = normalizedMatrix,
            weightedMatrix = weightedMatrix,
            idealSolution = idealSolution,
            antiIdealSolution = antiIdealSolution,
            ranking = ranking,
            allIdentical = allIdentical
        )
    }

    private fun bestOfColumn(matrix: Array<DoubleArray>, type: CriterionType, column: Int, m: Int): Double {
        val values = (0 until m).map { i -> matrix[i][column] }
        return if (type == CriterionType.BENEFIT) values.max() else values.min()
    }

    private fun worstOfColumn(matrix: Array<DoubleArray>, type: CriterionType, column: Int, m: Int): Double {
        val values = (0 until m).map { i -> matrix[i][column] }
        return if (type == CriterionType.BENEFIT) values.min() else values.max()
    }

    private fun euclideanDistance(row: DoubleArray, reference: DoubleArray): Double =
        sqrt(row.indices.sumOf { j -> (row[j] - reference[j]).pow(2) })

    /**
     * Ordena por CC decrescente e numera a posição com a regra de empate do RF23: produtos
     * cujo CC é igual com 4 casas decimais ficam na mesma posição, e a posição seguinte
     * pula as ocupadas (ex.: 1º, 2º, 2º, 4º).
     */
    private fun buildRanking(
        products: List<Product>,
        closeness: DoubleArray,
        distanceToIdeal: DoubleArray,
        distanceToAntiIdeal: DoubleArray
    ): List<DecisionResult> {
        val roundedCc = closeness.map { roundTo(it, TIE_DECIMALS) }
        val order = closeness.indices.sortedByDescending { roundedCc[it] }

        val result = mutableListOf<DecisionResult>()
        for ((rank, i) in order.withIndex()) {
            val tiedWithPrevious = rank > 0 && roundedCc[i] == roundedCc[order[rank - 1]]
            val position = if (tiedWithPrevious) result[rank - 1].rankPosition else rank + 1
            val isTie = order.count { roundedCc[it] == roundedCc[i] } > 1

            result.add(
                DecisionResult(
                    product = products[i],
                    distanceToIdeal = distanceToIdeal[i],
                    distanceToAntiIdeal = distanceToAntiIdeal[i],
                    closenessCoefficient = closeness[i],
                    rankPosition = position,
                    isTie = isTie
                )
            )
        }
        return result
    }

    private fun roundTo(value: Double, decimals: Int): Double {
        val factor = 10.0.pow(decimals)
        return round(value * factor) / factor
    }

    private fun validate(
        products: List<Product>,
        matrix: Array<DoubleArray>,
        weights: DoubleArray,
        types: Array<CriterionType>,
        m: Int,
        n: Int
    ) {
        require(m >= 2) { "São necessários ao menos 2 produtos." }
        require(products.size == m) { "Número de produtos deve ser igual ao número de linhas da matriz." }
        require(matrix.all { it.size == n }) { "A matriz deve ter o mesmo número de colunas em todas as linhas." }
        require(weights.size == n) { "Número de pesos deve ser igual ao número de critérios." }
        require(types.size == n) { "Número de tipos deve ser igual ao número de critérios." }
        require(matrix.all { row -> row.all { it >= 0.0 } }) { "Os valores da matriz de decisão devem ser não negativos." }
    }
}
