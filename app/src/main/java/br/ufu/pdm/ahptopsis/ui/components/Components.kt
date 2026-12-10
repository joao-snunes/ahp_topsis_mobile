package br.ufu.pdm.ahptopsis.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.domain.model.CriterionType
import br.ufu.pdm.ahptopsis.ui.theme.BorderDefault
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlue
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryNavy
import br.ufu.pdm.ahptopsis.ui.theme.StatusGreen
import br.ufu.pdm.ahptopsis.ui.theme.StatusGreenLight
import br.ufu.pdm.ahptopsis.ui.theme.StatusOrange
import br.ufu.pdm.ahptopsis.ui.theme.StatusOrangeLight
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.ui.theme.TextSecondary
import coil3.compose.AsyncImage

/**
 * Componentes visuais comuns reaproveitados entre as telas (RNF11), seguindo o Design System
 * do Figma: botão principal/secundário (altura 52dp, raio 14dp), card de produto, indicação
 * de critério de benefício/custo, cabeçalho com barra de etapas, cartões de métrica e barra
 * de peso/comparação.
 */

private val ButtonHeight = 52.dp
private val ButtonShape = RoundedCornerShape(14.dp)

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = BorderDefault,
            disabledContentColor = TextSecondary
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

/** Miniatura quadrada com a foto do produto/categoria; mostra "Foto" se a URL estiver vazia. */
@Composable
fun ProductPhoto(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    backgroundColor: androidx.compose.ui.graphics.Color = SurfaceGray,
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.small
) {
    Box(
        modifier = modifier
            .background(backgroundColor, shape)
            .clip(shape),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = stringResource(R.string.label_product_photo_placeholder),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Card de produto com foto, nome, marca/modelo, link "Ver detalhes" e seta, como no Figma.
 * Quando [selectable] é true, mostra um checkbox à esquerda (RF20: escolher quais produtos
 * entram na comparação); o toque no checkbox não aciona [onClick].
 */
@Composable
fun ProductCard(
    name: String,
    subtitle: String,
    imageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectable: Boolean = false,
    selected: Boolean = true,
    onSelectedChange: ((Boolean) -> Unit)? = null
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectable) {
                Checkbox(checked = selected, onCheckedChange = onSelectedChange)
            }
            ProductPhoto(
                imageUrl = imageUrl,
                contentDescription = stringResource(R.string.cd_product_photo, name),
                modifier = Modifier.size(72.dp)
            )
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.action_view_details),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "›",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Indicação de benefício/custo por critério (RNF11): pílula verde para benefício, laranja para custo. */
@Composable
fun CriterionTypeIndicator(type: CriterionType, modifier: Modifier = Modifier) {
    val label = when (type) {
        CriterionType.BENEFIT -> stringResource(R.string.criterion_type_benefit)
        CriterionType.COST -> stringResource(R.string.criterion_type_cost)
    }
    val (background, content) = when (type) {
        CriterionType.BENEFIT -> StatusGreenLight to StatusGreen
        CriterionType.COST -> StatusOrangeLight to StatusOrange
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = background
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = content,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Ilustração de categoria (Figma "Ilustração notebook"/"Ilustração phone"): formas geométricas
 * simples sobre um fundo azul claro, representando um notebook ou um smartphone. Cai no
 * desenho genérico para qualquer outra categoria que a API venha a retornar no futuro.
 */
@Composable
fun CategoryIllustration(categoryName: String, modifier: Modifier = Modifier) {
    val navy = PrimaryNavy
    val blue = PrimaryBlue
    Box(
        modifier = modifier
            .background(br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlueLight, MaterialTheme.shapes.medium)
            .clip(MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(328.dp)
                .height(140.dp)
        ) {
            when {
                categoryName.contains("notebook", ignoreCase = true) -> {
                    Box(
                        Modifier
                            .offset(x = 85.dp, y = 21.dp)
                            .size(width = 126.dp, height = 77.dp)
                            .background(navy, RoundedCornerShape(6.dp))
                    )
                    Box(
                        Modifier
                            .offset(x = 90.dp, y = 26.dp)
                            .size(width = 116.dp, height = 67.dp)
                            .background(blue, RoundedCornerShape(3.dp))
                    )
                    Box(
                        Modifier
                            .offset(x = 72.dp, y = 100.dp)
                            .size(width = 151.dp, height = 10.dp)
                            .background(navy, RoundedCornerShape(3.dp))
                    )
                }
                categoryName.contains("smartphone", ignoreCase = true) || categoryName.contains("celular", ignoreCase = true) -> {
                    Box(
                        Modifier
                            .offset(x = 119.dp, y = 14.dp)
                            .size(width = 59.dp, height = 112.dp)
                            .background(navy, RoundedCornerShape(10.dp))
                    )
                    Box(
                        Modifier
                            .offset(x = 123.dp, y = 22.dp)
                            .size(width = 51.dp, height = 96.dp)
                            .background(blue, RoundedCornerShape(5.dp))
                    )
                }
                else -> {
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .size(width = 126.dp, height = 77.dp)
                            .background(navy, RoundedCornerShape(6.dp))
                    )
                }
            }
        }
    }
}

/** Logotipo do app: ícone de gráfico de barras em um quadrado azul arredondado, como no Figma. */
@Composable
fun AppLogo(size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .background(PrimaryBlue, RoundedCornerShape((size.value * 0.25f).dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(size * 0.07f)
        ) {
            val barShape = RoundedCornerShape((size.value * 0.04f).dp)
            Box(Modifier.size(width = size * 0.14f, height = size * 0.3f).background(SurfaceWhite, barShape))
            Box(Modifier.size(width = size * 0.14f, height = size * 0.5f).background(SurfaceWhite, barShape))
            Box(Modifier.size(width = size * 0.14f, height = size * 0.7f).background(SurfaceWhite, barShape))
        }
    }
}

/**
 * Cabeçalho padrão das telas do fluxo (Figma "Barra superior" + "Etapas"): faixa azul-marinho
 * com seta de voltar (opcional) e título, seguida da barra de 5 etapas quando [step] != null.
 */
@Composable
fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)?,
    step: Int?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryNavy)
                .statusBarsPadding()
                .padding(start = if (onBack != null) 4.dp else 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Text("←", style = MaterialTheme.typography.titleLarge, color = SurfaceWhite)
                }
            }
            Text(title, style = MaterialTheme.typography.titleLarge, color = SurfaceWhite)
        }
        if (step != null) {
            Surface(color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
                StepProgress(currentStep = step, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

private val stepLabelsRes = listOf(
    R.string.step_label_products,
    R.string.step_label_ahp,
    R.string.step_label_evaluation,
    R.string.step_label_summary,
    R.string.step_label_result
)

/** Barra com as 5 etapas do fluxo; a etapa atual fica destacada e as anteriores com "✓". */
@Composable
fun StepProgress(currentStep: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        stepLabelsRes.forEachIndexed { index, labelRes ->
            val step = index + 1
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val (background, border, contentColor) = when {
                    step < currentStep -> Triple(PrimaryNavy, PrimaryNavy, SurfaceWhite)
                    step == currentStep -> Triple(PrimaryBlue, PrimaryBlue, SurfaceWhite)
                    else -> Triple(SurfaceWhite, BorderDefault, TextSecondary)
                }
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(background, CircleShape)
                        .border(if (step > currentStep) 2.dp else 0.dp, border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (step < currentStep) "✓" else step.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
                Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (step == currentStep) FontWeight.Bold else FontWeight.Normal,
                    color = if (step == currentStep) PrimaryNavy else TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Um dos cartões pequenos de métrica (λmax, IC, RC, CC, d+, d-), como no Figma. */
@Composable
fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = PrimaryNavy,
    borderColor: androidx.compose.ui.graphics.Color = BorderDefault,
    containerColor: androidx.compose.ui.graphics.Color = SurfaceWhite,
    labelColor: androidx.compose.ui.graphics.Color = TextSecondary
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(if (borderColor == BorderDefault) 1.dp else 2.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = labelColor)
            Text(value, style = MaterialTheme.typography.titleLarge, color = valueColor)
        }
    }
}

/** Linha "nome do critério: percentual" com uma barra de progresso horizontal (peso do critério). */
@Composable
fun WeightBar(name: String, percentText: String, fraction: Float, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name, style = MaterialTheme.typography.bodyMedium)
            Text(percentText, style = MaterialTheme.typography.bodyMedium, color = PrimaryNavy)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(SurfaceGray, MaterialTheme.shapes.extraSmall)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(8.dp)
                    .background(PrimaryBlue, MaterialTheme.shapes.extraSmall)
            )
        }
    }
}

/** Contador "-" / valor / "+" para a nota subjetiva de 1 a 10 (RF12, RF13), como no Figma. */
@Composable
fun Stepper1To10(value: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Surface(
            onClick = { if (value > 1) onValueChange(value - 1) },
            shape = CircleShape,
            color = br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlueLight,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("−", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }
        }
        Surface(
            shape = MaterialTheme.shapes.small,
            color = SurfaceWhite,
            border = BorderStroke(2.dp, PrimaryBlue),
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .size(width = 72.dp, height = 40.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(value.toString(), style = MaterialTheme.typography.titleLarge, color = PrimaryNavy)
            }
        }
        Surface(
            onClick = { if (value < 10) onValueChange(value + 1) },
            shape = CircleShape,
            color = PrimaryBlue,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("+", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = SurfaceWhite)
            }
        }
    }
}
