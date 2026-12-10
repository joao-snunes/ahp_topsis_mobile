package br.ufu.pdm.ahptopsis.ui.navigation

/** As 9 rotas da seção 3 da modelagem. */
object Routes {
    const val SPLASH = "splash"
    const val CATEGORIES = "categories"
    const val PRODUCTS = "products/{categoryId}"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val AHP = "ahp"
    const val EVALUATION = "evaluation"
    const val SUMMARY = "summary"
    const val RANKING = "ranking"
    const val DETAILS = "details"

    fun products(categoryId: String) = "products/$categoryId"
    fun productDetail(productId: String) = "product/$productId"
}
