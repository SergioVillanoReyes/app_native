package com.nativeauth.feature.auth.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.nativeauth.core.common.coroutine.DispatcherProvider
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreAuthTokenStoreTest {
    @get:Rule val folder = TemporaryFolder()
    private val tokens = StoredAuthTokens("fake-secret-token", "Bearer", "2026-11-30T18:15:00Z")
    private var failEncryption = false
    private val cipher = object : TokenCipher {
        override fun encrypt(plaintext: ByteArray): ByteArray {
            if (failEncryption) throw IOException("simulated encryption failure")
            return plaintext.map { (it.toInt() xor 0x55).toByte() }.toByteArray()
        }
        override fun decrypt(envelope: ByteArray): ByteArray = envelope.map { (it.toInt() xor 0x55).toByte() }.toByteArray()
    }

    private fun TestScope.open(file: File): Pair<DataStoreAuthTokenStore, CoroutineScope> {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        val store = DataStoreAuthTokenStore(
            PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }), cipher, Json,
            object : DispatcherProvider { override val io = dispatcher; override val default = dispatcher },
        )
        return store to scope
    }

    @Test fun persistsAllFieldsAcrossReopenWithoutPlaintextInFile() = runTest {
        val file = File(folder.root, "tokens.preferences_pb")
        val (store, scope) = open(file)
        assertNull(store.read())
        store.save(tokens)
        assertEquals(tokens, store.read())
        scope.cancel(); scope.coroutineContext.job.join()
        assertFalse(file.readBytes().toString(Charsets.ISO_8859_1).contains(tokens.accessToken))
        val (reopened, reopenedScope) = open(file)
        try { assertEquals(tokens, reopened.read()) }
        finally { reopenedScope.cancel(); reopenedScope.coroutineContext.job.join() }
    }

    @Test fun encryptionFailurePreservesPreviouslyCommittedRecord() = runTest {
        val (store, scope) = open(File(folder.root, "tokens.preferences_pb"))
        try {
            store.save(tokens)
            failEncryption = true
            try { store.save(tokens.copy(accessToken = "another-fake-token")); fail("Expected failure") }
            catch (_: IOException) { }
            assertEquals(tokens, store.read())
        } finally { scope.cancel(); scope.coroutineContext.job.join() }
    }
}
