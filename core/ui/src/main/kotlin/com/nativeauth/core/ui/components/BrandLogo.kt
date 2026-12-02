package com.nativeauth.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nativeauth.core.identity.BrandId
import com.nativeauth.core.ui.theme.NativeDesignSystem

@Composable
fun BrandLogo(modifier: Modifier = Modifier, compact: Boolean = false) {
    val identity = NativeDesignSystem.current.identity
    val name = stringResource(identity.nameResource)
    Row(modifier.background(Color.White, RoundedCornerShape(16.dp))
        .padding(horizontal = 16.dp, vertical = 12.dp)
        .testTag("brand_logo").semantics(mergeDescendants = true) { contentDescription = name },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(painterResource(identity.logoResource), contentDescription = null,
            modifier = if (identity.id == BrandId.AURORA) Modifier.size(if (compact) 28.dp else 40.dp)
            else Modifier.widthIn(max = if (compact) 112.dp else 160.dp)
                .heightIn(max = if (compact) 28.dp else 40.dp),
            contentScale = ContentScale.Fit)
        if (identity.id == BrandId.AURORA) Text(name, color = Color(identity.light.onSurface))
    }
}
