package com.antibrainrot.app.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlValidatorTest {

    @Test
    fun testIsSafeWebUrl() {
        assertTrue(UrlValidator.isSafeWebUrl("https://m.youtube.com"))
        assertTrue(UrlValidator.isSafeWebUrl("http://www.instagram.com"))
        assertTrue(UrlValidator.isSafeWebUrl("https://facebook.com/path?param=1"))

        assertFalse(UrlValidator.isSafeWebUrl("javascript:alert(1)"))
        assertFalse(UrlValidator.isSafeWebUrl("file:///data/data/com.antibrainrot.app/databases"))
        assertFalse(UrlValidator.isSafeWebUrl("intent://#Intent;package=com.instagram.android;end"))
        assertFalse(UrlValidator.isSafeWebUrl("content://media/external/images"))
        assertFalse(UrlValidator.isSafeWebUrl(""))
        assertFalse(UrlValidator.isSafeWebUrl(null))
    }

    @Test
    fun testIsIntentOrMarketUrl() {
        assertTrue(UrlValidator.isIntentOrMarketUrl("intent://instagram.com/reels#Intent"))
        assertTrue(UrlValidator.isIntentOrMarketUrl("market://details?id=com.instagram.android"))
        assertTrue(UrlValidator.isIntentOrMarketUrl("vnd.youtube:video123"))
        assertTrue(UrlValidator.isIntentOrMarketUrl("instagram://user?username=test"))
        assertTrue(UrlValidator.isIntentOrMarketUrl("fb://page/123"))
        assertTrue(UrlValidator.isIntentOrMarketUrl("snapchat://add/friend"))

        assertFalse(UrlValidator.isIntentOrMarketUrl("https://m.youtube.com"))
        assertFalse(UrlValidator.isIntentOrMarketUrl("https://www.instagram.com"))
    }
}
