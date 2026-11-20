package com.example.nativeposts.core.network.error

import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.common.result.AppResult
import java.io.IOException
import java.io.InterruptedIOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

object NetworkErrorMapper {
    fun map(exception: Exception): AppError = when (exception) {
        is HttpException -> when (exception.code()) {
            401, 403 -> AppError.Unauthorized
            404 -> AppError.NotFound
            else -> AppError.Server(exception.code())
        }
        is InterruptedIOException -> AppError.Timeout
        is IOException -> AppError.NetworkUnavailable
        is SerializationException -> AppError.InvalidResponse
        else -> AppError.Unexpected
    }
}

/** Boundary for recoverable transport failures. Coroutine cancellation must propagate. */
suspend fun <T> networkResult(block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (exception: CancellationException) {
    throw exception
} catch (exception: Exception) {
    AppResult.Failure(NetworkErrorMapper.map(exception), exception)
}
