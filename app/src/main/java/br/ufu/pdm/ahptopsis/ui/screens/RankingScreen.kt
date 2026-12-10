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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.util.Formatters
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
            Text(stringResource(R.string.screen_title_ranking), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            if (result != null) {
                if (result.allIdentical) {
                    Text(stringResource(R.string.label_all_identical))
                    Spacer(Modifier.height(8.dp))
                }
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
                    items(result.ranking) { decision ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    stringResource(
                                        R.string.label_rank_product,
                                        decision.rankPosition,
                                        decision.product.name
                                    )
                                )
                            },
                            supportingContent = {
                                Text(
                                    stringResource(
                                        R.string.label_cc,
                                        Formatters.decimal(decision.closenessCoefficient, 4)
                                    )
                                )
                            }
                        )
                        HorizontalDivider()
                    }
                }
            } else {
                Text(stringResource(R.string.label_process_for_ranking))
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(stringResource(R.string.action_view_calculation_details), onClick = onViewDetails)
            Spacer(Modifier.height(8.dp))
            SecondaryButton(stringResource(R.string.action_new_evaluation), onClick = onNewEvaluation)
        }
    }
}
