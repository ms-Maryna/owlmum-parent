package ie.dkit.owlmum.ui.tips

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import ie.dkit.owlmum.R
import ie.dkit.owlmum.data.model.Tip
import ie.dkit.owlmum.ui.AppViewModelProvider
import ie.dkit.owlmum.ui.components.LoadingView
import ie.dkit.owlmum.ui.components.MessageView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen(
    modifier: Modifier = Modifier,
    viewModel: TipsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Sleep tips") }) }
    ) { padding ->
        when (val state = viewModel.uiState) {
            TipsUiState.Loading -> LoadingView(Modifier.padding(padding), "Fetching sleep tips…")
            is TipsUiState.Error -> MessageView(
                state.message,
                Modifier.padding(padding),
                actionLabel = "Retry",
                onAction = { viewModel.loadTips() }
            )
            is TipsUiState.Success -> TipsGrid(
                tips = state.tips,
                fromNetwork = state.fromNetwork,
                selectedCategory = viewModel.selectedCategory,
                onCategorySelected = { viewModel.selectCategory(it) },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TipsGrid(
    tips: List<Tip>,
    fromNetwork: Boolean,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = tips.map { it.category }.distinct()
    val visibleTips = if (selectedCategory == null) tips else tips.filter { it.category == selectedCategory }

    // Adaptive grid: 1 column on phones, 2-3 columns on tablets / landscape
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                if (!fromNetwork) {
                    Text(
                        "Offline – showing saved tips (images need internet)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onCategorySelected(null) },
                            label = { Text("All") }
                        )
                    }
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onCategorySelected(category) },
                            label = { Text(category) }
                        )
                    }
                }
            }
        }
        items(visibleTips, key = { it.id }) { tip ->
            TipCard(tip)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TipCard(tip: Tip, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Card(
        onClick = { expanded = !expanded },
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        // Coil loads the image from the internet, with placeholder + error images
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(tip.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = tip.title,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.loading_img),
            error = painterResource(R.drawable.ic_broken_image),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Column(Modifier.padding(16.dp)) {
            Text(
                tip.category.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(tip.title, style = MaterialTheme.typography.titleMedium)
            Text(
                tip.summary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (expanded) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
