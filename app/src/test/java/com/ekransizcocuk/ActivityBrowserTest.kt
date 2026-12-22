package com.ekransizcocuk

import com.ekransizcocuk.data.ActivityBrowser
import com.ekransizcocuk.data.BrowserKind
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.data.UserState
import com.ekransizcocuk.data.UserStateStore
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class BrowseStore : UserStateStore {
    var state = UserState()
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ActivityBrowserTest {

    private val all = Catalog.activities
    private lateinit var vm: AppViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = AppViewModel(BrowseStore())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `tum etkinlikler ekrani katalogun tamamini listeler`() {
        assertEquals(100, ActivityBrowser.filter(all).size)
        assertEquals(100, all.size)
    }

    @Test
    fun `tur filtresi oyunlari ve gunluk hayati ayirir`() {
        val games = ActivityBrowser.filter(all, kind = BrowserKind.GAME)
        val daily = ActivityBrowser.filter(all, kind = BrowserKind.DAILY)
        assertEquals(games.size + daily.size, all.size)
        assertTrue(games.all { it.context == null })
        assertTrue(daily.all { it.context != null })
        assertTrue(daily.size >= 20)
    }

    @Test
    fun `yas filtresi etkinligin uygun oldugu yaslari getirir`() {
        val babies = ActivityBrowser.filter(all, ageIndex = 0)
        assertTrue(babies.isNotEmpty())
        assertTrue(babies.all { 0 in it.ages })
        assertTrue(babies.none { it.hasSmallPart })
    }

    @Test
    fun `gelisim alani filtresi dogru calisir`() {
        val motor = ActivityBrowser.filter(all, domain = Domain.MOTOR)
        assertTrue(motor.isNotEmpty())
        assertTrue(motor.all { it.domain == Domain.MOTOR })
        assertTrue(motor.size < all.size)
    }

    @Test
    fun `arama malzeme adim ve ipucunda eslesir`() {
        val titles = ActivityBrowser.filter(all, query = "kavanoz").map { it.title }
        assertTrue(titles.any { it.contains("Duygu Kavanozu") })
        // Arama adım metninde de çalışmalı:
        val byStep = ActivityBrowser.filter(all, query = "kavanoza atsın").map { it.title }
        assertTrue(byStep.any { it.contains("Duygu Kavanozu") })
        assertTrue(ActivityBrowser.filter(all, query = "duygu kavanozu").isNotEmpty())
        assertTrue(ActivityBrowser.filter(all, query = "olmayan-kelime-xyz").isEmpty())
    }

    @Test
    fun `arama Turkce buyuk kucuk harf duyarsizdir`() {
        val lower = ActivityBrowser.filter(all, query = "ayna").map { it.id }
        val upper = ActivityBrowser.filter(all, query = "AYNA").map { it.id }
        assertEquals(lower, upper)
        assertTrue(lower.isNotEmpty())
    }

    @Test
    fun `filtreler birlikte uygulanir`() {
        val result = ActivityBrowser.filter(
            all,
            query = "su",
            kind = BrowserKind.GAME,
            ageIndex = 1,
            domain = Domain.MOTOR
        )
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.context == null && 1 in it.ages && it.domain == Domain.MOTOR })
    }

    @Test
    fun `malzeme dizini her malzemeyi ilgili etkinliklerle eslestirir`() {
        val index = ActivityBrowser.materialIndex(all).toMap()
        assertTrue(index.containsKey(Material.SU))
        assertTrue(index.containsKey(Material.KAVANOZ))
        assertTrue(index.getValue(Material.KAVANOZ).any { it.contains("Duygu Kavanozu") })
        assertFalse(index.containsKey(Material.MANDAL) && index.getValue(Material.MANDAL).isEmpty())
        val noMat = ActivityBrowser.noMaterialTitles(all)
        assertTrue(noMat.isNotEmpty())
        assertTrue(noMat.all { title -> all.first { it.title == title }.materials.isEmpty() })
    }

    @Test
    fun `genel guvenlik ilkeleri bos degil`() {
        assertTrue(ActivityBrowser.generalSafetyPrinciples.size >= 5)
        assertTrue(ActivityBrowser.generalSafetyPrinciples.all { it.isNotBlank() })
    }

    @Test
    fun `tum etkinlikler ekrani acilir detaya gider ve geri doner`() {
        vm.go(Screen.ACTIVITIES)
        vm.openAllActivities()
        assertEquals(Screen.ALL_ACTIVITIES, vm.screen)
        assertEquals(Screen.ACTIVITIES, vm.currentTab())

        vm.openActivity(all.first().id)
        assertEquals(Screen.DETAIL, vm.screen)

        vm.back()
        assertEquals(Screen.ALL_ACTIVITIES, vm.screen)

        vm.back()
        assertEquals(Screen.ACTIVITIES, vm.screen)
    }

    @Test
    fun `tum etkinlikler ekrani zaten acikken geri donus hedefini bozmaz`() {
        vm.go(Screen.MATERIALS)
        vm.openAllActivities()
        vm.openAllActivities()
        assertEquals(Screen.ALL_ACTIVITIES, vm.screen)
        vm.back()
        assertEquals(Screen.MATERIALS, vm.screen)
    }
}
