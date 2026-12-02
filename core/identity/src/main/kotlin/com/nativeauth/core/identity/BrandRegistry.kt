package com.nativeauth.core.identity

import com.nativeauth.core.identity.brands.auroraIdentity
import com.nativeauth.core.identity.brands.tsoftIdentity

object BrandRegistry {
    fun resolve(id: BrandId): BrandIdentity = when (id) {
        BrandId.TSOFT -> tsoftIdentity
        BrandId.AURORA -> auroraIdentity
    }
}
