package br.ufu.pdm.ahptopsis.data

import br.ufu.pdm.ahptopsis.domain.model.Category
import br.ufu.pdm.ahptopsis.domain.model.Criterion
import br.ufu.pdm.ahptopsis.domain.model.CriterionType
import br.ufu.pdm.ahptopsis.domain.model.Product

/**
 * Converte os DTOs do JSON em modelos do domínio, aplicando as regras RN05, RN06 e RN08.
 * Se a categoria for inválida, lança IllegalArgumentException com o motivo
 * (o Repository registra o motivo no Logcat e descarta a categoria).
 */
object CatalogMapper {

    private const val MIN_CRITERIA = 2
    private const val MAX_CRITERIA = 10 // limite da tabela de IR de Saaty (RN06)
    private const val MIN_PRODUCTS = 2

    fun toCategory(dto: CategoryDto): Category {
        val id = requireNotNull(dto.id) { "categoria sem id" }

        val criteria = dto.criteria.orEmpty().map { toCriterion(requireNotNull(it) { "critério nulo" }) }
        require(criteria.size in MIN_CRITERIA..MAX_CRITERIA) {
            "precisa ter de $MIN_CRITERIA a $MAX_CRITERIA critérios, tem ${criteria.size}"
        }
        require(criteria.map { it.id }.toSet().size == criteria.size) { "ids de critério repetidos" }

        val products = dto.products.orEmpty().map { toProduct(requireNotNull(it) { "produto nulo" }, criteria) }
        require(products.size >= MIN_PRODUCTS) {
            "precisa ter pelo menos $MIN_PRODUCTS produtos, tem ${products.size}"
        }

        return Category(
            id = id,
            name = dto.name ?: id,
            description = dto.description.orEmpty(),
            iconUrl = dto.iconUrl.orEmpty(),
            criteria = criteria,
            products = products
        )
    }

    private fun toCriterion(dto: CriterionDto): Criterion {
        val id = requireNotNull(dto.id) { "critério sem id" }
        val type = when (dto.type) {
            "BENEFIT" -> CriterionType.BENEFIT
            "COST" -> CriterionType.COST
            else -> throw IllegalArgumentException("critério '$id' com tipo inválido: ${dto.type}")
        }
        return Criterion(
            id = id,
            name = dto.name ?: id,
            type = type,
            unit = dto.unit.orEmpty(),
            editable = dto.editable ?: false,
            description = dto.description.orEmpty()
        )
    }

    private fun toProduct(dto: ProductDto, criteria: List<Criterion>): Product {
        val id = requireNotNull(dto.id) { "produto sem id" }
        val values = criteria.associate { criterion ->
            val value = requireNotNull(dto.values?.get(criterion.id)) {
                "produto '$id' sem valor para '${criterion.id}'"
            }
            // "value > 0" também recusa NaN.
            require(value > 0) { "produto '$id' com '${criterion.id}' <= 0 ($value)" }
            if (criterion.editable) {
                require(value % 1.0 == 0.0 && value in 1.0..10.0) {
                    "produto '$id' com nota de '${criterion.id}' fora de 1 a 10 ou não inteira ($value)"
                }
            }
            criterion.id to value
        }
        return Product(
            id = id,
            name = dto.name ?: id,
            brand = dto.brand.orEmpty(),
            model = dto.model.orEmpty(),
            imageUrl = dto.imageUrl.orEmpty(),
            source = dto.source.orEmpty(),
            values = values
        )
    }
}
