package com.minikkasif.app.data

/** Uygulamanın tema kimlikleri. HTML sürümündeki `data-theme` değerleriyle aynıdır. */
enum class ThemeId(val key: String, val label: String, val emoji: String) {
    FOREST("forest", "Doğa Ormanı", "🌿"),
    SKY("sky", "Gökyüzü Masalı", "☀️"),
    NIGHT("night", "Yıldızlı Gece", "🌙"),
    CANDY("candy", "Şeker Bahçesi", "🍬"),
    OCEAN("ocean", "Derin Deniz", "🌊"),
    MONO("mono", "Siyah-Beyaz", "◐");

    companion object {
        fun fromKey(key: String?): ThemeId = entries.firstOrNull { it.key == key } ?: FOREST
    }
}

enum class Category(val key: String, val label: String) {
    OUTDOOR("outdoor", "Açık hava"),
    CREATE("create", "Yaratıcılık"),
    MOVE("move", "Hareket"),
    QUIET("quiet", "Sakinlik"),
    TOGETHER("together", "Birlikte zaman");

    companion object {
        fun fromKey(key: String?): Category = entries.firstOrNull { it.key == key } ?: OUTDOOR
    }
}

data class ActivityItem(
    val id: String,
    val name: String,
    val emoji: String,
    val category: Category,
    val time: String,
    val age: String,
    val minAge: Int,
    val xp: Int,
    val desc: String,
    val benefit: String,
    val materials: List<String>,
    val steps: List<String>,
    val tip: String
)

/** Bir günün ilerlemesi. Tek doğruluk kaynağı: hem uygulama hem widget bunu okur. */
data class DayData(
    val activities: List<String> = emptyList(),
    val timerMinutes: Int = 0,
    val timerSessions: Int = 0,
    val timerXp: Int = 0
)

data class PendingTask(
    val activityId: String,
    val day: String,
    val at: Long
)

data class Post(
    val id: String,
    val profileId: String,
    val name: String,
    val avatar: String,
    val avatarColor: String,
    val text: String,
    val at: Long
)

data class Profile(
    val id: String,
    val name: String = "",
    val avatar: String = "🦊",
    val avatarColor: String = "#e6eee0",
    val activityXp: Int = 0,
    val done: Set<String> = emptySet(),
    val days: Map<String, DayData> = emptyMap(),
    val pending: List<PendingTask> = emptyList(),
    val stickers: Set<String> = emptySet(),
    val celebrated: Set<String> = emptySet()
)

data class TimerState(
    val endAt: Long,
    val minutes: Int
)

data class AppState(
    val profiles: Map<String, Profile> = mapOf("p1" to Profile(id = "p1")),
    val activeProfileId: String = "p1",
    val theme: ThemeId = ThemeId.FOREST,
    val fontSize: Int = 15,
    val soundEnabled: Boolean = true,
    val highContrast: Boolean = false,
    val requireApproval: Boolean = true,
    val routines: Map<String, Boolean> = emptyMap(),
    val goalMinutes: Int = 30,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val board: List<Post> = emptyList(),
    val timer: TimerState? = null
) {
    val activeProfile: Profile
        get() = profiles[activeProfileId]
            ?: profiles.values.firstOrNull()
            ?: Profile(id = activeProfileId)
}

enum class MissionStatus { OPEN, PENDING, DONE }

data class ActionResult(
    val message: String,
    val newBadge: Badge? = null
)

data class TimerOutcome(
    val minutes: Int,
    val xp: Int,
    val newStickers: List<String>,
    val newBadges: List<Badge>
)

data class Level(
    val name: String,
    val emoji: String,
    val description: String,
    val xp: Int
)

enum class BadgeKind { TOTAL, OUTDOOR, CREATE, TOGETHER, MOVE, STREAK, TIMERS, MINUTES }

data class Badge(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val target: Int,
    val kind: BadgeKind
)

data class Sticker(
    val id: String,
    val emoji: String,
    val name: String,
    val description: String
)

data class Routine(
    val id: String,
    val label: String,
    val description: String = ""
)

data class GuideArticle(
    val id: String,
    val emoji: String,
    val title: String,
    val summary: String,
    val paragraphs: List<String>,
    val checklist: List<String> = emptyList()
)

data class DayReport(
    val day: String,
    val activityCount: Int,
    val minutes: Int,
    val xp: Int
)
