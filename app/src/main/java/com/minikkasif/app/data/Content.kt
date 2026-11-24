package com.minikkasif.app.data

/** Uygulama kuralları ve sabitleri. */
object Rules {
    const val DAY_GOAL = 2
    const val MINUTE_GOAL = 30
    const val MAX_PROFILES = 5
    const val MAX_POSTS = 80
    const val MAX_NAME = 18
    const val MAX_POST = 240
    const val MAX_DAYS = 400
    const val MAX_PENDING = 100
    const val MAX_TIMER_MINUTES = 180

    val timerChoices = listOf(15, 30, 45)
    val raceMarks = listOf(0, 30, 60, 120, 240, 480)
}

/** Ebeveyn paneline gösterilen tüm içerik. */
object Content {

    val avatars = listOf("🦊", "🐼", "🦁", "🐸", "🦉", "🐙", "🦄", "🐢", "🐝", "🐬", "🌟", "🚀")

    val avatarColors = listOf(
        "#e6eee0",
        "#fcf1d8",
        "#e7f0fb",
        "#f7e6f2",
        "#f0ead9",
        "#e4f2f0"
    )

    /** Günün ipucu olarak dönen kısa ebeveyn notları. */
    val parentTips = listOf(
        "Ekran süresini azaltmanın en etkili yolu, yerine koyacak bir şey sunmaktır: birlikte yapılacak bir etkinlik seçin.",
        "Kuralları çocuğunuzla birlikte belirleyin. Birlikte karar verilen kurallar daha kolay uygulanır.",
        "Ekranı ödül veya ceza aracı yapmayın; bu, ekranı çocuğunuz için daha çekici hâle getirebilir.",
        "Çocuklar en çok yetişkinleri örnek alır. Sizin ekran alışkanlıklarınız en güçlü mesajdır.",
        "Yemek masasında telefonları ortak bir sepete koymak, kuralı somut ve görünür kılar.",
        "Ekranı kapatmadan 5 dakika önce haber verin. Önceden bildirilen geçişler daha sakin olur.",
        "Uyku öncesi son bir saat ekransız olsun; bu, uykuya geçişi kolaylaştırabilir.",
        "Birlikte yapılan etkinliklerde süre değil, keyif önemlidir. Kısa ama tutarlı zamanlar daha değerlidir.",
        "Çocuğunuzun sevdiği etkinlikleri not alın. Zor günlerde elinizde hazır bir seçenek olur.",
        "Küçük ve tutarlı adımlar, büyük ve düzensiz hedeflerden daha etkilidir."
    )

    fun tipForDay(day: String = DateUtils.todayKey()): String {
        if (parentTips.isEmpty()) return ""
        val index = DateUtils.dayOfYear(day) % parentTips.size
        return parentTips[index]
    }

