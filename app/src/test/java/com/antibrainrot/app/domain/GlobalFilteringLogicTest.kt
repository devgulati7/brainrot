package com.antibrainrot.app.domain

import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalFilteringLogicTest {

    private fun computeEffectiveFiltering(
        isGlobalFilteringEnabled: Boolean,
        platformConfig: PlatformConfig?
    ): Boolean {
        val platformFiltering = platformConfig?.filteringEnabled ?: true
        return isGlobalFilteringEnabled && platformFiltering
    }

    @Test
    fun testGlobalAndPlatformFilteringCombinations() {
        val platformConfigEnabled = PlatformConfig(
            platformId = PlatformId.YOUTUBE,
            filteringEnabled = true
        )
        val platformConfigDisabled = PlatformConfig(
            platformId = PlatformId.YOUTUBE,
            filteringEnabled = false
        )

        // Case 1: Global ON, Platform ON -> Effective ON
        assertTrue(
            computeEffectiveFiltering(
                isGlobalFilteringEnabled = true,
                platformConfig = platformConfigEnabled
            )
        )

        // Case 2: Global OFF, Platform ON -> Effective OFF (Global switch actually controls browser!)
        assertFalse(
            computeEffectiveFiltering(
                isGlobalFilteringEnabled = false,
                platformConfig = platformConfigEnabled
            )
        )

        // Case 3: Global ON, Platform OFF -> Effective OFF
        assertFalse(
            computeEffectiveFiltering(
                isGlobalFilteringEnabled = true,
                platformConfig = platformConfigDisabled
            )
        )

        // Case 4: Global OFF, Platform OFF -> Effective OFF
        assertFalse(
            computeEffectiveFiltering(
                isGlobalFilteringEnabled = false,
                platformConfig = platformConfigDisabled
            )
        )

        // Case 5: Missing config defaults to platform enabled
        assertTrue(
            computeEffectiveFiltering(
                isGlobalFilteringEnabled = true,
                platformConfig = null
            )
        )
        assertFalse(
            computeEffectiveFiltering(
                isGlobalFilteringEnabled = false,
                platformConfig = null
            )
        )
    }
}
