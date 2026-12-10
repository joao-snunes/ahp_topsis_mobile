package br.ufu.pdm.ahptopsis.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ufu.pdm.ahptopsis.data.ApiService
import br.ufu.pdm.ahptopsis.data.DecisionRepository
import br.ufu.pdm.ahptopsis.data.InvalidCatalogException
import br.ufu.pdm.ahptopsis.domain.engine.AhpEngine
import br.ufu.pdm.ahptopsis.domain.engine.TopsisEngine
import br.ufu.pdm.ahptopsis.domain.model.AhpResult
import br.ufu.pdm.ahptopsis.domain.model.Category
import br.ufu.pdm.ahptopsis.domain.model.TopsisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel único, compartilhado por todas as telas do fluxo (seção 2.3 da modelagem).
 * Orquestra o Repository e os motores de cálculo; a UI só lê o estado e envia ações.
 */
class DecisionViewModel : ViewModel() {

    // Criado direto pelo ViewModel, sem injeção de dependência (decisão de modelagem, seção 6).
    private val repository = DecisionRepository(ApiService.create())

    private val _catalog = MutableStateFlow<LoadState>(LoadState.Loading)
    val catalog: StateFlow<LoadState> = _catalog.asStateFlow()

    var selectedCategory: Category? = null
        private set

    // Uma posição de -8 a +8 por par de critérios (n(n-1)/2 posições); todas começam em 0 (RF08).
    var sliderPositions: List<Int> = emptyList()
        private set

    var ahpResult: AhpResult? = null
        private set

    // Chave "produtoId|criterioId" -> nota ajustada pelo usuário (RF12). Só os critérios
    // "editable" têm entrada aqui; os demais usam a nota/característica de referência do JSON.
    private val _adjustedScores = mutableMapOf<String, Int>()
    val adjustedScores: Map<String, Int> get() = _adjustedScores

    var topsisResult: TopsisResult? = null
        private set

    init {
        loadCatalog()
    }

    fun loadCatalog() {
        _catalog.value = LoadState.Loading
        viewModelScope.launch {
            _catalog.value = try {
                LoadState.Success(repository.loadCategories())
            } catch (e: InvalidCatalogException) {
                LoadState.Error(
                    LoadErrorType.INVALID_DATA,
                    "Os dados dos produtos estão com problema. Tente novamente mais tarde."
                )
            } catch (e: Exception) {
                LoadState.Error(
                    LoadErrorType.NETWORK,
                    "Não foi possível carregar os dados. Verifique sua conexão com a internet."
                )
            }
        }
    }

    /** Escolher uma categoria começa uma avaliação do zero (RF18). */
    fun selectCategory(categoryId: String) {
        val state = _catalog.value
        if (state !is LoadState.Success) return
        selectedCategory = state.categories.firstOrNull { it.id == categoryId }
        resetEvaluation()
    }

    fun setSlider(pairIndex: Int, position: Int) {
        val category = selectedCategory ?: return
        val pairs = pairCount(category.criteria.size)
        val current = sliderPositions.ifEmpty { List(pairs) { 0 } }.toMutableList()
        if (pairIndex !in current.indices) return
        current[pairIndex] = position
        sliderPositions = current
        recalculateAhp()
    }

    /** Ajusta a nota subjetiva (1 a 10) de um critério "editable" para um produto (RF12, RF13). */
    fun setScore(productId: String, criterionId: String, score: Int) {
        require(score in 1..10) { "A nota deve ser um número inteiro de 1 a 10 (RF13)." }
        _adjustedScores[scoreKey(productId, criterionId)] = score
    }

    /** Roda o TOPSIS com os pesos calculados no AHP e a matriz de decisão atual. */
    fun process() {
        val category = selectedCategory ?: return
        val ahp = ahpResult ?: return
        topsisResult = TopsisEngine.calculate(
            products = category.products,
            matrix = buildDecisionMatrix(category),
            weights = ahp.weights,
            types = category.criteria.map { it.type }.toTypedArray()
        )
    }

    /** Limpa tudo: sliders voltam para "igual" e notas ajustadas voltam às de referência (RF18). */
    fun reset() {
        selectedCategory = null
        resetEvaluation()
    }

    private fun resetEvaluation() {
        sliderPositions = List(pairCount(selectedCategory?.criteria?.size ?: 0)) { 0 }
        ahpResult = null
        _adjustedScores.clear()
        topsisResult = null
        recalculateAhp()
    }

    private fun recalculateAhp() {
        val category = selectedCategory ?: return
        val n = category.criteria.size
        if (n < 2 || sliderPositions.size != pairCount(n)) return
        ahpResult = AhpEngine.calculate(AhpEngine.buildMatrix(sliderPositions, n))
    }

    private fun buildDecisionMatrix(category: Category): Array<DoubleArray> =
        Array(category.products.size) { i ->
            val product = category.products[i]
            DoubleArray(category.criteria.size) { j ->
                val criterion = category.criteria[j]
                _adjustedScores[scoreKey(product.id, criterion.id)]?.toDouble()
                    ?: product.values[criterion.id]
                    ?: error("Produto ${product.id} sem valor para o critério ${criterion.id}")
            }
        }

    private fun pairCount(n: Int) = if (n >= 2) n * (n - 1) / 2 else 0

    private fun scoreKey(productId: String, criterionId: String) = "$productId|$criterionId"
}
