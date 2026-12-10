package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel
import br.ufu.pdm.ahptopsis.viewmodel.LoadErrorType
import br.ufu.pdm.ahptopsis.viewmodel.LoadState

/** RF04: lista as categorias disponíveis; também mostra o erro de RF03/RF24 se o carregamento falhar. */
@Composable
fun CategoriesScreen(viewModel: DecisionViewModel, onCategorySelected: (String) -> Unit) {
    val state by viewModel.catalog.collectAsStateWithLifecycle()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(stringResource(R.string.screen_title_categories), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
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
                is LoadState.Success -> {
                    LazyColumn {
                        items(current.categories) { category ->
                            ListItem(
                                headlineContent = { Text(category.name) },
                                supportingContent = { Text(category.description) },
                                modifier = Modifier.clickable { onCategorySelected(category.id) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
