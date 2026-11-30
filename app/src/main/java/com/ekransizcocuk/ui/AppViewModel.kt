package com.ekransizcocuk.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.AfterMood
import com.ekransizcocuk.data.AgeGroup
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.Context
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.LogEntry
import com.ekransizcocuk.data.Mood
import com.ekransizcocuk.data.UserState
import com.ekransizcocuk.data.UserStateStore
import com.ekransizcocuk.data.formatMinutes
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class Screen { HOME, ACTIVITIES, MATERIALS, DAILY, STATS, DETAIL, JOURNAL }

enum class QuickFilter(val label: String) {
    ALL("Tümü"),
    FAVORITES("⭐ Favoriler"),
    NOT_PLAYED("🆕 Bugün oynanmadı")
}

enum class ActivitySort(val label: String) {
    SMART("Akıllı sıra"),
    SHORTEST_PREP("En kısa hazırlık"),
    MOST_PLAYED("En çok oynanan"),
    ALPHABETIC("A-Z");

    fun next(): ActivitySort = entries[(ordinal + 1) % entries.size]
}

data class BottomTab(val screen: Screen, val emoji: String, val label: String)

val BottomTabs = listOf(
    BottomTab(Screen.HOME, "🏠", "Ana ekran"),
    BottomTab(Screen.ACTIVITIES, "🎯", "Etkinlikler"),
    BottomTab(Screen.MATERIALS, "🧺", "Malzemeler"),
    BottomTab(Screen.DAILY, "⏱️", "Kurtarıcı"),
    BottomTab(Screen.STATS, "📊", "Karne")
)

data class StatsSnapshot(
    val weekLogs: List<LogEntry>,
    val weekMinutes: Int,
    val domainCounts: Map<Domain, Int>,
    val calmCount: Int,
    val bestStreak: Int,
    val processPraiseCount: Int,
    val allCalmCount: Int,
    val totalPoints: Int,
    val todayCount: Int,
    val weekValueCounts: List<Pair<String, Int>>,
    val todayLogs: List<LogEntry>
)

class AppViewModel(private val repository: UserStateStore) : ViewModel() {

    var user by mutableStateOf(repository.load())
        private set

    var screen by mutableStateOf(Screen.HOME)
        private set

    private var returnScreen by mutableStateOf(Screen.HOME)
    var selectedActivityId by mutableStateOf<String?>(null)
        private set

    var mood by mutableStateOf<Mood?>(null)
        private set
    var selectedMaterials by mutableStateOf<Set<com.ekransizcocuk.data.Material>>(emptySet())
        private set
    var domainFilter by mutableStateOf<Domain?>(null)
        private set
    var context by mutableStateOf(Context.MUTFAK)
        private set
    var showHomeList by mutableStateOf(false)
        private set

    var searchQuery by mutableStateOf("")
        private set
    var quickFilter by mutableStateOf(QuickFilter.ALL)
        private set
    var activityMood by mutableStateOf<Mood?>(null)
        private set
    var activitySort by mutableStateOf(ActivitySort.SMART)
        private set

    var showCsv by mutableStateOf(false)
        private set
    var resetArmed by mutableStateOf(false)
        private set

    var stepsDone by mutableStateOf<Set<Int>>(emptySet())
        private set
    var elapsedSeconds by mutableIntStateOf(0)
        private set
    var timerRunning by mutableStateOf(false)
        private set

    var journalMood by mutableStateOf<AfterMood?>(null)
        private set
    var journalMinutes by mutableIntStateOf(30)
        private set
    var journalObservations by mutableStateOf<Set<String>>(emptySet())
        private set

    var toast by mutableStateOf<String?>(null)
        private set
    private var toastJob: Job? = null
    private var timerJob: Job? = null

    val ageIndex: Int get() = user.ageIndex
    val ageGroup: AgeGroup get() = AgeGroup.entries[user.ageIndex]
    val selectedActivity: Activity? get() = Catalog.find(selectedActivityId)
    val targetSeconds: Int get() = ageGroup.focusMinutes * 60
    val remainingSeconds: Int get() = (targetSeconds - elapsedSeconds).coerceAtLeast(0)
    val timerProgress: Float
        get() = if (targetSeconds == 0) 0f else (elapsedSeconds.toFloat() / targetSeconds).coerceIn(0f, 1f)

    val today: Int get() = dayNumber()

    // ---------------------------------------------------------------- gezinme