    val activities = listOf(
        ActivityItem(
            id = "color",
            name = "Renk avcısı",
            emoji = "🌈",
            category = Category.OUTDOOR,
            time = "15 dk",
            age = "4+ yaş",
            minAge = 4,
            xp = 20,
            desc = "Çocuğunuzla birlikte çevrenizdeki renkleri fark edin. Dikkat ve gözlem becerisini destekleyen kısa bir açık hava oyunu.",
            benefit = "Dikkat, renk farkındalığı, dil gelişimi",
            materials = listOf("Merak", "İsteğe bağlı: küçük not defteri"),
            steps = listOf(
                "Güvenli bir bahçe, park veya balkon seçin; çocuğunuzun yanında kalın.",
                "Sırayla kırmızı, sarı, yeşil ve mavi birer nesne bulun. Hiçbir şeyi koparmayın.",
                "Çocuğunuza en sevdiği rengi ve nedenini sorun; siz de kendi seçiminizi paylaşın.",
                "İsterseniz aynı rengin açık ve koyu tonlarını bularak oyunu zorlaştırın."
            ),
            tip = "Canlılara ve bitkilere dokunmadan yalnızca gözlemleyin. Güneşte uzun süre kalmayın."
        ),
        ActivityItem(
            id = "bingo",
            name = "Doğa tombalası",
            emoji = "🍃",
            category = Category.OUTDOOR,
            time = "20 dk",
            age = "5+ yaş",
            minAge = 5,
            xp = 25,
            desc = "Yürüyüş sırasında doğadaki ayrıntıları fark etmeyi amaçlayan bir gözlem oyunu.",
            benefit = "Gözlem, sınıflandırma, doğa farkındalığı",
            materials = listOf("Bu ekrandaki liste", "Rahat ayakkabı"),
            steps = listOf(
                "Güvenli bir yürüyüş rotası seçin.",
                "Bir kuş sesi, yuvarlak bir taş, gölgeli bir yer, iki farklı yaprak ve hareket eden bir bulut bulun.",
                "Bulduklarınızı toplamadan birbirinize gösterin.",
                "Dönüşte en çok şaşırtan şeyi birlikte konuşun."
            ),
            tip = "Yabani meyve yemeyin, hayvanlara yaklaşmayın; uzaktan gözlemleyin."
        ),
        ActivityItem(
            id = "clouds",
            name = "Bulut hikâyeleri",
            emoji = "☁️",
            category = Category.OUTDOOR,
            time = "10 dk",
            age = "4+ yaş",
            minAge = 4,
            xp = 15,
            desc = "Gökyüzüne bakıp birlikte hikâye uydurarak hayal gücünü destekleyin.",
            benefit = "Hayal gücü, dil, sıra bekleme",
            materials = listOf("İsteğe bağlı: battaniye"),
            steps = listOf(
                "Güvenli bir yerde oturun; doğrudan güneşe bakmayın.",
                "Bir bulut seçin ve neye benzediğini çocuğunuza sorun.",
                "O şeklin başına gelen üç şeyi anlatan kısa bir hikâye uydurun.",
                "Sırayla hikâyeye birer cümle ekleyin."
            ),
            tip = "Hava uygun değilse bulutları pencereden izleyip hikâyeyi içeride anlatın."
        ),
        ActivityItem(
            id = "leaf",
            name = "Yaprak baskısı",
            emoji = "🎨",
            category = Category.CREATE,
            time = "25 dk",
            age = "5+ yaş",
            minAge = 5,
            xp = 25,
            desc = "Yere düşmüş yapraklarla desen çıkararak birlikte üretmeyi deneyimleyin.",
            benefit = "İnce motor beceri, estetik algı, sabır",
            materials = listOf("Kâğıt", "Pastel veya kuru boya", "Yere düşmüş kuru yaprak"),
            steps = listOf(
                "Yalnızca yere düşmüş, temiz bir yaprak seçin.",
                "Yaprağı damarlı yüzü üste gelecek şekilde kâğıdın altına koyun.",
                "Boyayı yan tutup kâğıdın üzerinde nazikçe gezdirin.",
                "Desene renkler ve bir başlık ekleyin; birlikte adını koyun."
            ),
            tip = "Ağaçtan yaprak koparmayın. Küçük çocuklarda boya kullanımına eşlik edin."
        ),
        ActivityItem(
            id = "sounds",
            name = "Ses dedektifi",
            emoji = "👂",
            category = Category.QUIET,
            time = "8 dk",
            age = "4+ yaş",
            minAge = 4,
            xp = 15,
            desc = "Sessizce dinleyerek dikkat ve işitsel ayırt etme becerisini çalıştırın.",
            benefit = "Dikkat, dinleme, ses ayırt etme",
            materials = listOf("Sakin bir yer"),
            steps = listOf(
                "Sakin ve güvenli bir yerde rahatça oturun.",
                "30 saniye boyunca sessizce dinleyin.",
                "Üç ses sayın: biri yakından, biri uzaktan, biri doğadan.",
                "Bir ses seçin ve nasıl oluştuğunu birlikte tahmin edin."
            ),
            tip = "Çocuğunuzun yanınızda ve güvenli bir yerde kalmasını sağlayın."
        ),
        ActivityItem(
            id = "kindness",
            name = "Birlikte iyilik",
            emoji = "💛",
            category = Category.TOGETHER,
            time = "10 dk",
            age = "4+ yaş",
            minAge = 4,
            xp = 20,
            desc = "Küçük bir iyilik planlayarak empati ve sosyal becerileri destekleyin.",
            benefit = "Empati, sosyal beceri, öz değer",
            materials = listOf("Birlikte karar vereceğiniz küçük bir iyilik"),
            steps = listOf(
                "Yakınınızdan birini seçin: aile, arkadaş veya komşu.",
                "Onu neyin mutlu edebileceğini çocuğunuza sorun.",
                "Masa kurmak, resim çizmek veya güzel bir söz söylemek gibi bir iyilik seçin.",
                "İyilikten sonra neler hissettiğinizi paylaşın."
            ),
            tip = "Tanımadığınız kişilere yönelik planları birlikte ve güvenli sınırlar içinde yapın."
        ),
        ActivityItem(
            id = "course",
            name = "Yastık parkuru",
            emoji = "🏃",
            category = Category.MOVE,
            time = "15 dk",
            age = "4+ yaş",
            minAge = 4,
            xp = 20,
            desc = "Ev içinde güvenli bir hareket parkuru kurarak enerji atmayı sağlayın.",
            benefit = "Kaba motor, denge, koordinasyon",
            materials = listOf("Yastıklar", "Geniş ve düz bir alan"),
            steps = listOf(
                "Kaymayan, eşyasız ve güvenli bir alan belirleyin.",
                "Yastıkları aralıklı dizin; etraflarından dolaşın veya küçük adımlarla geçin.",
                "Önce yavaş deneyin; güvenli adımlar atın.",
                "Parkuru birlikte değiştirin ve birbirinizi cesaretlendirin."
            ),
            tip = "Merdiven, keskin kenar ve kaygan zemin kullanmayın; yetişkin gözetimi şart."
        ),
        ActivityItem(
            id = "story",
            name = "Hikâye çemberi",
            emoji = "📚",
            category = Category.TOGETHER,
            time = "12 dk",
            age = "4+ yaş",
            minAge = 4,
            xp = 15,
            desc = "Sırayla cümle ekleyerek ortak bir hikâye oluşturun; dil ve hayal gücünü destekleyin.",
            benefit = "Dil, hayal gücü, sıra bekleme",
            materials = listOf("Hiçbir şey gerekmiyor"),
            steps = listOf(
                "Rahatça oturabileceğiniz bir yer seçin.",
                "Siz “Bir gün küçük bir kâşif...” diye başlayın.",
                "Sıradaki kişi tek bir cümle eklesin.",
                "Hikâye bitince herkes en sevdiği bölümü söylesin."
            ),
            tip = "Sırayı belirlemek için yumuşak bir oyuncak kullanabilirsiniz."
        )
    )

