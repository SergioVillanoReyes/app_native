package com.example.nativeposts.core.common.error

sealed interface AppError {
    data object NetworkUnavailable : AppError
    data object Timeout : AppError
    data object Unauthorized : AppError
    data object NotFound : AppError
    data object InvalidInput : AppError
    data object InvalidResponse : AppError
    data class Server(val statusCode: Int) : AppError
    data object Unexpected : AppError
}
