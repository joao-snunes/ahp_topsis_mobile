package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.domain.model.Category
import br.ufu.pdm.ahptopsis.domain.model.DecisionResult
import br.ufu.pdm.ahptopsis.domain.model.Product
import br.ufu.pdm.ahptopsis.domain.model.TopsisResult
import br.ufu.pdm.ahptopsis.ui.components.ScreenHeader
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlue
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryNavy
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.util.Formatters
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel
import kotlin.math.max

/**
 * RF17: detalhes do cálculo TOPSIS — matriz normalizada, matriz ponderada, soluções ideal
 * (A+) e anti-ideal (A-), distâncias d+/d- e um gráfico comparativo dos CC de todos os
 * produtos avaliados.
 */
@Composable
fun DetailsScreen(
    viewModel: DecisionViewModel,
    onBack: () -> Unit,
    onNewEvaluation: () -> Unit
) {
    val result = viewModel.topsisResult
    val category = viewModel.selectedCategory
    val selectedIds = viewModel.selectedProductIds.value
    val products = category?.products.orEmpty().filter { it.id in selectedIds }

    Scaffold(
        topBar = { ScreenHeader(title = stringResource(R.string.screen_title_details), onBack = onBack, step = null) },
        containerColor = SurfaceGray
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.label_details_intro_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.label_details_intro_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (result != null && category != null && products.isNotEmpty()) {
                SectionCard(
                    titleRes = R.string.label_normalized_matrix_title,
                    subtitleRes = R.string.label_normalized_matrix_subtitle
                ) {
                    MatrixTable(category = category, products = products, matrix = result.normalizedMatrix)
                }
                SectionCard(
                    titleRes = R.string.label_weighted_matrix_title,
                    subtitleRes = R.string.label_weighted_matrix_subtitle
                ) {
                    MatrixTable(category = category, products = products, matrix = result.weightedMatrix)
                }
                SectionCard(
                    titleRes = R.string.label_ideal_solutions_title,
                    subtitleRes = R.string.label_ideal_solutions_subtitle
                ) {
                    IdealSolutionsTable(category = category, result = result)
                }
                SectionCard(
                    titleRes = R.string.label_distances_title,
                    subtitleRes = R.string.label_distances_subtitle
                ) {
                    DistancesTable(result = result)
                }
                SectionCard(
                    titleRes = R.string.label_cc_title,
                    subtitleRes = R.string.label_cc_subtitle
                ) {
                    CcTable(result = result)
                }
                SectionCard(
                    titleRes = R.string.label_cc_chart_title,
                    subtitleRes = R.string.label_cc_chart_subtitle
                ) {
                    CcChart(result.ranking)
                }

                SecondaryButton(stringResource(R.string.action_back_to_ranking), onClick = onBack)
                PrimaryButton(stringResource(R.string.action_new_evaluation), onClick = onNewEvaluation)
            } else {
                Text(stringResource(R.string.label_process_for_details))
            }
        }
    }
}

@Composable
private fun SectionCard(titleRes: Int, subtitleRes: Int, content: @Composable () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = SurfaceWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(titleRes), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(subtitleRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
        }
    }
}

@Composable
private fun TableCell(text: String, width: Dp, header: Boolean = false, emphasize: Boolean = false) {
    Surface(color = if (header) SurfaceGray else SurfaceWhite) {
        Text(
            text = text,
            style = if (emphasize) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .width(width)
                .padding(6.dp)
        )
    }
}

@Composable
private fun MatrixTable(category: Category, products: List<Product>, matrix: Array<DoubleArray>) {
    Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
        Row {
            TableCell(stringResource(R.string.label_table_product), width = 96.dp, header = true)
            category.criteria.forEach { criterion -> TableCell(criterion.name, width = 80.dp, header = true) }
        }
        products.forEachIndexed { index, product ->
            val row = matrix.getOrNull(index)
            Row {
                TableCell(product.name, width = 96.dp, emphasize = true)
                category.criteria.indices.forEach { criterionIndex ->
                    TableCell(
                        text = row?.getOrNull(criterionIndex)?.let { Formatters.decimal(it, 4) } ?: "—",
                        width = 80.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun IdealSolutionsTable(category: Category, result: TopsisResult) {
    Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
        Row {
            TableCell(stringResource(R.string.label_table_solution), width = 96.dp, header = true)
            category.criteria.forEach { criterion -> TableCell(criterion.name, width = 80.dp, header = true) }
        }
        Row {
            TableCell(stringResource(R.string.label_ideal_row), width = 96.dp, emphasize = true)
            result.idealSolution.forEach { TableCell(Formatters.decimal(it, 4), width = 80.dp) }
        }
        Row {
            TableCell(stringResource(R.string.label_anti_ideal_row), width = 96.dp, emphasize = true)
            result.antiIdealSolution.forEach { TableCell(Formatters.decimal(it, 4), width = 80.dp) }
        }
    }
}

@Composable
private fun DistancesTable(result: TopsisResult) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            TableCell(stringResource(R.string.label_table_product), width = 140.dp, header = true)
            TableCell("d+", width = 90.dp, header = true)
            TableCell("d-", width = 90.dp, header = true)
        }
        result.ranking.sortedBy { it.product.name }.forEach { decision ->
            Row(modifier = Modifier.fillMaxWidth()) {
                TableCell(decision.product.name, width = 140.dp, emphasize = true)
                TableCell(Formatters.decimal(decision.distanceToIdeal, 4), width = 90.dp)
                TableCell(Formatters.decimal(decision.distanceToAntiIdeal, 4), width = 90.dp)
            }
        }
    }
}

@Composable
private fun CcTable(result: TopsisResult) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            TableCell(stringResource(R.string.label_table_product), width = 140.dp, header = true)
            TableCell("CC", width = 90.dp, header = true)
            TableCell(stringResource(R.string.label_table_position), width = 90.dp, header = true)
        }
        result.ranking.forEach { decision ->
            Row(modifier = Modifier.fillMaxWidth()) {
                TableCell(decision.product.name, width = 140.dp, emphasize = true)
                TableCell(Formatters.decimal(decision.closenessCoefficient, 4), width = 90.dp)
                TableCell(stringResource(R.string.label_position_badge, decision.rankPosition), width = 90.dp)
            }
        }
    }
}

/** Barras horizontais com o CC de cada produto, na ordem do ranking (maior para o menor). */
@Composable
private fun CcChart(ranking: List<DecisionResult>) {
    val maxCc = max(ranking.maxOfOrNull { it.closenessCoefficient } ?: 0.0, 0.0001)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ranking.forEachIndexed { index, decision ->
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(decision.product.name, style = MaterialTheme.typography.bodyMedium)
                    Text(Formatters.decimal(decision.closenessCoefficient, 4), style = MaterialTheme.typography.bodyMedium, color = PrimaryNavy)
                }
                val fraction = (decision.closenessCoefficient / maxCc).toFloat().coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(SurfaceGray, MaterialTheme.shapes.small)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(16.dp)
                            .background(if (index == 0) PrimaryBlue else PrimaryNavy.copy(alpha = 0.55f), MaterialTheme.shapes.small)
                    )
                }
            }
        }
    }
}
