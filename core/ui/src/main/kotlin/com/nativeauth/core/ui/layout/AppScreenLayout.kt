package com.nativeauth.core.ui.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.nativeauth.core.ui.components.BrandBackdrop
import com.nativeauth.core.ui.components.BrandLogo
import com.nativeauth.core.ui.components.GlassSurface
import com.nativeauth.core.ui.theme.NativeDesignSystem

@Composable
fun AppScreenLayout(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val design = NativeDesignSystem.current
    BrandBackdrop(modifier) {
        ResponsiveLayout(Modifier.fillMaxSize().safeDrawingPadding()) { layout ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(layout.outerMargin), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.widthIn(max = layout.contentMaxWidth).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(layout.mainSpacing)) {
                    GlassSurface(Modifier.fillMaxWidth().testTag("app_header"),
                        radius = design.dimensions.headerRadius) {
                        Column(Modifier.fillMaxWidth().heightIn(min = design.dimensions.headerMinHeight)
                            .padding(design.spacing.large), verticalArrangement = Arrangement.Center) {
                            BrandLogo(compact = true)
                        }
                    }
                    Text(title, color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.semantics { heading() })
                    content()
                }
            }
        }
    }
}
