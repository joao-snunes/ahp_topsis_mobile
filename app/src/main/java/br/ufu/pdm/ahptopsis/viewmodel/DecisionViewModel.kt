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
import br.ufu.pdm.ahptopsis.domain.model.Product
import br.ufu.pdm.ahptopsis.domain.model.SliderSuggestion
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

    // RF20: produtos escolhidos para entrar na comparação (mínimo 2). Começa com todos
    // selecionados.
    private val _selectedProductIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedProductIds: StateFlow<Set<String>> = _selectedProductIds.asStateFlow()

    private companion object {
        const val MIN_PRODUCTS_IN_COMPARISON = 2
    }

    // Uma posição de -8 a +8 por par de critérios (n(n-1)/2 posições); todas começam em 0 (RF08).
    private val _sliderPositions = MutableStateFlow<List<Int>>(emptyList())
    val sliderPositions: StateFlow<List<Int>> = _sliderPositions.asStateFlow()

    // RF09/RF10: recalculado a cada mudança de slider.
    private val _ahpResult = MutableStateFlow<AhpResult?>(null)
    val ahpResult: StateFlow<AhpResult?> = _ahpResult.asStateFlow()

    // RF21: quando RC > 0,10, a comparação que mais contradiz as outras e a posição sugerida.
    private val _suggestion = MutableStateFlow<SliderSuggestion?>(null)
    val suggestion: StateFlow<SliderSuggestion?> = _suggestion.asStateFlow()

    // Chave "produtoId|criterioId" -> nota ajustada pelo usuário (RF12). Só os critérios
    // "editable" têm entrada aqui; os demais usam a nota/característica de referência do JSON.
    private val _adjustedScores = MutableStateFlow<Map<String, Int>>(emptyMap())
    val adjustedScores: StateFlow<Map<String, Int>> = _adjustedScores.asStateFlow()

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

    /**
     * RF20: alterna se um produto entra na comparação. Não deixa cair abaixo do mínimo de 2
     * produtos selecionados (a UI deve impedir desmarcar o penúltimo).
     */
    fun toggleProductSelection(productId: String) {
        val current = _selectedProductIds.value
        _selectedProductIds.value = if (productId in current) {
            if (current.size > MIN_PRODUCTS_IN_COMPARISON) current - productId else current
        } else {
            current + productId
        }
    }

    /** RF08/RF09: posição de -8 a +8 do slider do par [pairIndex]; recalcula o AHP na hora. */
    fun setSlider(pairIndex: Int, position: Int) {
        val category = selectedCategory ?: return
        val pairs = pairCount(category.criteria.size)
        val current = _sliderPositions.value.ifEmpty { List(pairs) { 0 } }.toMutableList()
        if (pairIndex !in current.indices) return
        current[pairIndex] = position
        _sliderPositions.value = current
        recalculateAhp()
    }

    /** RF21: move o slider apontado para a posição sugerida. */
    fun applySuggestion() {
        val s = _suggestion.value ?: return
        setSlider(s.pairIndex, s.position)
    }

    /** Ajusta a nota subjetiva (1 a 10) de um critério "editable" para um produto (RF12, RF13). */
    fun setScore(productId: String, criterionId: String, score: Int) {
        require(score in 1..10) { "A nota deve ser um número inteiro de 1 a 10 (RF13)." }
        _adjustedScores.value = _adjustedScores.value + (scoreKey(productId, criterionId) to score)
    }

    /** O valor atual do critério para o produto: nota ajustada (se houver) ou a de referência. */
    fun valueFor(productId: String, criterionId: String, referenceValue: Double?): Double? =
        _adjustedScores.value[scoreKey(productId, criterionId)]?.toDouble() ?: referenceValue

    /** Roda o TOPSIS com os pesos calculados no AHP e só os produtos selecionados (RF20). */
    fun process() {
        val category = selectedCategory ?: return
        val ahp = _ahpResult.value ?: return
        val products = category.products.filter { it.id in _selectedProductIds.value }
        topsisResult = TopsisEngine.calculate(
            products = products,
            matrix = buildDecisionMatrix(category, products),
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
        _sliderPositions.value = List(pairCount(selectedCategory?.criteria?.size ?: 0)) { 0 }
        _ahpResult.value = null
        _suggestion.value = null
        _adjustedScores.value = emptyMap()
        topsisResult = null
        _selectedProductIds.value = selectedCategory?.products.orEmpty().map { it.id }.toSet()
        recalculateAhp()
    }

    private fun recalculateAhp() {
        val category = selectedCategory ?: return
        val n = category.criteria.size
        val positions = _sliderPositions.value
        if (n < 2 || positions.size != pairCount(n)) return
        _ahpResult.value = AhpEngine.calculate(AhpEngine.buildMatrix(positions, n))
        _suggestion.value = AhpEngine.suggestFix(positions, n)
    }

    private fun buildDecisionMatrix(category: Category, products: List<Product>): Array<DoubleArray> =
        Array(products.size) { i ->
            val product = products[i]
            DoubleArray(category.criteria.size) { j ->
                val criterion = category.criteria[j]
                _adjustedScores.value[scoreKey(product.id, criterion.id)]?.toDouble()
                    ?: product.values[criterion.id]
                    ?: error("Produto ${product.id} sem valor para o critério ${criterion.id}")
            }
        }

    private fun pairCount(n: Int) = if (n >= 2) n * (n - 1) / 2 else 0

    private fun scoreKey(productId: String, criterionId: String) = "$productId|$criterionId"
}
