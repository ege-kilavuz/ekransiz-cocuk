package com.ekransizcocuk.data

/**
 * Etkinlik sonrası ebeveyn geri bildirimlerinden öğrenen öneri motoru.
 *
 * Tamamen cihazda ve açıklanabilir çalışır: her öneri, geçmiş yanıtlardan gelen
 * puanlarla sıralanır ve yanında nedeni gösterilir. Makine öğrenmesi modeli
 * indirilmez, hiçbir veri dışarı çıkmaz.
 *
 * Puanlar [-10, 15] aralığında tutulur; tek bir kötü deneyim etkinliği tamamen
 * silmez, tekrarlanan olumlu deneyimler öne çıkarır.
 */
object FeedbackLearning {

    /** Tek bir etkinliğin öğrenilen puanı. */
    fun activityScore(feedback: List<ActivityFeedback>, activityId: String): Int {
        val entries = feedback.filter { it.activityId == activityId }
        if (entries.isEmpty()) return 0
        return entries.sumOf { scoreOf(it) }.coerceIn(-10, 15)
    }

    /** Tek geri bildirimin katkısı. */
    fun scoreOf(entry: ActivityFeedback): Int {
        var score = when (entry.mood) {
            AfterMood.SAKIN -> 3
            AfterMood.IYI -> 1
            AfterMood.ZOR -> -2
        }
        score += when (entry.difficulty) {
            Difficulty.KOLAY -> 1
            Difficulty.TAM -> 2
            Difficulty.ZOR -> -3
        }
        if (entry.repeatWanted) score += 3
        if (FeedbackTag.SEVDI in entry.tags) score += 3
        if (FeedbackTag.SAKINLESTI in entry.tags) score += 2
        if (FeedbackTag.KENDI_BASLADI in entry.tags) score += 1
        if (FeedbackTag.MALZEME_ZOR in entry.tags) score -= 1
        if (FeedbackTag.KISA_DIKKAT in entry.tags) score -= 2
        return score.coerceIn(-6, 10)
    }

    /** Gelişim alanı başına ortalama puan. */
    fun domainScores(
        feedback: List<ActivityFeedback>,
        activities: List<Activity>
    ): Map<Domain, Float> {
        val byId = activities.associateBy { it.id }
        val sums = mutableMapOf<Domain, Int>()
        val counts = mutableMapOf<Domain, Int>()
        feedback.forEach { entry ->
            val domain = byId[entry.activityId]?.domain ?: return@forEach
            sums[domain] = (sums[domain] ?: 0) + scoreOf(entry)
            counts[domain] = (counts[domain] ?: 0) + 1
        }
        return Domain.entries.associateWith { domain ->
            val count = counts[domain] ?: 0
            if (count == 0) 0f else (sums[domain] ?: 0).toFloat() / count
        }
    }

    /** Olumlu geçen etkinliklerdeki malzemelere eğilim. */
    fun materialScores(
        feedback: List<ActivityFeedback>,
        activities: List<Activity>
    ): Map<Material, Float> {
        val byId = activities.associateBy { it.id }
        val sums = mutableMapOf<Material, Int>()
        val counts = mutableMapOf<Material, Int>()
        feedback.forEach { entry ->
            val activity = byId[entry.activityId] ?: return@forEach
            val score = scoreOf(entry)
            activity.materials.forEach { material ->
                sums[material] = (sums[material] ?: 0) + score
                counts[material] = (counts[material] ?: 0) + 1
            }
        }
        return Material.entries.associateWith { material ->
            val count = counts[material] ?: 0
            if (count == 0) 0f else (sums[material] ?: 0).toFloat() / count
        }
    }

    /** Bir etkinliğin öneri puanı: geçmiş puan + alan eğilimi + malzeme eğilimi. */
    fun boostFor(
        activity: Activity,
        feedback: List<ActivityFeedback>,
        activities: List<Activity>
    ): Float {
        val direct = activityScore(feedback, activity.id) * 2f
        val domain = domainScores(feedback, activities)[activity.domain] ?: 0f
        val materials = materialScores(feedback, activities)
        val materialFit = if (activity.materials.isEmpty()) {
            0f
        } else {
            activity.materials.map { materials[it] ?: 0f }.average().toFloat()
        }
        return direct + domain + materialFit * 0.5f
    }

