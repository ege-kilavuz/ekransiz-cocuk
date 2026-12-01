package com.ekransizcocuk

import com.ekransizcocuk.data.ActivityRegistryBuilder
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.CatalogImport
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.data.Mood
import com.ekransizcocuk.data.UserState
import com.ekransizcocuk.data.UserStateStore
import com.ekransizcocuk.ui.AppViewModel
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

private class TestStore(var state: UserState = UserState()) : UserStateStore {
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogImportTest {

    private lateinit var store: TestStore
    private lateinit var vm: AppViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        store = TestStore()
        vm = AppViewModel(store)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `generated template parses back without errors`() {
        val result = CatalogImport.decode(CatalogImport.sampleJson())

        assertTrue(result.issues.joinToString(), result.ok)
        assertEquals(4, result.activities.size)
        assertEquals("ext-gazete-kalesi", result.activities.first().id)
        assertEquals(listOf(2, 3, 4), result.activities.first().ages)
        assertTrue(result.activities.all { it.origin == com.ekransizcocuk.data.ActivityOrigin.EXTERNAL })
    }

    @Test
    fun `turkish field values are resolved`() {
        val json = """
            {
              "activities": [{
                "title": "Mutfak Davulu",
                "domain": "Motor ve duyusal",
                "ages": ["13-24 Ay"],
                "moods": ["Hırçın / öfkeli"],
                "materials": ["makarna", "tahta kaşık"],
                "steps": ["Kabı ters çevir.", "Ritim vur."],
                "tip": "Sıra almayı adlandır."
              }]
            }
        """.trimIndent()

        val result = CatalogImport.decode(json)
        assertTrue(result.issues.joinToString(), result.ok)
        val activity = result.activities.single()
        assertEquals(Domain.MOTOR, activity.domain)
        assertEquals(listOf(1), activity.ages)
        assertEquals(listOf(Mood.HIRCIN), activity.moods)
        assertTrue(activity.materials.contains(Material.BAKLIYAT))
        assertTrue(activity.materials.contains(Material.KASIK))
    }

    @Test
    fun `age label for six years maps to last group`() {
        val json = """
            {"activities":[{"title":"Problem","domain":"bil","ages":"6 Yaş","steps":["Dene"]}]}
        """.trimIndent()

        val result = CatalogImport.decode(json)
        assertEquals(listOf(4), result.activities.single().ages)
    }

    @Test
    fun `bare array payload is accepted`() {
        val json = """
            [{"title":"Tek","domain":"dil","ages":[0],"steps":["Bak"]}]
        """.trimIndent()

        val result = CatalogImport.decode(json)
        assertTrue(result.ok)
        assertEquals(1, result.activities.size)
        assertTrue(result.activities.single().id.startsWith("ext-"))
    }

    @Test
    fun `duplicate ids are skipped with a warning`() {
        val json = """
            {"activities":[
              {"id":"dup","title":"Bir","domain":"dil","ages":[1],"steps":["a"]},
              {"id":"dup","title":"İki","domain":"dil","ages":[1],"steps":["b"]}
            ]}
        """.trimIndent()

        val result = CatalogImport.decode(json)
        assertEquals(1, result.activities.size)
        assertTrue(result.issues.any { it.message.contains("tekrar") })
    }

    @Test
    fun `missing title is fatal`() {
        val json = """{"activities":[{"domain":"dil","ages":[1],"steps":["a"]}]}"""
        val result = CatalogImport.decode(json)

        assertFalse(result.ok)
        assertTrue(result.issues.any { it.fatal })
    }

    @Test
    fun `invalid json returns a fatal issue instead of throwing`() {
        val result = CatalogImport.decode("{ bu bozuk")
        assertFalse(result.ok)
        assertTrue(result.issues.any { it.fatal })
    }

    @Test
    fun `csv with header is parsed`() {
        val csv = """
            id,title,ages,moods,domain,materials,prepMinutes,gains,value,steps,tip
            ext-ucak,Kâğıt Uçak,4-5 Yaş,enerjik,motor,kagit|bant,2,Uçma|Denge,Azim,Uçak yapın|Uçurun,Çabayı övün
        """.trimIndent()

        val result = CatalogImport.decode(csv)
        assertTrue(result.issues.joinToString(), result.ok)
        val activity = result.activities.single()
        assertEquals("ext-ucak", activity.id)
        assertEquals(listOf(3), activity.ages)
        assertEquals(2, activity.prepMinutes)
        assertEquals(2, activity.materials.size)
        assertEquals(2, activity.steps.size)
    }

    @Test
    fun `registry hides built in activities and allows overriding`() {
        val external = CatalogImport.decode(
            """
            {"activities":[{"id":"a1","title":"Güncellenmiş ayna","domain":"dil","ages":[0],"steps":["Yeni adım"]}]}
            """.trimIndent()
        ).activities

        val overridden = ActivityRegistryBuilder.build(Catalog.activities, external)
        assertEquals("Güncellenmiş ayna", overridden.find("a1")?.title)
        assertEquals(Catalog.activities.size, overridden.activities.size)

        val hidden = ActivityRegistryBuilder.build(Catalog.activities, external, setOf("a1"))
        assertNull(hidden.find("a1"))
    }

    @Test
    fun `importing persists and survives a new view model`() {
        vm.importFromText(CatalogImport.sampleJson(), "test kaynağı")

        assertEquals(4, vm.externalActivityCount)
        assertEquals(Catalog.activities.size + 4, vm.allActivities.size)
        assertNotNull(store.state.externalCatalogRaw)
        assertEquals("test kaynağı", store.state.externalSourceLabel)

        val restored = AppViewModel(store)
        assertEquals(4, restored.externalActivityCount)
        assertNull(restored.importError)
    }

    @Test
    fun `invalid import keeps the previous catalog`() {
        vm.importFromText(CatalogImport.sampleJson(), "iyi kaynak")
        val before = vm.allActivities.size

        vm.importFromText("{ bozuk json", "bozuk")
        assertNotNull(vm.importError)
        assertEquals(before, vm.allActivities.size)
        assertEquals(4, vm.externalActivityCount)
    }

    @Test
    fun `hidden ids from payload remove built in activity`() {
        val json = """
            {"hiddenIds":["a1"],"activities":[{"id":"ext-yeni","title":"Yeni","domain":"motor","ages":[2],"steps":["a"]}]}
        """.trimIndent()

        vm.importFromText(json, "test")
        assertNull(vm.findActivity("a1"))
        assertNotNull(vm.findActivity("ext-yeni"))
        assertEquals(1, vm.hiddenActivityCount)
    }

    @Test
    fun `clearing external catalog restores built in activities`() {
        vm.importFromText(CatalogImport.sampleJson(), "test")
        vm.clearExternalCatalog()

        assertEquals(0, vm.externalActivityCount)
        assertEquals(Catalog.activities.size, vm.allActivities.size)
        assertNull(store.state.externalCatalogRaw)
    }

    @Test
    fun `csv rows without title are skipped but others imported`() {
        val csv = """
            title,domain,ages,steps
            ,dil,2,boş
            Geçerli,motor,3,adım
        """.trimIndent()

        val result = CatalogImport.decode(csv)
        assertEquals(1, result.activities.size)
        assertTrue(result.issues.any { it.message.contains("atlandı") })
    }

    @Test
    fun `shipped sample catalog parses`() {
        val file = listOf(
            java.io.File("catalog/ornek-katalog.json"),
            java.io.File("../catalog/ornek-katalog.json")
        ).firstOrNull { it.exists() }

        org.junit.Assume.assumeTrue("Örnek katalog dosyası bulunamadı", file != null)
        val result = CatalogImport.decode(file!!.readText())

        assertTrue(result.issues.joinToString(), result.ok)
        assertEquals(4, result.activities.size)
    }

    @Test
    fun `remote catalog published to the cloud parses`() {
        val file = listOf(
            java.io.File("catalog/uzak-katalog.json"),
            java.io.File("../catalog/uzak-katalog.json")
        ).firstOrNull { it.exists() }

        org.junit.Assume.assumeTrue("Uzak katalog dosyası bulunamadı", file != null)
        val result = CatalogImport.decode(file!!.readText())

        assertTrue(result.issues.joinToString(), result.ok)
        assertTrue("En az 20 etkinlik beklenir", result.activities.size >= 20)
        assertEquals(1, result.rev)
        assertTrue(result.activities.any { it.context != null })
        assertTrue(result.activities.all { it.visualKey != null })
    }
}
