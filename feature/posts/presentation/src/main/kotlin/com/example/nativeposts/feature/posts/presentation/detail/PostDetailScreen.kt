package com.example.nativeposts.feature.posts.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.nativeposts.core.ui.components.ErrorContent
import com.example.nativeposts.core.ui.components.LoadingContent
import com.example.nativeposts.feature.posts.presentation.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(state: PostDetailUiState, onRetry: () -> Unit, onBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.detail_title)) },
            navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } },
        )
    }) { padding ->
        val modifier = Modifier.padding(padding)
        when (state) {
            PostDetailUiState.Loading -> LoadingContent(modifier)
            is PostDetailUiState.Error -> ErrorContent(state.error, onRetry, modifier)
            is PostDetailUiState.Content -> Column(
                modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(state.post.title, style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.post_author, state.post.userId), style = MaterialTheme.typography.labelLarge)
                Text(state.post.body, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
