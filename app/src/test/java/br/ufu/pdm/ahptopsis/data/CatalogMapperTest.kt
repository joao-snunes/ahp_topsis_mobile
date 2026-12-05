package br.ufu.pdm.ahptopsis.data

import br.ufu.pdm.ahptopsis.domain.model.CriterionType
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogMapperTest {

    private fun criterion(id: String, type: String = "BENEFIT", editable: Boolean = false) =
        CriterionDto(id, id, type, "un", editable, null)

    private fun product(id: String, vararg values: Pair<String, Double?>) =
        ProductDto(id, id, "Marca", "Modelo", "", "", mapOf(*values))

    private fun validCategory(
        criteria: List<CriterionDto?> = listOf(criterion("preco", "COST"), criterion("nota", editable = true)),
        products: List<ProductDto?> = listOf(
            product("p1", "preco" to 1000.0, "nota" to 7.0),
            product("p2", "preco" to 2000.0, "nota" to 9.0)
        )
    ) = CategoryDto("cat", "Categoria", "desc", "icon", criteria, products)

    private fun assertInvalid(dto: CategoryDto) {
        assertThrows(IllegalArgumentException::class.java) { CatalogMapper.toCategory(dto) }
    }

    @Test
    fun validCategory_isConverted() {
        val category = CatalogMapper.toCategory(validCategory())

        assertEquals("cat", category.id)
        assertEquals(CriterionType.COST, category.criteria[0].type)
        assertTrue(category.criteria[1].editable)
        assertEquals(2, category.products.size)
        assertEquals(1000.0, category.products[0].values.getValue("preco"), 0.0)
    }

    @Test
    fun lessThanTwoProducts_isInvalid() =
        assertInvalid(validCategory(products = listOf(product("p1", "preco" to 1000.0, "nota" to 7.0))))

    @Test
    fun oneCriterion_isInvalid() = assertInvalid(
        validCategory(
            criteria = listOf(criterion("preco", "COST")),
            products = listOf(product("p1", "preco" to 1.0), product("p2", "preco" to 2.0))
        )
    )

    @Test
    fun elevenCriteria_isInvalid() {
        val ids = (1..11).map { "c$it" }
        val values = ids.map { it to 1.0 }.toTypedArray()
        assertInvalid(
            validCategory(
                criteria = ids.map { criterion(it) },
                products = listOf(product("p1", *values), product("p2", *values))
            )
        )
    }

    @Test
    fun missingValue_isInvalid() = assertInvalid(
        validCategory(products = listOf(product("p1", "preco" to 1000.0), product("p2", "preco" to 2000.0, "nota" to 9.0)))
    )

    @Test
    fun zeroValue_isInvalid() = assertInvalid(
        validCategory(products = listOf(product("p1", "preco" to 0.0, "nota" to 7.0), product("p2", "preco" to 2000.0, "nota" to 9.0)))
    )

    @Test
    fun nonIntegerScore_isInvalid() = assertInvalid(
        validCategory(products = listOf(product("p1", "preco" to 1000.0, "nota" to 7.5), product("p2", "preco" to 2000.0, "nota" to 9.0)))
    )

    @Test
    fun scoreAboveTen_isInvalid() = assertInvalid(
        validCategory(products = listOf(product("p1", "preco" to 1000.0, "nota" to 11.0), product("p2", "preco" to 2000.0, "nota" to 9.0)))
    )

    @Test
    fun unknownCriterionType_isInvalid() =
        assertInvalid(validCategory(criteria = listOf(criterion("preco", "CUSTO"), criterion("nota", editable = true))))

    @Test
    fun nullProduct_isInvalid() =
        assertInvalid(validCategory(products = listOf(product("p1", "preco" to 1000.0, "nota" to 7.0), null)))

    // Garante que o JSON publicado no repositório continua válido (RF24).
    @Test
    fun publishedCatalog_isValid() {
        val json = File("../remote/catalog.json").readText()
        val catalog = Gson().fromJson(json, CatalogDto::class.java)

        val categories = catalog.categories!!.map { CatalogMapper.toCategory(it!!) }

        assertEquals(listOf("notebooks", "smartphones"), categories.map { it.id })
        categories.forEach { assertTrue(it.products.size >= 5) }
    }
}
