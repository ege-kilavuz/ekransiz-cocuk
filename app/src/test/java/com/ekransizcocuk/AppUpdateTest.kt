package com.ekransizcocuk

import com.ekransizcocuk.data.AppUpdate
import com.ekransizcocuk.data.UpdateDownloader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AppUpdateTest {

    private val sha = "a".repeat(64)

    private fun releaseJson(
        tag: String = "v4.18",
        draft: Boolean = false,
        prerelease: Boolean = false,
        withApk: Boolean = true,
        digest: String? = "sha256:$sha",
        body: String = "## EkransızÇocuk 4.18\n\n- **Sürüm:** `4.18` (versionCode 19)\n- **SHA-256:** `$sha`"
    ): String {
        val digestField = digest?.let { ""","digest":"$it"""" } ?: ""
        val apk = if (withApk) {
            """,{"name":"ekransizcocuk-4.18.apk","browser_download_url":"https://github.com/ege-kilavuz/ekransiz-cocuk/releases/download/v4.18/ekransizcocuk-4.18.apk","size":23522149$digestField}"""
        } else {
            """,{"name":"notlar.txt","browser_download_url":"https://example.com/notlar.txt","size":10}"""
        }
        return """
            {
              "tag_name":"$tag",
              "name":"EkransızÇocuk 4.18",
              "draft":$draft,
              "prerelease":$prerelease,
              "html_url":"https://github.com/ege-kilavuz/ekransiz-cocuk/releases/tag/$tag",
              "body":"${body.replace("\n", "\\n").replace("\"", "\\\"")}",
              "assets":[{"name":"kaynak.zip","browser_download_url":"https://example.com/kaynak.zip","size":1}$apk]
            }
        """.trimIndent()
    }

    // ---------------------------------------------------------------- sürüm karşılaştırma

    @Test
    fun `newer versions are detected`() {
        assertTrue(AppUpdate.isNewer("4.18", "4.17"))
        assertTrue(AppUpdate.isNewer("v4.18", "4.17"))
        assertTrue(AppUpdate.isNewer("4.10", "4.9"))
        assertTrue(AppUpdate.isNewer("4.17.1", "4.17"))
        assertTrue(AppUpdate.isNewer("5.0", "4.99"))
    }

    @Test
    fun `same or older versions are not newer`() {
        assertFalse(AppUpdate.isNewer("4.17", "4.17"))
        assertFalse(AppUpdate.isNewer("v4.17", "4.17"))
        assertFalse(AppUpdate.isNewer("4.16", "4.17"))
        assertFalse(AppUpdate.isNewer("4.9", "4.10"))
        assertFalse(AppUpdate.isNewer("4.17", "4.17.1"))
    }

    @Test
    fun `version parser tolerates prefixes and suffixes`() {
        assertEquals(listOf(4, 18), AppUpdate.versionParts("v4.18"))
        assertEquals(listOf(4, 18, 0), AppUpdate.versionParts("4.18.0"))
        assertEquals(listOf(4, 18), AppUpdate.versionParts("4.18-beta1"))
        assertEquals(listOf(4, 18), AppUpdate.versionParts("4.18+hotfix"))
        assertEquals(emptyList<Int>(), AppUpdate.versionParts("bilinmiyor"))
    }

    // ---------------------------------------------------------------- release ayrıştırma

    @Test
    fun `release json is parsed with apk asset and digest`() {
        val info = AppUpdate.parseRelease(releaseJson())
        assertNotNull(info)
        info!!
        assertEquals("4.18", info.versionName)
        assertEquals("v4.18", info.tag)
        assertEquals("ekransizcocuk-4.18.apk", info.apkName)
        assertTrue(info.apkUrl.endsWith("/releases/download/v4.18/ekransizcocuk-4.18.apk"))
        assertEquals(23522149L, info.apkSize)
        assertEquals(sha, info.sha256)
        assertEquals(19, info.versionCode)
        assertTrue(info.notes.contains("EkransızÇocuk 4.18"))
        assertTrue(info.pageUrl.contains("/releases/tag/v4.18"))
        assertEquals("22.4 MB", info.sizeLabel)
    }

    @Test
    fun `sha is read from notes when asset has no digest`() {
        val bodySha = "b".repeat(64)
        val info = AppUpdate.parseRelease(
            releaseJson(digest = null, body = "## 4.18\n- **SHA-256:** `$bodySha`\n- versionCode 19")
        )
        assertEquals(bodySha, info?.sha256)
        assertEquals(19, info?.versionCode)
    }

    @Test
    fun `prerelease and draft are ignored`() {
        assertNull(AppUpdate.parseRelease(releaseJson(prerelease = true)))
        assertNull(AppUpdate.parseRelease(releaseJson(draft = true)))
    }

    @Test
    fun `release without apk asset is ignored`() {
        assertNull(AppUpdate.parseRelease(releaseJson(withApk = false)))
    }

    @Test
    fun `broken or empty json returns null`() {
        assertNull(AppUpdate.parseRelease(""))
        assertNull(AppUpdate.parseRelease("{ bozuk"))
        assertNull(AppUpdate.parseRelease("""{"message":"Not Found"}"""))
        assertNull(AppUpdate.parseRelease(releaseJson(tag = "")))
    }

    @Test
    fun `latest published release is newer than the bundled 4-17`() {
        // Bu depodaki mevcut sürüm 4.17; v4.18 yayını güncelleme olarak görünmeli.
        val info = AppUpdate.parseRelease(releaseJson(tag = "v4.18"))
        assertTrue(AppUpdate.isNewer(info!!.versionName, "4.17"))
        assertFalse(AppUpdate.isNewer(AppUpdate.parseRelease(releaseJson(tag = "v4.17"))!!.versionName, "4.17"))
    }

    // ---------------------------------------------------------------- indirme yardımcısı

    @Test
    fun `sha256 of a file is computed correctly`() {
        val file = File.createTempFile("ec-update-test", ".bin")
        try {
            file.writeText("hello")
            assertEquals(
                "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                UpdateDownloader.sha256(file)
            )
        } finally {
            file.delete()
        }
    }

    @Test
    fun `release api url points to the public repo`() {
        assertEquals(
            "https://api.github.com/repos/ege-kilavuz/ekransiz-cocuk/releases/latest",
            AppUpdate.LATEST_RELEASE_API
        )
        assertTrue(AppUpdate.RELEASES_PAGE.startsWith("https://github.com/ege-kilavuz/ekransiz-cocuk/releases"))
    }

    /**
     * Gerçek GitHub API yanıtıyla ayrıştırıcıyı dener. Yalnızca EC_LIVE verildiğinde çalışır:
     *   EC_LIVE=1 ./gradlew :app:testDebugUnitTest --tests "*AppUpdateTest*"
     */
    @Test
    fun `live latest release json is parsed`() {
        org.junit.Assume.assumeTrue("EC_LIVE verilmedi", System.getenv("EC_LIVE") != null)

        val fetched = kotlinx.coroutines.runBlocking {
            com.ekransizcocuk.data.RemoteCatalogClient.fetch(AppUpdate.LATEST_RELEASE_API)
        }
        assertTrue(
            "Ağ hatası: $fetched",
            fetched is com.ekransizcocuk.data.RemoteFetch.Success
        )
        val info = AppUpdate.parseRelease(
            (fetched as com.ekransizcocuk.data.RemoteFetch.Success).text
        )
        assertNotNull("Yanıt ayrıştırılamadı", info)
        info!!
        assertTrue(info.versionName.isNotEmpty())
        assertTrue(info.apkUrl.startsWith("https://"))
        assertTrue(info.apkName.endsWith(".apk"))
        assertTrue("APK boyutu okunamadı", info.apkSize > 1_000_000L)
        assertNotNull("APK özeti (sha256) yok", info.sha256)
        assertNotNull("versionCode okunamadı", info.versionCode)
    }
}
