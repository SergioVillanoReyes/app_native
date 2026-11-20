package com.example.nativeposts.core.ui.error

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.ui.R

@Composable
fun AppError.userMessage(): String = stringResource(
    when (this) {
        AppError.NetworkUnavailable -> R.string.error_network
        AppError.Timeout -> R.string.error_timeout
        AppError.Unauthorized -> R.string.error_unauthorized
        AppError.NotFound -> R.string.error_not_found
        AppError.InvalidInput -> R.string.error_invalid_input
        AppError.InvalidResponse -> R.string.error_invalid_response
        is AppError.Server -> R.string.error_server
        AppError.Unexpected -> R.string.error_unexpected
    }
)
