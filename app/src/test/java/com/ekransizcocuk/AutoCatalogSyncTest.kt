package com.ekransizcocuk

import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.CatalogImport
import com.ekransizcocuk.data.DefaultCatalogSources
import com.ekransizcocuk.data.RemoteFetch
import com.ekransizcocuk.data.UserState
import com.ekransizcocuk.data.UserStateStore
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.SyncState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class AutoStore(var state: UserState = UserState()) : UserStateStore {
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

/** Ağ çağrısını taklit eden yardımcı. */
private class FakeNetwork(
    private val response: (String) -> RemoteFetch
) {
    val calls = mutableListOf<String>()
    suspend fun fetch(url: String): RemoteFetch {
        calls += url
        return response(url)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AutoCatalogSyncTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun okViewModel(network: FakeNetwork, store: AutoStore = AutoStore()): AppViewModel =
        AppViewModel(store, autoSync = true, fetch = network::fetch)

    @Test
    fun `embedded sources are https and non empty`() {
        assertTrue(DefaultCatalogSources.sources.isNotEmpty())
        DefaultCatalogSources.sources.forEach { source ->
            assertTrue(source.url, source.url.startsWith("https://"))
            assertTrue(source.label.isNotBlank())
        }
        assertTrue(DefaultCatalogSources.PRIMARY_URL in DefaultCatalogSources.urls)
        assertTrue(DefaultCatalogSources.MIRROR_URL in DefaultCatalogSources.urls)
        assertEquals(2, DefaultCatalogSources.sources.size)
    }

    @Test
    fun `first launch pulls catalog into the menu automatically`() {
        val network = FakeNetwork { RemoteFetch.Success(CatalogImport.sampleJson(), "application/json") }
        val store = AutoStore()
        val vm = okViewModel(network, store)

        vm.maybeAutoSync()

        assertEquals(SyncState.OK, vm.syncState)
        assertEquals(4, vm.externalActivityCount)
        assertEquals(Catalog.activities.size + 4, vm.allActivities.size)
        assertNotNull(store.state.autoSyncAt)
        assertEquals(DefaultCatalogSources.PRIMARY_URL, store.state.externalSourceUrl)
        assertEquals(DefaultCatalogSources.PRIMARY_URL, network.calls.first())
    }

    @Test
    fun `sync is skipped within the refresh interval`() {
        val network = FakeNetwork { RemoteFetch.Success(CatalogImport.sampleJson(), null) }
        val store = AutoStore()
        val vm = okViewModel(network, store)

        vm.maybeAutoSync()
        val afterFirst = network.calls.size
        vm.maybeAutoSync()

        assertEquals(afterFirst, network.calls.size)
    }

    @Test
    fun `stale sync runs again after the interval`() {
        val network = FakeNetwork { RemoteFetch.Success(CatalogImport.sampleJson(), null) }
        val stale = UserState(
            autoSyncAt = System.currentTimeMillis() - DefaultCatalogSources.AUTO_SYNC_INTERVAL_MS - 1_000
        )
        val vm = okViewModel(network, AutoStore(stale))

        vm.maybeAutoSync()

        assertEquals(SyncState.OK, vm.syncState)
        assertTrue(network.calls.isNotEmpty())
    }

    @Test
    fun `manual refresh ignores the interval`() {
        val network = FakeNetwork { RemoteFetch.Success(CatalogImport.sampleJson(), null) }
        val vm = okViewModel(network)

        vm.maybeAutoSync()
        val first = network.calls.size
        vm.refreshCatalog()

        assertTrue(network.calls.size > first)
    }

    @Test
    fun `mirror is used when the primary source fails`() {
        val network = FakeNetwork { url ->
            if (url == DefaultCatalogSources.PRIMARY_URL) RemoteFetch.Failure("zaman aşımı")
            else RemoteFetch.Success(CatalogImport.sampleJson(), null)
        }
        val store = AutoStore()
        val vm = okViewModel(network, store)

        vm.maybeAutoSync()

        assertEquals(SyncState.OK, vm.syncState)
        assertEquals(2, network.calls.size)
        assertEquals(DefaultCatalogSources.MIRROR_URL, store.state.externalSourceUrl)
        assertEquals(4, vm.externalActivityCount)
    }

    @Test
    fun `total failure keeps cached catalog and reports offline`() {
        val good = FakeNetwork { RemoteFetch.Success(CatalogImport.sampleJson(), null) }
        val store = AutoStore()
        okViewModel(good, store).maybeAutoSync()

        val broken = FakeNetwork { RemoteFetch.Failure("ağ yok") }
        val vm = AppViewModel(store, autoSync = true, fetch = broken::fetch)
        vm.refreshCatalog()

        assertEquals(SyncState.OFFLINE, vm.syncState)
        assertEquals(4, vm.externalActivityCount)
        assertEquals("ağ yok", vm.syncError)
        // Elle güncellemede kullanıcıya hata gösterilir; sessiz otomatik denemede gösterilmez.
        assertNotNull(vm.importError)
    }

    @Test
    fun `custom source disables cloud auto sync`() {
        val custom = UserState(
            externalCatalogRaw = CatalogImport.sampleJson(),
            externalSourceLabel = "Benim sunucum",
            externalSourceUrl = "https://ornek.com/katalog.json"
        )
        val network = FakeNetwork { RemoteFetch.Success(CatalogImport.sampleJson(), null) }
        val vm = okViewModel(network, AutoStore(custom))

        vm.maybeAutoSync()

        assertTrue(network.calls.isEmpty())
        assertFalse(vm.usingCloudCatalog)
        assertEquals(4, vm.externalActivityCount)
    }

    @Test
    fun `rev is parsed and reused for new-activity counting`() {
        val json = """
            {"rev": 7, "activities":[{"id":"ext-a","title":"A","domain":"dil","ages":[2],"steps":["x"]}]}
        """.trimIndent()
        val parsed = CatalogImport.decode(json)
        assertEquals(7, parsed.rev)

        val network = FakeNetwork { RemoteFetch.Success(json, null) }
        val store = AutoStore()
        val vm = okViewModel(network, store)

        vm.maybeAutoSync()
        assertEquals(1, vm.lastAddedCount)
        assertEquals(7, store.state.remoteRev)

        // Aynı rev tekrar gelirse "yeni" sayılmaz.
        vm.refreshCatalog()
        assertEquals(0, vm.lastAddedCount)
    }

    @Test
    fun `auto sync is off by default so tests never touch the network`() {
        val network = FakeNetwork { error("çağrılmamalıydı") }
        val vm = AppViewModel(AutoStore(), fetch = network::fetch)

        vm.maybeAutoSync()

        assertTrue(network.calls.isEmpty())
        assertEquals(SyncState.IDLE, vm.syncState)
    }

    @Test
    fun `shipped catalog file is complete`() {
        val file = listOf(
            java.io.File("catalog/uzak-katalog.json"),
            java.io.File("../catalog/uzak-katalog.json")
        ).firstOrNull { it.exists() }
        org.junit.Assume.assumeTrue("Katalog dosyası yok", file != null)

        val parsed = CatalogImport.decode(file!!.readText())
        assertTrue(parsed.issues.joinToString(), parsed.ok)
        assertTrue("En az 55 etkinlik beklenir", parsed.activities.size >= 55)
        assertTrue(parsed.activities.all { it.moodNotes.isNotEmpty() })
    }

    @Test
    fun `mirror source is a separate gist from the primary`() {
        assertTrue(DefaultCatalogSources.PRIMARY_URL != DefaultCatalogSources.MIRROR_URL)
        assertTrue(DefaultCatalogSources.MIRROR_URL.startsWith("https://gist.githubusercontent.com/"))
    }

    /**
     * Gerçek ağ kontrolü. Yalnızca EC_LIVE ortam değişkeni verildiğinde çalışır:
     *   EC_LIVE=1 ./gradlew :app:testDebugUnitTest
     */
    @Test
    fun `live cloud catalog is reachable and valid`() {
        org.junit.Assume.assumeTrue("EC_LIVE verilmedi", System.getenv("EC_LIVE") != null)

        val result = kotlinx.coroutines.runBlocking {
            com.ekransizcocuk.data.RemoteCatalogClient.fetch(DefaultCatalogSources.PRIMARY_URL)
        }
        assertTrue("Ağ hatası: $result", result is RemoteFetch.Success)

        val text = (result as RemoteFetch.Success).text
        val parsed = CatalogImport.decode(text)
        assertTrue(parsed.issues.joinToString(), parsed.ok)
        assertTrue("En az 55 etkinlik beklenir", parsed.activities.size >= 55)
        assertTrue("rev 2 beklenir", (parsed.rev ?: 0) >= 2)
        assertTrue(parsed.activities.all { it.moodNotes.isNotEmpty() })

        // Uygulama akışının tamamı: indirilen içerik → doğrulama → menüye ekleme.
        val store = AutoStore()
        val vm = AppViewModel(store, autoSync = true) { RemoteFetch.Success(text, null) }
        vm.maybeAutoSync()

        val deadline = System.currentTimeMillis() + 15_000
        while (vm.syncState == SyncState.SYNCING && System.currentTimeMillis() < deadline) {
            Thread.sleep(50)
        }

        assertEquals(SyncState.OK, vm.syncState)
        assertEquals(parsed.activities.size, vm.externalActivityCount)
        assertEquals(Catalog.activities.size + parsed.activities.size, vm.allActivities.size)

        // Görsel zinciri: katalogdaki adres gerçekten erişilebilir bir PNG mi?
        assertTrue("images haritası boş", parsed.images.size >= 100)
        val coverUrl = parsed.images.getValue("a1")
        val (code, bytes, contentType) = kotlinx.coroutines.runBlocking {
            java.net.URL(coverUrl).openConnection().let { conn ->
                (conn as java.net.HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 15_000
                    setRequestProperty("User-Agent", "EkransizCocuk-test")
                }
                val code = conn.responseCode
                val type = conn.contentType
                val bytes = conn.inputStream.use { it.readBytes().size }
                conn.disconnect()
                Triple(code, bytes, type)
            }
        }
        assertEquals(200, code)
        // adım görseli (4 panel)
        val stepUrl = parsed.stepImages.getValue("a1")
        val stepCode = kotlinx.coroutines.runBlocking {
            java.net.URL(stepUrl).openConnection().let { conn ->
                (conn as java.net.HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 15_000
                    setRequestProperty("User-Agent", "EkransizCocuk-test")
                }
                val code = conn.responseCode
                conn.disconnect()
                code
            }
        }
        assertEquals(200, stepCode)
        assertTrue("Görsel çok küçük: $bytes", bytes > 2_000)
        assertTrue("İçerik tipi: $contentType", contentType?.contains("image") == true)
    }
}
