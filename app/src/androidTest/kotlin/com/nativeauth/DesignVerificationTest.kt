package com.nativeauth

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.SystemClock
import android.os.Handler
import android.os.HandlerThread
import android.view.FrameMetrics
import android.view.Window
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.nativeauth.core.identity.BrandId
import com.nativeauth.core.identity.BrandRegistry
import com.nativeauth.core.ui.theme.GlassTreatment
import com.nativeauth.core.ui.theme.NativeAuthTheme
import com.nativeauth.feature.auth.domain.model.LoginError
import com.nativeauth.feature.auth.presentation.login.LoginScreen
import com.nativeauth.feature.auth.presentation.login.LoginUiState
import com.nativeauth.feature.home.HomeRoute
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.rules.TestName
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Device evidence uses only synthetic form state, without invoking the authentication route. */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class DesignVerificationTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val evidenceEnabled get() = InstrumentationRegistry.getArguments()
        .getString("designEvidence", "false").toBoolean()
    private val evidenceDirectory get() = File(
        instrumentation.targetContext.getExternalFilesDir(null), "design-verification")

    @get:Rule(order = 2) val testName = TestName()
    private val frameDurations = mutableListOf<Long>()
    private var metricsDroppedByCollector = 0L
    private lateinit var frameThread: HandlerThread
    private lateinit var frameWindow: Window
    private lateinit var frameHandler: Handler
    private val frameListener = Window.OnFrameMetricsAvailableListener { _, metrics, dropped ->
        val duration = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
        synchronized(frameDurations) {
            if (duration >= 0L) frameDurations.add(duration)
            metricsDroppedByCollector += dropped
        }
    }

    @Before fun resetFakeAndObserveFrames() {
        FakeAuthRepository.reset()
        frameThread = HandlerThread("design-frame-observer").apply { start() }
        frameHandler = Handler(frameThread.looper)
        instrumentation.runOnMainSync {
            frameWindow = compose.activity.window
            frameWindow.addOnFrameMetricsAvailableListener(frameListener, frameHandler)
        }
    }

    @After fun stopObservingFrames() {
        if (!::frameWindow.isInitialized) return
        try {
            instrumentation.runOnMainSync {
                frameWindow.removeOnFrameMetricsAvailableListener(frameListener)
            }
            // Drain already delivered callbacks without changing the device's global settings.
            val drained = CountDownLatch(1)
            frameHandler.post { drained.countDown() }
            val complete = drained.await(2, TimeUnit.SECONDS)
            val durations = synchronized(frameDurations) { frameDurations.sorted() }
            if (durations.isNotEmpty()) {
                fun percentile(fraction: Double): Double =
                    durations[(kotlin.math.ceil(durations.size * fraction).toInt() - 1)
                        .coerceIn(0, durations.lastIndex)] / 1_000_000.0
                record("frame-metrics,${testName.methodName},count=${durations.size},p50ms=${percentile(0.50)},p95ms=${percentile(0.95)},maxms=${durations.last() / 1_000_000.0},collectorDropped=$metricsDroppedByCollector,drained=$complete")
            } else record("frame-metrics,${testName.methodName},count=0,no-rendering-conclusion")
        } finally {
            frameThread.quitSafely()
            frameThread.join(2_000)
        }
    }

    @Test fun capturesBothScreensAcrossBrandsModesAndGlassTreatments() {
        for (brand in BrandId.entries) for (dark in listOf(false, true)) {
            for (treatment in GlassTreatment.entries) {
                val variant = "${brand.name.lowercase()}-${if (dark) "dark" else "light"}-${treatment.name.lowercase()}"
                val started = SystemClock.elapsedRealtime()
                render(brand, dark, treatment, home = true)
                compose.onNodeWithContentDescription(brandName(brand)).assertIsDisplayed()
                compose.onNodeWithText("Home").assertIsDisplayed()
                    .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
                inspectTextContrast("Home", "$variant-home", minimum = 3.0)
                capture("$variant-home")
                record("render-diagnostic,$variant-home,${SystemClock.elapsedRealtime() - started},ms-including-test-synchronization")

                render(brand, dark, treatment, error = true)
                compose.onNodeWithContentDescription(brandName(brand)).assertIsDisplayed()
                compose.onNodeWithTag("login_submit").performScrollTo().assertIsDisplayed()
                    .assertHasClickAction()
                    .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                compose.onNodeWithTag("login_password")
                    .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
                for (tag in listOf("login_username", "login_password", "login_submit")) {
                    val bounds = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
                    val density = compose.activity.resources.displayMetrics.density
                    assertTrue("$variant/$tag touch height >=48dp", bounds.height / density >= 48f)
                }
                inspectTextContrast("No se pudo guardar el acceso. Inténtalo de nuevo.",
                    "$variant-login-error", minimum = 4.5)
                inspectTextContrast("Entrar", "$variant-login-action", minimum = 4.5)
                capture("$variant-login-error")
            }
        }
    }

    @Test fun capturesNormalFocusedAndDisabledLoadingStates() {
        for (brand in BrandId.entries) for (dark in listOf(false, true)) {
            val variant = "${brand.name.lowercase()}-${if (dark) "dark" else "light"}"
            render(brand, dark)
            capture("$variant-login-normal")
            compose.onNodeWithTag("login_username").performClick()
            compose.waitForIdle()
            capture("$variant-login-focused")
            hideKeyboard()
            render(brand, dark, loading = true)
            compose.onNodeWithTag("login_loading").assertIsDisplayed()
            capture("$variant-login-loading")
        }
    }

    @Test fun realKeyboardKeepsSubmitReachable() {
        try {
            render(BrandId.TSOFT, false)
            compose.onNodeWithTag("login_password").performClick()
            compose.waitUntil(timeoutMillis = 10_000) {
                var visible = false
                instrumentation.runOnMainSync {
                    visible = ViewCompat.getRootWindowInsets(compose.activity.window.decorView)
                        ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                }
                visible
            }
            compose.onNodeWithTag("login_submit").performScrollTo().assertIsDisplayed()
            record("keyboard,visible,true,real-window-insets")
            capture("tsoft-light-login-real-keyboard", wholeDisplay = true)
        } finally { hideKeyboard() }
    }

    @Test fun realLandscapeAndLargeTextKeepScreensReachable() {
        val original = compose.activity.requestedOrientation
        try {
            compose.runOnIdle { compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
            compose.waitUntil(timeoutMillis = 10_000) {
                compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            }
            for (home in listOf(false, true)) {
                render(BrandId.AURORA, true, GlassTreatment.Opaque, home = home, fontScale = 2f)
                if (home) compose.onNodeWithText("Home").performScrollTo().assertIsDisplayed()
                else compose.onNodeWithTag("login_submit").performScrollTo().assertIsDisplayed()
                val metrics = compose.activity.resources.configuration
                record("window,${if (home) "home" else "login"},${metrics.screenWidthDp}x${metrics.screenHeightDp},dp-real-landscape-font2x-local")
                capture("aurora-dark-opaque-${if (home) "home" else "login"}-real-landscape-font2x")
                compose.onNodeWithContentDescription("Aurora Demo").performScrollTo().assertIsDisplayed()
                capture("aurora-dark-opaque-${if (home) "home" else "login"}-real-landscape-font2x-logo")
            }
        } finally {
            instrumentation.runOnMainSync { compose.activity.requestedOrientation = original }
        }
    }

    private fun render(
        brand: BrandId,
        dark: Boolean,
        treatment: GlassTreatment = GlassTreatment.Standard,
        home: Boolean = false,
        error: Boolean = false,
        loading: Boolean = false,
        fontScale: Float? = null,
    ) {
        compose.activity.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale ?: density.fontScale)) {
                NativeAuthTheme(identity = BrandRegistry.resolve(brand), dark = dark, glassTreatment = treatment) {
                    if (home) HomeRoute()
                    else {
                        val state = androidx.compose.runtime.remember(brand, dark, treatment, error, loading) {
                            mutableStateOf(LoginUiState(error = if (error) LoginError.Storage else null, isLoading = loading))
                        }
                        LoginScreen(state.value,
                            { state.value = state.value.copy(usernameOrEmail = it) },
                            { state.value = state.value.copy(password = it) }, {}, {})
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    /** Local estimate from rendered background immediately above/below the text bounds.
     * Sampling outside the glyphs avoids solid glyph pixels dominating a gradient histogram.
     * This is not a whole-screen audit or a certification of accessibility.
     */
    private fun inspectTextContrast(text: String, label: String, minimum: Double) {
        val node = compose.onNodeWithText(text, useUnmergedTree = true)
        val layouts = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val foreground = layouts.single().layoutInput.style.color
        assertTrue("$label resolved text color", foreground != Color.Unspecified)
        val bounds = node.fetchSemanticsNode().boundsInRoot
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val samples = mutableSetOf<Int>()
        val rows = listOf((bounds.top.toInt() - 2).coerceIn(0, bitmap.height - 1),
            (bounds.bottom.toInt() + 2).coerceIn(0, bitmap.height - 1))
        for (y in rows) {
            for (x in bounds.left.toInt().coerceAtLeast(0) until bounds.right.toInt().coerceAtMost(bitmap.width)) {
                samples.add(bitmap.getPixel(x, y))
            }
        }
        assertTrue("$label text has visible sampled area", samples.isNotEmpty())
        fun contrast(pixel: Int): Double {
            val background = Color(pixel)
            val first = foreground.compositeOver(background).luminance().toDouble()
            val second = background.luminance().toDouble()
            return (maxOf(first, second) + 0.05) / (minOf(first, second) + 0.05)
        }
        val worstBackground = samples.minBy { contrast(it) }
        val ratio = contrast(worstBackground)
        record("contrast,$label,$ratio,adjacent-background-local-estimate,foreground=${Integer.toHexString(foreground.toArgb())},background=${Integer.toHexString(worstBackground)},bounds=$bounds")
        // Keep diagnostic evidence even when the assertion fails.
        capture("$label-contrast-sample")
        assertTrue("$label contrast $ratio >= $minimum", ratio >= minimum)
    }

    private fun capture(name: String, wholeDisplay: Boolean = false) {
        if (!evidenceEnabled) return
        evidenceDirectory.mkdirs()
        val bitmap = if (wholeDisplay) requireNotNull(instrumentation.uiAutomation.takeScreenshot())
            else compose.onRoot().captureToImage().asAndroidBitmap()
        File(evidenceDirectory, "$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun record(line: String) {
        android.util.Log.i("DesignVerification", line)
        if (evidenceEnabled) {
            evidenceDirectory.mkdirs()
            File(evidenceDirectory, "measurements.csv").appendText("$line\n")
        }
    }

    private fun hideKeyboard() {
        instrumentation.runOnMainSync {
            val activity = compose.activity
            (activity.getSystemService(InputMethodManager::class.java))
                .hideSoftInputFromWindow(activity.window.decorView.windowToken, 0)
        }
        compose.waitForIdle()
    }

    private fun brandName(brand: BrandId): String = if (brand == BrandId.TSOFT) "TSOFT" else "Aurora Demo"
}