    fun go(next: Screen) {
        stopTimer()
        screen = next
        resetArmed = false
        if (next != Screen.JOURNAL) journalMood = null
    }

    fun openActivity(id: String) {
        returnScreen = if (screen == Screen.DETAIL || screen == Screen.JOURNAL) returnScreen else screen
        selectedActivityId = id
        stepsDone = emptySet()
        elapsedSeconds = 0
        stopTimer()
        screen = Screen.DETAIL
    }

    fun back() {
        when (screen) {
            Screen.DETAIL -> go(returnScreen)
            Screen.JOURNAL -> go(Screen.DETAIL)
            Screen.HOME -> Unit
            else -> go(Screen.HOME)
        }
    }

    fun canGoBack(): Boolean = screen != Screen.HOME

    fun currentTab(): Screen = when (screen) {
        Screen.DETAIL -> returnScreen
        Screen.JOURNAL -> returnScreen
        else -> screen
    }

    // ---------------------------------------------------------------- ana ekran

    fun setAge(index: Int) {
        if (index !in AgeGroup.entries.indices) return
        user = user.copy(ageIndex = index)
        showHomeList = false
        persist()
    }

    fun toggleMood(m: Mood) {
        mood = if (mood == m) null else m
        showHomeList = false
    }

    fun showList() {
        showHomeList = true
    }

    /** Ruh haline uygun oyunlar; tam eşleşme yoksa yaş grubunun tamamı döner. */
    fun homeActivities(): Pair<List<Activity>, Boolean> {
        val eligible = ageActivities()
        val selected = mood ?: return eligible to false
        val filtered = eligible.filter { selected in it.moods }
        return if (filtered.isNotEmpty()) filtered to false else eligible to true
    }

    fun ageActivities(): List<Activity> = Catalog.activities.filter {
        it.context == null && it.isAgeAppropriate(ageIndex) && it.isSafeFor(ageIndex)
    }

    fun randomActivity() {
        val pool = homeActivities().first
        if (pool.isEmpty()) return
        openActivity(pool.random().id)
    }

    fun activityOfTheDay(): Activity? = Catalog.activityOfTheDay(ageIndex, today)

    // ---------------------------------------------------------------- etkinlikler

    fun setSearch(query: String) {
        searchQuery = query
    }

    fun chooseQuickFilter(filter: QuickFilter) {
        quickFilter = filter
    }

    fun chooseActivityMood(m: Mood?) {
        activityMood = if (activityMood == m) null else m
    }

    fun chooseActivitySort(sort: ActivitySort) {
        activitySort = sort
    }

    fun cycleSort() {
        activitySort = activitySort.next()
    }

    fun setDomain(domain: Domain?) {
        domainFilter = domain
    }

    fun filteredActivities(): List<Activity> {
        val query = searchQuery.trim().lowercase(Locale("tr", "TR"))
        var list = Catalog.activities.filter {
            it.context == null && it.isAgeAppropriate(ageIndex) && it.isSafeFor(ageIndex)
        }

        domainFilter?.let { d -> list = list.filter { it.domain == d } }
        activityMood?.let { m -> list = list.filter { m in it.moods } }

        list = when (quickFilter) {
            QuickFilter.ALL -> list
            QuickFilter.FAVORITES -> list.filter { it.id in user.favorites }
            QuickFilter.NOT_PLAYED -> list.filter { activity ->
                user.logs.none { it.activityId == activity.id && it.day == today }
            }
        }

        if (query.isNotEmpty()) {
            list = list.filter { activity ->
                activity.title.lowercase(Locale("tr", "TR")).contains(query) ||
                    activity.gains.any { it.lowercase(Locale("tr", "TR")).contains(query) } ||
                    activity.value.lowercase(Locale("tr", "TR")).contains(query) ||
                    activity.materials.any { it.label.lowercase(Locale("tr", "TR")).contains(query) }
            }
        }

        return when (activitySort) {
            ActivitySort.SMART -> list.sortedWith(
                compareByDescending<Activity> { activity -> activityMood?.let { it in activity.moods } == true }
                    .thenByDescending { playCount(it.id) }
                    .thenBy { it.prepMinutes }
                    .thenBy { it.title }
            )
            ActivitySort.SHORTEST_PREP -> list.sortedWith(
                compareBy<Activity> { it.prepMinutes }.thenBy { it.title }
            )
            ActivitySort.MOST_PLAYED -> list.sortedWith(
                compareByDescending<Activity> { playCount(it.id) }.thenBy { it.title }
            )
            ActivitySort.ALPHABETIC -> list.sortedBy { it.title }
        }
    }

