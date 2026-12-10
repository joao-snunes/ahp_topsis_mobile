package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.domain.model.Criterion
import br.ufu.pdm.ahptopsis.domain.model.Product
import br.ufu.pdm.ahptopsis.ui.components.CriterionTypeIndicator
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.components.ProductPhoto
import br.ufu.pdm.ahptopsis.ui.components.ScreenHeader
import br.ufu.pdm.ahptopsis.ui.components.Stepper1To10
import br.ufu.pdm.ahptopsis.ui.theme.BorderDefault
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlue
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlueLight
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.util.Formatters
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel
import kotlin.math.roundToInt

/**
 * RF11: características fixas de cada produto, só leitura. RF12/RF13: nota subjetiva dos
 * critérios "editable", de 1 a 10 (inteiro), partindo da nota de referência do JSON.
 */
@Composable
fun EvaluationScreen(viewModel: DecisionViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val category = viewModel.selectedCategory
    val selectedIds by viewModel.selectedProductIds.collectAsStateWithLifecycle()
    val adjustedScores by viewModel.adjustedScores.collectAsStateWithLifecycle()
    val products = category?.products.orEmpty().filter { it.id in selectedIds }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = stringResource(R.string.screen_title_evaluation),
                onBack = onBack,
                step = 3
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
                Text(stringResource(R.string.label_evaluation_intro_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.label_evaluation_intro_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendChip(stringResource(R.string.label_legend_readonly), BorderDefault, MaterialTheme.colorScheme.onSurfaceVariant)
                LegendChip(stringResource(R.string.label_legend_editable), PrimaryBlueLight, PrimaryBlue)
            }

            if (category == null || products.isEmpty()) {
                Text(stringResource(R.string.label_no_products_selected))
            } else {
                products.forEach { product ->
                    ProductEvaluationCard(
                        product = product,
                        criteria = category.criteria,
                        currentValue = { criterionId, reference ->
                            val adjusted = adjustedScores["${product.id}|$criterionId"]
                            adjusted?.toDouble() ?: reference
                        },
                        onScoreChange = { criterionId, score ->
                            viewModel.setScore(product.id, criterionId, score)
                        }
                    )
                }
            }

            PrimaryButton(stringResource(R.string.action_advance_to_summary), onClick = onNext)
        }
    }
}

@Composable
private fun LegendChip(text: String, background: androidx.compose.ui.graphics.Color, content: androidx.compose.ui.graphics.Color) {
    Surface(color = background, shape = MaterialTheme.shapes.extraLarge) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = content,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ProductEvaluationCard(
    product: Product,
    criteria: List<Criterion>,
    currentValue: (criterionId: String, reference: Double?) -> Double?,
    onScoreChange: (criterionId: String, score: Int) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductPhoto(
                    imageUrl = product.imageUrl,
                    contentDescription = stringResource(R.string.cd_product_photo, product.name),
                    modifier = Modifier.size(48.dp)
                )
                Column {
                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.label_brand_model, product.brand, product.model),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            criteria.forEach { criterion ->
                val reference = product.values[criterion.id]
                val value = currentValue(criterion.id, reference)
                if (criterion.editable) {
                    EditableCriterionRow(
                        criterion = criterion,
                        reference = reference?.roundToInt() ?: 1,
                        value = value?.roundToInt() ?: 1,
                        onValueChange = { onScoreChange(criterion.id, it) }
                    )
                } else {
                    ReadOnlyCriterionRow(criterion = criterion, value = value)
                }
            }
        }
    }
}

@Composable
private fun ReadOnlyCriterionRow(criterion: Criterion, value: Double?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(criterion.name, style = MaterialTheme.typography.bodyMedium)
            CriterionTypeIndicator(type = criterion.type)
        }
        Surface(color = SurfaceGray, shape = MaterialTheme.shapes.small) {
            Text(
                text = if (value != null) {
                    stringResource(R.string.label_criterion_value, Formatters.decimal(value, 2), criterion.unit)
                } else {
                    "—"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
private fun EditableCriterionRow(criterion: Criterion, reference: Int, value: Int, onValueChange: (Int) -> Unit) {
    Surface(
        color = PrimaryBlueLight,
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(criterion.name, style = MaterialTheme.typography.bodyMedium)
                CriterionTypeIndicator(type = criterion.type)
                Text(
                    stringResource(R.string.label_reference_note, reference),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Stepper1To10(value = value, onValueChange = onValueChange)
        }
    }
}
