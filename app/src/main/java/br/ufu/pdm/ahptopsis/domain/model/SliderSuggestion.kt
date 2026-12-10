package br.ufu.pdm.ahptopsis.domain.model

/**
 * RF21: comparação que mais contradiz as outras e a posição sugerida para o slider dela.
 * [rc] é a Razão de Consistência que o usuário teria ao aplicar a sugestão.
 */
data class SliderSuggestion(
    val pairIndex: Int,
    val position: Int,
    val rc: Double
)