    fun playCount(activityId: String): Int = user.logs.count { it.activityId == activityId }

    fun playedToday(activityId: String): Boolean =
        user.logs.any { it.activityId == activityId && it.day == today }

    fun toggleFavorite(activityId: String) {
        user = if (activityId in user.favorites) {
            user.copy(favorites = user.favorites - activityId)
        } else {
            user.copy(favorites = user.favorites + activityId)
        }
        persist()
    }

    fun favoriteActivities(): List<Activity> =
        Catalog.activities.filter { it.id in user.favorites }

    // ---------------------------------------------------------------- malzemeler

    fun toggleMaterial(material: com.ekransizcocuk.data.Material) {
        selectedMaterials = if (material in selectedMaterials) {
            selectedMaterials - material
        } else {
            selectedMaterials + material
        }
    }

    fun clearMaterials() {
        selectedMaterials = emptySet()
    }

    fun availableMaterials(): List<com.ekransizcocuk.data.Material> =
        com.ekransizcocuk.data.Material.entries.filter { ageIndex > 1 || !it.smallPart }

    fun materialMatches(): List<Activity> {
        return ageActivities()
            .filter { domainFilter == null || it.domain == domainFilter }
            .filter { activity -> activity.materials.all { it in selectedMaterials } }
    }

    fun almostMatches(): List<Activity> {
        if (selectedMaterials.isEmpty()) return emptyList()
        return ageActivities()
            .filter { domainFilter == null || it.domain == domainFilter }
            .filter { activity ->
                val missing = activity.materials.filter { it !in selectedMaterials }
                missing.size == 1 && activity.materials.isNotEmpty()
            }
    }

    fun missingMaterial(activity: Activity): com.ekransizcocuk.data.Material? =
        activity.materials.firstOrNull { it !in selectedMaterials }

    // ---------------------------------------------------------------- günlük hayat

    fun selectContext(ctx: Context) {
        context = ctx
    }

    fun contextActivities(): List<Activity> = Catalog.activities.filter {
        it.context == context && it.isAgeAppropriate(ageIndex) && it.isSafeFor(ageIndex)
    }

    fun toggleChecklist(item: String) {
        user = if (item in user.checklist) {
            user.copy(checklist = user.checklist - item)
        } else {
            user.copy(checklist = user.checklist + item)
        }
        persist()
    }

    fun markToyRotationDone() {
        user = user.copy(lastRotationDay = today)
        persist()
        showToast("Oyuncak rotasyonu kaydedildi. 2 hafta sonra kutuyu açın 🧸")
    }

    fun rotationDaysAgo(): Int? = user.lastRotationDay?.let { today - it }

    // ---------------------------------------------------------------- detay & sayaç

    fun toggleStep(index: Int) {
        stepsDone = if (index in stepsDone) stepsDone - index else stepsDone + index
    }

    fun toggleTimer() {
        if (timerRunning) {
            stopTimer()
            return
        }
        if (elapsedSeconds >= targetSeconds) elapsedSeconds = 0
        timerRunning = true
        timerJob = viewModelScope.launch {
            while (isActive && timerRunning) {
                delay(1_000)
                if (!timerRunning) break
                elapsedSeconds += 1
                if (elapsedSeconds >= targetSeconds) {
                    timerRunning = false
                    showToast("${ageGroup.label} için ideal odak süresi doldu. Birlikte esneyip mola verin 🌿")
                    break
                }
            }
        }
    }

    fun stopTimer() {
        timerRunning = false
        timerJob?.cancel()
        timerJob = null
    }

    fun resetTimer() {
        stopTimer()
        elapsedSeconds = 0
    }

    fun shareMessage(activity: Activity): String = buildString {
        appendLine("🌱 EkransızÇocuk · ${activity.title}")
        appendLine("👶 ${activity.ageLabel} · ${activity.domain.label} · ${activity.prepLabel}")
        appendLine()
        activity.steps.forEachIndexed { index, step -> appendLine("${index + 1}. $step") }
        appendLine()
        appendLine("💡 ${activity.tip}")
        appendLine()
        append("Ekransız bir an için birlikte oynayalım 💚")
    }

    // ---------------------------------------------------------------- günlük