    val byId: Map<String, ActivityItem> = activities.associateBy { it.id }
    val validIds: Set<String> = byId.keys

    fun activity(id: String): ActivityItem? = byId[id]

    /** Yaşa göre genel ekran süresi çerçevesi (bilgilendirme amaçlı). */
    val screenTimeRows = listOf(
        "0-2 yaş" to "Ekran önerilmez. Yüz yüze oyun, konuşma ve fiziksel temas en değerli uyarandır.",
        "3-5 yaş" to "Günde yaklaşık 1 saati aşmayan, nitelikli ve birlikte izlenen içerik tercih edilir.",
        "6-10 yaş" to "Tutarlı sınırlar belirleyin; içerik ve süre için ortak kurallar oluşturun.",
        "11+ yaş" to "Süre kadar içerik, mahremiyet ve dijital denge üzerine açık sohbet edin."
    )

    val guides = listOf(
        GuideArticle(
            id = "age",
            emoji = "🧭",
            title = "Yaşa göre ekran süresi",
            summary = "Küçük yaşlarda sınır, büyüdükçe içerik ve denge öne çıkar.",
            paragraphs = listOf(
                "Ekran süresi tek bir sayıyla yönetilemez. Çocuğun yaşı, içeriğin niteliği ve ekranın hangi ihtiyaca cevap verdiği birlikte değerlendirilmelidir.",
                "Küçük çocuklarda ekran yerine yüz yüze oyun, hareket ve uyku rutini önceliklidir. Okul çağında ise süre kadar içerik seçimi ve ekran sonrası geçişler önem kazanır.",
                "Buradaki bilgiler genel bir çerçevedir; çocuğunuzun gelişimi ve ihtiyaçları için bir uzmana danışabilirsiniz."
            ),
            checklist = listOf(
                "Ekranı yemek ve uyku rutininin dışında tutun.",
                "İçeriği önce siz değerlendirin.",
                "Kuralları çocuğunuzla birlikte belirleyin."
            )
        ),
        GuideArticle(
            id = "stop",
            emoji = "⏹️",
            title = "Ekranı kapatmayı kolaylaştırmanın 4 adımı",
            summary = "Sert kesintiler yerine öngörülebilir geçişler kullanın.",
            paragraphs = listOf(
                "Ekranı aniden kapatmak çoğu çocuk için zorlayıcıdır. Kapatmadan birkaç dakika önce haber vermek geçişi yumuşatır.",
                "Kapatma anında alternatif sunun: “Şimdi birlikte bir kitap seçelim mi?” gibi somut bir öneri, boşluğu doldurur.",
                "Kuralı her seferinde aynı şekilde uygulamak, çocuğun ne bekleyeceğini bilmesini sağlar."
            ),
            checklist = listOf(
                "5 dakika önce sözlü uyarı verin.",
                "Kapatma anını bir rutine bağlayın.",
                "Alternatif bir etkinlik önerin.",
                "Sakin kalın ve kuralı tutarlı uygulayın."
            )
        ),
        GuideArticle(
            id = "plan",
            emoji = "🗓️",
            title = "Ekransız zamanı planlamak",
            summary = "Belirsiz “az ekran” hedefi yerine küçük ve düzenli aralıklar koyun.",
            paragraphs = listOf(
                "Gün içinde ekransız olacağı kesin zamanlar belirlemek, sürekli müzakere etmekten daha kolaydır. Örneğin yemekler, uyku öncesi ve dışarı çıkış saatleri.",
                "Bu aralıklar için önceden bir etkinlik menüsü hazırlayın. Malzemeleri erişilebilir bir kutuda tutmak, “ne yapacağız?” sorusunu azaltır.",
                "Hedefinizi gerçekçi tutun. Her gün 30 dakika ekransız zaman, ara sıra yapılan çok uzun molalardan daha etkilidir."
            ),
            checklist = listOf(
                "Günün 2-3 ekransız aralığını işaretleyin.",
                "Bir etkinlik kutusu hazırlayın.",
                "Haftalık hedefi birlikte gözden geçirin."
            )
        ),
        GuideArticle(
            id = "costop",
            emoji = "👀",
            title = "Birlikte izlemek",
            summary = "Ekran başında yalnız bırakmak yerine içeriği birlikte keşfedin.",
            paragraphs = listOf(
                "Birlikte izlemek, içeriği anlamlandırmayı ve sohbet açmayı kolaylaştırır. Reklam, şiddet veya hızlı sahne geçişleri gibi konuları fark etmenizi sağlar.",
                "İzlerken kısa sorular sorun: “Bu karakter ne hissediyor?”, “Sen olsan ne yapardın?”",
                "İzlediklerinizi gerçek hayata bağlayın: bir hayvanı, bir mesleği veya bir duyguyu günlük yaşamda birlikte gözlemleyin."
            )
        ),
        GuideArticle(
            id = "contract",
            emoji = "🤝",
            title = "Aile ekran sözleşmesi",
            summary = "Kuralları görünür ve ortak hale getiren kısa bir anlaşma yapın.",
            paragraphs = listOf(
                "Birkaç maddelik basit bir sözleşme, kuralların hatırlanmasını kolaylaştırır. Maddeleri çocuğunuzla birlikte yazın ve görünür bir yere asın.",
                "Sözleşmede yalnızca sınırlar değil, yetişkinlerin de uyacağı maddeler olsun. Örneğin yemek masasında herkesin telefonu sepette.",
                "Belirli aralıklarla sözleşmeyi gözden geçirin; çocuğunuz büyüdükçe kurallar da güncellenmeli."
            ),
            checklist = listOf(
                "Herkesin uyacağı 3-5 madde yazın.",
                "Görünür bir yere asın.",
                "Ayda bir birlikte gözden geçirin."
            )
        ),
        GuideArticle(
            id = "replace",
            emoji = "🧺",
            title = "Ekranın yerine ne koymalı?",
            summary = "Boşluk bırakmak yerine hazır alternatifler sunun.",
            paragraphs = listOf(
                "Ekranı kaldırmak tek başına yeterli olmaz; yerine gelecek etkinliğin kolay erişilebilir olması gerekir.",
                "Evde bir “etkinlik kutusu” bulundurun: kâğıt, boya, yapboz, kitap, top veya basit ev malzemeleri. Sıkıldığı anda seçenek hazır olsun.",
                "Birlikte yapılan kısa etkinlikler, tek başına yapılan uzun etkinliklerden daha etkili olabilir."
            ),
            checklist = listOf(
                "Bir etkinlik kutusu hazırlayın.",
                "Haftada bir yeni bir etkinlik deneyin.",
                "Çocuğunuzun sevdiği fikirleri not alın."
            )
        )
    )

