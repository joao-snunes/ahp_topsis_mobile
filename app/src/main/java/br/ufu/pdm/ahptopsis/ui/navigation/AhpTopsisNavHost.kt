package br.ufu.pdm.ahptopsis.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.ufu.pdm.ahptopsis.ui.screens.AhpScreen
import br.ufu.pdm.ahptopsis.ui.screens.CategoriesScreen
import br.ufu.pdm.ahptopsis.ui.screens.DetailsScreen
import br.ufu.pdm.ahptopsis.ui.screens.EvaluationScreen
import br.ufu.pdm.ahptopsis.ui.screens.ProductDetailScreen
import br.ufu.pdm.ahptopsis.ui.screens.ProductsScreen
import br.ufu.pdm.ahptopsis.ui.screens.RankingScreen
import br.ufu.pdm.ahptopsis.ui.screens.SplashScreen
import br.ufu.pdm.ahptopsis.ui.screens.SummaryScreen
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel

/**
 * NavHost com as 9 rotas do fluxo (seção 3 da modelagem). O DecisionViewModel é pedido uma
 * única vez aqui, no topo do grafo de navegação (equivalente ao escopo da Activity), e
 * passado para cada tela, para os dados não se perderem ao navegar (RF19, RNF07).
 */
@Composable
fun AhpTopsisNavHost() {
    val viewModel: DecisionViewModel = viewModel()
    val navController = rememberNavController()

    fun startNewEvaluation() {
        viewModel.reset()
        navController.navigate(Routes.CATEGORIES) {
            popUpTo(Routes.CATEGORIES) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                viewModel = viewModel,
                onLoaded = {
                    navController.navigate(Routes.CATEGORIES) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.CATEGORIES) {
            CategoriesScreen(
                viewModel = viewModel,
                onCategorySelected = { categoryId ->
                    viewModel.selectCategory(categoryId)
                    navController.navigate(Routes.products(categoryId))
                }
            )
        }
        composable(
            route = Routes.PRODUCTS,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId").orEmpty()
            ProductsScreen(
                viewModel = viewModel,
                categoryId = categoryId,
                onProductSelected = { productId -> navController.navigate(Routes.productDetail(productId)) },
                onStartEvaluation = { navController.navigate(Routes.AHP) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PRODUCT_DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId").orEmpty()
            ProductDetailScreen(
                viewModel = viewModel,
                productId = productId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.AHP) {
            AhpScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNext = { navController.navigate(Routes.EVALUATION) }
            )
        }
        composable(Routes.EVALUATION) {
            EvaluationScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNext = { navController.navigate(Routes.SUMMARY) }
            )
        }
        composable(Routes.SUMMARY) {
            SummaryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onProcess = {
                    viewModel.process()
                    navController.navigate(Routes.RANKING)
                }
            )
        }
        composable(Routes.RANKING) {
            RankingScreen(
                viewModel = viewModel,
                onViewDetails = { navController.navigate(Routes.DETAILS) },
                onNewEvaluation = { startNewEvaluation() }
            )
        }
        composable(Routes.DETAILS) {
            DetailsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNewEvaluation = { startNewEvaluation() }
            )
        }
    }
}
