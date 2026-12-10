package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.domain.engine.AhpEngine
import br.ufu.pdm.ahptopsis.domain.model.AhpResult
import br.ufu.pdm.ahptopsis.domain.model.Criterion
import br.ufu.pdm.ahptopsis.domain.model.SliderSuggestion
import br.ufu.pdm.ahptopsis.ui.components.CriterionTypeIndicator
import br.ufu.pdm.ahptopsis.ui.components.MetricTile
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.components.ScreenHeader
import br.ufu.pdm.ahptopsis.ui.components.SecondaryButton
import br.ufu.pdm.ahptopsis.ui.components.WeightBar
import br.ufu.pdm.ahptopsis.ui.theme.BorderDefault
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlue
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlueLight
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryNavy
import br.ufu.pdm.ahptopsis.ui.theme.StatusGreen
import br.ufu.pdm.ahptopsis.ui.theme.StatusGreenLight
import br.ufu.pdm.ahptopsis.ui.theme.StatusRed
import br.ufu.pdm.ahptopsis.ui.theme.StatusRedLight
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.ui.theme.TextSecondary
import br.ufu.pdm.ahptopsis.util.Formatters
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel
import kotlin.math.roundToInt

/**
 * RF07: cada critério mostra se é benefício ou custo. RF08: um slider de Saaty por par de
 * critérios, com a frase da escolha atual. RF09: pesos, λmax, IC e RC recalculados a cada
 * mudança. RF10: pesos e RC exibidos; RC > 0,10 mostra alerta e bloqueia o avanço.
 */
@Composable
fun AhpScreen(viewModel: DecisionViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val category = viewModel.selectedCategory
    val criteria = category?.criteria.orEmpty()
    val positions by viewModel.sliderPositions.collectAsStateWithLifecycle()
    val result by viewModel.ahpResult.collectAsStateWithLifecycle()
    val suggestion by viewModel.suggestion.collectAsStateWithLifecycle()
    val pairs = remember(criteria) { buildPairs(criteria.size) }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = stringResource(R.string.screen_title_ahp),
                onBack = onBack,
                step = 2
            )
        },
        // RC e botão de avançar sempre visíveis, para o usuário ver o efeito de cada slider.
        bottomBar = {
            ConsistencyBar(
                criteria = criteria,
                pairs = pairs,
                result = result,
                suggestion = suggestion,
                onApplySuggestion = viewModel::applySuggestion,
                onNext = onNext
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
                Text(stringResource(R.string.label_ahp_intro_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.label_ahp_intro_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            pairs.forEachIndexed { index, (i, j) ->
                val position = positions.getOrElse(index) { 0 }
                val highlighted = suggestion?.pairIndex == index // RF21
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = if (highlighted) {
                        Modifier
                            .border(2.dp, StatusRed, MaterialTheme.shapes.medium)
                            .padding(12.dp)
                    } else {
                        Modifier
                    }
                ) {
                    Text(
                        stringResource(R.string.label_comparison_of, index + 1, pairs.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PairwiseSlider(
                        criterionA = criteria[i],
                        criterionB = criteria[j],
                        position = position,
                        onPositionChange = { viewModel.setSlider(index, it) }
                    )
                    if (highlighted) {
                        Text(
                            stringResource(R.string.label_suggestion_here),
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusRed
                        )
                    }
                }
            }

            val currentResult = result
            if (currentResult != null) {
                WeightsCard(criteria = criteria, result = currentResult)
                MetricsRow(result = currentResult)
                ConsistencyAlert(result = currentResult)
            }

            SecondaryButton(stringResource(R.string.action_back), onClick = onBack)
        }
    }
}

@Composable
private fun WeightsCard(criteria: List<Criterion>, result: AhpResult) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.label_weights_card_title), style = MaterialTheme.typography.titleMedium)
            criteria.forEachIndexed { index, criterion ->
                WeightBar(
                    name = criterion.name,
                    percentText = Formatters.percent(result.weights[index]),
                    fraction = result.weights[index].toFloat()
                )
            }
        }
    }
}

@Composable
private fun MetricsRow(result: AhpResult) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        MetricTile(
            label = stringResource(R.string.label_metric_lambda),
            value = Formatters.decimal(result.lambdaMax, 3),
            modifier = Modifier.weight(1f)
        )
        MetricTile(
            label = stringResource(R.string.label_metric_ic),
            value = Formatters.decimal(result.ci, 3),
            modifier = Modifier.weight(1f)
        )
        MetricTile(
            label = stringResource(R.string.label_metric_rc),
            value = Formatters.decimal(result.rc, 3),
            modifier = Modifier.weight(1f),
            valueColor = if (result.consistent) StatusGreen else StatusRed,
            borderColor = if (result.consistent) StatusGreen else StatusRed
        )
    }
}

