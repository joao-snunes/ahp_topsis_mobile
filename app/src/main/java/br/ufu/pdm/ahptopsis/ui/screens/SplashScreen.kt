package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.ui.components.AppLogo
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlue
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryNavy
import br.ufu.pdm.ahptopsis.ui.theme.StatusOrange
import br.ufu.pdm.ahptopsis.ui.theme.StatusOrangeLight
import br.ufu.pdm.ahptopsis.ui.theme.StatusRed
import br.ufu.pdm.ahptopsis.ui.theme.StatusRedLight
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel
import br.ufu.pdm.ahptopsis.viewmodel.LoadErrorType
import br.ufu.pdm.ahptopsis.viewmodel.LoadState
import kotlinx.coroutines.delay

private const val MIN_SPLASH_MS = 2000L

/** RF01: nome e logo do app, com animação de entrada. RF02: carrega o catálogo remoto (no
 * ViewModel) e segue para Categorias assim que o carregamento termina. RF03: erro de conexão
 * ou de dados inválidos, com botão para tentar novamente. */
@Composable
fun SplashScreen(viewModel: DecisionViewModel, onLoaded: () -> Unit) {
    val state by viewModel.catalog.collectAsStateWithLifecycle()
    var animationStarted by remember { mutableFloatStateOf(0f) }
    val progress by animateFloatAsState(
        targetValue = if (animationStarted > 0f) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "splash-logo"
    )

    val shownAt = remember { System.currentTimeMillis() }

    LaunchedEffect(Unit) {
        animationStarted = 1f
    }

    LaunchedEffect(state) {
        if (state is LoadState.Success) {
            // A splash fica pelo menos ~2 s na tela, mesmo com a internet rápida.
            delay(MIN_SPLASH_MS - (System.currentTimeMillis() - shownAt))
            onLoaded()
        }
    }

    Scaffold(containerColor = PrimaryNavy) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            when (val current = state) {
                // Com os dados já carregados, continua mostrando logo e nome até o tempo mínimo.
                is LoadState.Loading, is LoadState.Success -> {
                    AppLogo(
                        size = 104.dp,
                        modifier = Modifier
                            .scale(0.85f + 0.15f * progress)
                            .alpha(progress)
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.app_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = SurfaceWhite,
                        modifier = Modifier.alpha(progress)
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.label_splash_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SurfaceWhite,
                        modifier = Modifier.alpha(progress * 0.85f)
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(6.dp)
                            .background(SurfaceWhite.copy(alpha = 0.25f), MaterialTheme.shapes.extraSmall)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(6.dp)
                                .background(PrimaryBlue, MaterialTheme.shapes.extraSmall)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.label_splash_loading),
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceWhite.copy(alpha = 0.75f)
                    )
                }
                is LoadState.Error -> {
                    AppLogo(size = 64.dp)
                    Spacer(Modifier.height(20.dp))
                    val (message, accent, background) = when (current.type) {
                        LoadErrorType.NETWORK -> Triple(stringResource(R.string.error_network), StatusOrange, StatusOrangeLight)
                        LoadErrorType.INVALID_DATA -> Triple(stringResource(R.string.error_invalid_data), StatusRed, StatusRedLight)
                    }
                    Surface(
                        color = SurfaceWhite,
                        shape = MaterialTheme.shapes.extraLarge,
                        border = androidx.compose.foundation.BorderStroke(2.dp, accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = background,
                                shape = androidx.compose.foundation.shape.CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (current.type == LoadErrorType.NETWORK) "!" else "×",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = accent
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            PrimaryButton(stringResource(R.string.action_try_again), onClick = viewModel::loadCatalog)
                        }
                    }
                }
            }
        }
    }
}
