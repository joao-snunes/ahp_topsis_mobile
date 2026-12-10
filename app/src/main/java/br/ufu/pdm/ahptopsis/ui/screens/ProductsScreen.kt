package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.components.ProductCard
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel

/** RF05: lista os produtos da categoria escolhida; RF06/RF20 ficam para a T7. */
@Composable
fun ProductsScreen(
    viewModel: DecisionViewModel,
    categoryId: String,
    onProductSelected: (String) -> Unit,
    onStartEvaluation: () -> Unit,
    onBack: () -> Unit
) {
    val category = viewModel.selectedCategory

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(stringResource(R.string.screen_title_products), style = MaterialTheme.typography.headlineMedium)
            Text(category?.name ?: categoryId, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
                items(category?.products.orEmpty()) { product ->
                    ProductCard(
                        name = product.name,
                        subtitle = stringResource(R.string.label_brand_model, product.brand, product.model),
                        onClick = { onProductSelected(product.id) },
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(stringResource(R.string.action_start_evaluation), onClick = onStartEvaluation)
            Spacer(Modifier.height(8.dp))
            SecondaryButton(stringResource(R.string.action_back), onClick = onBack)
        }
    }
}
