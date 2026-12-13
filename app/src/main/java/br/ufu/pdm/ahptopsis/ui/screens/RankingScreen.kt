package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.domain.model.DecisionResult
import br.ufu.pdm.ahptopsis.ui.components.MetricTile
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.components.ProductPhoto
import br.ufu.pdm.ahptopsis.ui.components.ScreenHeader
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlue
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryNavy
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.ui.theme.WinnerGold
import br.ufu.pdm.ahptopsis.util.Formatters
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel
import kotlin.math.max

/**
 * RF16: ranking por CC, do maior para o menor, com destaque do(s) vencedor(es) e os valores
 * de CC, d+ e d-. RF23: empates (CC igual com 4 casas decimais) ficam na mesma posição, com
 * a indicação "empate"; se o empate for em 1º lugar, todos recebem destaque de vencedor com
 * a frase "Empate entre X e Y"; se todos os produtos forem idênticos, avisa que não dá para
 * diferenciá-los.
 */
@Composable
fun RankingScreen(
    viewModel: DecisionViewModel,
    onViewDetails: () -> Unit,
    onNewEvaluation: () -> Unit
) {
    val result = viewModel.topsisResult

    Scaffold(
        topBar = { ScreenHeader(title = stringResource(R.string.screen_title_ranking), onBack = null, step = 5) },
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
            if (result != null) {
                if (result.allIdentical) {
                    Text(stringResource(R.string.label_all_identical))
                } else {
                    val winners = result.ranking.filter { it.rankPosition == 1 }
                    WinnerCard(winners = winners)
                }

                Text(stringResource(R.string.label_ranking_full_title), style = MaterialTheme.typography.titleMedium)
                val maxCc = max(result.ranking.maxOfOrNull { it.closenessCoefficient } ?: 0.0, 0.0001)
                result.ranking.forEach { decision ->
                    RankingRow(decision, maxCc)
                }

                PrimaryButton(stringResource(R.string.action_view_calculation_details), onClick = onViewDetails)
                SecondaryButton(stringResource(R.string.action_new_evaluation), onClick = onNewEvaluation)
            } else {
                Text(stringResource(R.string.label_process_for_ranking))
                PrimaryButton(stringResource(R.string.action_new_evaluation), onClick = onNewEvaluation)
            }
        }
    }
}

@Composable
private fun WinnerCard(winners: List<DecisionResult>) {
    val starDescription = stringResource(R.string.cd_winner_star)
    Surface(color = PrimaryNavy, shape = MaterialTheme.shapes.extraLarge, shadowElevation = 8.dp) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(color = PrimaryBlue, shape = MaterialTheme.shapes.extraLarge) {
                    Text(
                        text = stringResource(
                            if (winners.size > 1) R.string.label_winners_badge_tie else R.string.label_winner_badge
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = SurfaceWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "★",
                        style = MaterialTheme.typography.titleLarge,
                        color = WinnerGold,
                        modifier = Modifier.semantics { contentDescription = starDescription }
                    )
                    Text(stringResource(R.string.label_place_n, 1), style = MaterialTheme.typography.titleMedium, color = SurfaceWhite)
                }
            }
            winners.forEach { winner ->
                ProductPhoto(
                    imageUrl = winner.product.imageUrl,
                    contentDescription = stringResource(R.string.cd_product_photo, winner.product.name),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
                Column {
                    Text(winner.product.name, style = MaterialTheme.typography.headlineSmall, color = SurfaceWhite)
                    Text(
                        stringResource(R.string.label_brand_model, winner.product.brand, winner.product.model),
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceWhite
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricTile(
                        label = "CC",
                        value = Formatters.decimal(winner.closenessCoefficient, 4),
                        modifier = Modifier.weight(1f),
                        valueColor = SurfaceWhite,
                        labelColor = SurfaceWhite,
                        containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f),
                        borderColor = androidx.compose.ui.graphics.Color.Transparent
                    )
                    MetricTile(
                        label = "d+",
                        value = Formatters.decimal(winner.distanceToIdeal, 4),
                        modifier = Modifier.weight(1f),
                        valueColor = SurfaceWhite,
                        labelColor = SurfaceWhite,
                        containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f),
                        borderColor = androidx.compose.ui.graphics.Color.Transparent
                    )
                    MetricTile(
                        label = "d-",
                        value = Formatters.decimal(winner.distanceToAntiIdeal, 4),
                        modifier = Modifier.weight(1f),
                        valueColor = SurfaceWhite,
                        labelColor = SurfaceWhite,
                        containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f),
                        borderColor = androidx.compose.ui.graphics.Color.Transparent
                    )
                }
            }
            Text(
                stringResource(R.string.label_winner_metrics_note),
                style = MaterialTheme.typography.bodySmall,
                color = SurfaceWhite
            )
        }
    }
}

@Composable
private fun RankingRow(decision: DecisionResult, maxCc: Double) {
    val isWinner = decision.rankPosition == 1
    Surface(
        color = SurfaceWhite,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(if (isWinner) 2.dp else 1.dp, if (isWinner) PrimaryBlue else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape,
                    color = if (isWinner) PrimaryBlue else SurfaceGray,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            stringResource(R.string.label_position_badge, decision.rankPosition),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isWinner) SurfaceWhite else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(decision.product.name, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        stringResource(R.string.label_brand_model, decision.product.brand, decision.product.model) +
                            if (decision.isTie) " · ${stringResource(R.string.label_tie_indicator)}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("CC", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        Formatters.decimal(decision.closenessCoefficient, 4),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isWinner) PrimaryBlue else PrimaryNavy
                    )
                }
            }
            val fraction = (decision.closenessCoefficient / maxCc).toFloat().coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(SurfaceGray, MaterialTheme.shapes.extraSmall)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(8.dp)
                        .background(if (isWinner) PrimaryBlue else PrimaryNavy, MaterialTheme.shapes.extraSmall)
                )
            }
            // RF16: d+ e d- de todos os produtos, não só do vencedor.
            Text(
                stringResource(
                    R.string.label_row_distances,
                    Formatters.decimal(decision.distanceToIdeal, 4),
                    Formatters.decimal(decision.distanceToAntiIdeal, 4)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
