package br.ufu.pdm.ahptopsis.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.components.ProductCard
import br.ufu.pdm.ahptopsis.ui.components.ScreenHeader
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel

/**
 * RF05: lista os produtos da categoria escolhida, com foto, nome e marca.
 * RF20: permite escolher quais produtos entram na comparação (mínimo 2).
 */
@Composable
fun ProductsScreen(
    viewModel: DecisionViewModel,
    categoryId: String,
    onProductSelected: (String) -> Unit,
    onStartEvaluation: () -> Unit,
    onBack: () -> Unit
) {
    val category = viewModel.selectedCategory
    val selectedIds by viewModel.selectedProductIds.collectAsStateWithLifecycle()
    val products = category?.products.orEmpty()
    val context = LocalContext.current
    val minWarning = stringResource(R.string.label_products_min_warning)

    Scaffold(
        topBar = {
            ScreenHeader(
                title = category?.name ?: categoryId,
                onBack = onBack,
                step = 1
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
                Text(stringResource(R.string.label_products_count, products.size), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.label_products_intro_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.label_products_selected_count, selectedIds.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            products.forEach { product ->
                ProductCard(
                    name = product.name,
                    subtitle = stringResource(R.string.label_brand_model, product.brand, product.model),
                    imageUrl = product.imageUrl,
                    onClick = { onProductSelected(product.id) },
                    selectable = true,
                    selected = product.id in selectedIds,
                    onSelectedChange = {
                        // Aviso visível mesmo com a lista rolada: o mínimo de 2 não deixa desmarcar.
                        if (product.id in selectedIds && selectedIds.size <= MIN_PRODUCTS) {
                            Toast.makeText(context, minWarning, Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.toggleProductSelection(product.id)
                        }
                    }
                )
            }
            PrimaryButton(
                text = stringResource(R.string.action_start_evaluation),
                onClick = onStartEvaluation,
                enabled = selectedIds.size >= MIN_PRODUCTS
            )
            SecondaryButton(stringResource(R.string.action_back), onClick = onBack)
        }
    }
}

private const val MIN_PRODUCTS = 2 // RN06
