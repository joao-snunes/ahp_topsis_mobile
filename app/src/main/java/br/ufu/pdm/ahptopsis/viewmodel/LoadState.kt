package br.ufu.pdm.ahptopsis.viewmodel

import br.ufu.pdm.ahptopsis.domain.model.Category

/** Motivo da falha ao carregar o catálogo: as mensagens são diferentes para cada um (RF03, RF24). */
enum class LoadErrorType { NETWORK, INVALID_DATA }

/** Estado do carregamento do catálogo remoto, exposto pelo DecisionViewModel (seção 2.3 da modelagem). */
sealed interface LoadState {
    data object Loading : LoadState
    data class Success(val categories: List<Category>) : LoadState
    data class Error(val type: LoadErrorType, val message: String) : LoadState
}
