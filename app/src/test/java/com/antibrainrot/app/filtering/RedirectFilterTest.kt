package com.antibrainrot.app.filtering

import com.antibrainrot.app.domain.model.PlatformId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RedirectFilterTest {

    private lateinit var filterEngine: FilterEngine

    @Before
    fun setup() {
        filterEngine = FilterEngine()
    }

    @Test
    fun testInternalBlockedRouteRedirect() {
        val internalRedirectUrl = "https://antibrainrot.local/blocked?platform=youtube&url=https%3A%2F%2Fm.youtube.com%2Fshorts%2F123"
        val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, internalRedirectUrl, filteringEnabled = true)

        assertTrue(result is FilterResult.BlockedRoute)
        val blocked = result as FilterResult.BlockedRoute
        assertEquals("YouTube Shorts", blocked.feedName)
        assertEquals("https://m.youtube.com", blocked.fallbackUrl)
    }

    @Test
    fun testPercentEncodedRoutesBlocked() {
        // %73 is 's' in URL encoding -> /shorts/
        val encodedShortsUrl = "https://m.youtube.com/%73horts/video123"
        val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, encodedShortsUrl, filteringEnabled = true)

        assertTrue("Percent-encoded route must be decoded and blocked", result is FilterResult.BlockedRoute)
    }

    @Test
    fun testUppercaseRouteFormsBlocked() {
        val uppercaseShortsUrl = "https://m.youtube.com/SHORTS/VIDEO123"
        val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, uppercaseShortsUrl, filteringEnabled = true)

        assertTrue("Uppercase route must be blocked case-insensitively", result is FilterResult.BlockedRoute)

        val uppercaseReelsUrl = "https://www.instagram.com/REELS/trending"
        val igResult = filterEngine.evaluateNavigation(PlatformId.INSTAGRAM, uppercaseReelsUrl, filteringEnabled = true)
        assertTrue(igResult is FilterResult.BlockedRoute)
    }

    @Test
    fun testCrossDomainRedirectToUnapprovedDomainBlocked() {
        val redirectTarget = "https://malicious-redirect-target.example.org/tracker"
        val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, redirectTarget, filteringEnabled = true)

        assertTrue(result is FilterResult.UnapprovedDomain)
    }

    @Test
    fun testExternalAppLaunchSchemeRedirectBlocked() {
        val intentRedirect = "intent://instagram.com/#Intent;package=com.instagram.android;scheme=https;end"
        val result = filterEngine.evaluateNavigation(PlatformId.INSTAGRAM, intentRedirect, filteringEnabled = true)

        assertTrue(result is FilterResult.ExternalIntent)
    }

    @Test
    fun testSafeExternalWebUrlDistinguishedFromAppScheme() {
        val safeExternal = "https://en.wikipedia.org/wiki/Kotlin"
        val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, safeExternal, filteringEnabled = true)

        // It is an unapproved domain, but a safe web URL (so external browser handoff can be offered)
        assertTrue(result is FilterResult.UnapprovedDomain)
    }
}
