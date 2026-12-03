package com.nativeauth.feature.auth.data.mapper

import com.nativeauth.core.common.error.AppError
import com.nativeauth.feature.auth.domain.model.RegisterError
import com.nativeauth.feature.auth.domain.model.RegisterFieldError
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class RegisterErrorMapperTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test fun recognizesPartialAndMultipleCapitalizedFieldsOnly() {
        assertEquals(RegisterError.InvalidFields(email = RegisterFieldError.REJECTED),
            mapRegisterError(400, """{"errors":{"Email":["private text"],"username":["ignored"]}}""", json))
        assertEquals(RegisterError.InvalidFields(RegisterFieldError.REJECTED, RegisterFieldError.REJECTED, RegisterFieldError.REJECTED),
            mapRegisterError(400, """{"errors":{"Username":["x"],"Email":["x"],"Password":["x"]}}""", json))
    }

    @Test fun malformedAndUnknown400RetainGeneralValidationMeaning() {
        for (body in listOf(null, "", "invalid", "{}", """{"errors":{"Other":["x"]}}""", """{"errors":{"Email":12}}""")) {
            assertEquals(RegisterError.InvalidFields(), mapRegisterError(400, body, json))
        }
    }

    @Test fun readsConflictCodeAtRootAndDoesNotReadExtensions() {
        assertEquals(RegisterError.UsernameAlreadyExists, mapRegisterError(409, """{"code":"username_already_exists"}""", json))
        assertEquals(RegisterError.EmailAlreadyExists, mapRegisterError(409, """{"code":"email_already_exists"}""", json))
        for (body in listOf(null, "bad", "{}", """{"code":"other"}""", """{"extensions":{"code":"email_already_exists"}}""")) {
            assertEquals(RegisterError.Conflict, mapRegisterError(409, body, json))
        }
    }

    @Test fun mapsOtherHttpErrors() {
        for (code in listOf(401, 403)) assertEquals(RegisterError.Technical(AppError.Unauthorized), mapRegisterError(code, null, json))
        assertEquals(RegisterError.Technical(AppError.NotFound), mapRegisterError(404, null, json))
        assertEquals(RegisterError.Technical(AppError.Server(500)), mapRegisterError(500, null, json))
    }
}
