package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.util.Formatters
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
                Text(stringResource(R.string.screen_title_details), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(16.dp))
                if (result != null) {
                    val ideal = result.idealSolution.joinToString { Formatters.decimal(it, 4) }
                    val antiIdeal = result.antiIdealSolution.joinToString { Formatters.decimal(it, 4) }
                    Text(stringResource(R.string.label_ideal_solution, ideal))
                    Text(stringResource(R.string.label_anti_ideal_solution, antiIdeal))
                } else {
                    Text(stringResource(R.string.label_process_for_details))
                }
            }
            Column {
                SecondaryButton(stringResource(R.string.action_back), onClick = onBack)
                Spacer(Modifier.height(8.dp))
                SecondaryButton(stringResource(R.string.action_new_evaluation), onClick = onNewEvaluation)
            }
        }
    }
}
