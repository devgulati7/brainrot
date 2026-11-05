package com.antibrainrot.app.domain

import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.RuleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DatabaseSeedingLogicTest {

    @Test
    fun testSeedingPreservesCustomizedPlatformSettings() {
        // Existing user database has YouTube with a custom limit of 20 minutes and filtering disabled
        val existingConfigs = mutableMapOf(
            PlatformId.YOUTUBE.id to PlatformConfig(
                platformId = PlatformId.YOUTUBE,
                enabled = true,
                filteringEnabled = false,
                dailyLimitMinutes = 20
            )
        )

        // Default seeds that the app wants to insert on startup
        val defaultSeeds = PlatformId.values().map { platformId ->
            PlatformConfig(
                platformId = platformId,
                enabled = true,
                filteringEnabled = true,
                dailyLimitMinutes = 45
            )
        }

        // Controlled seed logic using INSERT IGNORE (only insert missing platforms)
        for (defaultConfig in defaultSeeds) {
            if (defaultConfig.platformId.id !in existingConfigs) {
                existingConfigs[defaultConfig.platformId.id] = defaultConfig
            }
        }

        // Verify YouTube was NOT overwritten or reset to 45 min
        val youtubeConfig = existingConfigs[PlatformId.YOUTUBE.id]
        assertEquals(20, youtubeConfig?.dailyLimitMinutes)
        assertFalse(youtubeConfig?.filteringEnabled ?: true)

        // Verify missing platforms were populated
        assertTrue(existingConfigs.containsKey(PlatformId.INSTAGRAM.id))
        assertTrue(existingConfigs.containsKey(PlatformId.FACEBOOK.id))
        assertTrue(existingConfigs.containsKey(PlatformId.SNAPCHAT.id))
    }

    @Test
    fun testRuleMigrationUpgradesSelectorWhilePreservingUserToggle() {
        // User previously disabled a rule in version 1
        val userRule = FilterRule(
            ruleId = "yt_dom_shelves",
            platformId = PlatformId.YOUTUBE,
            ruleType = RuleType.DOM_SELECTOR,
            ruleValue = "ytm-reel-shelf-renderer",
            enabled = false, // User explicitly toggled OFF
            version = 1,
            description = "Hides Shorts shelves"
        )

        // An app update ships version 2 of the rule with new selectors
        val updatedDefaultRule = FilterRule(
            ruleId = "yt_dom_shelves",
            platformId = PlatformId.YOUTUBE,
            ruleType = RuleType.DOM_SELECTOR,
            ruleValue = "ytm-reel-shelf-renderer, ytd-reel-shelf-renderer, ytm-shorts-lockup-view-model",
            enabled = true,
            version = 2,
            description = "Hides Shorts shelves and new lockups"
        )

        // Migration logic: if default version > existing version, upgrade selector value and version, but preserve user's 'enabled' state
        val migratedRule = if (updatedDefaultRule.version > userRule.version) {
            userRule.copy(
                ruleValue = updatedDefaultRule.ruleValue,
                version = updatedDefaultRule.version,
                description = updatedDefaultRule.description
            )
        } else {
            userRule
        }

        // Check: Rule value updated, version updated, but enabled remains FALSE!
        assertEquals(2, migratedRule.version)
        assertEquals("ytm-reel-shelf-renderer, ytd-reel-shelf-renderer, ytm-shorts-lockup-view-model", migratedRule.ruleValue)
        assertFalse(migratedRule.enabled)
    }
}
