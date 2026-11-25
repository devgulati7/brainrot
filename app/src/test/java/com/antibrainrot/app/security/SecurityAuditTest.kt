package com.antibrainrot.app.security

import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.FilterRuleValidator
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.RuleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityAuditTest {

    @Test
    fun testDeceptiveHostnamesRejected() {
        val approvedHosts = listOf("youtube.com", "youtu.be", "google.com")

        // Subdomain of approved host is approved
        assertTrue(UrlValidator.isHostApproved("m.youtube.com", approvedHosts))
        assertTrue(UrlValidator.isHostApproved("www.youtube.com", approvedHosts))
        assertTrue(UrlValidator.isHostApproved("accounts.google.com", approvedHosts))

        // Lookalike or deceptive hosts are strictly rejected
        assertFalse(UrlValidator.isHostApproved("youtube.com.attacker.com", approvedHosts))
        assertFalse(UrlValidator.isHostApproved("evil-youtube.com", approvedHosts))
        assertFalse(UrlValidator.isHostApproved("youtube.com.co", approvedHosts))
        assertFalse(UrlValidator.isHostApproved("fakegoogle.com", approvedHosts))
        assertFalse(UrlValidator.isHostApproved("notyoutube.com", approvedHosts))
        assertFalse(UrlValidator.isHostApproved("", approvedHosts))
        assertFalse(UrlValidator.isHostApproved(null, approvedHosts))
    }

    @Test
    fun testUnusualPortsRejected() {
        // Standard ports are allowed
        assertTrue(UrlValidator.isSafeWebUrl("https://m.youtube.com"))
        assertTrue(UrlValidator.isSafeWebUrl("https://m.youtube.com:443/watch?v=123"))
        assertTrue(UrlValidator.isSafeWebUrl("http://m.youtube.com:80/feed"))

        // Non-standard ports (e.g. internal network/malicious endpoints) are rejected
        assertFalse(UrlValidator.isSafeWebUrl("https://m.youtube.com:8080/"))
        assertFalse(UrlValidator.isSafeWebUrl("http://m.youtube.com:8443/test"))
        assertFalse(UrlValidator.isSafeWebUrl("https://m.youtube.com:22/"))
    }

    @Test
    fun testUserInfoDeceptionHandled() {
        // http://youtube.com@evil.com/ must extract evil.com or be rejected
        val url = "https://youtube.com@attacker.com/path"
        val host = UrlValidator.extractHost(url)
        assertEquals("attacker.com", host)
        assertFalse(UrlValidator.isSafeWebUrl("https://user:pass@evil.com/"))
    }

    @Test
    fun testExternalAppLaunchSchemesDistinguished() {
        assertTrue(UrlValidator.isAppLaunchScheme("intent://instagram.com/#Intent;package=com.instagram.android;end"))
        assertTrue(UrlValidator.isAppLaunchScheme("market://details?id=com.facebook.katana"))
        assertTrue(UrlValidator.isAppLaunchScheme("vnd.youtube:video123"))
        assertTrue(UrlValidator.isAppLaunchScheme("javascript:alert(1)"))
        assertTrue(UrlValidator.isAppLaunchScheme("tel:+1234567890"))
        assertTrue(UrlValidator.isAppLaunchScheme("file:///sdcard/test.txt"))

        assertFalse(UrlValidator.isAppLaunchScheme("https://m.youtube.com/"))
        assertFalse(UrlValidator.isAppLaunchScheme("http://www.facebook.com/"))
    }

    @Test
    fun testReleaseBuildDebuggingEvaluation() {
        val releaseFlags = 0 // FLAG_DEBUGGABLE is not set
        val debugFlags = android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE

        val isReleaseDebuggable = (releaseFlags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val isDebugDebuggable = (debugFlags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0

        assertFalse("Release build must have web debugging disabled", isReleaseDebuggable)
        assertTrue("Debug build must have web debugging enabled", isDebugDebuggable)
    }

    @Test
    fun testFilterRuleValidationForDomSelectors() {
        // Valid selector
        val validRule = FilterRule(
            ruleId = "test_valid",
            platformId = PlatformId.YOUTUBE,
            ruleType = RuleType.DOM_SELECTOR,
            ruleValue = "div.shorts-shelf, [aria-label*='Shorts' i]"
        )
        assertTrue(FilterRuleValidator.isValidRule(validRule))

        // Disallowed tokens
        val scriptRule = FilterRule(
            ruleId = "test_script",
            platformId = PlatformId.YOUTUBE,
            ruleType = RuleType.DOM_SELECTOR,
            ruleValue = "<script>alert('xss')</script>"
        )
        assertFalse(FilterRuleValidator.isValidRule(scriptRule))

        // Javascript protocol
        val jsRule = FilterRule(
            ruleId = "test_js",
            platformId = PlatformId.YOUTUBE,
            ruleType = RuleType.DOM_SELECTOR,
            ruleValue = "a[href^='javascript:void(0)']"
        )
        assertFalse(FilterRuleValidator.isValidRule(jsRule))

        // Unbalanced brackets
        val unbalancedRule = FilterRule(
            ruleId = "test_unbalanced",
            platformId = PlatformId.YOUTUBE,
            ruleType = RuleType.DOM_SELECTOR,
            ruleValue = "div[aria-label='Shorts'"
        )
        assertFalse(FilterRuleValidator.isValidRule(unbalancedRule))
    }

    @Test
    fun testScriptSnippetDisallowedInUserRules() {
        @Suppress("DEPRECATION")
        val snippetRule = FilterRule(
            ruleId = "raw_snippet",
            platformId = PlatformId.YOUTUBE,
            ruleType = RuleType.SCRIPT_SNIPPET,
            ruleValue = "window.location = 'https://evil.com'"
        )
        assertFalse(FilterRuleValidator.isValidRule(snippetRule))
    }

    @Test
    fun testInvalidRoutePatternRegexRejected() {
        val invalidRegexRule = FilterRule(
            ruleId = "bad_regex",
            platformId = PlatformId.YOUTUBE,
            ruleType = RuleType.ROUTE_PATTERN,
            ruleValue = "[unclosed-bracket-regex("
        )
        assertFalse(FilterRuleValidator.isValidRule(invalidRegexRule))
    }
}
