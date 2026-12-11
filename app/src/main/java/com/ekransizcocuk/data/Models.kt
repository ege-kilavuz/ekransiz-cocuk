package com.ekransizcocuk.data

import java.util.Calendar

/** Gelişim alanları — etkinlik kartlarındaki renk ve etiketler buradan gelir. */
enum class Domain(val label: String, val emoji: String, val short: String) {
    MOTOR("Motor ve duyusal", "🤲", "Motor"),
    DIL("Dil ve ortak dikkat", "💬", "Dil"),
    BIL("Bilişsel", "🧩", "Bilişsel")
}

/** Çocuğun o anki ruh hali ve buna karşılık gelen regülasyon önerisi. */
enum class Mood(
    val label: String,
    val emoji: String,
    val subtitle: String,
    val regulation: String
) {
    ENERJIK(
        label = "Enerjik",
        emoji = "⚡",
        subtitle = "Kaba motor ve hareket",
        regulation = "Birikmiş enerjiyi büyük kas hareketleriyle (itme, çekme, yürüme, tırmanma) " +
            "boşaltmak, sonrasında sakinleşmeyi kolaylaştırır."
    ),
    HIRCIN(
        label = "Hırçın / öfkeli",
        emoji = "🌊",
        subtitle = "Sakinleştirici duyusal",
        regulation = "Öfke ve ağlama anlarında sözel komutlar yerine dokunsal (su, kap aktarımı, " +
            "ritim) oyunlar çocuğun sakinleşmesini destekler."
    ),
    SIKILMIS(
        label = "Sıkılmış",
        emoji = "☁️",
        subtitle = "Göz teması ve etkileşim",
        regulation = "Sıkıntı anında yüz yüze göz teması ve ortak dikkat, ekranın yerini alan " +
            "en güçlü etkileşimdir."
    )
}

/** Evde bulunabilecek malzemeler. smallPart = 3,17 cm boğulma kuralı kapsamında küçük parça. */
enum class Material(
    val label: String,
    val emoji: String,
    val smallPart: Boolean = false
) {
    KAP("Plastik kap / kase", "🥣"),
    SU("Su / sünger", "💧"),
    BANT("Kağıt bant", "📏"),
    KASIK("Tahta kaşık", "🥄"),
    MANDAL("Mandal", "📎", smallPart = true),
    AYNA("Ayna", "🪞"),
    KAVANOZ("Boş kavanoz", "🫙"),
    MINDER("Yastık / minder", "🛋️"),
    BAKLIYAT("Nohut / fasulye", "🫘", smallPart = true),
    KAGIT("Kağıt / boya kalemi", "🖍️"),
    BATTANIYE("Battaniye / çarşaf", "🛏️"),
    TULBENT("Tülbent / eşarp", "🧣"),
    KOPUK("Sabun köpüğü", "🫧"),
    IP("İp / kurdele", "🧵"),
    TOP("Yumuşak top", "⚽"),
    BLOK("Yumuşak bloklar", "🧱"),
    FENER("El feneri", "🔦"),
    DOGAL("Yaprak / taş", "🍂")
}

/** Günlük hayatın ekran verdiren anları. */
enum class Context(val emoji: String, val label: String) {
    MUTFAK("🍳", "Yemek hazırlarken"),
    EV("🧹", "Ev işi yaparken"),
    YOL("🚗", "Yolculukta / misafirlikte"),
    YORGUN("🛋", "Çok yorgunken")
}

/**
 * 6 ay – 6 yaş gelişim segmentasyonu.
 * focusMinutes = o yaş aralığında gerçekçi ideal odaklanma süresi.
 */
enum class AgeGroup(val label: String, val focusMinutes: Int, val howTheyPlay: String) {
    AY_6_12("6-12 Ay", 4, "Duyusal keşif, uzanma ve taklit"),
    AY_13_24("13-24 Ay", 5, "Yürüme, taklit ve neden-sonuç"),
    YAS_2_3("2-3 Yaş", 7, "İnce motor, dil ve sıra alma"),
    YAS_4_5("4-5 Yaş", 12, "Sembolik oyun ve dikkat"),
    YAS_6("6 Yaş", 18, "Problem çözme ve ilkokula hazırlık")
}

enum class ActivityOrigin {
    /** Uygulama ile birlikte gelen yerleşik katalog. */
    BUILT_IN,

    /** Dış kaynaktan (URL, dosya, pano) içe aktarılan katalog. */
    EXTERNAL
}

data class Activity(
    val id: String,
    val title: String,
    val ages: List<Int>,
    val moods: List<Mood> = emptyList(),
    val context: Context? = null,
    val domain: Domain,
    val materials: List<Material> = emptyList(),
    val prepMinutes: Int = 0,
    val gains: List<String>,
    val value: String,
    val steps: List<String>,
    val tip: String,
    /** Görsel sahnede kullanılacak ipucu (water, blocks, light...). Boşsa malzemeden türetilir. */
    val visualKey: String? = null,
    /** Ruh haline özgü yorum: bu etkinlik seçili ruh halinde neden işe yarar, nasıl ayarlanır. */
    val moodNotes: Map<Mood, String> = emptyMap(),
    /** Dayanak: CDC/WHO gibi kaynak etiketi. */
    val evidence: String? = null,
    /** Uzak görsel adresi (https). Kullanıcı cihazdan fotoğraf eklerse o öncelik alır. */
    val imageUrl: String? = null,
    /** 4 panelli, adım adım görsel adresi (https). */
    val stepImageUrl: String? = null,
    val origin: ActivityOrigin = ActivityOrigin.BUILT_IN
) {
    val ageLabel: String
        get() = ages.joinToString(", ") { AgeGroup.entries[it].label }

    val prepLabel: String
        get() = if (prepMinutes == 0) "Hazırlık yok" else "Hazırlık $prepMinutes dk"

    val hasSmallPart: Boolean
        get() = materials.any { it.smallPart }

    fun isAgeAppropriate(ageIndex: Int): Boolean = ages.contains(ageIndex)

    /** Verilen ruh hali için özel yorum; yoksa null. */
    fun moodNote(mood: Mood?): String? = mood?.let { moodNotes[it] }

    /** 6-24 ay için küçük parçalı etkinlikler gizlenir (3,17 cm kuralı). */
    fun isSafeFor(ageIndex: Int): Boolean = ageIndex > 1 || !hasSmallPart
}

