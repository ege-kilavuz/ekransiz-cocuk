package com.ekransizcocuk.data

/**
 * Yerleşik katalog + dış katalogdan oluşan çalışma zamanı kaydı.
 *
 * Birleştirme kuralları:
 *  - Yerleşik etkinlikler sırasını korur.
 *  - Dış katalog, aynı kimliğe sahip yerleşik kaydı **günceller** (düzeltme kolaylığı).
 *  - Yeni kimlikler listenin sonuna eklenir.
 *  - `hiddenIds` içindeki kayıtlar (yerleşik veya dış) listeden çıkarılır.
 *  - `images` haritası (etkinlik kimliği → https adres) yerleşik kayıtlara da uygulanır.
 */
class ActivityRegistry(
    val activities: List<Activity>,
    val hiddenIds: Set<String> = emptySet(),
    val externalIds: Set<String> = emptySet(),
    val customIds: Set<String> = emptySet()
) {
    private val byId: Map<String, Activity> = activities.associateBy { it.id }

    fun find(id: String?): Activity? = id?.let { byId[it] }

    val externalCount: Int get() = activities.count { it.id in externalIds }

    val customCount: Int get() = activities.count { it.id in customIds }

    val builtInCount: Int get() = activities.size - externalCount - customCount
}

object ActivityRegistryBuilder {

    fun build(
        builtIn: List<Activity>,
        external: List<Activity>,
        hiddenIds: Set<String> = emptySet(),
        images: Map<String, String> = emptyMap(),
        stepImages: Map<String, String> = emptyMap(),
        custom: List<Activity> = emptyList()
    ): ActivityRegistry {
        val externalById = external.associateBy { it.id }
        val merged = LinkedHashMap<String, Activity>(builtIn.size + external.size + custom.size)

        builtIn.forEach { activity ->
            merged[activity.id] = externalById[activity.id] ?: activity
        }
        external.forEach { activity ->
            if (!merged.containsKey(activity.id)) merged[activity.id] = activity
        }
        // Ebeveynin kendi etkinlikleri her zaman en sonda, kendi sırasıyla gelir;
        // yerleşik veya dış katalogdaki bir kaydı ezmez.
        custom.forEach { activity ->
            if (!merged.containsKey(activity.id)) merged[activity.id] = activity
        }

        val visible = merged.values
            .filterNot { it.id in hiddenIds }
            .map { activity ->
                // Katalogdaki görsel adresi, etkinliğin kendi adresi yoksa uygulanır.
                val cover = images[activity.id]
                val steps = stepImages[activity.id]
                activity.copy(
                    imageUrl = activity.imageUrl ?: cover,
                    stepImageUrl = activity.stepImageUrl ?: steps
                )
            }

        return ActivityRegistry(
            activities = visible,
            hiddenIds = hiddenIds,
            externalIds = external.map { it.id }.toSet(),
            customIds = custom.map { it.id }.toSet()
        )
    }
}
