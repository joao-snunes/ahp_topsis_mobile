package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel

/**
 * RF08-RF10: sliders de comparação par a par e bloqueio por RC > 0,10 entram na T8. Aqui só o
 * esqueleto com a navegação e o próprio bloqueio de avanço já ligado ao ahpResult do ViewModel.
 */
@Composable
fun AhpScreen(viewModel: DecisionViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val result = viewModel.ahpResult

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Pesos AHP", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(16.dp))
                Text("Sliders de comparação par a par entram na T8.")
                if (result != null) {
                    Spacer(Modifier.height(8.dp))
                    Text("RC = ${"%.4f".format(result.rc)}")
                }
            }
            Column {
                Button(
                    onClick = onNext,
                    enabled = result == null || result.consistent, // RF10
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Avançar") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Voltar") }
            }
        }
    }
}
