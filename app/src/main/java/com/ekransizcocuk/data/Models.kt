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
        regulation = "Çocuğunuzun şu anda enerjik olduğunu düşünüyorsunuz. Enerji de diğer tüm " +
            "duygular gibi kabul edilebilir; önce “Enerjini görüyorum, hadi birlikte boşaltalım” " +
            "diyerek onu anladığınızı ifade edin. Birikmiş enerjiyi büyük kas hareketleriyle " +
            "(itme, çekme, yürüme, tırmanma) boşaltmak, sonrasında sakinleşmeyi kolaylaştırır."
    ),
    HIRCIN(
        label = "Hırçın / öfkeli",
        emoji = "🌊",
        subtitle = "Sakinleştirici duyusal",
        regulation = "Çocuğunuzun şu anda öfkeli olduğunu düşünüyorsunuz. Öfke de diğer tüm " +
            "duygular gibi kabul edilebilir bir duygudur. Çocuğunuza öfkeli hissetmesini " +
            "anladığınızı sözel ve sözel olmayan (sarılma, okşama) yollarla ifade edin. " +
            "Çocuğunuz kendini daha iyi hissettiyse şimdi birlikte bir oyunla devam " +
            "edebilirsiniz. Öfke ve ağlama anlarında sözel komutlar yerine dokunsal (su, kap " +
            "aktarımı, ritim) oyunlar çocuğun sakinleşmesini destekler."
    ),
    SIKILMIS(
        label = "Sıkılmış",
        emoji = "☁️",
        subtitle = "Göz teması ve etkileşim",
        regulation = "Çocuğunuzun şu anda sıkıldığını düşünüyorsunuz. Sıkılmak da doğal bir " +
            "duygudur; önce bunu kabul edip “Sıkıldığını görüyorum” diyerek onu anladığınızı " +
            "ifade edin. Ardından yüz yüze göz teması ve ortak dikkat, ekranın yerini alan en " +
            "güçlü etkileşimdir."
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
    BLOK("Bloklar / boş kutular", "🧱"),
    FENER("El feneri", "🔦"),
    DOGAL("Yaprak / taş", "🍂"),
    MAKARNA("İçi delik makarna", "🍝", smallPart = true),
    HALKA("Büyük oyuncak halkalar", "⭕")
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
    EXTERNAL,

    /** Ebeveynin uygulama içindeki formla kendi eklediği etkinlik. */
    CUSTOM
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

/** Etkinliğin çocuğa zorluk derecesi: ebeveynin geri bildirimi. */
enum class Difficulty(val key: String, val emoji: String, val label: String) {
    KOLAY("kolay", "🟢", "Çok kolay geldi"),
    TAM("tam", "🟡", "Tam kararında"),
    ZOR("zor", "🔴", "Zorlandı");

    companion object {
        fun fromKey(key: String?): Difficulty? = entries.firstOrNull { it.key == key }
    }
}

/**
 * Etkinlik sonrası ebeveyn gözlemi. Öneri motoru bu işaretlerden öğrenir;
 * yanıtlar yalnızca cihazda saklanır, hiçbir yere gönderilmez.
 */
enum class FeedbackTag(val key: String, val emoji: String, val label: String) {
    SEVDI("sevdi", "❤️", "Çok sevdi"),
    SAKINLESTI("sakinlesti", "🌿", "Sakinleşti"),
    KENDI_BASLADI("kendi", "🙌", "Kendiliğinden başladı"),
    MALZEME_ZOR("malzeme", "🧺", "Malzeme zorladı"),
    KISA_DIKKAT("dikkat", "⏳", "Dikkati kısa sürdü");

    companion object {
        fun fromKey(key: String?): FeedbackTag? = entries.firstOrNull { it.key == key }
    }
}

/** Etkinlik sonrası tek bir ebeveyn geri bildirimi. */
data class ActivityFeedback(
    val activityId: String,
    /** Günlük sayı (epoch gün). */
    val day: Int,
    val createdAt: Long,
    val mood: AfterMood,
    val difficulty: Difficulty,
    /** “Bu etkinliği tekrar oynarız” işareti. */
    val repeatWanted: Boolean,
    val tags: Set<FeedbackTag> = emptySet()
)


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
    val localCovers: Map<String, String> = emptyMap(),
    /** Etkinlik sonrası ebeveyn geri bildirimleri; öneri motoru buradan öğrenir. */
    val feedback: List<ActivityFeedback> = emptyList(),
    /** Ebeveynin kendi eklediği etkinlikler (cihazda saklanır, yedeğe dahildir). */
    val customActivities: List<Activity> = emptyList()
)

