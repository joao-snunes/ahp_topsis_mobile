package br.ufu.pdm.ahptopsis.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.ufu.pdm.ahptopsis.R
import br.ufu.pdm.ahptopsis.ui.components.CategoryIllustration
import br.ufu.pdm.ahptopsis.ui.components.PrimaryButton
import br.ufu.pdm.ahptopsis.ui.components.ScreenHeader
import br.ufu.pdm.ahptopsis.ui.theme.PrimaryBlue
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceGray
import br.ufu.pdm.ahptopsis.ui.theme.SurfaceWhite
import br.ufu.pdm.ahptopsis.viewmodel.DecisionViewModel
import br.ufu.pdm.ahptopsis.viewmodel.LoadErrorType
import br.ufu.pdm.ahptopsis.viewmodel.LoadState

/** RF04: lista as categorias disponíveis; também mostra o erro de RF03/RF24 se o carregamento falhar. */
@Composable
fun CategoriesScreen(viewModel: DecisionViewModel, onCategorySelected: (String) -> Unit) {
    val state by viewModel.catalog.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { ScreenHeader(title = stringResource(R.string.app_title), onBack = null, step = null) },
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
                Text(stringResource(R.string.label_categories_intro_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.label_categories_intro_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            when (val current = state) {
                is LoadState.Loading -> CircularProgressIndicator()
                is LoadState.Error -> {
                    val message = when (current.type) {
                        LoadErrorType.NETWORK -> stringResource(R.string.error_network)
                        LoadErrorType.INVALID_DATA -> stringResource(R.string.error_invalid_data)
                    }
                    Text(message)
                    PrimaryButton(stringResource(R.string.action_try_again), onClick = viewModel::loadCatalog)
                }
                is LoadState.Success -> {
                    if (current.categories.isEmpty()) {
                        Text(stringResource(R.string.label_no_categories))
                    } else {
                        current.categories.forEach { category ->
                            CategoryCard(
                                name = category.name,
                                description = category.description,
                                onClick = { onCategorySelected(category.id) }
                            )
                        }
                        Text(
                            stringResource(R.string.label_categories_footer),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(name: String, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = SurfaceWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CategoryIllustration(
                categoryName = name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
            Text(name, style = MaterialTheme.typography.headlineSmall)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.action_view_products),
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryBlue
                )
                Text(" ›", style = MaterialTheme.typography.titleMedium, color = PrimaryBlue)
            }
        }
    }
}