    fun startJournal() {
        journalMood = null
        journalMinutes = 30
        journalObservations = emptySet()
        stopTimer()
        screen = Screen.JOURNAL
    }

    fun chooseJournalMood(m: AfterMood) {
        journalMood = m
    }

    fun chooseJournalMinutes(minutes: Int) {
        journalMinutes = minutes
    }

    fun toggleObservation(key: String) {
        journalObservations = if (key in journalObservations) {
            journalObservations - key
        } else {
            journalObservations + key
        }
    }

    fun saveJournal() {
        val activity = selectedActivity ?: return
        val moodAfter = journalMood ?: return
        val entry = LogEntry(
            day = today,
            activityId = activity.id,
            domain = activity.domain,
            value = activity.value,
            moodAfter = moodAfter.key,
            minutes = journalMinutes,
            eyeContact = "g" in journalObservations,
            processPraise = "p" in journalObservations,
            laughed = "c" in journalObservations,
            wasHircin = Mood.HIRCIN in activity.moods
        )
        user = user.copy(logs = user.logs + entry)
        persist()
        showToast("+30 puan! Karneye eklendi 🎉")
        screen = Screen.STATS
    }

    // ---------------------------------------------------------------- karne

    fun stats(): StatsSnapshot {
        val now = today
        val week = user.logs.filter { it.day in (now - 6)..now }
        val domainCounts = week.groupingBy { it.domain }.eachCount()

        var bestStreak = 0
        var run = 0
        val days = user.logs.map { it.day }.distinct().sorted()
        days.forEachIndexed { i, day ->
            run = if (i > 0 && day == days[i - 1] + 1) run + 1 else 1
            if (run > bestStreak) bestStreak = run
        }

        val valueCounts = week.groupingBy { it.value }.eachCount()
            .toList()
            .sortedByDescending { it.second }
            .take(4)

        return StatsSnapshot(
            weekLogs = week,
            weekMinutes = week.sumOf { it.minutes },
            domainCounts = domainCounts,
            calmCount = week.count { it.wasHircin && it.moodAfter == AfterMood.SAKIN.key },
            bestStreak = bestStreak,
            processPraiseCount = user.logs.count { it.processPraise },
            allCalmCount = user.logs.count { it.wasHircin && it.moodAfter == AfterMood.SAKIN.key },
            totalPoints = user.logs.size * 30,
            todayCount = user.logs.count { it.day == now },
            weekValueCounts = valueCounts,
            todayLogs = week.sortedByDescending { it.day }.take(5)
        )
    }

    fun csvData(): String {
        val header = "tarih,etkinlik,gelisim,kok_deger,ruh_hali,dakika,goz_temasi,surec_ovgusu,birlikte_gulme"
        val rows = user.logs.map { entry ->
            val activity = Catalog.find(entry.activityId)
            listOf(
                dateForCsv(entry.day),
                activity?.title ?: entry.activityId,
                entry.domain.label,
                entry.value,
                entry.moodAfter,
                entry.minutes.toString(),
                if (entry.eyeContact) "1" else "0",
                if (entry.processPraise) "1" else "0",
                if (entry.laughed) "1" else "0"
            ).joinToString(",") { csvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun toggleCsv() {
        showCsv = !showCsv
    }

    fun requestReset() {
        if (resetArmed) {
            user = user.copy(logs = emptyList())
            persist()
            resetArmed = false
            showToast("Kayıtlar silindi")
        } else {
            resetArmed = true
        }
    }

    fun cancelReset() {
        resetArmed = false
    }

    fun showToast(message: String) {
        toast = message
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(2_400)
            if (toast == message) toast = null
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        toast = null
    }

    private fun persist() {
        repository.save(user)
    }

    private fun dayNumber(): Int {
        val now = System.currentTimeMillis()
        val offset = Calendar.getInstance().let {
            it.get(Calendar.ZONE_OFFSET) + it.get(Calendar.DST_OFFSET)
        }
        return Math.floorDiv(now / 60_000 - offset / 60_000, 1_440L).toInt()
    }

    private fun dateForCsv(day: Int): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(day * 86_400_000L))

    private fun csvCell(value: String): String =
        if (value.contains(',') || value.contains('"')) "\"${value.replace("\"", "\"\"")}\"" else value

    fun formatDate(day: Int): String =
        SimpleDateFormat("d MMMM", Locale("tr", "TR")).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(day * 86_400_000L))

    fun timerLabel(): String = formatMinutes(elapsedSeconds)
}
