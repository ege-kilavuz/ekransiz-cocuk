package com.ekransizcocuk

import com.ekransizcocuk.data.SafeHomeChecklist
import com.ekransizcocuk.data.SafetyGuides
import com.ekransizcocuk.data.UserState
import com.ekransizcocuk.data.UserStateStore
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.Screen
import com.ekransizcocuk.ui.components.SafetyScene
import com.ekransizcocuk.ui.components.safetySceneFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class SafetyStore(var state: UserState = UserState()) : UserStateStore {
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SafetyGuideTest {

    private lateinit var vm: AppViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = AppViewModel(SafetyStore())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `guvenlik rehberi alti konu icerir ve kimlikleri benzersizdir`() {
        assertEquals(6, SafetyGuides.size)
        assertEquals(
            SafetyGuides.size,
            SafetyGuides.map { it.id }.toSet().size
        )
        assertEquals(
            SafetyGuides.size,
            SafetyGuides.map { it.title }.toSet().size
        )
    }

    @Test
    fun `her rehber maddesi aciklama, uyari ve kaynak icerir`() {
        SafetyGuides.forEach { guide ->
            assertTrue(guide.id, guide.title.isNotBlank())
            assertTrue(guide.id, guide.subtitle.isNotBlank())
            assertTrue(guide.id, guide.emoji.isNotBlank())
            assertTrue(guide.id, guide.sections.size >= 2)
            guide.sections.forEach { section ->
                assertTrue(guide.id, section.heading.isNotBlank())
                assertTrue(guide.id, section.body.isNotBlank())
            }
            assertTrue(guide.id, !guide.warning.isNullOrBlank())
            assertTrue(guide.id, !guide.source.isNullOrBlank())
        }
    }

    @Test
    fun `kontrol listesi rehber maddeleriyle eslesir`() {
        assertEquals(SafetyGuides.map { it.title }, SafeHomeChecklist)
    }

    @Test
    fun `guvenlik maddesi acilinca detay ekrani acilir ve geri doner`() {
        vm.go(Screen.DAILY)
        vm.openSafetyGuide("kucuk-parca")

        assertEquals(Screen.SAFETY_DETAIL, vm.screen)
        assertEquals(Screen.DAILY, vm.currentTab())
        val guide = vm.selectedSafetyGuide
        assertNotNull(guide)
        assertEquals("Küçük Parça ve Boğulma Riski", guide?.title)

        vm.back()
        assertEquals(Screen.DAILY, vm.screen)
    }

    @Test
    fun `kontrolu tamamla maddesi kontrol listesine eklenir ve geri alinir`() {
        val key = SafetyGuides.first { it.id == "ev" }.checkKey

        vm.toggleChecklist(key)
        assertTrue(key in vm.user.checklist)

        vm.toggleChecklist(key)
        assertTrue(key !in vm.user.checklist)
    }

    @Test
    fun `bilinmeyen guvenlik kimligi secili madde dondurmez`() {
        vm.openSafetyGuide("olmayan-konu")
        assertNull(vm.selectedSafetyGuide)
    }

    @Test
    fun `her rehber maddesinin kendi cizimi vardir`() {
        val expected = mapOf(
            "ev" to SafetyScene.HOME,
            "kucuk-parca" to SafetyScene.SMALL_PART,
            "su" to SafetyScene.WATER,
            "oyuncak" to SafetyScene.TOY,
            "kesif" to SafetyScene.CHECK,
            "gozetim" to SafetyScene.SUPERVISION
        )
        expected.forEach { (id, scene) ->
            assertEquals(scene, safetySceneFor(id))
        }
        assertEquals(
            "rehber maddeleri tek bir cizime dusmemeli",
            6,
            SafetyGuides.map { safetySceneFor(it.id) }.toSet().size
        )
    }

    @Test
    fun `bilinmeyen rehber kimligi yetiskin gozetimi cizimine duser`() {
        assertEquals(SafetyScene.SUPERVISION, safetySceneFor("bilinmeyen"))
    }

    @Test
    fun `adacik menusu guvenlik listesini acar ve geri doner`() {
        vm.go(Screen.HOME)
        vm.openSafetyList()

        assertEquals(Screen.SAFETY_LIST, vm.screen)
        assertEquals(Screen.DAILY, vm.currentTab())

        vm.openSafetyGuide("su")
        assertEquals(Screen.SAFETY_DETAIL, vm.screen)

        vm.back()
        assertEquals(Screen.SAFETY_LIST, vm.screen)

        vm.back()
        assertEquals(Screen.HOME, vm.screen)
    }

    @Test
    fun `guvenlik listesi zaten acikken yeniden acmak geri donus ekranini bozmaz`() {
        vm.go(Screen.MATERIALS)
        vm.openSafetyList()
        vm.openSafetyList()

        assertEquals(Screen.SAFETY_LIST, vm.screen)
        vm.back()
        assertEquals(Screen.MATERIALS, vm.screen)
    }
}
