package com.ekransizcocuk.data

import androidx.annotation.DrawableRes
import com.ekransizcocuk.R

/**
 * Etkinlik ↔ görsel eşlemesi.
 *
 * 4 aşamalı görseller APK içinde (`res/drawable-nodpi`) taşınır; internet gerekmez.
 * Aynı görsel hem yerleşik hem uzak katalogdaki eşdeğer etkinlikte kullanılabilir.
 */
object ActivityImages {

    private val storyboards: Map<String, Int> = mapOf(
        // yerleşik etkinlikler
        "a1" to R.drawable.ec_ayna_ce_ee,
        "a4" to R.drawable.ec_sunger_su_aktarma,
        "n3" to R.drawable.ec_fener_golge,
        "n6" to R.drawable.ec_blok_kulesi,
        // uzak katalogdaki eşleşmeler
        "rt-blok-kulesi" to R.drawable.ec_blok_kulesi,
        "rt-fener-golge" to R.drawable.ec_fener_golge,
        "rt-mutfak-tarti" to R.drawable.ec_kasik_terazisi,
        "rt-renkli-su-sisesi" to R.drawable.ec_renkli_su_sisesi
    )

    /** Etkinliğin 4 panelli görseli (varsa). */
    @DrawableRes
    fun storyboard(activityId: String?): Int? = activityId?.let { storyboards[it] }

    /** Test/doğrulama için eşlenen kimlikler. */
    val mappedIds: Set<String> get() = storyboards.keys
}
