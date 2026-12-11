package com.ekransizcocuk

import com.ekransizcocuk.data.LogEntry
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.UserBackup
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

private class MemoryStore(var state: UserState = UserState()) : UserStateStore {
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BackupRestoreFlowTest {

    private lateinit var store: MemoryStore
    private lateinit var vm: AppViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        store = MemoryStore()
        vm = AppViewModel(store)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `gecerli yedek once onaya sunulur`() {
        val state = UserState(
            ageIndex = 3,
            favorites = setOf("a1"),
            logs = listOf(
                LogEntry(
                    day = 20_000,
                    activityId = "a1",
                    domain = Domain.BIL,
                    value = "Merak",
                    moodAfter = "sakin",
                    minutes = 20,
                    eyeContact = true,
                    processPraise = false,
                    laughed = true,
                    wasHircin = false
                )
            )
        )
        vm.prepareRestore(UserBackup.encode(state))

        assertNull(vm.restoreError)
        assertNotNull(vm.pendingRestore)
        assertEquals(1, vm.pendingRestore?.logCount)
        // Onaylanana kadar mevcut veri değişmez.
        assertEquals(0, vm.user.logs.size)
    }

    @Test
    fun `onaylanan yedek uygulanir ve kaydedilir`() {
        val current = UserState(ageIndex = 1, favorites = setOf("eski"))
        store.state = current
        vm = AppViewModel(store)

        val incoming = UserState(
            ageIndex = 4,
            favorites = setOf("yeni"),
            logs = emptyList()
        )
        vm.prepareRestore(UserBackup.encode(incoming))
        vm.applyRestore()

        assertNull(vm.pendingRestore)
        assertEquals(4, vm.user.ageIndex)
        assertEquals(setOf("yeni"), vm.user.favorites)
        assertEquals(vm.user, store.state)
    }

    @Test
    fun `gecersiz yedek mevcut veriyi degistirmez`() {
        val current = UserState(ageIndex = 2, favorites = setOf("a1"))
        store.state = current
        vm = AppViewModel(store)

        vm.prepareRestore("bu bir yedek degil")

        assertFalse(vm.restoreError.isNullOrBlank())
        assertNull(vm.pendingRestore)
        assertEquals(current, vm.user)
    }

    @Test
    fun `vazgecince aday temizlenir`() {
        vm.prepareRestore(UserBackup.encode(UserState(ageIndex = 3)))
        assertNotNull(vm.pendingRestore)

        vm.cancelRestore()

        assertNull(vm.pendingRestore)
        assertNull(vm.restoreError)
    }

    @Test
    fun `yedek dosya adi tarih icerir`() {
        val name = vm.backupFileName()
        assertTrue(name.startsWith("ekransiz-cocuk-yedek-"))
        assertTrue(name.endsWith(".json"))
    }

    @Test
    fun `yedek json mevcut durumu yansitir`() {
        vm.setAge(3)
        vm.toggleFavorite("a1")

        val restore = UserBackup.decode(vm.backupJson())

        assertTrue(restore.ok)
        assertEquals(3, restore.state!!.ageIndex)
        assertTrue(restore.state!!.favorites.contains("a1"))
    }
}
