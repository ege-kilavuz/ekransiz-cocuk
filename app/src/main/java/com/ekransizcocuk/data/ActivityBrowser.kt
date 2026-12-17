package com.ekransizcocuk.data

import java.util.Locale

/** “Tüm Etkinlikler” ekranındaki tür filtresi. */
enum class BrowserKind(val label: String) {
    ALL("Hepsi"),
    GAME("🎯 Oyunlar"),
    DAILY("⏱ Günlük hayat")
}

/**
 * “Tüm Etkinlikler” ekranının arama, filtre ve dizin mantığı.
 *
 * Durum tutmaz; saf fonksiyonlardır ve birim testleriyle doğrulanır.
 */
object ActivityBrowser {

    private fun trLower(text: String): String = text.lowercase(Locale("tr", "TR"))

    /** Etkinliğin tüm okunabilir metinleri (arama için). */
    fun searchText(activity: Activity): String = trLower(
        buildString {
            append(activity.title).append(' ')
            activity.ages.forEach { append(AgeGroup.entries[it].label).append(' ') }
            append(activity.domain.label).append(' ')
            activity.context?.let { append(it.label).append(' ') }
            activity.moods.forEach { append(it.label).append(' ') }
            activity.materials.forEach { append(it.label).append(' ') }
            append(activity.gains.joinToString(" ")).append(' ')
            append(activity.value).append(' ')
            append(activity.steps.joinToString(" ")).append(' ')
            append(activity.tip).append(' ')
            append(SafetyWarnings.forActivity(activity, effectiveAge(activity)).joinToString(" "))
        }
    )

    /** Etkinliğin güvenlik uyarıları için kullanılacak yaş: seçili yaş uygunsa o, değilse en küçük yaş. */
    fun effectiveAge(activity: Activity, selectedAge: Int? = null): Int =
        if (selectedAge != null && activity.isAgeAppropriate(selectedAge)) selectedAge
        else activity.ages.firstOrNull()?.coerceIn(0, AgeGroup.entries.lastIndex) ?: 1

    /**
     * Etkinlikleri arama metni, tür, yaş ve gelişim alanına göre filtreler.
     *
     * [query] boşlukla ayrılmış birden çok kelime içerebilir; tüm kelimelerin
     * etkinliğin herhangi bir metninde geçmesi gerekir.
     */
    fun filter(
        activities: List<Activity>,
        query: String = "",
        kind: BrowserKind = BrowserKind.ALL,
        ageIndex: Int? = null,
        domain: Domain? = null
    ): List<Activity> {
        val terms = trLower(query.trim()).split(Regex("\\s+")).filter { it.isNotEmpty() }
        return activities.filter { activity ->
            val kindOk = when (kind) {
                BrowserKind.ALL -> true
                BrowserKind.GAME -> activity.context == null
                BrowserKind.DAILY -> activity.context != null
            }
            if (!kindOk) return@filter false
            if (ageIndex != null && ageIndex !in activity.ages) return@filter false
            if (domain != null && activity.domain != domain) return@filter false
            if (terms.isEmpty()) return@filter true
            val haystack = searchText(activity)
            terms.all { haystack.contains(it) }
        }
    }

    /** Malzeme dizini: her malzeme ve onu kullanan etkinliklerin başlıkları. */
    fun materialIndex(activities: List<Activity>): List<Pair<Material, List<String>>> =
        Material.entries.mapNotNull { material ->
            val titles = activities.filter { material in it.materials }.map { it.title }
            if (titles.isEmpty()) null else material to titles
        }

    /** Hiç malzeme gerektirmeyen etkinliklerin başlıkları. */
    fun noMaterialTitles(activities: List<Activity>): List<String> =
        activities.filter { it.materials.isEmpty() }.map { it.title }

    /** Genel güvenlik ilkeleri (doküman ve ekran aynı metni kullanır). */
    val generalSafetyPrinciples: List<String> = listOf(
        "Küçük parçalar (nohut, fasulye, mandal) 3 yaş altı için boğulma riskidir; 1 yaş altında " +
            "bu malzemelerle etkinlik önerilmez.",
        "Su etkinliklerinde yükseklik 2-3 cm'yi geçmemeli, çocuk asla yalnız bırakılmamalıdır.",
        "İp ve kâğıt bant boyna veya parmağa dolanabilir; uzun ip kullanılmamalıdır.",
        "Yastık ve battaniye yüze kapanmamalıdır; 1 yaş altında daha güçlü uyarı verilir.",
        "El feneri doğrudan göze tutulmamalı, ayna kırılmaz yüzeyli olmalıdır.",
        "Sabun köpüğü göze kaçarsa bol suyla yıkanmalı; ıslak zemin kaygan olacağından koşulmamalıdır.",
        "Her etkinlikte çocuk görüş ve işitme alanında tutulmalı; telefon gibi dikkat dağıtıcılar " +
            "kenara bırakılmalıdır."
    )
}
