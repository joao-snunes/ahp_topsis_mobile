package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.domain.model.Category
import br.ufu.pdm.ahptopsis.domain.model.Product
import br.ufu.pdm.ahptopsis.ui.components.CriterionTypeIndicator
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.components.ScreenHeader
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryNavy
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.util.Formatters
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel

/**
 * RF14: resumo com os pesos calculados e a matriz de decisão (produtos selecionados x
 * critérios), com o botão "Processar" que dispara o TOPSIS.
 */
@Composable
fun SummaryScreen(viewModel: DecisionViewModel, onBack: () -> Unit, onProcess: () -> Unit) {
    val category = viewModel.selectedCategory
    val criteria = category?.criteria.orEmpty()
    val selectedIds by viewModel.selectedProductIds.collectAsStateWithLifecycle()
    val adjustedScores by viewModel.adjustedScores.collectAsStateWithLifecycle()
    val ahpResult by viewModel.ahpResult.collectAsStateWithLifecycle()
    val products = category?.products.orEmpty().filter { it.id in selectedIds }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = stringResource(R.string.screen_title_summary),
                onBack = onBack,
                step = 4
            )
        },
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
                Text(stringResource(R.string.label_summary_intro_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.label_summary_intro_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (category != null) {
                CategoryAndProductsCard(category = category, products = products)
            }

            val result = ahpResult
            if (result != null && category != null) {
                WeightsCard(category = category, weights = result.weights)
            }

            if (category != null) {
                DecisionMatrixCard(category = category, products = products, adjustedScores = adjustedScores)
            }

            PrimaryButton(
                text = stringResource(R.string.action_process_evaluation),
                onClick = onProcess,
                enabled = ahpResult?.consistent == true && products.size >= 2
            )
            SecondaryButton(stringResource(R.string.action_back), onClick = onBack)
        }
    }
}

@Composable
private fun CategoryAndProductsCard(category: Category, products: List<Product>) {
    Surface(shape = MaterialTheme.shapes.large, color = SurfaceWhite, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.label_category_row), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(category.name, style = MaterialTheme.typography.bodyMedium)
            }
            Text(stringResource(R.string.label_participating_products), color = MaterialTheme.colorScheme.onSurfaceVariant)
            products.forEach { product ->
                Text(
                    stringResource(R.string.label_participating_product_row, product.name, product.brand, product.model),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun WeightsCard(category: Category, weights: DoubleArray) {
    Surface(shape = MaterialTheme.shapes.large, color = SurfaceWhite, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.label_weights_card_title), style = MaterialTheme.typography.titleMedium)
            category.criteria.forEachIndexed { index, criterion ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(criterion.name, style = MaterialTheme.typography.bodyMedium)
                        CriterionTypeIndicator(type = criterion.type)
                    }
                    Text(
                        Formatters.percent(weights[index]),
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryNavy
                    )
                }
            }
        }
    }
}

@Composable
private fun DecisionMatrixCard(category: Category, products: List<Product>, adjustedScores: Map<String, Int>) {
    Surface(shape = MaterialTheme.shapes.large, color = SurfaceWhite, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.label_decision_matrix_section), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.label_scroll_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // A coluna do produto fica fixa; só as colunas dos critérios rolam para o lado.
            Row {
                Column {
                    TableCell(stringResource(R.string.label_table_product), width = 112.dp, header = true)
                    products.forEach { product ->
                        TableCell(product.name, width = 112.dp, emphasize = true)
                    }
                }
                Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Row {
                    category.criteria.forEach { criterion ->
                        TableCell(criterion.name, width = 88.dp, header = true)
                    }
                }
                products.forEach { product ->
                    Row {
                        category.criteria.forEach { criterion ->
                            val value = adjustedScores["${product.id}|${criterion.id}"]?.toDouble()
                                ?: product.values[criterion.id]
                            TableCell(
                                text = if (value != null) Formatters.number(value) else "—",
                                width = 88.dp
                            )
                        }
                    }
                }
                }
            }
            Text(
                stringResource(R.string.label_decision_matrix_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TableCell(text: String, width: androidx.compose.ui.unit.Dp, header: Boolean = false, emphasize: Boolean = false) {
    // Altura fixa para as linhas da coluna fixa e das colunas que rolam ficarem alinhadas.
    Surface(color = if (header) SurfaceGray else SurfaceWhite) {
        Text(
            text = text,
            style = if (emphasize) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .width(width)
                .height(56.dp)
                .padding(6.dp)
        )
    }
}