    val routines = listOf(
        Routine(
            id = "meals",
            label = "Yemeklerde ekransız masa",
            description = "Yemek sırasında telefon ve tabletleri masadan uzak tutun."
        ),
        Routine(
            id = "outdoors",
            label = "Her gün açık hava",
            description = "Günde en az 20 dakika birlikte dışarı çıkın."
        ),
        Routine(
            id = "bedtime",
            label = "Uyku öncesi ekransız rutin",
            description = "Yatmadan önce kitap veya sohbetle sakinleşin."
        ),
        Routine(
            id = "homework",
            label = "Ödev öncesi kısa mola",
            description = "Ödevden önce 10 dakika ekransız hazırlık yapın."
        )
    )

    // ------------------------------------------------------------ iç veri
    // Aşağıdaki seviye/rozet/çıkartma tanımları yalnızca eski yedeklerle
    // uyumluluk için tutulur; ebeveyn arayüzünde gösterilmez.

    val levels = listOf(
        Level("Başlangıç", "🌱", "İlk adımlar.", 0),
        Level("Düzenli", "🌼", "50 puan.", 50),
        Level("İstikrarlı", "🌳", "150 puan.", 150),
        Level("Örnek", "🔎", "300 puan.", 300),
        Level("Uzman", "🧭", "500 puan.", 500)
    )

