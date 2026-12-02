package com.nativeauth.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import com.nativeauth.core.common.error.AppError
import com.nativeauth.core.ui.components.BrandBackdrop
import com.nativeauth.core.ui.components.ErrorContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nativeauth.core.identity.BrandId
import com.nativeauth.core.identity.BrandRegistry
import com.nativeauth.core.ui.layout.AppScreenLayout
import com.nativeauth.core.ui.theme.GlassTreatment
import com.nativeauth.core.ui.theme.NativeAuthTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DesignSystemTest {
    @get:Rule val compose = createComposeRule()

    @Test fun themeSelectsEveryBrandAndModeWithoutChangingGlobalConfiguration() {
        val brand = mutableStateOf(BrandId.TSOFT)
        val dark = mutableStateOf(false)
        var actual = Color.Unspecified
        compose.setContent {
            NativeAuthTheme(identity = BrandRegistry.resolve(brand.value), dark = dark.value) {
                val primary = MaterialTheme.colorScheme.primary
                SideEffect { actual = primary }
                AppScreenLayout("Home") { }
            }
        }
        for (id in BrandId.entries) for (isDark in listOf(false, true)) {
            compose.runOnIdle { brand.value = id; dark.value = isDark }
            compose.waitForIdle()
            val identity = BrandRegistry.resolve(id)
            compose.runOnIdle {
                assertEquals(Color(if (isDark) identity.dark.primary else identity.light.primary), actual)
            }
            compose.onNodeWithContentDescription(if (id == BrandId.TSOFT) "TSOFT" else "Aurora Demo")
                .assertIsDisplayed()
            compose.onAllNodesWithText("Home").assertCountEquals(1)
        }
    }

    @Test fun opaqueLayoutKeepsHeaderAndSingleTitleAcrossWindowSizes() {
        val width = mutableStateOf(360)
        val height = mutableStateOf(640)
        compose.setContent {
            NativeAuthTheme(glassTreatment = GlassTreatment.Opaque) {
                Box(Modifier.requiredSize(width.value.dp, height.value.dp)) {
                    AppScreenLayout("Home") { }
                }
            }
        }
        for ((w, h) in listOf(360 to 640, 720 to 900, 1000 to 700, 640 to 360)) {
            compose.runOnIdle { width.value = w; height.value = h }
            compose.waitForIdle()
            compose.onNodeWithTag("app_header").assertExists()
            compose.onNodeWithText("Home").assertExists()
            compose.onAllNodesWithText("Home").assertCountEquals(1)
        }
    }

    @Test fun darkErrorContentUsesSemanticTextColor() {
        val identity = BrandRegistry.resolve(BrandId.TSOFT)
        compose.setContent {
            NativeAuthTheme(identity = identity, dark = true) {
                BrandBackdrop { ErrorContent(AppError.NetworkUnavailable, {}) }
            }
        }
        val textLayouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("No se pudo conectar. Comprueba tu conexión.")
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { action ->
                action(textLayouts)
            }
        assertEquals("Error text must use the active dark identity, not default black",
            Color(identity.dark.onBackground), textLayouts.single().layoutInput.style.color)
    }

    @Test fun largeTextCompactHeightKeepsScreenTitleReachable() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                NativeAuthTheme(identity = BrandRegistry.resolve(BrandId.AURORA), dark = true) {
                    Box(Modifier.requiredSize(320.dp, 240.dp)) {
                        AppScreenLayout("Home") { }
                    }
                }
            }
        }
        compose.onNodeWithText("Home").performScrollTo().assertIsDisplayed()
    }

}
