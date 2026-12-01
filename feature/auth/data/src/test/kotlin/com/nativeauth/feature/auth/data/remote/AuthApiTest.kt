package com.nativeauth.feature.auth.data.remote

import com.nativeauth.feature.auth.data.remote.dto.LoginRequestDto
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AuthApiTest {
    private val server = MockWebServer()
    private val json = Json { ignoreUnknownKeys = true }
    private lateinit var api: AuthApi

    @Before fun setUp() {
        server.start()
        api = Retrofit.Builder().baseUrl(server.url("/api/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build().create(AuthApi::class.java)
    }
    @After fun tearDown() { server.shutdown() }

    @Test fun sendsExactLoginContractWithoutAuthorization() = runTest {
        server.enqueue(MockResponse().setBody("""{"accessToken":"fake-token","tokenType":"Bearer","expiresAtUtc":"2026-11-30T18:15:00Z","extra":true}"""))
        val response = api.login(LoginRequestDto("test-user", "test-password"))
        assertEquals(200, response.code())
        assertEquals("fake-token", response.body()?.accessToken)
        val request = checkNotNull(server.takeRequest(2, TimeUnit.SECONDS))
        assertEquals("POST", request.method)
        assertEquals("/api/auth/login", request.path)
        assertTrue(request.getHeader("Content-Type")!!.startsWith("application/json"))
        assertNull(request.getHeader("Authorization"))
        val body = json.parseToJsonElement(request.body.readUtf8()).jsonObject
        assertEquals(setOf("usernameOrEmail", "password"), body.keys)
        assertEquals("test-user", body.getValue("usernameOrEmail").jsonPrimitive.content)
        assertEquals("test-password", body.getValue("password").jsonPrimitive.content)
    }

    @Test fun leavesHttpErrorsAvailableToRepository() = runTest {
        for (code in listOf(400, 401, 500)) {
            server.enqueue(MockResponse().setResponseCode(code).setBody("""{"status":$code}"""))
            val response = api.login(LoginRequestDto("test-user", "test-password"))
            assertEquals(code, response.code())
            response.errorBody()?.close()
        }
    }
}
