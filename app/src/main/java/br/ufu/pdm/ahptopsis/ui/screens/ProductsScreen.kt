package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
            Text("Produtos", style = MaterialTheme.typography.headlineMedium)
            Text(category?.name ?: categoryId, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
                items(category?.products.orEmpty()) { product ->
                    ListItem(
                        headlineContent = { Text(product.name) },
                        supportingContent = { Text(product.brand) },
                        modifier = Modifier.clickable { onProductSelected(product.id) }
                    )
                    HorizontalDivider()
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onStartEvaluation, modifier = Modifier.fillMaxWidth()) {
                Text("Iniciar avaliação")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Voltar") }
        }
    }
}
