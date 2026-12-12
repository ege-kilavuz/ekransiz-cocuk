package com.ekransizcocuk

import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.AfterMood
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.LogEntry
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.data.Mood
import com.ekransizcocuk.data.UserState
import com.ekransizcocuk.data.UserStateStore
import com.ekransizcocuk.ui.AppViewModel
import com.ekransizcocuk.ui.QuickFilter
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

private class InMemoryStore(var state: UserState = UserState()) : UserStateStore {
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private lateinit var store: InMemoryStore
    private lateinit var vm: AppViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        store = InMemoryStore()
        vm = AppViewModel(store)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `katalog ids are unique`() {
        val ids = Catalog.activities.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(Catalog.activities.size >= 45)
    }

    @Test
    fun `every activity has steps and a tip`() {
        Catalog.activities.forEach { activity ->
            assertTrue(activity.id, activity.steps.isNotEmpty())
            assertTrue(activity.id, activity.tip.isNotBlank())
            assertTrue(activity.id, activity.gains.isNotEmpty())
        }
    }

    @Test
    fun `small parts are hidden for 6 to 24 months`() {
        vm.setAge(0)
        val activities = vm.ageActivities()
        assertTrue(activities.isNotEmpty())
        assertTrue(activities.none { it.hasSmallPart })
    }

    @Test
    fun `small parts are allowed for older children`() {
        vm.setAge(3)
        assertTrue(vm.ageActivities().any { it.hasSmallPart })
    }

    @Test
    fun `mood filter returns matching activities`() {
        vm.setAge(2)
        vm.toggleMood(Mood.ENERJIK)
        val (list, fallback) = vm.homeActivities()
        assertFalse(fallback)
        assertTrue(list.isNotEmpty())
        assertTrue(list.all { Mood.ENERJIK in it.moods })
    }

    @Test
    fun `mood filter falls back to all age activities when nothing matches`() {
        vm.setAge(0)
        // 6-12 ay için "bil" ağırlıklı sadece context oyunları var; mood filtresi boş kalırsa fallback olmalı.
        vm.toggleMood(Mood.HIRCIN)
        val (list, _) = vm.homeActivities()
        assertTrue(list.isNotEmpty())
    }

    @Test
    fun `material filter only shows activities whose materials are all available`() {
        vm.setAge(3)
        vm.toggleMaterial(Material.MINDER)
        val matches = vm.materialMatches()
        assertTrue(matches.isNotEmpty())
        assertTrue(matches.all { it.materials.all { m -> m == Material.MINDER } })
    }

    @Test
    fun `almost matches list activities missing exactly one material`() {
        vm.setAge(3)
        vm.toggleMaterial(Material.KAP)
        vm.toggleMaterial(Material.SU)
        val almost = vm.almostMatches()
        almost.forEach { activity ->
            val missing = activity.materials.filter { it != Material.KAP && it != Material.SU }
            assertEquals(1, missing.size)
        }
    }

    @Test
    fun `favorites are saved to the store`() {
        val id = Catalog.activities.first().id
        vm.toggleFavorite(id)
        assertTrue(id in store.state.favorites)
        vm.toggleFavorite(id)
        assertFalse(id in store.state.favorites)
    }

    @Test
    fun `saving journal adds a log entry worth 30 points`() {
        val activity = Catalog.activities.first()
        vm.openActivity(activity.id)
        vm.startJournal()
        vm.chooseJournalMood(AfterMood.SAKIN)
        vm.chooseJournalMinutes(45)
        vm.toggleObservation("g")
        vm.saveJournal()

        assertEquals(1, store.state.logs.size)
        val entry = store.state.logs.first()
        assertEquals(activity.id, entry.activityId)
        assertEquals(45, entry.minutes)
        assertTrue(entry.eyeContact)
        assertEquals(30, vm.stats().totalPoints)
    }

    @Test
    fun `streak counts consecutive days`() {
        val today = vm.today
        val logs = listOf(today, today - 1, today - 2, today - 5).map { day ->
            LogEntry(
                day = day,
                activityId = "a1",
                domain = Domain.DIL,
                value = "Sevgi",
                moodAfter = AfterMood.IYI.key,
                minutes = 30,
                eyeContact = true,
                processPraise = true,
                laughed = false,
                wasHircin = false
            )
        }
        store.state = UserState(logs = logs)
        val freshVm = AppViewModel(store)
        assertEquals(3, freshVm.stats().bestStreak)
    }