/** Güvenlik rehberindeki tek bir başlık ve açıklaması. */
data class SafetyGuideSection(
    val heading: String,
    val body: String
)

/**
 * Çocuk güvenliği rehberi maddesi. Listede kısaca görünür, üzerine dokununca
 * açıklama sayfası açılır. [checkKey] aynı zamanda kontrol listesindeki anahtardır.
 */
data class SafetyGuide(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val sections: List<SafetyGuideSection>,
    val warning: String? = null,
    val source: String? = null
) {
    val checkKey: String get() = title
}

/**
 * Ebeveyn güvenlik rehberi. Sıra, "Çocuk Güvenliği" ekranındaki sırayı belirler.
 * Metinler genel güvenlik önerileridir; tıbbi tavsiye yerine geçmez.
 */
val SafetyGuides = listOf(
    SafetyGuide(
        id = "ev",
        emoji = "🏠",
        title = "Evde Güvenli Oyun Alanı",
        subtitle = "Mobilyalar, prizler, kablolar ve ev eşyaları",
        sections = listOf(
            SafetyGuideSection(
                heading = "Oyun alanını birlikte hazırlayın",
                body = "Çocuğun yerde oynayacağı alanı birlikte belirleyin. Keskin köşeleri, " +
                    "cam eşyaları ve devrilebilecek mobilyaları kontrol edin."
            ),
            SafetyGuideSection(
                heading = "Prizler ve kablolar",
                body = "Priz kapaklarını takın; kabloları ve uzatma prizlerini çocuğun " +
                    "uzanamayacağı bir yere toplayın."
            ),
            SafetyGuideSection(
                heading = "Zemin ve eşyalar",
                body = "Kaymaz halı kullanın, küçük halıları kaldırın. Masa örtüsü, sıcak " +
                    "içecek ve kırılabilir eşyaları kenara alın."
            )
        ),
        warning = "Oyun alanını çocuğun göz hizasından da kontrol edin. Yetişkine zararsız " +
            "görünen bir nesne, çocuk için ciddi bir risk olabilir.",
        source = "Kaynak: CDC ve Safe Kids Worldwide güvenli oyun önerileri."
    ),
    SafetyGuide(
        id = "kucuk-parca",
        emoji = "🔎",
        title = "Küçük Parça ve Boğulma Riski",
        subtitle = "Yaşa uygun malzeme seçimi ve rulo kontrolü",
        sections = listOf(
            SafetyGuideSection(
                heading = "Evde küçük parça riskini fark etme",
                body = "Düğme, bozuk para, pil, mıknatıs, nohut, boncuk ve oyuncak parçaları " +
                    "3 yaş altı çocuklar için boğulma riski taşır. Bu nesneleri kapaklı " +
                    "kutularda ve ulaşılamayan yükseklikte saklayın."
            ),
            SafetyGuideSection(
                heading = "Tuvalet kâğıdı rulosu ile ön kontrol",
                body = "Boş bir tuvalet kâğıdı rulosunun içine tamamen sığabilen nesneler " +
                    "küçük çocuklar için boğulma riski oluşturabilir. Bu nesneleri özellikle 36 ay " +
                    "altındaki çocuklardan uzak tutun."
            ),
            SafetyGuideSection(
                heading = "3,17 cm ölçüsü ne anlama gelir?",
                body = "31,7 mm, standart küçük parça test silindirinin iç çapıdır. Evdeki " +
                    "tuvalet kâğıdı rulolarının ölçüsü farklı olabilir."
            )
        ),
        warning = "Rulo kontrolü bilimsel bir ürün güvenliği testi değildir. Ruloya sığmayan " +
            "bir nesnenin güvenli olduğu anlamına gelmez.",
        source = "Bilgilendirme kaynakları: CPSC ve Philadelphia Hastanesi."
    ),
    SafetyGuide(
        id = "su",
        emoji = "💧",
        title = "Su ve Duyusal Oyun Güvenliği",
        subtitle = "Su, hamur ve duyusal oyun malzemeleri",
        sections = listOf(
            SafetyGuideSection(
                heading = "Su yüksekliğini sınırlayın",
                body = "Küçük kaplarda 2-3 cm'den fazla su kullanmayın. Su oyununu asla dolu " +
                    "küvet veya kova ile başlatmayın."
            ),
            SafetyGuideSection(
                heading = "Duyusal malzemeleri seçin",
                body = "Hamur, pirinç, kum gibi malzemelerin yenilebilir ve yaşa uygun " +
                    "olduğundan emin olun; alerjen içerikleri kontrol edin."
            ),
            SafetyGuideSection(
                heading = "Yakın gözetim",
                body = "Su ve duyusal oyun sırasında telefonu kenara bırakın, çocuğu kol boyu " +
                    "mesafede izleyin."
            )
        ),
        warning = "Çocuk suyun içinde veya yanında yalnız bırakılmamalıdır. Boğulma sessiz " +
            "olur; sıçrama sesi her zaman duyulmaz.",
        source = "Kaynak: WHO ve AAP boğulma önleme önerileri."
    ),
    SafetyGuide(
        id = "oyuncak",
        emoji = "🧸",
        title = "Oyuncak ve Malzeme Güvenliği",
        subtitle = "Piller, mıknatıslar ve kırılabilir nesneler",
        sections = listOf(
            SafetyGuideSection(
                heading = "Yaşa uygun oyuncak",
                body = "Ambalajındaki yaş aralığını okuyun. 3 yaş altı için küçük parça " +
                    "içermeyen, tek parça oyuncakları seçin."
            ),
            SafetyGuideSection(
                heading = "Pil ve mıknatıs",
                body = "Düğme piller ve güçlü mıknatıslar yutulduğunda ciddi hasara yol " +
                    "açabilir. Pil yuvası vida ile kapalı oyuncakları tercih edin."
            ),
            SafetyGuideSection(
                heading = "Hasarlı oyuncaklar",
                body = "Kırık, çatlak veya parçası çıkan oyuncakları hemen ayırın; keskin " +
                    "kenarları onarmaya çalışmayın."
            )
        ),
        warning = "Şişmiş veya hasarlı pilleri çocuğun erişemeyeceği şekilde, diğer " +
            "atıklardan ayrı olarak bertaraf edin.",
        source = "Kaynak: CPSC oyuncak güvenliği ve pil uyarıları."
    ),
    SafetyGuide(
        id = "kesif",
        emoji = "✅",
        title = "Güvenli Keşif Kontrol Listesi",
        subtitle = "Etkinlik öncesi güvenlik kontrolü",
        sections = listOf(
            SafetyGuideSection(
                heading = "Oyun öncesi 5 dakikalık kontrol",
                body = "Priz kapakları takılı mı? Çekmece ve dolap kilitleri kapalı mı? " +
                    "Kaymaz halı serili mi? Sivri köşe koruyucuları yerinde mi? Sıcak " +
                    "içecek ve kablolar erişim dışında mı?"
            ),
            SafetyGuideSection(
                heading = "Malzemeleri gözden geçirin",
                body = "Etkinlikte kullanılacak her malzemeyi tek tek elinize alın; kırık, " +
                    "küçük veya keskin parça olup olmadığını kontrol edin."
            ),
            SafetyGuideSection(
                heading = "Acil durum hazırlığı",
                body = "En yakın acil servisin ve zehir danışma hattının numarasını " +
                    "bildiğinizden emin olun."
            )
        ),
        warning = "Kontrol listesi bir alışkanlık aracıdır, tek başına yeterli değildir. " +
            "Gözden geçirdiğiniz alanı çocuk oynarken de izlemeye devam edin.",
        source = "Kaynak: CDC ev kazaları önleme kontrol listeleri."
    ),
    SafetyGuide(
        id = "gozetim",
        emoji = "👀",
        title = "Yetişkin Gözetimi",
        subtitle = "Yaşa ve etkinlik türüne uygun gözetim",
        sections = listOf(
            SafetyGuideSection(
                heading = "Yaşa göre gözetim",
                body = "6-24 ay arası çocuklar sürekli gözetim ister. 2-3 yaşta yakın " +
                    "mesafede kalın; 4-6 yaşta görüş ve işitme alanınızda olması yeterli " +
                    "olabilir."
            ),
            SafetyGuideSection(
                heading = "Etkinliğe göre gözetim",
                body = "Su, makas, yapıştırıcı ve küçük parça içeren etkinliklerde çocuğun " +
                    "yanına oturun."
            ),
            SafetyGuideSection(
                heading = "Dikkat dağıtıcıları kapatın",
                body = "Gözetim sırasında telefon ve televizyon gibi dikkat dağıtıcıları " +
                    "kapatın; kısa bir an bile yeterli değildir."
            )
        ),
        warning = "Gözetim, çocuğun oyununu yönetmek değildir; güvenliği sağlarken " +
            "keşfetmesine alan açmaktır.",
        source = "Kaynak: AAP çocuk güvenliği ve gözetim önerileri."
    )
)

/** Güvenli keşif kontrol listesi (Modül 2.3): her rehber maddesi tamamlanabilir. */
val SafeHomeChecklist: List<String> = SafetyGuides.map { it.checkKey }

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
