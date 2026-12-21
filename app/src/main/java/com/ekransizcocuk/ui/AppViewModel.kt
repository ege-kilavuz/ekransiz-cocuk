package com.ekransizcocuk.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.ActivityFeedback
import com.ekransizcocuk.data.ActivityRegistry
import com.ekransizcocuk.data.ActivityRegistryBuilder
import com.ekransizcocuk.data.AfterMood
import com.ekransizcocuk.data.AgeGroup
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.CatalogImport
import com.ekransizcocuk.data.Context
import com.ekransizcocuk.data.CustomActivities
import com.ekransizcocuk.data.DefaultCatalogSources
import com.ekransizcocuk.data.Difficulty
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.FeedbackLearning
import com.ekransizcocuk.data.FeedbackTag
import com.ekransizcocuk.data.ImportIssue
import com.ekransizcocuk.data.ImportResult
import com.ekransizcocuk.data.LogEntry
import com.ekransizcocuk.data.Mood
import com.ekransizcocuk.data.RemoteCatalogClient
import com.ekransizcocuk.data.RemoteFetch
import com.ekransizcocuk.data.SafetyGuide
import com.ekransizcocuk.data.SafetyGuides
import com.ekransizcocuk.data.SampleExternalActivities
import com.ekransizcocuk.data.UserState
import com.ekransizcocuk.data.UserStateStore
import com.ekransizcocuk.data.UserBackup
import com.ekransizcocuk.data.currentDayNumber
import com.ekransizcocuk.data.formatMinutes
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class Screen {
    HOME, ACTIVITIES, MATERIALS, DAILY, STATS, DETAIL, JOURNAL, CATALOG, VIDEO, SAFETY_DETAIL,
    SAFETY_LIST, CUSTOM_ACTIVITY, CUSTOM_IMPORT, ALL_ACTIVITIES
}

enum class QuickFilter(val label: String) {
    ALL("Tümü"),
    FAVORITES("⭐ Favoriler"),
    NOT_PLAYED("🆕 Bugün oynanmadı")
}

enum class ActivitySort(val label: String) {
    FOR_YOU("🧠 Sana özel"),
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

enum class SyncState { IDLE, SYNCING, OK, FAILED, OFFLINE }

/** Dış katalogdan çözülen etkinlikler ve son içe aktarma raporu. */
data class ExternalCatalogState(
    val activities: List<Activity> = emptyList(),
    val hiddenIds: Set<String> = emptySet(),
    val issues: List<ImportIssue> = emptyList(),
    val format: String = "json",
    val images: Map<String, String> = emptyMap(),
    val stepImages: Map<String, String> = emptyMap()
) {
    val isEmpty: Boolean get() = activities.isEmpty()

    /** Görsel haritasındaki adres (yerleşik etkinlikler için de). */
    fun imageFor(activityId: String): String? = images[activityId]
}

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
    val todayLogs: List<LogEntry>,
    /** Son 7 günün dakika toplamı; bugün sonda. */
    val dailyMinutes: List<Int> = List(7) { 0 },
    /** Son 8 hafta (56 gün) için günlük etkinlik sayıları; bugün sonda. */
    val heatmapCounts: List<Int> = List(56) { 0 },
    /** Toplam oynanan farklı etkinlik / katalogdaki etkinlik. */
    val exploredCount: Int = 0,
    val catalogSize: Int = 0
)

