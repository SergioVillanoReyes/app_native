package com.nativeauth.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nativeauth.core.ui.theme.NativeDesignSystem
import com.nativeauth.core.common.error.AppError
import com.nativeauth.core.ui.R
import com.nativeauth.core.ui.error.userMessage

@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorContent(error: AppError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(NativeDesignSystem.current.spacing.xLarge),
        verticalArrangement = Arrangement.spacedBy(NativeDesignSystem.current.spacing.large, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(error.userMessage(), color = MaterialTheme.colorScheme.onBackground)
        NativePrimaryButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}
