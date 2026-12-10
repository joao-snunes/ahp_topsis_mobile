package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel

/** RF06: detalhes do produto, somente leitura. */
@Composable
fun ProductDetailScreen(viewModel: DecisionViewModel, productId: String, onBack: () -> Unit) {
    val product = viewModel.selectedCategory?.products?.firstOrNull { it.id == productId }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Detalhe do produto", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(16.dp))
                if (product != null) {
                    Text(product.name, style = MaterialTheme.typography.titleLarge)
                    Text("${product.brand} · ${product.model}")
                    Text("Fonte: ${product.source}")
                } else {
                    Text("Produto $productId não encontrado.")
                }
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Voltar") }
        }
    }
}
