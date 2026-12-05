package br.ufu.pdm.ahptopsis.domain.model

enum class CriterionType { BENEFIT, COST }

data class Criterion(
    val id: String,          // ex.: "preco"
    val name: String,        // ex.: "Preço"
    val type: CriterionType,
    val unit: String,        // ex.: "R$", "h", "kg", "nota 1-10"
    val editable: Boolean = false, // true só para notas subjetivas (1 a 10)
    val description: String = ""
)

data class Product(
    val id: String,
    val name: String,
    val brand: String,
    val model: String,
    val imageUrl: String,
    val source: String,                  // de onde vieram as especificações
    val values: Map<String, Double>      // criterionId -> característica ou nota de referência
)

data class Category(
    val id: String,
    val name: String,
    val description: String,
    val iconUrl: String,
    val criteria: List<Criterion>,
    val products: List<Product>
)