class AppViewModel(
    private val repository: UserStateStore,
    /** Uygulama açılışında gömülü kaynaktan katalog çekilsin mi? Testlerde false. */
    private val autoSync: Boolean = false,
    /** Ağ çağrısı; testlerde sahte uygulama verilebilir. */
    private val fetch: suspend (String) -> RemoteFetch = { url -> RemoteCatalogClient.fetch(url) }
) : ViewModel() {

    var user by mutableStateOf(repository.load())
        private set

    var screen by mutableStateOf(Screen.HOME)
        private set

    private var returnScreen by mutableStateOf(Screen.HOME)

    /** Güvenlik listesinin geri döneceği sekme; detay dönüşünden bağımsızdır. */
    private var safetyListReturn by mutableStateOf(Screen.HOME)

    /** “Tüm Etkinlikler” ekranının geri döneceği ekran; detay dönüşünden bağımsızdır. */
    private var allActivitiesReturn by mutableStateOf(Screen.ACTIVITIES)
    var selectedActivityId by mutableStateOf<String?>(null)
        private set

    /** Güvenlik rehberi detayında gösterilen madde. */
    var selectedSafetyGuideId by mutableStateOf<String?>(null)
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
    var activitySort by mutableStateOf(ActivitySort.FOR_YOU)
        private set
    var galleryMode by mutableStateOf(false)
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
    var journalDifficulty by mutableStateOf(Difficulty.TAM)
        private set
    var journalRepeatWanted by mutableStateOf(false)
        private set
    var journalTags by mutableStateOf<Set<FeedbackTag>>(emptySet())
        private set

    var toast by mutableStateOf<String?>(null)
        private set
    private var toastJob: Job? = null
    private var timerJob: Job? = null

    // ---------------------------------------------------------------- kendi etkinliğim

    /** Form hangi ekrandan açıldıysa oraya dönülür. */
    private var customReturn by mutableStateOf(Screen.ACTIVITIES)
    private var editingCustomId by mutableStateOf<String?>(null)

    var customTitle by mutableStateOf("")
        private set
    var customAges by mutableStateOf<Set<Int>>(emptySet())
        private set
    var customDomain by mutableStateOf(Domain.MOTOR)
        private set
    var customMaterials by mutableStateOf<Set<com.ekransizcocuk.data.Material>>(emptySet())
        private set
    var customSteps by mutableStateOf("")
        private set
    var customGains by mutableStateOf("")
        private set
    var customValue by mutableStateOf("")
        private set
    var customTip by mutableStateOf("")
        private set
    var customError by mutableStateOf<String?>(null)
        private set

    var customImportText by mutableStateOf("")
        private set
    var customImportError by mutableStateOf<String?>(null)
        private set

    val editingCustom: Boolean get() = editingCustomId != null
    val customCount: Int get() = user.customActivities.size

    // ---------------------------------------------------------------- dış katalog

    /** Yerleşik + dış katalog birleşimi. Tüm ekranlar buradan beslenir. */
    var registry by mutableStateOf(ActivityRegistry(emptyList()))
        private set

    var external by mutableStateOf(ExternalCatalogState())
        private set

    var sourceUrl by mutableStateOf("")
        private set
    var importBusy by mutableStateOf(false)
        private set
    var importError by mutableStateOf<String?>(null)
        private set
    var importMessage by mutableStateOf<String?>(null)
        private set

    /** Otomatik güncelleme durumu (kullanıcıya sade bir gösterge olarak yansır). */
    var syncState by mutableStateOf(SyncState.IDLE)
        private set
    var syncError by mutableStateOf<String?>(null)
        private set
    /** Son güncellemede eklenen/güncellenen etkinlik sayısı. */
    var lastAddedCount by mutableIntStateOf(0)
        private set

    private val cloudCatalog: Boolean
        get() {
            val stored = user.externalSourceUrl
            return stored == null || stored in DefaultCatalogSources.urls
        }

    init {
        reloadExternalCatalog()
    }

    private fun reloadExternalCatalog() {
        val raw = user.externalCatalogRaw
        external = if (raw.isNullOrBlank()) {
            ExternalCatalogState()
        } else {
            val result = CatalogImport.decode(raw)
            ExternalCatalogState(
                activities = result.activities,
                hiddenIds = result.hiddenIds,
                issues = result.issues,
                format = result.format,
                images = result.images,
                stepImages = result.stepImages
            )
        }
        registry = ActivityRegistryBuilder.build(
            builtIn = Catalog.activities,
            external = external.activities,
            hiddenIds = external.hiddenIds,
            images = external.images,
            stepImages = external.stepImages,
            custom = user.customActivities
        )
    }

    val allActivities: List<Activity> get() = registry.activities
    val externalActivityCount: Int get() = external.activities.size
    val hiddenActivityCount: Int get() = external.hiddenIds.size
    val externalSource: String? get() = user.externalSourceLabel
    val externalSyncedAt: Long? get() = user.externalSyncedAt

    /** Kaynak gömülü bulut kataloğu mu, kullanıcı kendi kaynağını mı seçti? */
    val usingCloudCatalog: Boolean get() = cloudCatalog
    val cloudSourceLabel: String get() = DefaultCatalogSources.DISPLAY_LABEL

    fun findActivity(id: String?): Activity? = registry.find(id)

    // ---------------------------------------------------------------- kendi etkinliğim

    /** Kendi etkinliğini ekleme/düzenleme formunu açar; [id] verilirse düzenler. */
    fun openCustomForm(id: String? = null) {
        val existing = id?.let { registry.find(it) }
        fillCustomForm(existing)
        customReturn = if (screen == Screen.CUSTOM_ACTIVITY) customReturn else screen
        stopTimer()
        screen = Screen.CUSTOM_ACTIVITY
    }

    private fun fillCustomForm(existing: Activity?) {
        customError = null
        editingCustomId = existing?.id
        customTitle = existing?.title.orEmpty()
        customAges = existing?.ages?.toSet() ?: setOf(ageIndex)
        customDomain = existing?.domain ?: Domain.MOTOR
        customMaterials = existing?.materials?.toSet() ?: emptySet()
        customSteps = existing?.steps?.joinToString("\n").orEmpty()
        customGains = existing?.gains?.joinToString(", ").orEmpty()
        customValue = existing?.value.orEmpty()
        customTip = existing?.tip.orEmpty()
    }

    fun updateCustomTitle(value: String) {
        customTitle = value.take(80)
        customError = null
    }

    fun updateCustomSteps(value: String) {
        customSteps = value.take(1500)
        customError = null
    }

    fun updateCustomGains(value: String) {
        customGains = value.take(200)
    }

    fun updateCustomValue(value: String) {
        customValue = value.take(40)
    }

    fun updateCustomTip(value: String) {
        customTip = value.take(400)
    }

    fun toggleCustomAge(index: Int) {
        if (index !in AgeGroup.entries.indices) return
        customAges = if (index in customAges) customAges - index else customAges + index
        // 1 yaş altı seçildiyse küçük parçalı malzemeleri formdan da kaldır.
        if (0 in customAges) {
            customMaterials = customMaterials.filterNot { it.smallPart }.toSet()
        }
        customError = null
    }

    fun chooseCustomDomain(domain: Domain) {
        customDomain = domain
    }

    fun toggleCustomMaterial(material: com.ekransizcocuk.data.Material) {
        if (0 in customAges && material.smallPart) return
        customMaterials = if (material in customMaterials) {
            customMaterials - material
        } else {
            customMaterials + material
        }
    }

    /** Formu doğrular ve etkinliği kaydeder. Hata varsa [customError] dolar, `null` döner. */
    fun saveCustomActivity(): String? {
        val existing = editingCustomId?.let { registry.find(it) }
        val id = existing?.id ?: CustomActivities.newId(
            existingIds = allActivities.map { it.id }.toSet() + user.customActivities.map { it.id }
        )
        val built = CustomActivities.build(
            id = id,
            title = customTitle,
            ages = customAges,
            domain = customDomain,
            materials = customMaterials,
            stepsText = customSteps,
            gainsText = customGains,
            value = customValue,
            tip = customTip
        )
        if (built == null) {
            customError = when {
                customTitle.isBlank() -> "Etkinliğe bir başlık verin."
                customAges.isEmpty() -> "En az bir yaş grubu seçin."
                else -> "En az bir adım yazın (her satır ayrı adım)."
            }
            return null
        }
        val list = user.customActivities.toMutableList()
        val index = list.indexOfFirst { it.id == built.id }
        if (index >= 0) list[index] = built else list += built
        user = user.copy(customActivities = list)
        // 1 yaş altı seçildiyse küçük parçalı malzeme güvenlik için çıkarılmış olabilir.
        val removedSmallParts = built.materials.size < customMaterials.size
        reloadExternalCatalog()
        persist()
        editingCustomId = null
        customError = null
        showToast(
            if (existing != null) "Etkinlik güncellendi"
            else if (removedSmallParts) "Etkinlik eklendi · küçük parçalar güvenlik için çıkarıldı"
            else "Etkinlik eklendi 🎉"
        )
        // Detaydan düzenleme yapıldıysa detail dönüş hedefi korunur; aksi hâlde
        // form ekranı geri yığınında kalmamalı.
        if (customReturn != Screen.DETAIL) screen = customReturn
        openActivity(built.id)
        return built.id
    }

    /** Kullanıcının kendi eklediği etkinliği siler. Yerleşik/dış etkinlikler silinemez. */
    fun deleteCustomActivity(id: String): Boolean {
        if (user.customActivities.none { it.id == id }) return false
        user = user.copy(
            customActivities = user.customActivities.filterNot { it.id == id },
            favorites = user.favorites - id
        )
        reloadExternalCatalog()
        persist()
        if (selectedActivityId == id) selectedActivityId = null
        showToast("Etkinlik silindi")
        go(Screen.ACTIVITIES)
        return true
    }

    // ---------------------------------------------------------------- paylaşım kodu

    /** Başka bir velinin paylaştığı etkinlik kodunu yapıştırma ekranını açar. */
    fun openCustomImport() {
        customImportText = ""
        customImportError = null
        customReturn = if (screen == Screen.CUSTOM_IMPORT || screen == Screen.CUSTOM_ACTIVITY) {
            customReturn
        } else {
            screen
        }
        stopTimer()
        screen = Screen.CUSTOM_IMPORT
    }

    fun updateCustomImportText(value: String) {
        customImportText = value.take(20_000)
        customImportError = null
    }

    /** Bir etkinliğin paylaşım kodunu üretir (paylaşma, kopyalama için). */
    fun shareCodeFor(activityId: String): String? {
        val activity = findActivity(activityId) ?: return null
        return CustomActivities.encodeShareCode(activity)
    }

    /**
     * Yapıştırılan paylaşım kodunu (veya ham JSON'u) yeni bir kişisel etkinlik olarak ekler.
     *
     * Aynı başlık ve adımlara sahip bir etkinlik zaten varsa tekrar eklenmez.
     * Başarıda etkinliğin yeni kimliğini döndürür; hata durumunda [customImportError] dolar.
     */
    fun importCustomActivity(): String? {
        val decoded = CustomActivities.decodeShareCode(customImportText)
        if (decoded == null) {
            customImportError = "Kod okunamadı. Paylaşılan etkinlik kodunun tamamını " +
                "yapıştırdığınızdan emin olun."
            return null
        }
        val duplicate = allActivities.firstOrNull { CustomActivities.isSameContent(it, decoded) }
        if (duplicate != null) {
            customImportError = "Bu etkinlik zaten kütüphanenizde var: “${duplicate.title}”."
            return null
        }
        val id = CustomActivities.newId(
            existingIds = allActivities.map { it.id }.toSet() + user.customActivities.map { it.id }
        )
        val built = CustomActivities.build(
            id = id,
            title = decoded.title,
            ages = decoded.ages.toSet(),
            domain = decoded.domain,
            materials = decoded.materials.toSet(),
            stepsText = decoded.steps.joinToString("\n"),
            gainsText = decoded.gains.joinToString(", "),
            value = decoded.value,
            tip = decoded.tip
        )
        if (built == null) {
            customImportError = "Kodda eksik bilgi var; etkinlik başlığı, yaş grubu ve adımlar bulunmalı."
            return null
        }
        user = user.copy(customActivities = user.customActivities + built)
        reloadExternalCatalog()
        persist()
        customImportText = ""
        customImportError = null
        showToast("Etkinlik içe aktarıldı 🎉")
        if (customReturn != Screen.DETAIL) screen = customReturn
        openActivity(built.id)
        return built.id
    }

    /** Kullanıcının cihazdan eklediği kapak dosyasının adı (varsa). */
    fun localCoverName(activityId: String?): String? =
        activityId?.let { user.localCovers[it] }

    fun setLocalCover(activityId: String, fileName: String) {
        user = user.copy(localCovers = user.localCovers + (activityId to fileName))
        persist()
    }

    fun removeLocalCover(activityId: String) {
        if (activityId !in user.localCovers) return
        user = user.copy(localCovers = user.localCovers - activityId)
        persist()
    }

    val ageIndex: Int get() = user.ageIndex
    val ageGroup: AgeGroup get() = AgeGroup.entries[user.ageIndex]
    val selectedActivity: Activity? get() = findActivity(selectedActivityId)
    val selectedSafetyGuide: SafetyGuide?
        get() = SafetyGuides.firstOrNull { it.id == selectedSafetyGuideId }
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

    /** Güvenlik rehberi maddesinin açıklama sayfasını açar. */
    fun openSafetyGuide(id: String) {
        returnScreen = if (screen == Screen.SAFETY_DETAIL) returnScreen else screen
        selectedSafetyGuideId = id
        stopTimer()
        screen = Screen.SAFETY_DETAIL
    }

    /** Adacık menüsünden açılan tam ekran güvenlik listesini gösterir. */
    fun openSafetyList() {
        if (screen == Screen.SAFETY_LIST) return
        // Liste, detaydan dönüşte kullanılan [returnScreen]'den bağımsız çalışır;
        // aksi hâlde detaya girmek listenin dönüş hedefini ezer.
        safetyListReturn = if (screen == Screen.SAFETY_DETAIL) safetyListReturn else screen
        stopTimer()
        screen = Screen.SAFETY_LIST
    }

    /** Uygulama içi çevrimdışı “Tüm Etkinlikler” ekranını açar. */
    fun openAllActivities() {
        if (screen == Screen.ALL_ACTIVITIES) return
        allActivitiesReturn = if (screen == Screen.DETAIL) allActivitiesReturn else screen
        stopTimer()
        screen = Screen.ALL_ACTIVITIES
    }

    fun back() {
        when (screen) {
            Screen.DETAIL -> go(returnScreen)
            Screen.JOURNAL -> go(Screen.DETAIL)
            Screen.CATALOG -> go(Screen.ACTIVITIES)
            Screen.VIDEO -> go(Screen.DAILY)
            Screen.SAFETY_DETAIL -> go(returnScreen)
            Screen.SAFETY_LIST -> go(safetyListReturn)
            Screen.CUSTOM_ACTIVITY -> go(customReturn)
            Screen.CUSTOM_IMPORT -> go(customReturn)
            Screen.ALL_ACTIVITIES -> go(allActivitiesReturn)
            Screen.HOME -> Unit
            else -> go(Screen.HOME)
        }
    }

    fun canGoBack(): Boolean = screen != Screen.HOME

    fun currentTab(): Screen = when (screen) {
        Screen.DETAIL -> returnScreen
        Screen.JOURNAL -> returnScreen
        Screen.CATALOG -> Screen.ACTIVITIES
        Screen.VIDEO -> Screen.DAILY
        Screen.SAFETY_DETAIL -> Screen.DAILY
        Screen.SAFETY_LIST -> Screen.DAILY
        Screen.CUSTOM_ACTIVITY -> Screen.ACTIVITIES
        Screen.CUSTOM_IMPORT -> Screen.ACTIVITIES
        Screen.ALL_ACTIVITIES -> Screen.ACTIVITIES
        else -> screen
    }

    // ---------------------------------------------------------------- ana ekran

    fun setAge(index: Int) {
        if (index !in AgeGroup.entries.indices) return
        user = user.copy(ageIndex = index)
        showHomeList = false
        persist()
    }

    /** İlk açılış tanıtımını tamamlar; seçilen yaş grubu kaydedilir. */
    fun completeOnboarding(ageIndex: Int) {
        val safeAge = ageIndex.coerceIn(0, AgeGroup.entries.lastIndex)
        user = user.copy(ageIndex = safeAge, onboardingDone = true)
        showHomeList = false
        persist()
    }

    /** Günlük hatırlatıcıyı açar/kapatır. Zamanlama App tarafında yapılır. */
    fun setRemindersEnabled(enabled: Boolean) {
        user = user.copy(remindersEnabled = enabled)
        persist()
    }

    /** Hatırlatıcı saatini 0-23 aralığında günceller. */
    fun setReminderHour(hour: Int) {
        user = user.copy(reminderHour = hour.coerceIn(0, 23))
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
        val selected = mood
            ?: return eligible.sortedByDescending { learningScore(it.id) } to false
        val filtered = eligible.filter { selected in it.moods }
        return if (filtered.isNotEmpty()) {
            filtered.sortedByDescending { learningScore(it.id) } to false
        } else {
            eligible.sortedByDescending { learningScore(it.id) } to true
        }
    }

    fun ageActivities(): List<Activity> = allActivities.filter {
        it.context == null && it.isAgeAppropriate(ageIndex) && it.isSafeFor(ageIndex)
    }

    // ---------------------------------------------------------------- öğrenen öneriler

    /** Geçmiş geri bildirimlerden bir etkinliğin öğrenilen puanı. */
    fun learningScore(activityId: String): Float {
        val activity = findActivity(activityId) ?: return 0f
        return FeedbackLearning.boostFor(
            activity = activity,
            feedback = user.feedback,
            activities = allActivities
        )
    }

    /** Ebeveyn geri bildirimlerinden çıkarılan kısa içgörü. */
    val learnedInsight: String?
        get() = FeedbackLearning.insight(user.feedback, allActivities)

    /** Karne ekranında gösterilen öğrenen öneriler. */
    fun learnedSuggestions(limit: Int = 3): List<FeedbackLearning.Suggestion> =
        FeedbackLearning.suggest(
            activities = ageActivities(),
            feedback = user.feedback,
            playedToday = ageActivities().filter { playedToday(it.id) }.map { it.id }.toSet(),
            limit = limit
        )

    /** Bir etkinlik için kayıtlı son geri bildirim. */
    fun lastFeedback(activityId: String): ActivityFeedback? =
        FeedbackLearning.lastFor(user.feedback, activityId)

    fun feedbackCount(): Int = user.feedback.size

    /** Detayda kullanılacak ruh hali: ana ekranda veya etkinlik filtresinde seçilen. */
    val activeMood: Mood? get() = mood ?: activityMood

    fun randomActivity() {
        val pool = homeActivities().first
        if (pool.isEmpty()) return
        openActivity(pool.random().id)
    }

    fun activityOfTheDay(): Activity? {
        val pool = ageActivities()
        if (pool.isEmpty()) return null
        // Geri bildirim varsa günün etkinliği öğrenilen tercihlere göre döner;
        // yoksa eski davranış korunur (katalog sırası).
        val ordered = if (user.feedback.isEmpty()) {
            pool
        } else {
            pool.sortedByDescending { learningScore(it.id) }.take(minOf(pool.size, 12))
        }
        val index = Math.floorMod(today, ordered.size)
        return ordered[index]
    }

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

    fun toggleGallery() {
        galleryMode = !galleryMode
    }

    fun setDomain(domain: Domain?) {
        domainFilter = domain
    }

    fun filteredActivities(): List<Activity> {
        val query = searchQuery.trim().lowercase(Locale("tr", "TR"))
        var list = allActivities.filter {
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
            ActivitySort.FOR_YOU -> list
                .filter { learningScore(it.id) > -4f }
                .sortedWith(
                    compareByDescending<Activity> { learningScore(it.id) }
                        .thenByDescending { activityMood?.let { m -> m in it.moods } == true }
                        .thenBy { it.prepMinutes }
                        .thenBy { it.title }
                )
            ActivitySort.SMART -> list.sortedWith(
                compareByDescending<Activity> { activity -> activityMood?.let { it in activity.moods } == true }
                    .thenByDescending { learningScore(it.id) }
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
        allActivities.filter { it.id in user.favorites }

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

    fun contextActivities(): List<Activity> = allActivities.filter {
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

    // ---------------------------------------------------------------- dış katalog

    var lastIssues by mutableStateOf<List<ImportIssue>>(emptyList())
        private set

    fun updateSourceUrl(value: String) {
        sourceUrl = value
    }

    /** Adresten kataloğu indirir ve yerleşik katalogla birleştirir. */
    fun syncFromUrl() {
        val url = sourceUrl.trim()
        if (url.isEmpty()) {
            importError = "Önce bir katalog adresi girin."
            return
        }
        importBusy = true
        importError = null
        importMessage = null
        viewModelScope.launch {
            when (val result = RemoteCatalogClient.fetch(url)) {
                is RemoteFetch.Success -> {
                    importBusy = false
                    applyImport(CatalogImport.decode(result.text), result.text, url)
                }
                is RemoteFetch.Failure -> {
                    importBusy = false
                    importError = result.message
                }
            }
        }
    }

    /** Panodan veya dosyadan gelen JSON/CSV içeriğini uygular. */
    fun importFromText(text: String, label: String) {
        importError = null
        importMessage = null
        applyImport(CatalogImport.decode(text), text, label)
    }

    fun importSample() {
        importFromText(CatalogImport.sampleJson(), "Yerleşik örnek katalog")
    }

    fun clearExternalCatalog() {
        user = user.copy(
            externalCatalogRaw = null,
            externalSourceLabel = null,
            externalSourceUrl = null,
            externalSyncedAt = null,
            remoteRev = null
        )
        persist()
        sourceUrl = ""
        importError = null
        importMessage = "Dış katalog kaldırıldı; yerleşik katalog kullanılıyor."
        lastIssues = emptyList()
        lastAddedCount = 0
        syncState = SyncState.IDLE
        reloadExternalCatalog()
    }

    // ---------------------------------------------------------------- otomatik güncelleme

    /**
     * Bulut kataloğunu gerekiyorsa kendiliğinden günceller.
     * Kullanıcı elle bir kaynak seçtiyse ona dokunmaz; 6 saatten sık çalışmaz.
     */
    fun maybeAutoSync() {
        if (!autoSync) return
        if (!cloudCatalog) return
        if (syncState == SyncState.SYNCING) return
        val now = System.currentTimeMillis()
        val last = user.autoSyncAt
        if (last != null && now - last < DefaultCatalogSources.AUTO_SYNC_INTERVAL_MS) return
        syncFromCloud(silent = true)
    }

    /** “Şimdi güncelle” düğmesi. */
    fun refreshCatalog() {
        syncFromCloud(silent = false)
    }

    private fun syncFromCloud(silent: Boolean) {
        if (syncState == SyncState.SYNCING) return
        syncState = SyncState.SYNCING
        syncError = null
        if (!silent) {
            importError = null
            importMessage = null
        }

        viewModelScope.launch {
            var failure: String? = null

            for (source in DefaultCatalogSources.sources) {
                when (val result = fetch(source.url)) {
                    is RemoteFetch.Success -> {
                        val parsed = CatalogImport.decode(result.text)
                        if (!parsed.ok) {
                            failure = parsed.issues.firstOrNull { it.fatal }?.let {
                                "${it.location}: ${it.message}"
                            } ?: "Katalog doğrulanamadı."
                            continue
                        }
                        val isNew = parsed.rev == null || parsed.rev != user.remoteRev
                        val before = external.activities.map { it.id }.toSet()
                        applyImport(parsed, result.text, source.label, source.url)
                        lastAddedCount = if (isNew) {
                            parsed.activities.count { it.id !in before }
                        } else {
                            0
                        }
                        syncState = SyncState.OK
                        syncError = null
                        if (!silent) {
                            importMessage = parsed.summary
                            if (lastAddedCount > 0) {
                                showToast("$lastAddedCount yeni etkinlik eklendi 📡")
                            }
                        }
                        return@launch
                    }

                    is RemoteFetch.Failure -> {
                        failure = result.message
                    }
                }
            }

            syncError = failure
            syncState = if (external.activities.isNotEmpty()) SyncState.OFFLINE else SyncState.FAILED
            if (!silent) {
                importError = "Katalog güncellenemedi. ${failure ?: ""}".trim()
            }
        }
    }

    private fun applyImport(
        result: ImportResult,
        raw: String,
        label: String,
        url: String? = null
    ) {
        lastIssues = result.issues
        if (!result.ok) {
            importError = buildString {
                append("Katalog uygulanmadı. ")
                val first = result.issues.firstOrNull { it.fatal } ?: result.issues.firstOrNull()
                if (first != null) append("${first.location}: ${first.message}")
                else append("Geçerli etkinlik bulunamadı.")
            }
            return
        }

        val now = System.currentTimeMillis()
        user = user.copy(
            externalCatalogRaw = raw,
            externalSourceLabel = label,
            externalSourceUrl = url,
            externalSyncedAt = now,
            autoSyncAt = now,
            remoteRev = result.rev
        )
        persist()
        reloadExternalCatalog()
        importMessage = result.summary
    }

    /** Düzenlenip yeniden yayınlanabilecek güncel katalog metni. */
    fun catalogTemplateText(): String =
        CatalogImport.template(external.activities, external.hiddenIds)

    fun syncedAtLabel(): String? {
        val millis = user.externalSyncedAt ?: return null
        return SimpleDateFormat("d MMMM yyyy · HH:mm", Locale("tr", "TR"))
            .format(Date(millis))
    }

    /** “3 saat önce” gibi kısa, insan dilinde güncelleme zamanı. */
    fun syncedAgoLabel(): String? {
        val millis = user.externalSyncedAt ?: return null
        val diff = System.currentTimeMillis() - millis
        if (diff < 0) return "az önce"
        val minutes = diff / 60_000
        return when {
            minutes < 2 -> "az önce"
            minutes < 60 -> "$minutes dakika önce"
            minutes < 1_440 -> "${minutes / 60} saat önce"
            else -> "${minutes / 1_440} gün önce"
        }
    }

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
        journalDifficulty = Difficulty.TAM
        journalRepeatWanted = false
        journalTags = emptySet()
        stopTimer()
        screen = Screen.JOURNAL
    }

    fun chooseJournalMood(m: AfterMood) {
        journalMood = m
    }

    fun chooseJournalMinutes(minutes: Int) {
        journalMinutes = minutes
    }

    fun chooseJournalDifficulty(difficulty: Difficulty) {
        journalDifficulty = difficulty
    }

    fun toggleJournalRepeat() {
        journalRepeatWanted = !journalRepeatWanted
    }

    fun toggleJournalTag(tag: FeedbackTag) {
        journalTags = if (tag in journalTags) journalTags - tag else journalTags + tag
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
        // Ebeveyn geri bildirimi: öneri motoru bir sonraki listede bunu kullanır.
        val feedback = ActivityFeedback(
            activityId = activity.id,
            day = today,
            createdAt = System.currentTimeMillis(),
            mood = moodAfter,
            difficulty = journalDifficulty,
            repeatWanted = journalRepeatWanted,
            tags = journalTags
        )
        user = user.copy(feedback = user.feedback + feedback)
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

        val dailyMinutes = (6 downTo 0).map { offset ->
            val day = now - offset
            user.logs.filter { it.day == day }.sumOf { it.minutes }
        }

        val heatmapCounts = (55 downTo 0).map { offset ->
            val day = now - offset
            user.logs.count { it.day == day }
        }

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
            todayLogs = week.sortedByDescending { it.day }.take(5),
            dailyMinutes = dailyMinutes,
            heatmapCounts = heatmapCounts,
            exploredCount = user.logs.map { it.activityId }.distinct().count(),
            catalogSize = allActivities.size
        )
    }

    fun csvData(): String {
        val header = "tarih,etkinlik,gelisim,kok_deger,ruh_hali,dakika,goz_temasi,surec_ovgusu,birlikte_gulme"
        val rows = user.logs.map { entry ->
            val activity = findActivity(entry.activityId)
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

    // ---------------------------------------------------------------- yedekleme

    /** Geri yükleme onayı bekleyen aday (UI'da onay diyaloğu gösterilir). */
    var pendingRestore by mutableStateOf<UserBackup.Restore?>(null)
        private set
    var restoreError by mutableStateOf<String?>(null)
        private set

    /** Tüm kullanıcı verisini sürümlü JSON yedeğine çevirir. */
    fun backupJson(): String = UserBackup.encode(user)

    fun backupFileName(): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "ekransiz-cocuk-yedek-$stamp.json"
    }

    /**
     * Yedek metnini doğrular. Geçerliyse [pendingRestore] dolar; kullanıcı onaylayınca
     * [applyRestore] çağrılır. Geçersizse hata mesajı gösterilir, mevcut veriye dokunulmaz.
     */
    fun prepareRestore(text: String) {
        restoreError = null
        val result = UserBackup.decode(text)
        if (result.ok) {
            pendingRestore = result
        } else {
            pendingRestore = null
            val message = result.error ?: "Yedek dosyası okunamadı."
            restoreError = message
            showToast(message)
        }
    }

    /** Onaylanan yedeği uygular; cihazdaki kapak fotoğrafları korunur. */
    fun applyRestore() {
        val restored = pendingRestore?.state ?: return
        user = restored.copy(localCovers = user.localCovers)
        persist()
        reloadExternalCatalog()
        pendingRestore = null
        restoreError = null
        resetArmed = false
        showToast("Yedek geri yüklendi: ${user.logs.size} kayıt")
    }

    fun cancelRestore() {
        pendingRestore = null
        restoreError = null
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

    private fun dayNumber(): Int = currentDayNumber()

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

    fun shortDayLabel(day: Int): String =
        SimpleDateFormat("EEE", Locale("tr", "TR")).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(day * 86_400_000L))

    fun timerLabel(): String = formatMinutes(elapsedSeconds)
}
