package com.nativeauth.feature.auth.data.mapper

import com.nativeauth.feature.auth.data.remote.dto.RegisterResponseDto
import kotlinx.serialization.SerializationException
import org.junit.Assert.*
import org.junit.Test

class RegisterResponseMapperTest {
    private val valid = RegisterResponseDto("c41ab378-035c-4f25-a383-62687ecdc493", "Demo", "demo@example.test")

    @Test fun preservesUuidAndReturnedValues() {
        val user = valid.toRegisteredUser()
        assertEquals(valid.id, user.id)
        assertEquals(valid.username, user.username)
        assertEquals(valid.email, user.email)
    }

    @Test fun rejectsInvalidUuidOrMissingData() {
        for (body in listOf(valid.copy(id = "invalid"), valid.copy(id = "1-1-1-1-1"), valid.copy(username = " "), valid.copy(email = ""))) {
            try { body.toRegisteredUser(); fail("Expected invalid response") }
            catch (_: SerializationException) { }
        }
    }
}
