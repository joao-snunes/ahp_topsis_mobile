package br.ufu.pdm.ahptopsis.data

import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class DecisionRepositoryTest {

    private val logs = mutableListOf<String>()

    private fun repository(response: () -> CatalogDto) = DecisionRepository(
        api = object : ApiService {
            override suspend fun getCatalog() = response()
        },
        logWarning = { logs += it }
    )

    private fun category(id: String, productCount: Int) = CategoryDto(
        id, id, "", "",
        listOf(CriterionDto("a", "A", "BENEFIT", "", false, null), CriterionDto("b", "B", "COST", "", false, null)),
        (1..productCount).map { ProductDto("p$it", "P$it", "", "", "", "", mapOf("a" to 1.0, "b" to 2.0)) }
    )

    @Test
    fun invalidCategory_isDroppedAndLogged() = runBlocking {
        val result = repository { CatalogDto(listOf(category("ok", 2), category("ruim", 1))) }.loadCategories()

        assertEquals(listOf("ok"), result.map { it.id })
        assertEquals(1, logs.size)
        assertTrue(logs[0].contains("ruim"))
    }

    @Test
    fun noValidCategory_throwsInvalidCatalog() {
        val repo = repository { CatalogDto(listOf(category("ruim", 1))) }
        assertThrows(InvalidCatalogException::class.java) { runBlocking { repo.loadCategories() } }
    }

    @Test
    fun emptyCatalog_throwsInvalidCatalog() {
        val repo = repository { CatalogDto(null) }
        assertThrows(InvalidCatalogException::class.java) { runBlocking { repo.loadCategories() } }
    }

    @Test
    fun unreadableJson_throwsInvalidCatalog() {
        val repo = repository { throw JsonSyntaxException("JSON quebrado") }
        assertThrows(InvalidCatalogException::class.java) { runBlocking { repo.loadCategories() } }
    }

    @Test
    fun networkFailure_isPassedThrough() {
        val repo = repository { throw IOException("sem internet") }
        assertThrows(IOException::class.java) { runBlocking { repo.loadCategories() } }
    }
}
