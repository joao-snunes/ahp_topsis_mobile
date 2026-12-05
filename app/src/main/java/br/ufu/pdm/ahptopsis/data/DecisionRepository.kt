package br.ufu.pdm.ahptopsis.data

import android.util.Log
import br.ufu.pdm.ahptopsis.domain.model.Category
import com.google.gson.JsonParseException

/** JSON ilegível ou sem nenhuma categoria válida (erro INVALID_DATA, RF24). */
class InvalidCatalogException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Busca o catálogo remoto e devolve só as categorias válidas.
 *
 * Erros que chegam ao ViewModel:
 * - [InvalidCatalogException]: dados com problema (INVALID_DATA, RF24);
 * - qualquer outra exceção (IOException, HttpException): falha de conexão (NETWORK, RF03).
 */
class DecisionRepository(
    private val api: ApiService,
    // Recebido por parâmetro para os testes não dependerem do Logcat do Android.
    private val logWarning: (String) -> Unit = { Log.w(TAG, it) }
) {

    suspend fun loadCategories(): List<Category> {
        val catalog = try {
            api.getCatalog()
        } catch (e: JsonParseException) {
            throw InvalidCatalogException("JSON ilegível", e)
        }

        val categories = catalog.categories.orEmpty().mapNotNull { dto ->
            try {
                CatalogMapper.toCategory(requireNotNull(dto) { "categoria nula" })
            } catch (e: IllegalArgumentException) {
                logWarning("Categoria '${dto?.id}' descartada: ${e.message}") // RNF13
                null
            }
        }

        if (categories.isEmpty()) throw InvalidCatalogException("Nenhuma categoria válida no JSON")
        return categories
    }

    private companion object {
        const val TAG = "DecisionRepository"
    }
}
