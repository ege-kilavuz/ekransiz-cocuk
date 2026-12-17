package com.ekransizcocuk

import com.ekransizcocuk.data.ActivityOrigin
import com.ekransizcocuk.data.CustomActivities
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.data.UserBackup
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class CustomStore(var state: UserState = UserState()) : UserStateStore {
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CustomActivityTest {

    private lateinit var store: CustomStore
    private lateinit var vm: AppViewModel

    private fun drafts() = CustomActivities.build(
        id = "custom-1",
        title = "  Duygu kavanozu  ",
        ages = setOf(2, 3),
        domain = Domain.DIL,
        materials = setOf(Material.KAVANOZ, Material.KAGIT),
        stepsText = "1. Kavanozu yıkayın\n\n2. Yüz ifadeleri çizin\n3. Doldurun",
        gainsText = "Duyguları adlandırma, ince motor",
        value = "Empati",
        tip = "Çocuğunuzu dinleyin."
    )!!

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        store = CustomStore()
        vm = AppViewModel(store)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `form dogrulamasi baslik yas ve adim ister`() {
        assertNull(
            CustomActivities.build("x", " ", setOf(1), Domain.MOTOR, emptySet(), "adım", "", "", "")
        )
        assertNull(
            CustomActivities.build("x", "Başlık", emptySet(), Domain.MOTOR, emptySet(), "adım", "", "", "")
        )
        assertNull(
            CustomActivities.build("x", "Başlık", setOf(1), Domain.MOTOR, emptySet(), "  \n ", "", "", "")
        )
    }

    @Test
    fun `form alanlarini temizler ve varsayilanlari atar`() {
        val activity = CustomActivities.build(
            id = "custom-9",
            title = "  Duygu kavanozu  ",
            ages = setOf(3, 2, 2),
            domain = Domain.DIL,
            materials = emptySet(),
            stepsText = " 1. Adım \n\n2. Adım ",
            gainsText = "",
            value = "",
            tip = ""
        )!!
        assertEquals("custom-9", activity.id)
        assertEquals("Duygu kavanozu", activity.title)
        assertEquals(listOf(2, 3), activity.ages)
        assertEquals(listOf("1. Adım", "2. Adım"), activity.steps)
        assertEquals(ActivityOrigin.CUSTOM, activity.origin)
        assertTrue(activity.gains.isNotEmpty())
        assertTrue(activity.value.isNotBlank())
        assertTrue(activity.tip.isNotBlank())
    }

    @Test
    fun `bir yas altinda kucuk parcali malzemeler cikarilir`() {
        val activity = CustomActivities.build(
            id = "custom-baby",
            title = "Bebek oyunu",
            ages = setOf(0),
            domain = Domain.MOTOR,
            materials = setOf(Material.BAKLIYAT, Material.SU),
            stepsText = "Suyla oynayın",
            gainsText = "",
            value = "",
            tip = ""
        )!!
        assertEquals(listOf(Material.SU), activity.materials)
    }

    @Test
    fun `kodlama ve cozme etkinligi korur`() {
        val encoded = CustomActivities.encode(listOf(drafts()))
        val decoded = CustomActivities.decode(encoded)
        assertEquals(1, decoded.size)
        val restored = decoded.first()
        assertEquals(drafts().title, restored.title)
        assertEquals(drafts().ages, restored.ages)
        assertEquals(drafts().domain, restored.domain)
        assertEquals(drafts().materials, restored.materials)
        assertEquals(drafts().steps, restored.steps)
        assertEquals(drafts().gains, restored.gains)
        assertEquals(ActivityOrigin.CUSTOM, restored.origin)
    }

    @Test
    fun `bozuk kayitlar atlanir`() {
        assertTrue(CustomActivities.decode(null).isEmpty())
        assertTrue(CustomActivities.decode("bozuk").isEmpty())
        assertTrue(CustomActivities.decode("[{\"id\":\"x\"}]").isEmpty())
    }

    @Test
    fun `yeni kimlik cakismaz`() {
        val id = CustomActivities.newId(setOf("custom-5"), now = 5L)
        assertTrue(id.startsWith(CustomActivities.ID_PREFIX))
        assertFalse(id == "custom-5")
    }

    @Test
    fun `kaydedilen etkinlik listeye girer ve favorilenebilir`() {
        vm.setAge(2)
        vm.go(Screen.ACTIVITIES)
        vm.openCustomForm()
        assertEquals(Screen.CUSTOM_ACTIVITY, vm.screen)
        vm.updateCustomTitle("Duygu kavanozu")
        assertEquals(setOf(2), vm.customAges)
        vm.chooseCustomDomain(Domain.DIL)
        vm.toggleCustomMaterial(Material.KAVANOZ)
        vm.updateCustomSteps("Kavanozu hazırlayın\nYüz ifadeleri çizin")
        vm.updateCustomGains("Duyguları adlandırma")
        vm.updateCustomValue("Empati")
        vm.updateCustomTip("Dinleyin.")
        val id = vm.saveCustomActivity()!!
        assertEquals(Screen.DETAIL, vm.screen)
        assertEquals(1, vm.user.customActivities.size)
        assertNotNull(vm.findActivity(id))
        assertTrue(vm.ageActivities().any { it.id == id })
        assertTrue(vm.filteredActivities().any { it.id == id })
        assertFalse(vm.playedToday(id))

        vm.toggleFavorite(id)
        assertTrue(id in vm.user.favorites)

        vm.back()
        assertEquals(Screen.ACTIVITIES, vm.screen)
    }

    @Test
    fun `eksik form kaydedilmez ve hata gosterir`() {
        vm.openCustomForm()
        vm.updateCustomTitle("Adı var")
        vm.updateCustomSteps("")
        assertNull(vm.saveCustomActivity())
        assertNotNull(vm.customError)
        assertTrue(vm.user.customActivities.isEmpty())
        assertEquals(Screen.CUSTOM_ACTIVITY, vm.screen)
    }

    @Test
    fun `kendi etkinligi duzenlenir ve silinir`() {
        vm.setAge(2)
        vm.openCustomForm()
        vm.updateCustomTitle("İlk ad")
        vm.updateCustomSteps("Bir adım")
        val id = vm.saveCustomActivity()!!

        vm.openCustomForm(id)
        assertTrue(vm.editingCustom)
        assertEquals("İlk ad", vm.customTitle)
        vm.updateCustomTitle("Düzenlenmiş ad")
        vm.saveCustomActivity()
        assertEquals(1, vm.user.customActivities.size)
        assertEquals("Düzenlenmiş ad", vm.findActivity(id)?.title)

        assertTrue(vm.deleteCustomActivity(id))
        assertNull(vm.findActivity(id))
        assertTrue(vm.user.customActivities.isEmpty())
        assertEquals(Screen.ACTIVITIES, vm.screen)
    }

    @Test
    fun `yerlesik etkinlik silinemez`() {
        val builtIn = vm.allActivities.first { it.origin == ActivityOrigin.BUILT_IN }
        assertFalse(vm.deleteCustomActivity(builtIn.id))
        assertNotNull(vm.findActivity(builtIn.id))
    }

    @Test
    fun `kendi etkinlikleri yedege yazilir ve geri okunur`() {
        val state = UserState(customActivities = listOf(drafts()))
        val text = UserBackup.encode(state, exportedAt = 7L)
        val restored = UserBackup.decode(text)
        assertTrue(restored.ok)
        assertEquals(1, restored.state!!.customActivities.size)
        assertEquals("Duygu kavanozu", restored.state!!.customActivities.first().title)
        assertEquals(ActivityOrigin.CUSTOM, restored.state!!.customActivities.first().origin)
    }

    // ---------------------------------------------------------------- paylaşım kodu

    @Test
    fun `paylasim kodu etkinlik icerigini korur`() {
        val activity = drafts()
        val code = CustomActivities.encodeShareCode(activity)
        assertTrue(code.startsWith(CustomActivities.SHARE_PREFIX))
        val decoded = CustomActivities.decodeShareCode(code)!!
        assertEquals(activity.title, decoded.title)
        assertEquals(activity.ages, decoded.ages)
        assertEquals(activity.domain, decoded.domain)
        assertEquals(activity.materials, decoded.materials)
        assertEquals(activity.steps, decoded.steps)
        assertEquals(activity.gains, decoded.gains)
        assertEquals(activity.value, decoded.value)
        assertEquals(activity.tip, decoded.tip)
        assertEquals(ActivityOrigin.CUSTOM, decoded.origin)
    }

    @Test
    fun `paylasim kodu bosluk ve on eksiz de okunur`() {
        val byte = drafts()
        val code = CustomActivities.encodeShareCode(byte)
        val bare = code.removePrefix(CustomActivities.SHARE_PREFIX)
        assertEquals(byte.title, CustomActivities.decodeShareCode(bare)?.title)
        val spaced = "  " + code.chunked(20).joinToString("\n") + "  "
        assertEquals(byte.title, CustomActivities.decodeShareCode(spaced)?.title)
    }

    @Test
    fun `ham json etkinlik olarak cozulur`() {
        val json = CustomActivities.encode(listOf(drafts()))
        val single = json.trim().removePrefix("[").removeSuffix("]").trim().trimEnd(',')
        assertEquals("Duygu kavanozu", CustomActivities.decodeShareCode(single)?.title)
        assertEquals("Duygu kavanozu", CustomActivities.decodeShareCode(json)?.title)
    }

    @Test
    fun `gecersiz paylasim kodu null doner`() {
        assertNull(CustomActivities.decodeShareCode(null))
        assertNull(CustomActivities.decodeShareCode(""))
        assertNull(CustomActivities.decodeShareCode("EC-ETKINLIK1:"))
        assertNull(CustomActivities.decodeShareCode("EC-ETKINLIK1:!!!bozuk!!!"))
        assertNull(CustomActivities.decodeShareCode("rastgele metin"))
    }

    @Test
    fun `paylasilan etkinlik iceri aktarilir ve yeni kimlik alir`() {
        vm.setAge(2)
        vm.openCustomForm()
        vm.updateCustomTitle("Kod ile gelen oyun")
        vm.updateCustomSteps("Bir adım\nİkinci adım")
        val id = vm.saveCustomActivity()!!
        val code = vm.shareCodeFor(id)!!

        assertTrue(vm.deleteCustomActivity(id))
        assertTrue(vm.user.customActivities.isEmpty())

        vm.go(Screen.ACTIVITIES)
        vm.openCustomImport()
        assertEquals(Screen.CUSTOM_IMPORT, vm.screen)
        vm.updateCustomImportText(code)
        val imported = vm.importCustomActivity()
        assertNotNull(imported)
        assertEquals(Screen.DETAIL, vm.screen)
        assertEquals(1, vm.user.customActivities.size)
        val activity = vm.findActivity(imported)!!
        assertEquals("Kod ile gelen oyun", activity.title)
        assertEquals(listOf("Bir adım", "İkinci adım"), activity.steps)
        assertEquals(ActivityOrigin.CUSTOM, activity.origin)
    }

    @Test
    fun `ayni etkinlik iki kez ice aktarilmaz`() {
        val activity = drafts()
        val code = CustomActivities.encodeShareCode(activity)
        vm.go(Screen.ACTIVITIES)
        vm.openCustomImport()
        vm.updateCustomImportText(code)
        assertNotNull(vm.importCustomActivity())
        vm.openCustomImport()
        vm.updateCustomImportText(code)
        assertNull(vm.importCustomActivity())
        assertNotNull(vm.customImportError)
        assertEquals(1, vm.user.customActivities.size)
    }

    @Test
    fun `bozuk kod ice aktarilmaz ve hata gosterir`() {
        vm.go(Screen.ACTIVITIES)
        vm.openCustomImport()
        vm.updateCustomImportText("EC-ETKINLIK1:bozuk")
        assertNull(vm.importCustomActivity())
        assertNotNull(vm.customImportError)
        assertEquals(Screen.CUSTOM_IMPORT, vm.screen)
        vm.back()
        assertEquals(Screen.ACTIVITIES, vm.screen)
    }
}
