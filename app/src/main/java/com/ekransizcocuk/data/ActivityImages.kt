package com.ekransizcocuk.data

import androidx.annotation.DrawableRes
import com.ekransizcocuk.R

/**
 * Etkinlik ↔ görsel eşlemesi.
 *
 * Etkinlik görselleri APK içinde (`res/drawable-nodpi`) taşınır; internet gerekmez.
 * Görseller ya 4 panelli adım şeridi ya da 3 adımlı infografik sayfası olabilir.
 * Aynı görsel hem yerleşik hem uzak katalogdaki eşdeğer etkinlikte kullanılabilir.
 */
object ActivityImages {

    private val storyboards: Map<String, Int> = mapOf(
        // yerleşik etkinlikler — 6-12 ay / 13-24 ay
        "a1" to R.drawable.ec_ayna_ce_ee,
        "a2" to R.drawable.ec_mat_karin_ustu,
        "a3" to R.drawable.ec_kasikla_ritim_sohbeti,
        "a4" to R.drawable.ec_sunger_kaptan_kaba,
        "a5" to R.drawable.ec_suda_yuzen_kapak,
        "a6" to R.drawable.ec_yastik_dagi_tirmanis,
        "b1" to R.drawable.ec_kucakta_salinim_ninni,
        "b2" to R.drawable.ec_tulbent_saklambac,
        "b3" to R.drawable.ec_kaba_at_bosalt,
        "b4" to R.drawable.ec_ilik_su_sunger_masaji,
        "b5" to R.drawable.ec_hayvan_sesi_yuruyus,
        "b6" to R.drawable.ec_ayna_beden_parcalari,
        "d1" to R.drawable.ec_tencere_kapak_ritim,
        "d3" to R.drawable.ec_toz_bezi_yardimcisi,
        "d5" to R.drawable.ec_parmak_sarkilari_yuz,
        "d7" to R.drawable.ec_yatarak_ayak_gidik,
        "d9" to R.drawable.ec_cekmeceden_kasik,
        "d11" to R.drawable.ec_sepete_atma,
        "d13" to R.drawable.ec_kus_sesi_yolculuk,
        "d15" to R.drawable.ec_parmak_kuklasi_hikaye,
        "n2" to R.drawable.ec_sabun_kopugu_yakalama,
        "n3" to R.drawable.ec_fener_golge_avi,
        "n4" to R.drawable.ec_ipe_halka_dizme,
        "n5" to R.drawable.ec_yumusak_top_duvar,
        "n6" to R.drawable.ec_blok_kulesi,
        "n7" to R.drawable.ec_tulbent_ruzgar_dansi,
        "n8" to R.drawable.ec_doga_hazinesi,
        "n9" to R.drawable.ec_yastik_denge_taklit,
        "n10" to R.drawable.ec_duygu_maskesi,
        "n11" to R.drawable.ec_buz_kupu_renk_avi,
        "n12" to R.drawable.ec_mutfak_ritim_orkestrasi,
        "n13" to R.drawable.ec_camasir_sepeti_eslestirme,
        "n14" to R.drawable.ec_sirt_ustu_hikaye,
        // yerleşik etkinlikler — 2-3 yaş / 4-5 yaş
        "a7" to R.drawable.ec_kagit_bant_kopru,
        "a8" to R.drawable.ec_kopuklu_su_dagitma,
        "a9" to R.drawable.ec_mimik_tahmin,
        "a10" to R.drawable.ec_renkli_mandal_kart,
        "a11" to R.drawable.ec_yastik_engel_parkuru,
        "a12" to R.drawable.ec_duygu_kavanozu,
        "b7" to R.drawable.ec_bant_sekilleri_ziplama,
        "b8" to R.drawable.ec_karalama_duygu,
        "b9" to R.drawable.ec_kavanoz_kapagi,
        "b10" to R.drawable.ec_minder_adalari,
        "b11" to R.drawable.ec_yuzer_mi_batar_mi,
        "b12" to R.drawable.ec_gizli_resim,
        "d2" to R.drawable.ec_mutfak_dedektifi,
        "d4" to R.drawable.ec_corap_eslestirme,
        "d6" to R.drawable.ec_pencereden_renk_sayi,
        "d8" to R.drawable.ec_yastik_kalesi_hikaye,
        "d10" to R.drawable.ec_hamur_yogurma,
        "d12" to R.drawable.ec_camasir_sepeti_basketi,
        "d14" to R.drawable.ec_ben_neyim,
        "d16" to R.drawable.ec_kapali_ses_dedektifi,
        "y42" to R.drawable.ec_battaniyede_oyuncak_ayi,
        // yerleşik etkinlikler — 5-6 yaş
        "a13" to R.drawable.ec_duygu_kartlari_hikaye,
        "a14" to R.drawable.ec_bant_labirenti,
        "b13" to R.drawable.ec_kasede_girdap,
        "b14" to R.drawable.ec_mimik_pandomimi,
        "b15" to R.drawable.ec_mandalla_resim_cercevesi,
        // uzak katalogdaki eşleşmeler
        "rt-blok-kulesi" to R.drawable.ec_blok_kulesi,
        "rt-fener-golge" to R.drawable.ec_fener_golge,
        "rt-mutfak-tarti" to R.drawable.ec_kasik_terazisi,
        "rt-renkli-su-sisesi" to R.drawable.ec_renkli_su_sisesi
    )

    /** Etkinliğin gömülü görseli (varsa): 4 panelli şerit ya da 3 adımlı infografik. */
    @DrawableRes
    fun storyboard(activityId: String?): Int? = activityId?.let { storyboards[it] }

    /** Test/doğrulama için eşlenen kimlikler. */
    val mappedIds: Set<String> get() = storyboards.keys
}