    /** Öneri listesi: neden alanıyla birlikte. */
    data class Suggestion(
        val activity: Activity,
        val score: Float,
        val reason: String
    )

    /**
     * En uygun etkinlikleri döndürür.
     *
     * [playedToday] içindeki etkinlikler geri plana atılır, [limit] kadar sonuç
     * döner. Hiç geri bildirim yoksa puanlar eşit kalır ve neden alanı keşif
     * önerisine döner.
     */
    fun suggest(
        activities: List<Activity>,
        feedback: List<ActivityFeedback>,
        playedToday: Set<String> = emptySet(),
        limit: Int = 3
    ): List<Suggestion> {
        if (activities.isEmpty()) return emptyList()
        val domains = domainScores(feedback, activities)
        val materials = materialScores(feedback, activities)

        return activities
            .map { activity ->
                val direct = activityScore(feedback, activity.id)
                if (direct <= -6) return@map null

                val domainScore = domains[activity.domain] ?: 0f
                val materialFit = if (activity.materials.isEmpty()) {
                    0f
                } else {
                    activity.materials.map { materials[it] ?: 0f }.average().toFloat()
                }
                val exploration = if (feedback.none { it.activityId == activity.id }) 1.5f else 0f
                val todayPenalty = if (activity.id in playedToday) 4f else 0f
                val score = direct * 2f + domainScore + materialFit * 0.5f + exploration - todayPenalty

                val entry = feedback.lastOrNull { it.activityId == activity.id }
                Suggestion(activity = activity, score = score, reason = reasonFor(activity, entry, domains, direct))
            }
            .filterNotNull()
            .sortedWith(compareByDescending<Suggestion> { it.score }.thenBy { it.activity.prepMinutes })
            .take(limit)
    }

    private fun reasonFor(
        activity: Activity,
        last: ActivityFeedback?,
        domains: Map<Domain, Float>,
        direct: Int
    ): String {
        if (last != null) {
            if (last.repeatWanted && direct > 0) return "Tekrar oynamak istediğiniz bir etkinlik"
            if (last.difficulty == Difficulty.ZOR) return "Geçen sefer zorlandı, kısaltarak deneyin"
            if (AfterMood.SAKIN == last.mood) return "Geçen sefer sakinleşmeyi destekledi"
            if (FeedbackTag.SEVDI in last.tags) return "Çocuğunuz bu etkinliği sevmişti"
        }
        val domain = domains[activity.domain] ?: 0f
        if (domain >= 2f) return "${activity.domain.label} etkinliklerinde iyi sonuç alıyorsunuz"
        if (domain <= -2f) return "Farklı bir alan denemek için"
        return "Henüz denenmedi, keşfetmeye uygun"
    }

    /** Karne ekranındaki kısa öğrenme özeti. */
    fun insight(
        feedback: List<ActivityFeedback>,
        activities: List<Activity>
    ): String? {
        if (feedback.size < 3) return null
        val domains = domainScores(feedback, activities)
        val best = domains.maxByOrNull { it.value }
        val repeat = feedback.count { it.repeatWanted }
        return when {
            best != null && best.value >= 2f ->
                "En çok ${best.key.label} etkinliklerinde iyi sonuç alıyorsunuz."
            repeat >= 2 ->
                "$repeat etkinliği tekrar oynamak istediğinizi işaretlediniz."
            else -> "${feedback.size} geri bildirimden öneriler güncellendi."
        }
    }

    /** Bir etkinlik için son geri bildirim (varsa). */
    fun lastFor(feedback: List<ActivityFeedback>, activityId: String): ActivityFeedback? =
        feedback.lastOrNull { it.activityId == activityId }
}
