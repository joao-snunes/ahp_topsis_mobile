package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel
import br.ufu.pdm.ahptopsis.viewmodel.LoadErrorType
import br.ufu.pdm.ahptopsis.viewmodel.LoadState

/** RF01/RF02: carrega o catálogo remoto e segue para Categorias; RF03 mostra erro de conexão. */
@Composable
fun SplashScreen(viewModel: DecisionViewModel, onLoaded: () -> Unit) {
    val state by viewModel.catalog.collectAsStateWithLifecycle()

    LaunchedEffect(state) {
        if (state is LoadState.Success) onLoaded()
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(64.dp))
            Text(stringResource(R.string.app_title), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(24.dp))
            when (val current = state) {
                is LoadState.Loading -> CircularProgressIndicator()
                is LoadState.Error -> {
                    val message = when (current.type) {
                        LoadErrorType.NETWORK -> stringResource(R.string.error_network)
                        LoadErrorType.INVALID_DATA -> stringResource(R.string.error_invalid_data)
                    }
                    Text(message)
                    Spacer(Modifier.height(8.dp))
                    PrimaryButton(stringResource(R.string.action_try_again), onClick = viewModel::loadCatalog)
                }
                is LoadState.Success -> Unit // LaunchedEffect já navega
            }
        }
    }
}