    @Test
    fun `csv export includes header and one row per log`() {
        val today = vm.today
        store.state = UserState(
            logs = listOf(
                LogEntry(today, "a1", Domain.DIL, "Sevgi, güven", AfterMood.SAKIN.key, 30, true, false, true, false)
            )
        )
        val freshVm = AppViewModel(store)
        val csv = freshVm.csvData()
        val lines = csv.lines()
        assertEquals(2, lines.size)
        assertTrue(lines[0].startsWith("tarih,etkinlik,gelisim"))
        // Virgül içeren değer tırnaklanmalı.
        assertTrue(lines[1].contains("\"Sevgi, güven\""))
    }

    @Test
    fun `activity of the day is stable for the same day`() {
        val first = Catalog.activityOfTheDay(2, 20_000)
        val second = Catalog.activityOfTheDay(2, 20_000)
        assertEquals(first?.id, second?.id)
        assertTrue(first!!.isAgeAppropriate(2))
        assertTrue(first.isSafeFor(2))
    }

    @Test
    fun `search finds activities by material label`() {
        vm.setAge(3)
        vm.setSearch("minder")
        val results = vm.filteredActivities()
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { activity -> activity.materials.any { it == Material.MINDER } })
    }

    @Test
    fun `not played filter excludes activities logged today`() {
        val activity = Catalog.activities.first { it.isAgeAppropriate(3) && !it.hasSmallPart }
        store.state = UserState(
            ageIndex = 3,
            logs = listOf(
                LogEntry(
                    day = vm.today,
                    activityId = activity.id,
                    domain = activity.domain,
                    value = activity.value,
                    moodAfter = AfterMood.IYI.key,
                    minutes = 30,
                    eyeContact = false,
                    processPraise = false,
                    laughed = false,
                    wasHircin = false
                )
            )
        )
        val freshVm = AppViewModel(store)
        freshVm.setAge(3)
        freshVm.chooseQuickFilter(QuickFilter.NOT_PLAYED)
        val results = freshVm.filteredActivities()
        assertTrue(results.none { it.id == activity.id })
    }

    @Test
    fun `timer target follows age group focus minutes`() {
        vm.setAge(0)
        assertEquals(4 * 60, vm.targetSeconds)
        vm.setAge(4)
        assertEquals(18 * 60, vm.targetSeconds)
    }

    @Test
    fun `going back from detail returns to originating tab`() {
        vm.go(com.ekransizcocuk.ui.Screen.ACTIVITIES)
        vm.openActivity(Catalog.activities.first().id)
        assertEquals(com.ekransizcocuk.ui.Screen.DETAIL, vm.screen)
        vm.back()
        assertEquals(com.ekransizcocuk.ui.Screen.ACTIVITIES, vm.screen)
    }

    @Test
    fun `activity ages map to valid age groups`() {
        val maxIndex = com.ekransizcocuk.data.AgeGroup.entries.lastIndex
        Catalog.activities.forEach { activity ->
            assertTrue(activity.id, activity.ages.isNotEmpty())
            activity.ages.forEach { index -> assertTrue(activity.id, index in 0..maxIndex) }
        }
    }

    @Test
    fun `domain filter narrows the activity list`() {
        vm.setAge(3)
        vm.setDomain(Domain.BIL)
        val results: List<Activity> = vm.filteredActivities()
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.domain == Domain.BIL })
    }

    @Test
    fun `video screen keeps daily tab and returns to daily on back`() {
        vm.go(com.ekransizcocuk.ui.Screen.DAILY)
        vm.go(com.ekransizcocuk.ui.Screen.VIDEO)
        assertEquals(com.ekransizcocuk.ui.Screen.VIDEO, vm.screen)
        assertEquals(com.ekransizcocuk.ui.Screen.DAILY, vm.currentTab())
        assertTrue(vm.canGoBack())
        vm.back()
        assertEquals(com.ekransizcocuk.ui.Screen.DAILY, vm.screen)
    }
}
