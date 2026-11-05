package com.antibrainrot.app.domain

import com.antibrainrot.app.domain.model.PlatformCatalog
import com.antibrainrot.app.domain.model.PlatformId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformCatalogTest {

    @Test
    fun testAllPlatformsDefinedInCatalog() {
        val platforms = PlatformCatalog.getAllPlatforms()
        assertEquals(5, platforms.size)

        for (id in PlatformId.values()) {
            val meta = PlatformCatalog.get(id)
            assertNotNull("Platform $id must have metadata", meta)
            assertTrue("Platform must have non-blank name", meta.displayName.isNotBlank())
            assertTrue("Platform must have non-blank start URL", meta.startUrl.startsWith("https://"))
            assertTrue("Platform must have primary package", meta.packageName.isNotBlank())
            assertTrue("Platform must have approved hosts", meta.approvedHosts.isNotEmpty())
        }
    }

    @Test
    fun testIdentifyPrimaryPackages() {
        assertEquals(PlatformId.YOUTUBE, PlatformCatalog.findPlatformByPackage("com.google.android.youtube"))
        assertEquals(PlatformId.INSTAGRAM, PlatformCatalog.findPlatformByPackage("com.instagram.android"))
        assertEquals(PlatformId.FACEBOOK, PlatformCatalog.findPlatformByPackage("com.facebook.katana"))
        assertEquals(PlatformId.SNAPCHAT, PlatformCatalog.findPlatformByPackage("com.snapchat.android"))
        assertEquals(PlatformId.TIKTOK, PlatformCatalog.findPlatformByPackage("com.zhiliaoapp.musically"))
    }

    @Test
    fun testIdentifyAlternateAndLitePackages() {
        // YouTube Go / Mango
        assertEquals(PlatformId.YOUTUBE, PlatformCatalog.findPlatformByPackage("com.google.android.apps.youtube.mango"))
        // Instagram Lite
        assertEquals(PlatformId.INSTAGRAM, PlatformCatalog.findPlatformByPackage("com.instagram.lite"))
        // Facebook Lite & Wakizashi
        assertEquals(PlatformId.FACEBOOK, PlatformCatalog.findPlatformByPackage("com.facebook.lite"))
        assertEquals(PlatformId.FACEBOOK, PlatformCatalog.findPlatformByPackage("com.facebook.wakizashi"))
        // TikTok Regional / Lite
        assertEquals(PlatformId.TIKTOK, PlatformCatalog.findPlatformByPackage("com.ss.android.ugc.trill"))
        assertEquals(PlatformId.TIKTOK, PlatformCatalog.findPlatformByPackage("com.zhiliaoapp.musically.go"))
    }

    @Test
    fun testUnknownPackagesReturnNull() {
        assertNull(PlatformCatalog.findPlatformByPackage(null))
        assertNull(PlatformCatalog.findPlatformByPackage(""))
        assertNull(PlatformCatalog.findPlatformByPackage("   "))
        assertNull(PlatformCatalog.findPlatformByPackage("com.android.chrome"))
        assertNull(PlatformCatalog.findPlatformByPackage("com.spotify.music"))
    }
}
