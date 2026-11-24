package com.minikkasif.app.data

/** Oyunlaştırma kuralları. Hepsi saf Kotlin; Android'e bağlı olmadığı için test edilebilir. */
object Progression {

    fun totalXp(profile: Profile): Int =
        profile.activityXp + profile.days.values.sumOf { it.timerXp }

    fun totalTimerMinutes(profile: Profile): Int =
        profile.days.values.sumOf { it.timerMinutes }

    fun totalTimerSessions(profile: Profile): Int =
        profile.days.values.sumOf { it.timerSessions }

    fun today(profile: Profile, day: String = DateUtils.todayKey()): DayData =
        profile.days[day] ?: DayData()

    fun dayHasProgress(profile: Profile, day: String): Boolean {
        val data = profile.days[day] ?: return false
        return data.activities.isNotEmpty() || data.timerSessions > 0
    }

    fun streak(profile: Profile, today: String = DateUtils.todayKey()): Int {
        var cal = DateUtils.parse(today) ?: return 0
        if (!dayHasProgress(profile, DateUtils.key(cal))) {
            cal = DateUtils.addDays(cal, -1)
        }
        var count = 0
        repeat(3660) {
            if (!dayHasProgress(profile, DateUtils.key(cal))) return count
            count++
            cal = DateUtils.addDays(cal, -1)
        }
        return count
    }

    fun levelIndex(xp: Int = 0): Int =
        Content.levels.indexOfLast { xp >= it.xp }.coerceAtLeast(0)

    fun levelFor(xp: Int): Level = Content.levels[levelIndex(xp)]

    fun nextLevel(xp: Int): Level? = Content.levels.getOrNull(levelIndex(xp) + 1)

    fun levelProgress(xp: Int): Float {
        val index = levelIndex(xp)
        val current = Content.levels[index]
        val next = Content.levels.getOrNull(index + 1) ?: return 1f
        val span = (next.xp - current.xp).coerceAtLeast(1)
        return ((xp - current.xp).toFloat() / span).coerceIn(0f, 1f)
    }

    fun timerXpFor(minutes: Int): Int = maxOf(5, Math.round(minutes / 2f))

    fun dailyMissions(today: String = DateUtils.todayKey()): List<ActivityItem> {
        if (Content.activities.isEmpty()) return emptyList()
        val start = DateUtils.dayOfYear(today) % Content.activities.size
        return (0 until Rules.DAY_GOAL).map { offset ->
            Content.activities[(start + offset) % Content.activities.size]
        }
    }

    fun status(profile: Profile, activityId: String, day: String = DateUtils.todayKey()): MissionStatus {
        if (profile.days[day]?.activities?.contains(activityId) == true) return MissionStatus.DONE
        if (profile.pending.any { it.activityId == activityId && it.day == day }) return MissionStatus.PENDING
        return MissionStatus.OPEN
    }

    fun pendingToday(profile: Profile, day: String = DateUtils.todayKey()): List<PendingTask> =
        profile.pending.filter { it.day == day }

    fun completedToday(profile: Profile, day: String = DateUtils.todayKey()): Int =
        profile.days[day]?.activities?.size ?: 0

    fun badgeValue(profile: Profile, badge: Badge, today: String = DateUtils.todayKey()): Int =
        when (badge.kind) {
            BadgeKind.TOTAL -> profile.done.size
            BadgeKind.OUTDOOR -> doneInCategory(profile, Category.OUTDOOR)
            BadgeKind.CREATE -> doneInCategory(profile, Category.CREATE)
            BadgeKind.TOGETHER -> doneInCategory(profile, Category.TOGETHER)
            BadgeKind.MOVE -> doneInCategory(profile, Category.MOVE)
            BadgeKind.STREAK -> streak(profile, today)
            BadgeKind.TIMERS -> totalTimerSessions(profile)
            BadgeKind.MINUTES -> totalTimerMinutes(profile)
        }

    fun isBadgeUnlocked(profile: Profile, badge: Badge, today: String = DateUtils.todayKey()): Boolean =
        badgeValue(profile, badge, today) >= badge.target

    fun newBadges(before: Profile, after: Profile, today: String = DateUtils.todayKey()): List<Badge> {
        val previouslyUnlocked = Content.badges
            .filter { isBadgeUnlocked(before, it, today) }
            .map { it.id }
            .toSet()
        return Content.badges.filter {
            it.id !in previouslyUnlocked && isBadgeUnlocked(after, it, today)
        }
    }

    fun stickersEarned(profile: Profile, goalMinutes: Int, today: String = DateUtils.todayKey()): List<String> {
        val earned = mutableListOf<String>()
        if (today(profile, today).timerMinutes >= goalMinutes) earned += "goal"
        if (totalTimerMinutes(profile) >= 120) earned += "rocket"
        if (totalTimerMinutes(profile) >= 300) earned += "champion"
        if (streak(profile, today) >= 7) earned += "streak"
        return earned
    }

    fun report(profile: Profile, days: Int = 7): List<DayReport> =
        DateUtils.lastDays(days).map { day ->
            val data = profile.days[day] ?: DayData()
            val activityXp = data.activities.sumOf { Content.activity(it)?.xp ?: 0 }
            DayReport(
                day = day,
                activityCount = data.activities.size,
                minutes = data.timerMinutes,
                xp = activityXp + data.timerXp
            )
        }

    fun raceProgress(totalMinutes: Int): Float {
        val last = Rules.raceMarks.last()
        if (last <= 0) return 0f
        return (totalMinutes.toFloat() / last).coerceIn(0f, 1f)
    }

    fun nextRaceMark(totalMinutes: Int): Int? =
        Rules.raceMarks.firstOrNull { it > totalMinutes }

    private fun doneInCategory(profile: Profile, category: Category): Int =
        profile.done.count { Content.activity(it)?.category == category }
}
