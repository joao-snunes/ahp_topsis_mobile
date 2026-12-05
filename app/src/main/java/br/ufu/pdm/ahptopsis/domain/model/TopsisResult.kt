package br.ufu.pdm.ahptopsis.domain.model

data class DecisionResult(
    val product: Product,
    val distanceToIdeal: Double,      // d+
    val distanceToAntiIdeal: Double,  // d-
    val closenessCoefficient: Double, // CC
    val rankPosition: Int,            // empates repetem a posição: 1, 2, 2, 4 (RF23)
    val isTie: Boolean
)

// Guarda os valores intermediários porque a tela "Detalhes do cálculo" mostra esses números.
data class TopsisResult(
    val normalizedMatrix: Array<DoubleArray>,
    val weightedMatrix: Array<DoubleArray>,
    val idealSolution: DoubleArray,       // A+
    val antiIdealSolution: DoubleArray,   // A-
    val ranking: List<DecisionResult>,    // ordenado por CC decrescente
    val allIdentical: Boolean             // d+ + d- = 0 para todos (RN07)
)
