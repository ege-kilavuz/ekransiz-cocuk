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

    val praise = listOf(
        "Harika gidiyorsun!",
        "Ekransız molan süper!",
        "Doğayı keşfetmek çok eğlenceli!",
        "Bir adım daha, şampiyon! 🎉"
    )

    val activities = listOf(
        ActivityItem(
            id = "color",
            name = "Renk avcısı",
            emoji = "🌈",
            category = Category.OUTDOOR,
            time = "15 dk",
            age = "4+ yaş",
            xp = 20,
            desc = "Etrafındaki renkleri bul, doğanın ayrıntılarını fark et.",
            materials = listOf("Biraz merak", "Kalem (isteğe bağlı)"),
            steps = listOf(
                "Bir yetişkinle güvenli bir bahçe, park veya balkon seçin.",
                "Kırmızı, sarı, yeşil ve mavi birer şey bulun. Hiçbir şeyi koparmadan sadece işaret edin.",
                "En sevdiğiniz rengi ve neden onu seçtiğinizi anlatın.",
                "Ek görev: Aynı rengin açık ve koyu tonlarını bulun."
            ),
            tip = "Bitkilere ve canlılara dokunmadan, yalnızca gözlerinizle keşfedin."
        ),
        ActivityItem(
            id = "bingo",
            name = "Doğa tombalası",
            emoji = "🍃",
            category = Category.OUTDOOR,
            time = "20 dk",
            age = "5+ yaş",
            xp = 25,
            desc = "Bir kuş, yaprak ya da bulut bul; çevreni dikkatle dinle.",
            materials = listOf("Bu listedeki maddeler", "Yetişkin eşlikçisi"),
            steps = listOf(
                "Bir yetişkinle güvenli bir yürüyüş rotası seçin.",
                "Bir kuş sesi, yuvarlak taş, gölgeli yer, farklı şekilli iki yaprak ve hareket eden bulut bulun.",
                "Bulduklarınızı toplamadan birbirinize gösterin.",
                "Dönüşte en şaşırtıcı bulduğunuz şeyi paylaşın."
            ),
            tip = "Yabani meyveleri yemeyin, hayvanlara yaklaşmayın; uzaktan gözlemleyin."
        ),
        ActivityItem(
            id = "clouds",
            name = "Bulut hikâyeleri",
            emoji = "☁️",
            category = Category.OUTDOOR,
            time = "10 dk",
            age = "4+ yaş",
            xp = 15,
            desc = "Gökyüzündeki şekillere bak ve bulutlardan öykü uydur.",
            materials = listOf("Battaniye (isteğe bağlı)"),
            steps = listOf(
                "Bir yetişkinin yanında güvenli bir yere oturun; doğrudan güneşe bakmayın.",
                "Gökyüzünde bir bulut seçin. Sence neye benziyor?",
                "O şeklin başına gelen üç şeylik minicik bir hikâye anlatın.",
                "Sırayla hikâyeye birer cümle ekleyin."
            ),
            tip = "Hava kötüyse bulutları pencereden izleyip hikâyeyi içeride anlatın."
        ),
        ActivityItem(
            id = "leaf",
            name = "Yaprak baskısı",
            emoji = "🎨",
            category = Category.CREATE,
            time = "25 dk",
            age = "5+ yaş",
            xp = 25,
            desc = "Yere düşmüş yaprakların izini kâğıda çıkar, desen tasarla.",
            materials = listOf("Kâğıt", "Pastel veya kuru boya", "Yere düşmüş yaprak"),
            steps = listOf(
                "Yetişkinle yalnızca yere düşmüş, temiz ve kuru bir yaprak bulun.",
                "Yaprağı damarlı yüzü üste gelecek şekilde kâğıdın altına yerleştirin.",
                "Boyayı yan tutup kâğıdın üzerinde nazikçe gezdirin.",
                "Desene renkler ve bir başlık ekleyin."
            ),
            tip = "Bitkilerden yaprak koparmayın. Küçük çocuklara boya kullanırken yetişkin eşlik etsin."
        ),
        ActivityItem(
            id = "sounds",
            name = "Ses dedektifi",
            emoji = "👂",
            category = Category.QUIET,
            time = "8 dk",
            age = "4+ yaş",
            xp = 15,
            desc = "Sessizce dinle; yakın ve uzak sesleri ayırt et.",
            materials = listOf("Sakin bir yer"),
            steps = listOf(
                "Güvenli ve sakin bir yerde rahatça oturun.",
                "30 saniye boyunca sessizce dinleyin; gözlerinizi kapatmak şart değil.",
                "Duyduğunuz üç sesi sayın: biri yakından, biri uzaktan, biri doğadan olabilir.",
                "Bir ses seçin; nasıl oluştuğunu tahmin edin."
            ),
            tip = "Çevrenizdeki yetişkini görebileceğiniz yerde kalın."
        ),
        ActivityItem(
            id = "kindness",
            name = "İyilik görevi",
            emoji = "💛",
            category = Category.TOGETHER,
            time = "10 dk",
            age = "4+ yaş",
            xp = 20,
            desc = "Birine küçük bir iyilik yap ve gününe güzellik kat.",
            materials = listOf("İyi bir fikir", "Birlikte yapacağınız bir şey"),
            steps = listOf(
                "Birlikte olduğunuz bir kişiyi düşünün: aileden biri, arkadaş veya komşu.",
                "Onu neyin mutlu edebileceğini sorun ya da tahmin edin.",
                "Masa kurmaya yardım etmek, resim çizmek veya güzel bir şey söylemek gibi iyilik seçin.",
                "İyilikten sonra nasıl hissettiğinizi paylaşın."
            ),
            tip = "Tanımadığınız kişilere yaklaşmayın; planı güvendiğiniz yetişkinle yapın."
        ),
        ActivityItem(
            id = "course",
            name = "Yastık parkuru",
            emoji = "🏃",
            category = Category.MOVE,
            time = "15 dk",
            age = "4+ yaş",
            xp = 20,
            desc = "Yumuşak eşyalarla minik bir hareket parkuru oluştur.",
            materials = listOf("Yastıklar", "Geniş, düz bir alan"),
            steps = listOf(
                "Bir yetişkinle kaymayan ve eşyalardan arınmış bir alan belirleyin.",
                "Yastıkları yere aralıklı dizin; etraflarından dolaşın veya küçük adımlarla geçin.",
                "Parkuru önce yavaşça deneyin; güvenli adımlar atın.",
                "Sırayla parkuru değiştirin ve birbirinize tezahürat yapın."
            ),
            tip = "Merdiven, keskin kenar, yüksek mobilya ve kaygan zemin kullanmayın. Yetişkin gözetimi şart."
        ),
        ActivityItem(
            id = "story",
            name = "Hikâye çemberi",
            emoji = "📚",
            category = Category.TOGETHER,
            time = "12 dk",
            age = "4+ yaş",
            xp = 15,
            desc = "Herkes sırayla cümle eklesin; ortak bir masal çıksın.",
            materials = listOf("Hiçbir şey gerekmiyor!"),
            steps = listOf(
                "Herkesin rahatça oturabildiği bir yer seçin.",
                "İlk kişi masala “Bir gün küçük bir kaşif...” diye başlasın.",
                "Sıradaki kişi hikâyeye tek bir cümle eklesin.",
                "Hikâye sona ulaşınca herkes en sevdiği kısmı söylesin."
            ),
            tip = "Sırayı kolaylaştırmak için konuşma sırasını yumuşak bir oyuncakla belirleyebilirsiniz."
        )
    )

    val byId: Map<String, ActivityItem> = activities.associateBy { it.id }
    val validIds: Set<String> = byId.keys

    fun activity(id: String): ActivityItem? = byId[id]

    val levels = listOf(
        Level("Minik Tohum", "🌱", "İlk keşiflerle merakını uyandır.", 0),
        Level("Bahçe Kaşifi", "🌼", "50 XP topla.", 50),
        Level("Orman Dostu", "🌳", "150 XP topla.", 150),
        Level("Doğa Dedektifi", "🔎", "300 XP topla.", 300),
        Level("Büyük Kaşif", "🧭", "500 XP topla!", 500)
    )

    val badges = listOf(
        Badge("first", "İlk Adım", "👣", "İlk ekransız görevini tamamla", 1, BadgeKind.TOTAL),
        Badge("curious", "Meraklı Zihin", "💡", "3 farklı görevi tamamla", 3, BadgeKind.TOTAL),
        Badge("little", "Minik Kaşif", "🧭", "5 farklı görevi tamamla", 5, BadgeKind.TOTAL),
        Badge("big", "Büyük Kaşif", "🏆", "Tüm aktiviteleri keşfet", 8, BadgeKind.TOTAL),
        Badge("outdoor", "Açık Hava Kaşifi", "☀️", "3 doğa görevi tamamla", 3, BadgeKind.OUTDOOR),
        Badge("create", "Yaratıcı Eller", "🎨", "Bir üretim aktivitesi tamamla", 1, BadgeKind.CREATE),
        Badge("kind", "İyilik Elçisi", "💛", "2 birlikte aktivitesi tamamla", 2, BadgeKind.TOGETHER),
        Badge("move", "Hareket Ustası", "🏃", "Bir hareket görevi tamamla", 1, BadgeKind.MOVE),
        Badge("streak3", "Üç Günlük Seri", "🔥", "3 gün keşif serisi yakala", 3, BadgeKind.STREAK),
        Badge("timer1", "Mola Kaşifi", "⏳", "İlk ekransız molanı tamamla", 1, BadgeKind.TIMERS),
        Badge("minutes60", "Ekransız Saat", "🕰️", "Toplam 60 dakika ekransız zaman", 60, BadgeKind.MINUTES),
        Badge("timer5", "Mola Ustası", "📵", "5 ekransız mola tamamla", 5, BadgeKind.TIMERS),
        Badge("minutes180", "Ekransız Şampiyon", "🏅", "Toplam 180 dakika ekransız zaman", 180, BadgeKind.MINUTES)
    )

    val stickers = listOf(
        Sticker("goal", "🌟", "İlk hedef", "Günlük hedefi tamamla"),
        Sticker("rocket", "🚀", "Roket", "Toplam 120 dk"),
        Sticker("champion", "🏅", "Şampiyon", "Toplam 300 dk"),
        Sticker("streak", "🔥", "Ateş seri", "7 gün seri")
    )

    val routines = listOf(
        Routine("meals", "Yemeklerde telefonları sepete bırak"),
        Routine("outdoors", "Her gün kısa bir açık hava molası"),
        Routine("bedtime", "Uyku öncesi kitap veya sohbet")
    )
}
