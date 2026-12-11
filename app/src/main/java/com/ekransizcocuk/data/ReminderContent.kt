package com.ekransizcocuk.data

/**
 * Günlük hatırlatıcıda gösterilecek etkinliği seçer.
 *
 * Seçim deterministiktir: aynı gün için her zaman aynı etkinlik önerilir, ertesi gün
 * bir sonrakine geçilir. Yalnızca çocuğun yaşına uygun, küçük parça güvenliği olan ve
 * belirli bir bağlama (yemek, yolculuk...) bağlı olmayan oyunlar aday olur.
 */
object ReminderContent {

    fun pickActivity(state: UserState, day: Int = currentDayNumber()): Activity? {
        val imported = state.externalCatalogRaw
            ?.takeIf { it.isNotBlank() }
            ?.let { raw -> runCatching { CatalogImport.decode(raw) }.getOrNull() }

        val registry = ActivityRegistryBuilder.build(
            builtIn = Catalog.activities,
            external = imported?.activities.orEmpty(),
            hiddenIds = imported?.hiddenIds.orEmpty()
        )

        val pool = registry.activities
            .filter { it.context == null && it.isAgeAppropriate(state.ageIndex) && it.isSafeFor(state.ageIndex) }
            .ifEmpty { registry.activities.filter { it.isSafeFor(state.ageIndex) } }
            .ifEmpty { registry.activities }

        if (pool.isEmpty()) return null
        return pool[Math.floorMod(day, pool.size)]
    }
}
