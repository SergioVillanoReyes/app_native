package com.nativeauth

import android.graphics.Bitmap
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Native accessibility actions leave the real Android frame clock running for video review. */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class RegisterEvidenceTest {
    @get:Rule val hilt = HiltAndroidRule(this)
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val automation get() = instrumentation.uiAutomation
    private val evidenceDirectory by lazy {
        val requested = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")
        File(requested ?: File(instrumentation.targetContext.getExternalFilesDir(null),
            "qa-register-evidence").absolutePath).apply { check(mkdirs() || isDirectory) }
    }

    @Test fun capturesNativeTransitionsAndToastWithSyntheticRegistration() {
        automation.serviceInfo = automation.serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        FakeAuthRepository.reset()
        val gate = CompletableDeferred<Unit>()
        FakeAuthRepository.registerGate = gate
        ActivityScenario.launch(MainActivity::class.java).use {
            waitForText("Regístrate aquí")
            capture("01-login")
            pause("before-enter", 2_000)
            clickText("Regístrate aquí")
            waitForText("Registro")
            pause("after-enter", 1_000)
            capture("02-register")
            pause("before-return", 2_000)
            clickText("Regresar al login")
            waitForText("Regístrate aquí")
            pause("after-return", 1_000)
            capture("03-login-return")
            pause("before-second-enter", 2_000)
            clickText("Regístrate aquí")
            waitForText("Registro")
            pause("before-fill", 1_000)
            val fields = waitForEditableFields()
            setText(fields[0], "qa_demo")
            setText(fields[1], "qa@example.test")
            fields[2].performAction(AccessibilityNodeInfo.ACTION_CLICK)
            setText(fields[2], " ".repeat(12))
            pause("keyboard", 1_000)
            capture("04-register-keyboard")
            Espresso.closeSoftKeyboard()
            pause("before-submit", 1_000)
            clickText("Registrarse")
            waitUntil { FakeAuthRepository.registerCalls.get() == 1 }
            capture("05-register-loading")
            pause("loading", 2_000)
            gate.complete(Unit)
            waitForText("Regístrate aquí")
            pause("toast-capture", 150)
            capture("06-success-toast")
            pause("toast-second-frame", 750)
            capture("07-success-toast-later")
            pause("after-toast", 3_000)
            capture("08-login-after-toast")
            assertEquals(1, FakeAuthRepository.registerCalls.get())
            assertEquals(0, FakeAuthRepository.calls.get())
            assertEquals(listOf("qa_demo", "qa@example.test", " ".repeat(12)),
                FakeAuthRepository.registerInput)
        }
    }

    private fun waitForEditableFields(): List<AccessibilityNodeInfo> {
        var fields = emptyList<AccessibilityNodeInfo>()
        waitUntil {
            fields = applicationNodes().filter { it.isEditable }.distinctBy { it.windowId to it.hashCode() }
            fields.size == 3
        }
        return fields
    }

    private fun descendants(node: AccessibilityNodeInfo?): List<AccessibilityNodeInfo> {
        if (node == null) return emptyList()
        return listOf(node) + (0 until node.childCount).flatMap { descendants(node.getChild(it)) }
    }

    private fun waitForText(text: String) {
        waitUntil { findText(text) != null }
    }

    private fun applicationNodes(): List<AccessibilityNodeInfo> {
        val roots = listOfNotNull(automation.rootInActiveWindow) + automation.windows.mapNotNull { it.root }
        return roots.flatMap { descendants(it) }.filter {
            it.packageName?.toString() == instrumentation.targetContext.packageName
        }
    }

    private fun findText(text: String): AccessibilityNodeInfo? = applicationNodes().firstOrNull {
        it.isVisibleToUser && (it.text?.toString()?.contains(text) == true ||
            it.contentDescription?.toString()?.contains(text) == true)
    }

    private fun clickText(text: String) {
        var node = checkNotNull(findText(text)) { "Missing action: $text" }
        node.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SHOW_ON_SCREEN.id)
        while (!node.isClickable && node.parent != null) node = node.parent
        assertTrue("Action click: $text", node.performAction(AccessibilityNodeInfo.ACTION_CLICK))
    }

    private fun setText(node: AccessibilityNodeInfo, value: String) {
        val arguments = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value)
        }
        assertTrue("Editable field accepts synthetic value",
            node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments))
    }

    private fun waitUntil(condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + 10_000
        while (!condition()) {
            if (SystemClock.uptimeMillis() >= deadline) {
                capture("timeout-screen")
                val roots = listOfNotNull(automation.rootInActiveWindow) + automation.windows.mapNotNull { it.root }
                File(evidenceDirectory, "timeout-tree.txt").writeText(
                    roots.flatMap { descendants(it) }.joinToString("\n") {
                        "package=${it.packageName} class=${it.className} visible=${it.isVisibleToUser} " +
                            "clickable=${it.isClickable} editable=${it.isEditable} text=${it.text} description=${it.contentDescription}"
                    },
                )
                error("Native UI did not reach expected state; screenshot and tree saved")
            }
            SystemClock.sleep(50)
        }
    }

    private fun pause(phase: String, durationMs: Long) {
        File(evidenceDirectory, "phases.csv").appendText("$phase,${SystemClock.elapsedRealtime()}\n")
        SystemClock.sleep(durationMs)
    }

    private fun capture(name: String) {
        val bitmap = checkNotNull(automation.takeScreenshot())
        File(evidenceDirectory, "$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        bitmap.recycle()
    }
}
