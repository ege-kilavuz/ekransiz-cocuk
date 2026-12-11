package com.ekransizcocuk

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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class OnboardingStore(var state: UserState = UserState()) : UserStateStore {
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingFlowTest {

    private lateinit var store: OnboardingStore
    private lateinit var vm: AppViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        store = OnboardingStore()
        vm = AppViewModel(store)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `yeni kurulumda tanitim gerekir`() {
        assertFalse(vm.user.onboardingDone)
    }

    @Test
    fun `tanitim tamamlaninca yas kaydedilir`() {
        vm.completeOnboarding(3)

        assertTrue(vm.user.onboardingDone)
        assertEquals(3, vm.user.ageIndex)
        assertEquals(vm.user, store.state)
    }

    @Test
    fun `gecersiz yas guvenli araliga cekilir`() {
        vm.completeOnboarding(99)

        assertTrue(vm.user.onboardingDone)
        assertEquals(4, vm.user.ageIndex)
    }

    @Test
    fun `hatirlatici tercihleri kaydedilir`() {
        vm.setRemindersEnabled(true)
        vm.setReminderHour(21)

        assertTrue(vm.user.remindersEnabled)
        assertEquals(21, vm.user.reminderHour)
        assertEquals(vm.user, store.state)
    }

    @Test
    fun `hatirlatici saati sinirlanir`() {
        vm.setReminderHour(42)
        assertEquals(23, vm.user.reminderHour)

        vm.setReminderHour(-3)
        assertEquals(0, vm.user.reminderHour)
    }
}
