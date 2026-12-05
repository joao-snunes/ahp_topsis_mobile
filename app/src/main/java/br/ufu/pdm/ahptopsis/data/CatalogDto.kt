package br.ufu.pdm.ahptopsis.data

// Espelham o JSON remoto. Tudo é anulável porque o Gson preenche com null o que faltar no
// JSON, mesmo em campos não anuláveis; a validação acontece no CatalogMapper.

data class CatalogDto(
    val categories: List<CategoryDto?>?
)

data class CategoryDto(
    val id: String?,
    val name: String?,
    val description: String?,
    val iconUrl: String?,
    val criteria: List<CriterionDto?>?,
    val products: List<ProductDto?>?
)

data class CriterionDto(
    val id: String?,
    val name: String?,
    val type: String?,       // "BENEFIT" ou "COST"
    val unit: String?,
    val editable: Boolean?,
    val description: String?
)

data class ProductDto(
    val id: String?,
    val name: String?,
    val brand: String?,
    val model: String?,
    val imageUrl: String?,
    val source: String?,
    val values: Map<String, Double?>?
)
