package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.domain.model.Criterion
import br.ufu.pdm.ahptopsis.ui.components.CriterionTypeIndicator
import br.ufu.pdm.ahptopsis.ui.components.ProductPhoto
import br.ufu.pdm.ahptopsis.ui.components.ScreenHeader
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlueLight
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.util.Formatters
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel

/** RF06: foto, nome, modelo e característica/nota de referência de cada critério, com unidade
 * e fonte das especificações — tudo somente leitura, como no Figma. */
@Composable
fun ProductDetailScreen(viewModel: DecisionViewModel, productId: String, onBack: () -> Unit) {
    val category = viewModel.selectedCategory
    val product = category?.products?.firstOrNull { it.id == productId }

    Scaffold(
        topBar = { ScreenHeader(title = stringResource(R.string.screen_title_product_detail), onBack = onBack, step = null) },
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
            if (product != null && category != null) {
                ProductPhoto(
                    imageUrl = product.imageUrl,
                    contentDescription = stringResource(R.string.cd_product_photo, product.name),
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    backgroundColor = PrimaryBlueLight,
                    shape = MaterialTheme.shapes.medium
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(product.name, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        stringResource(R.string.label_brand_model, product.brand, product.model),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                InfoCard(title = stringResource(R.string.label_info_general_title)) {
                    InfoRow(stringResource(R.string.label_brand_row), product.brand)
                    InfoRow(stringResource(R.string.label_model_row), product.model)
                }
                InfoCard(title = stringResource(R.string.label_characteristics_section)) {
                    category.criteria.forEach { criterion ->
                        CriterionRow(criterion, product.values[criterion.id])
                    }
                }
                InfoCard(title = stringResource(R.string.label_specs_source_title)) {
                    Text(
                        product.source,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    stringResource(R.string.label_readonly_info),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SecondaryButton(stringResource(R.string.action_back_to_list), onClick = onBack)
            } else {
                Text(stringResource(R.string.label_product_not_found, productId))
                SecondaryButton(stringResource(R.string.action_back), onClick = onBack)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = SurfaceWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CriterionRow(criterion: Criterion, value: Double?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(criterion.name, style = MaterialTheme.typography.bodyMedium)
            Spacer2dp()
            CriterionTypeIndicator(type = criterion.type)
        }
        Text(
            text = if (value != null) {
                stringResource(R.string.label_criterion_value, Formatters.decimal(value, 2), criterion.unit)
            } else {
                "—"
            },
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun Spacer2dp() {
    androidx.compose.foundation.layout.Spacer(Modifier.height(4.dp))
}
