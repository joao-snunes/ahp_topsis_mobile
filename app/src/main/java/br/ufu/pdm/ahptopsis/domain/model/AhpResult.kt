package br.ufu.pdm.ahptopsis.domain.model

data class AhpResult(
    val weights: DoubleArray,   // mesma ordem dos critérios; somam 1 (RN03)
    val lambdaMax: Double,
    val ci: Double,             // IC
    val ri: Double,             // IR da tabela de Saaty
    val rc: Double,
    val consistent: Boolean     // rc <= 0,10 (RN02)
)
