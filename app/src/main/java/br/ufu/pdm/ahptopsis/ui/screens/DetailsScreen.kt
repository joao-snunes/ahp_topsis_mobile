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

/** RF17: matriz ponderada, A+, A- e gráfico comparativo dos CC entram na T9. */
@Composable
fun DetailsScreen(
    viewModel: DecisionViewModel,
    onBack: () -> Unit,
    onNewEvaluation: () -> Unit
) {
    val result = viewModel.topsisResult

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Detalhes do cálculo", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(16.dp))
                if (result != null) {
                    Text("A+ = ${result.idealSolution.joinToString { "%.4f".format(it) }}")
                    Text("A- = ${result.antiIdealSolution.joinToString { "%.4f".format(it) }}")
                } else {
                    Text("Processe uma avaliação para ver os detalhes.")
                }
            }
            Column {
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Voltar") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onNewEvaluation, modifier = Modifier.fillMaxWidth()) {
                    Text("Nova avaliação")
                }
            }
        }
    }
}
