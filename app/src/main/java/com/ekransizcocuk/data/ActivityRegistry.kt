package com.ekransizcocuk.data

/**
 * Yerleşik katalog + dış katalogdan oluşan çalışma zamanı kaydı.
 *
 * Birleştirme kuralları:
 *  - Yerleşik etkinlikler sırasını korur.
 *  - Dış katalog, aynı kimliğe sahip yerleşik kaydı **günceller** (düzeltme kolaylığı).
 *  - Yeni kimlikler listenin sonuna eklenir.
 *  - `hiddenIds` içindeki kayıtlar (yerleşik veya dış) listeden çıkarılır.
 */
class ActivityRegistry(
    val activities: List<Activity>,
    val hiddenIds: Set<String> = emptySet(),
    val externalIds: Set<String> = emptySet()
) {
    private val byId: Map<String, Activity> = activities.associateBy { it.id }

    fun find(id: String?): Activity? = id?.let { byId[it] }

    val externalCount: Int get() = activities.count { it.id in externalIds }

    val builtInCount: Int get() = activities.size - externalCount
}

object ActivityRegistryBuilder {

    fun build(
        builtIn: List<Activity>,
        external: List<Activity>,
        hiddenIds: Set<String> = emptySet()
    ): ActivityRegistry {
        val externalById = external.associateBy { it.id }
        val merged = LinkedHashMap<String, Activity>(builtIn.size + external.size)

        builtIn.forEach { activity ->
            merged[activity.id] = externalById[activity.id] ?: activity
        }
        external.forEach { activity ->
            if (!merged.containsKey(activity.id)) merged[activity.id] = activity
        }

        val visible = merged.values.filterNot { it.id in hiddenIds }
        return ActivityRegistry(
            activities = visible,
            hiddenIds = hiddenIds,
            externalIds = external.map { it.id }.toSet()
        )
    }
}