@Composable
private fun ConsistencyAlert(result: AhpResult) {
    val style = if (result.consistent) {
        AlertStyle(StatusGreenLight, StatusGreen, R.string.label_rc_alert_ok_title, R.string.label_rc_alert_ok_body)
    } else {
        AlertStyle(StatusRedLight, StatusRed, R.string.label_rc_alert_bad_title, R.string.label_rc_alert_bad_body)
    }

    Surface(
        color = style.background,
        shape = MaterialTheme.shapes.medium,
        border = androidx.compose.foundation.BorderStroke(1.dp, style.accent)
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = CircleShape, color = style.accent, modifier = Modifier.size(24.dp)) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                    Text(
                        if (result.consistent) "✓" else "!",
                        style = MaterialTheme.typography.labelMedium,
                        color = SurfaceWhite
                    )
                }
            }
            Column {
                Text(stringResource(style.titleRes), style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(style.bodyRes, Formatters.decimal(result.rc, 3)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Barra fixa no rodapé: RC atual, e, se RC > 0,10, qual comparação revisar com a sugestão
 * de ajuste (RF21) e um botão para aplicá-la. O botão de avançar só libera com RC ≤ 0,10 (RF10).
 */
@Composable
private fun ConsistencyBar(
    criteria: List<Criterion>,
    pairs: List<Pair<Int, Int>>,
    result: AhpResult?,
    suggestion: SliderSuggestion?,
    onApplySuggestion: () -> Unit,
    onNext: () -> Unit
) {
    val consistent = result == null || result.consistent
    Surface(color = SurfaceWhite, shadowElevation = 8.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (result != null) {
                Text(
                    text = stringResource(
                        if (consistent) R.string.label_rc_bar_ok else R.string.label_rc_bar_bad,
                        Formatters.decimal(result.rc, 3)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (consistent) StatusGreen else StatusRed
                )
            }
            if (!consistent && suggestion != null) {
                val (i, j) = pairs[suggestion.pairIndex]
                Text(
                    text = stringResource(
                        R.string.label_suggestion_body,
                        suggestion.pairIndex + 1,
                        pairPhrase(criteria[i].name, criteria[j].name, suggestion.position),
                        Formatters.decimal(suggestion.rc, 3)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SecondaryButton(stringResource(R.string.action_apply_suggestion), onClick = onApplySuggestion)
            }
            PrimaryButton(
                text = stringResource(R.string.action_advance_to_evaluation),
                onClick = onNext,
                enabled = consistent // RF10
            )
        }
    }
}

private data class AlertStyle(
    val background: androidx.compose.ui.graphics.Color,
    val accent: androidx.compose.ui.graphics.Color,
    val titleRes: Int,
    val bodyRes: Int
)

@Composable
private fun PairwiseSlider(
    criterionA: Criterion,
    criterionB: Criterion,
    position: Int,
    onPositionChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(criterionA.name, style = MaterialTheme.typography.bodyMedium)
                CriterionTypeIndicator(type = criterionA.type)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(criterionB.name, style = MaterialTheme.typography.bodyMedium)
                CriterionTypeIndicator(type = criterionB.type)
            }
        }
        SaatyTrack(position = position, onPositionChange = onPositionChange)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(9, 7, 5, 3, 1, 3, 5, 7, 9).forEach {
                Text(it.toString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Surface(color = PrimaryBlueLight, shape = MaterialTheme.shapes.small) {
            Text(
                text = pairPhrase(criterionA.name, criterionB.name, position),
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryNavy,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

/**
 * Trilha de -8 a +8 (escala de Saaty), como no Figma: a barra azul preenche do centro até a
 * posição atual (não do início), com uma marca no centro e uma bolinha arrastável/tocável.
 */
@Composable
private fun SaatyTrack(position: Int, onPositionChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val thumbSize = 24.dp
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
    ) {
        val trackWidth = maxWidth
        // Posição +8 (critério A, à esquerda) fica na ponta esquerda; -8 (critério B) na direita.
        val fraction = ((8 - position) / 16f).coerceIn(0f, 1f)
        val leftFraction = minOf(0.5f, fraction)
        val rightFraction = maxOf(0.5f, fraction)

        // Trilho base
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .height(8.dp)
                .background(BorderDefault, RoundedCornerShape(4.dp))
        )
        // Trecho ativo: do centro até a posição atual
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = trackWidth * leftFraction)
                .width(trackWidth * (rightFraction - leftFraction))
                .height(8.dp)
                .background(PrimaryBlue, RoundedCornerShape(4.dp))
        )
        // Marca do centro (posição 0 = mesma importância)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(2.dp)
                .height(16.dp)
                .background(TextSecondary)
        )
        // Bolinha indicadora
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = trackWidth * fraction - thumbSize / 2)
                .size(thumbSize)
                .background(PrimaryBlue, CircleShape)
                .border(2.dp, SurfaceWhite, CircleShape)
        )
        // Área de toque/arraste por cima de toda a trilha
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onPositionChange(positionForX(offset.x, size.width))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        onPositionChange(positionForX(change.position.x, size.width))
                    }
                }
        )
    }
}

private fun positionForX(x: Float, widthPx: Int): Int {
    if (widthPx <= 0) return 0
    val fraction = (x / widthPx).coerceIn(0f, 1f)
    // Inverso de SaatyTrack: ponta esquerda = +8 (critério A), ponta direita = -8 (critério B).
    return (8 - fraction * 16).roundToInt().coerceIn(-8, 8)
}

@Composable
private fun pairPhrase(nameA: String, nameB: String, position: Int): String = when {
    position == 0 -> stringResource(R.string.label_pair_equal, nameA, nameB)
    position > 0 -> stringResource(
        R.string.label_pair_first_more_important,
        nameA,
        nameB,
        AhpEngine.sliderToValue(position).roundToInt()
    )
    else -> stringResource(
        R.string.label_pair_second_more_important,
        nameA,
        nameB,
        (1.0 / AhpEngine.sliderToValue(position)).roundToInt()
    )
}

private fun buildPairs(n: Int): List<Pair<Int, Int>> = buildList {
    for (i in 0 until n) {
        for (j in i + 1 until n) {
            add(i to j)
        }
    }
}
