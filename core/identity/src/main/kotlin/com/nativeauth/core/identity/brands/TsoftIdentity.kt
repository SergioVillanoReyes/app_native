package com.nativeauth.core.identity.brands

import com.nativeauth.core.identity.BrandId
import com.nativeauth.core.identity.BrandIdentity
import com.nativeauth.core.identity.R
import com.nativeauth.core.identity.createPalette

internal val tsoftIdentity: BrandIdentity = BrandIdentity(
    id = BrandId.TSOFT,
    nameResource = R.string.tsoft_name,
    logoResource = R.drawable.tsoft_logo,
    light = createPalette(
        primary = 0xFFB42335.toInt(),
        onPrimary = 0xFFFFFFFF.toInt(),
        primaryContainer = 0xFFFFDADF.toInt(),
        onPrimaryContainer = 0xFF40000B.toInt(),
        secondary = 0xFF5B5268.toInt(),
        background = 0xFFFFF8F7.toInt(),
        surface = 0xFFFFFBFF.toInt(),
        text = 0xFF24191D.toInt(),
        outline = 0xFF837378.toInt(),
        inverseSurface = 0xFF211B1E.toInt(), inverseText = 0xFFF1DFE4.toInt(),
        inversePrimary = 0xFFFFB2BC.toInt(), dark = false,
    ),
    dark = createPalette(
        primary = 0xFFFFB2BC.toInt(),
        onPrimary = 0xFF680014.toInt(),
        primaryContainer = 0xFF8E1029.toInt(),
        onPrimaryContainer = 0xFFFFDADF.toInt(),
        secondary = 0xFFCEC1DE.toInt(),
        background = 0xFF151113.toInt(),
        surface = 0xFF211B1E.toInt(),
        text = 0xFFF1DFE4.toInt(),
        outline = 0xFFA18C93.toInt(),
        inverseSurface = 0xFFFFFBFF.toInt(), inverseText = 0xFF24191D.toInt(),
        inversePrimary = 0xFFB42335.toInt(), dark = true,
    ),
)
