package com.example.nativeposts.core.network.error

import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.common.result.AppResult
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class NetworkErrorMapperTest {
    @Test fun `maps connection errors`() {
        assertEquals(AppError.NetworkUnavailable, NetworkErrorMapper.map(IOException()))
    }
    @Test fun `maps socket timeout before generic IO errors`() {
        assertEquals(AppError.Timeout, NetworkErrorMapper.map(SocketTimeoutException()))
    }
    @Test fun `maps HTTP statuses`() {
        for ((code, error) in mapOf(401 to AppError.Unauthorized, 403 to AppError.Unauthorized,
            404 to AppError.NotFound, 429 to AppError.Server(429), 503 to AppError.Server(503))) {
            assertEquals(error, NetworkErrorMapper.map(HttpException(Response.error<String>(code, "".toResponseBody()))))
        }
    }
    @Test fun `maps malformed responses`() {
        assertEquals(AppError.InvalidResponse, NetworkErrorMapper.map(SerializationException("invalid")))
    }
    @Test fun `maps unexpected exceptions`() {
        assertEquals(AppError.Unexpected, NetworkErrorMapper.map(IllegalStateException()))
    }
    @Test fun `result preserves original cause`() = runTest {
        val cause = IOException("connection failed")
        val result = networkResult<Unit> { throw cause } as AppResult.Failure
        assertSame(cause, result.cause)
    }
    @Test fun `result propagates coroutine cancellation`() = runTest {
        val cancellation = CancellationException("cancelled")
        try {
            networkResult<Unit> { throw cancellation }
            fail("Cancellation must propagate")
        } catch (actual: CancellationException) {
            assertSame(cancellation, actual)
        }
    }
}
