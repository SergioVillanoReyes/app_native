package com.nativeauth.core.identity.brands

import com.nativeauth.core.identity.BrandId
import com.nativeauth.core.identity.BrandIdentity
import com.nativeauth.core.identity.R
import com.nativeauth.core.identity.createPalette

internal val auroraIdentity: BrandIdentity = BrandIdentity(
    id = BrandId.AURORA,
    nameResource = R.string.aurora_name,
    logoResource = R.drawable.aurora_logo,
    light = createPalette(
        primary = 0xFF006B62.toInt(),
        onPrimary = 0xFFFFFFFF.toInt(),
        primaryContainer = 0xFF9EF2E2.toInt(),
        onPrimaryContainer = 0xFF00201C.toInt(),
        secondary = 0xFF4B607B.toInt(),
        background = 0xFFF4FBF8.toInt(),
        surface = 0xFFFAFDFB.toInt(),
        text = 0xFF14211D.toInt(),
        outline = 0xFF6D7973.toInt(),
        inverseSurface = 0xFF19211F.toInt(), inverseText = 0xFFDFE5DF.toInt(),
        inversePrimary = 0xFF7CDBCB.toInt(), dark = false,
    ),
    dark = createPalette(
        primary = 0xFF7CDBCB.toInt(),
        onPrimary = 0xFF003730.toInt(),
        primaryContainer = 0xFF005047.toInt(),
        onPrimaryContainer = 0xFF9EF2E2.toInt(),
        secondary = 0xFFB3C8E8.toInt(),
        background = 0xFF0D1513.toInt(),
        surface = 0xFF19211F.toInt(),
        text = 0xFFDFE5DF.toInt(),
        outline = 0xFF8D9993.toInt(),
        inverseSurface = 0xFFFAFDFB.toInt(), inverseText = 0xFF14211D.toInt(),
        inversePrimary = 0xFF006B62.toInt(), dark = true,
    ),
)