    val badges = listOf(
        Badge("first", "İlk Adım", "👣", "İlk etkinliği tamamla", 1, BadgeKind.TOTAL),
        Badge("curious", "Meraklı", "💡", "3 farklı etkinlik tamamla", 3, BadgeKind.TOTAL),
        Badge("little", "Düzenli", "🧭", "5 farklı etkinlik tamamla", 5, BadgeKind.TOTAL),
        Badge("big", "Kapsamlı", "🏆", "Tüm etkinlikleri dene", 8, BadgeKind.TOTAL),
        Badge("outdoor", "Açık Hava", "☀️", "3 açık hava etkinliği tamamla", 3, BadgeKind.OUTDOOR),
        Badge("create", "Yaratıcı", "🎨", "Bir yaratıcılık etkinliği tamamla", 1, BadgeKind.CREATE),
        Badge("kind", "Birlikte", "💛", "2 birlikte zaman etkinliği tamamla", 2, BadgeKind.TOGETHER),
        Badge("move", "Hareketli", "🏃", "Bir hareket etkinliği tamamla", 1, BadgeKind.MOVE),
        Badge("streak3", "Üç Gün", "🔥", "3 gün üst üste etkinlik", 3, BadgeKind.STREAK),
        Badge("timer1", "İlk Süre", "⏳", "İlk ekransız süreyi tamamla", 1, BadgeKind.TIMERS),
        Badge("minutes60", "Bir Saat", "🕰️", "Toplam 60 dakika ekransız süre", 60, BadgeKind.MINUTES),
        Badge("timer5", "Beş Süre", "📵", "5 ekransız süre tamamla", 5, BadgeKind.TIMERS),
        Badge("minutes180", "Üç Saat", "🏅", "Toplam 180 dakika ekransız süre", 180, BadgeKind.MINUTES)
    )

    val stickers = listOf(
        Sticker("goal", "🌟", "İlk hedef", "Günlük hedefi tamamla"),
        Sticker("rocket", "🚀", "Roket", "Toplam 120 dk"),
        Sticker("champion", "🏅", "Şampiyon", "Toplam 300 dk"),
        Sticker("streak", "🔥", "Ateş seri", "7 gün seri")
    )
}
