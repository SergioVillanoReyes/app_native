package com.example.nativeposts.feature.posts.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.nativeposts.core.ui.components.ErrorContent
import com.example.nativeposts.core.ui.components.LoadingContent
import com.example.nativeposts.feature.posts.presentation.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsScreen(state: PostsUiState, onRetry: () -> Unit, onPostClick: (Int) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.posts_title)) }) }) { padding ->
        val modifier = Modifier.padding(padding)
        when (state) {
            PostsUiState.Loading -> LoadingContent(modifier)
            PostsUiState.Empty -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.posts_empty))
            }
            is PostsUiState.Error -> ErrorContent(state.error, onRetry, modifier)
            is PostsUiState.Content -> LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.posts, key = { it.id }) { post ->
                    Card(onClick = { onPostClick(post.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(post.title, style = MaterialTheme.typography.titleMedium)
                            Text(post.body, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
