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

/** RF16, RF18, RF23: ranking por CC com destaque do vencedor e empates entram na T9. */
@Composable
fun RankingScreen(
    viewModel: DecisionViewModel,
    onViewDetails: () -> Unit,
    onNewEvaluation: () -> Unit
) {
    val result = viewModel.topsisResult

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Ranking", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            if (result != null) {
                if (result.allIdentical) {
                    Text("Todos os produtos são idênticos nos critérios avaliados.")
                    Spacer(Modifier.height(8.dp))
                }
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
                    items(result.ranking) { decision ->
                        ListItem(
                            headlineContent = {
                                Text("${decision.rankPosition}º ${decision.product.name}")
                            },
                            supportingContent = {
                                Text("CC = ${"%.4f".format(decision.closenessCoefficient)}")
                            }
                        )
                        HorizontalDivider()
                    }
                }
            } else {
                Text("Processe uma avaliação para ver o ranking.")
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onViewDetails, modifier = Modifier.fillMaxWidth()) {
                Text("Ver detalhes do cálculo")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onNewEvaluation, modifier = Modifier.fillMaxWidth()) {
                Text("Nova avaliação")
            }
        }
    }
}