data class LogEntry(
    val day: Int,
    val activityId: String,
    val domain: Domain,
    val value: String,
    val moodAfter: String,
    val minutes: Int,
    val eyeContact: Boolean,
    val processPraise: Boolean,
    val laughed: Boolean,
    val wasHircin: Boolean
)

enum class AfterMood(val key: String, val emoji: String, val label: String) {
    SAKIN("sakin", "😊", "Sakin ve mutlu, regüle oldu"),
    IYI("iyi", "🙂", "Normal / iyi, keyif aldı"),
    ZOR("zor", "😣", "Çabuk sıkıldı, zorlandı");

    companion object {
        fun fromKey(key: String?): AfterMood? = entries.firstOrNull { it.key == key }
    }
}

/** Cihazda saklanan tüm kullanıcı verisi. Sunucuya hiçbir şey gönderilmez. */
data class UserState(
    val ageIndex: Int = 1,
    val favorites: Set<String> = emptySet(),
    val logs: List<LogEntry> = emptyList(),
    val checklist: Set<String> = emptySet(),
    val lastRotationDay: Int? = null,
    /** Dış katalogdan en son içe aktarılan ham içerik (JSON/CSV). */
    val externalCatalogRaw: String? = null,
    /** Dış kataloğun kaynağı: URL, dosya adı veya "Pano". */
    val externalSourceLabel: String? = null,
    /** Kaynağın tam adresi (otomatik güncelleme için). */
    val externalSourceUrl: String? = null,
    /** Dış kataloğun içe aktarıldığı an (epoch ms). */
    val externalSyncedAt: Long? = null,
    /** Son otomatik/elle güncelleme denemesi (epoch ms). */
    val autoSyncAt: Long? = null,
    /** Uygulanan kataloğun "rev" değeri. */
    val remoteRev: Int? = null,
    /** İlk açılış tanıtımı tamamlandı mı? Yeni kurulumlarda false. */
    val onboardingDone: Boolean = false,
    /** Günlük ekransız oyun hatırlatıcısı açık mı? */
    val remindersEnabled: Boolean = false,
    /** Hatırlatıcı saati (0-23). Varsayılan 19:00. */
    val reminderHour: Int = 19,
    /** Kullanıcının cihazdan eklediği kapak fotoğrafları: etkinlik kimliği → dosya adı. */
    val localCovers: Map<String, String> = emptyMap()
)

/** Güvenli keşif alanı kontrol listesi (Modül 2.3). */
val SafeHomeChecklist = listOf(
    "Priz kapakları takılı",
    "Çekmece ve dolap kilitleri kapalı",
    "Kaymaz halı / paspas serili",
    "Sivri köşe koruyucuları yerinde",
    "Sıcak içecek ve kablolar erişim dışında"
)

/** Oyuncak rotasyonu ipucu (Modül 4.2). */
const val ToyRotationHint =
    "Oyuncakların yarısını bir kutuya kaldırın, 2 hafta sonra çıkarın. " +
        "Az sayıda oyuncak = daha derin oyun, daha az uyaran yorgunluğu."

/** Ekrandan oyuna krizsiz geçiş adımları (Modül 3.4). */
val SoftScreenOffSteps = listOf(
    "Kapatmadan 5 dakika önce haber verin: “Beş dakika sonra kapatıyoruz.”",
    "Kapatma tuşuna çocuğun basmasına izin verin; kontrol duygusu krizi azaltır.",
    "Alternatif oyunu önceden masaya koyun: “Bak, seni ne bekliyor!”",
    "Ekranı kapatırken birlikte derin bir nefes alın.",
    "İlk 2 dakika yanında kalın ve oyunu birlikte başlatın."
)

/** 60 saniyelik 4-4-4 kutu nefesi (Modül 2.4). */
val BreathingTips = listOf(
    "4 saniye burundan al",
    "4 saniye tut",
    "4 saniye ağzından ver"
)

fun formatMinutes(totalSeconds: Int): String {
    val m = totalSeconds.coerceAtLeast(0) / 60
    val s = totalSeconds.coerceAtLeast(0) % 60
    return "%02d:%02d".format(m, s)
}

fun formatClock(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return if (h > 0) "$h sa $m dk" else "$m dk"
}

/**
 * Cihazın yerel saat dilimine göre epoch gün sayısı.
 * Etkinlik günlüğü, seri hesabı ve günün etkinliği aynı sayacı kullanır.
 */
fun currentDayNumber(nowMillis: Long = System.currentTimeMillis()): Int {
    val offset = Calendar.getInstance().let {
        it.get(Calendar.ZONE_OFFSET) + it.get(Calendar.DST_OFFSET)
    }
    return Math.floorDiv(nowMillis / 60_000 - offset / 60_000, 1_440L).toInt()
}
