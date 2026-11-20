package com.example.nativeposts.feature.posts.data.repository

import com.example.nativeposts.core.common.coroutine.DispatcherProvider
import com.example.nativeposts.core.common.error.AppError
import com.example.nativeposts.core.common.result.AppResult
import com.example.nativeposts.feature.posts.data.remote.PostApi
import com.example.nativeposts.feature.posts.domain.model.Post
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@OptIn(ExperimentalCoroutinesApi::class)
class PostRepositoryImplTest {
    private val server = MockWebServer()
    private val format = Json { ignoreUnknownKeys = true }
    private val json = """{"id":1,"userId":7,"title":"Title","body":"Body","extra":true}"""
    @Before fun setUp() { server.start() }
    @After fun tearDown() { server.shutdown() }

    private fun TestScope.repository(api: PostApi? = null): PostRepositoryImpl {
        val dispatchers = object : DispatcherProvider {
            override val io = StandardTestDispatcher(testScheduler)
            override val default = io
        }
        val service = api ?: Retrofit.Builder().baseUrl(server.url("/"))
            .addConverterFactory(format.asConverterFactory("application/json".toMediaType()))
            .build().create(PostApi::class.java)
        return PostRepositoryImpl(service, dispatchers)
    }
    @Test fun `list maps JSON to domain and uses posts endpoint`() = runTest {
        server.enqueue(MockResponse().setBody("[$json]"))
        assertEquals(AppResult.Success(listOf(Post(1, 7, "Title", "Body"))), repository().getPosts())
        assertEquals("/posts", server.takeRequest().path)
    }
    @Test fun `detail maps JSON and uses requested ID`() = runTest {
        server.enqueue(MockResponse().setBody(json))
        assertEquals(AppResult.Success(Post(1, 7, "Title", "Body")), repository().getPost(1))
        assertEquals("/posts/1", server.takeRequest().path)
    }
    @Test fun `empty list is successful`() = runTest {
        server.enqueue(MockResponse().setBody("[]"))
        assertEquals(AppResult.Success(emptyList<Post>()), repository().getPosts())
    }
    @Test fun `missing post maps to not found`() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))
        assertEquals(AppError.NotFound, (repository().getPost(1) as AppResult.Failure).error)
    }
    @Test fun `server failure maps to typed error`() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))
        assertEquals(AppError.Server(503), (repository().getPosts() as AppResult.Failure).error)
    }
    @Test fun `malformed JSON maps to invalid response`() = runTest {
        server.enqueue(MockResponse().setBody("[{invalid}]"))
        assertEquals(AppError.InvalidResponse, (repository().getPosts() as AppResult.Failure).error)
    }
    @Test fun `timeout maps to typed error`() = runTest {
        val api = object : PostApi {
            override suspend fun getPosts() = throw SocketTimeoutException()
            override suspend fun getPost(id: Int) = throw SocketTimeoutException()
        }
        assertEquals(AppError.Timeout, (repository(api).getPosts() as AppResult.Failure).error)
    }
    @Test fun `repository preserves cancellation`() = runTest {
        val api = object : PostApi {
            override suspend fun getPosts() = throw CancellationException("cancelled")
            override suspend fun getPost(id: Int) = throw CancellationException("cancelled")
        }
        try {
            repository(api).getPosts()
            fail("Cancellation must propagate")
        } catch (_: CancellationException) {
            // Expected: cancellation is never converted into a recoverable error.
        }
    }
}
