package com.example.rickandmorty.feature.characters.presentation.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.FloatingActionButton
import coil.compose.AsyncImage
import com.example.rickandmorty.feature.characters.domain.model.CharacterModel
import com.example.rickandmorty.feature.characters.presentation.CharacterListViewModel
import com.example.rickandmorty.feature.characters.presentation.contract.CharacterListAction

@SuppressLint("FrequentlyChangingValue")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListScreen(
    onCharacterClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    viewModel: CharacterListViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Pagination
    LaunchedEffect(listState.layoutInfo.visibleItemsInfo) {
        val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
        if (lastVisibleItem != null &&
            lastVisibleItem.index >= uiState.displayedCharacters.size - 2 &&
            !uiState.isLoading &&
            !uiState.isLoadingNextPage &&
            !uiState.endReached &&
            !uiState.showOnlyFavorites) {
            viewModel.onAction(CharacterListAction.LoadNextPage)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Rick & Morty") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onFavoritesClick) {
                Icon(Icons.Filled.Star, contentDescription = "Favorites")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = { viewModel.onAction(CharacterListAction.SearchChanged(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search characters...") },
                singleLine = true,
                enabled = !uiState.showOnlyFavorites
            )

            Box(modifier = Modifier.fillMaxSize()) {
                if (uiState.isLoading && uiState.displayedCharacters.isEmpty()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (uiState.errorMessage != null && uiState.displayedCharacters.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = uiState.errorMessage ?: "Error", color = MaterialTheme.colorScheme.error)
                        Button(onClick = { viewModel.onAction(CharacterListAction.Retry) }, modifier = Modifier.padding(top = 8.dp)) {
                            Text("Retry")
                        }
                    }
                } else if (uiState.displayedCharacters.isEmpty() && !uiState.isLoading) {
                    Text(
                        text = if (uiState.showOnlyFavorites) "No favorites yet" else "No characters found",
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(uiState.displayedCharacters, key = { it.id }) { character ->
                            CharacterItem(
                                character = character,
                                onFavoriteClick = { viewModel.onAction(CharacterListAction.ToggleFavorite(character.id)) },
                                modifier = Modifier.clickable { onCharacterClick(character.id) }
                            )
                        }
                        if (uiState.isLoadingNextPage && !uiState.showOnlyFavorites) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterItem(
    character: CharacterModel,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = "${character.name} image",
                modifier = Modifier.size(80.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = character.name, style = MaterialTheme.typography.titleMedium)
                Text(text = "${character.species} - ${character.status}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Location: ${character.locationName}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (character.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorite",
                    tint = if (character.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
