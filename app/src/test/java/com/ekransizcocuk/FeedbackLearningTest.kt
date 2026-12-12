package com.ekransizcocuk

import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.ActivityFeedback
import com.ekransizcocuk.data.AfterMood
import com.ekransizcocuk.data.Difficulty
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.FeedbackLearning
import com.ekransizcocuk.data.FeedbackTag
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FeedbackStore(var state: UserState = UserState()) : UserStateStore {
    override fun load(): UserState = state
    override fun save(state: UserState) {
        this.state = state
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FeedbackLearningTest {

    private lateinit var store: FeedbackStore
    private lateinit var vm: AppViewModel

    private fun activity(
        id: String,
        domain: Domain,
        materials: List<Material> = emptyList(),
        prep: Int = 0
    ) = Activity(
        id = id,
        title = "Etkinlik $id",
        ages = listOf(1),
        domain = domain,
        materials = materials,
        prepMinutes = prep,
        gains = listOf("Test"),
        value = "Merak",
        steps = listOf("Adım"),
        tip = "İpucu"
    )

    private fun feedback(
        id: String,
        mood: AfterMood = AfterMood.SAKIN,
        difficulty: Difficulty = Difficulty.TAM,
        repeat: Boolean = true,
        tags: Set<FeedbackTag> = setOf(FeedbackTag.SEVDI)
    ) = ActivityFeedback(
        activityId = id,
        day = 1,
        createdAt = 1L,
        mood = mood,
        difficulty = difficulty,
        repeatWanted = repeat,
        tags = tags
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        store = FeedbackStore()
        vm = AppViewModel(store)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `olumlu geri bildirim puani yuksek olumsuz dusuk`() {
        val good = feedback("a")
        val bad = feedback(
            "a",
            mood = AfterMood.ZOR,
            difficulty = Difficulty.ZOR,
            repeat = false,
            tags = setOf(FeedbackTag.KISA_DIKKAT, FeedbackTag.MALZEME_ZOR)
        )
        assertTrue(FeedbackLearning.scoreOf(good) > 5)
        assertTrue(FeedbackLearning.scoreOf(bad) < 0)
    }

    @Test
    fun `tek kotu deneyim puani sinirlar`() {
        val entries = listOf(
            feedback("a", mood = AfterMood.ZOR, difficulty = Difficulty.ZOR, repeat = false, tags = emptySet()),
            feedback("a", mood = AfterMood.ZOR, difficulty = Difficulty.ZOR, repeat = false, tags = emptySet())
        )
        assertEquals(-10, FeedbackLearning.activityScore(entries, "a"))
    }

    @Test
    fun `oneriler sevilen alani ve etkinligi one cikarir`() {
        val liked = activity("liked", Domain.MOTOR)
        val other = activity("other", Domain.DIL)
        val feedback = listOf(
            feedback("liked"),
            feedback("liked"),
            feedback("liked")
        )
        val result = FeedbackLearning.suggest(listOf(other, liked), feedback)
        assertEquals("liked", result.first().activity.id)
        assertTrue(result.first().score > result.last().score)
    }

    @Test
    fun `cok zorlanilan etkinlik onerilmez`() {
        val hard = activity("hard", Domain.BIL)
        val easy = activity("easy", Domain.MOTOR)
        val entries = listOf(
            feedback("hard", mood = AfterMood.ZOR, difficulty = Difficulty.ZOR, repeat = false, tags = emptySet()),
            feedback("hard", mood = AfterMood.ZOR, difficulty = Difficulty.ZOR, repeat = false, tags = emptySet())
        )
        val result = FeedbackLearning.suggest(listOf(hard, easy), entries, limit = 5)
        assertFalse(result.any { it.activity.id == "hard" })
    }

    @Test
    fun `bugun oynanan etkinlik geri plana duser`() {
        val a = activity("a", Domain.MOTOR)
        val b = activity("b", Domain.MOTOR)
        val result = FeedbackLearning.suggest(
            activities = listOf(a, b),
            feedback = emptyList(),
            playedToday = setOf("a")
        )
        assertEquals("b", result.first().activity.id)
    }

    @Test
    fun `geri bildirim yoksa oneri nedeni kesif olur`() {
        val result = FeedbackLearning.suggest(listOf(activity("a", Domain.MOTOR)), emptyList())
        assertEquals(1, result.size)
        assertTrue(result.first().reason.contains("keşfetmeye", ignoreCase = true))
    }

    @Test
    fun `uc geri bildirimden sonra icgoru uretilir`() {
        val activities = listOf(activity("a", Domain.MOTOR))
        val entries = listOf(feedback("a"), feedback("a"), feedback("a"))
        val insight = FeedbackLearning.insight(entries, activities)
        assertNotNull(insight)
        assertTrue(insight!!.isNotBlank())
    }

    @Test
    fun `gunluk kaydi geri bildirim olarak saklanir`() {
        val activity = vm.ageActivities().first()
        vm.openActivity(activity.id)
        vm.startJournal()
        vm.chooseJournalMood(AfterMood.SAKIN)
        vm.chooseJournalDifficulty(Difficulty.ZOR)
        vm.toggleJournalRepeat()
        vm.toggleJournalTag(FeedbackTag.SEVDI)
        vm.toggleJournalTag(FeedbackTag.SAKINLESTI)
        vm.saveJournal()

        assertEquals(Screen.STATS, vm.screen)
        val saved = store.state.feedback.last()
        assertEquals(activity.id, saved.activityId)
        assertEquals(AfterMood.SAKIN, saved.mood)
        assertEquals(Difficulty.ZOR, saved.difficulty)
        assertTrue(saved.repeatWanted)
        assertEquals(setOf(FeedbackTag.SEVDI, FeedbackTag.SAKINLESTI), saved.tags)
        assertEquals(1, store.state.logs.size)
    }

    @Test
    fun `yeni gunluk onceki geri bildirim secimlerini sifirlar`() {
        vm.chooseJournalDifficulty(Difficulty.ZOR)
        vm.toggleJournalRepeat()
        vm.toggleJournalTag(FeedbackTag.SEVDI)
        vm.startJournal()

        assertEquals(Difficulty.TAM, vm.journalDifficulty)
        assertFalse(vm.journalRepeatWanted)
        assertTrue(vm.journalTags.isEmpty())
    }

    @Test
    fun `geri bildirim yedege yazilir ve geri okunur`() {
        val entry = feedback(
            "a",
            mood = AfterMood.IYI,
            difficulty = Difficulty.KOLAY,
            tags = setOf(FeedbackTag.KENDI_BASLADI, FeedbackTag.SEVDI)
        )
        val text = UserBackup.encode(UserState(feedback = listOf(entry)), exportedAt = 42L)
        val restored = UserBackup.decode(text)

        assertTrue(restored.ok)
        assertEquals(1, restored.state!!.feedback.size)
        val read = restored.state!!.feedback.first()
        assertEquals("a", read.activityId)
        assertEquals(AfterMood.IYI, read.mood)
        assertEquals(Difficulty.KOLAY, read.difficulty)
        assertTrue(read.repeatWanted)
        assertEquals(setOf(FeedbackTag.KENDI_BASLADI, FeedbackTag.SEVDI), read.tags)
    }
}
