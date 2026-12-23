# 🌱 EkransızÇocuk — Android (Kotlin + Jetpack Compose)

6 ay – 6 yaş çocuğu olan ebeveynler için **ekransız etkinlik rehberi**.
Başlangıçtaki tek dosyalık HTML prototipi, tamamen Kotlin ve Jetpack Compose ile
yeniden yazıldı; üstüne etkinlik keşfi, sayaç, ebeveyn alanı ve karne geliştirmeleri eklendi.
Sürüm 4.6 ile ilk açılış tanıtımı, günlük hatırlatıcı, JSON yedekleme ve çevrimdışı
görsel önbelleği eklendi. Sürüm 4.7 ile uygulama içi **“Ekran yerine sen”** kısa filmi
geldi: ağlama anında ekran vermenin öğrettiği şeyi anlatan, cihazda saklı bir video.
Sürüm 4.8 ile film **seslendirildi**: Türkçe anlatım ve özgün, telifsiz müzik eklendi.
Sürüm 4.9 ile film, sahibinin izniyle 65 saniyelik dikey sürümle değiştirildi; altındaki
kullanıcı adı **“Ekransız Çocuk”** olarak düzenlendi. Sürüm 4.10 ile etkinlik kartları
dokununca açıklama sayfasına gidiyor; adımlar büyük kartlara dönüştü ve Kurtarıcı
sekmesine **6 konulu çocuk güvenliği rehberi** eklendi. Sürüm 4.11 ile etkinlik sonunda
verilen **ebeveyn geri bildirimi** (zorluk, tekrar isteği, gözlemler) önerileri
kişiselleştiriyor: karne ekranındaki “Öğrenen öneriler” ve etkinlik sıralaması bu
yanıtlardan öğreniyor. Sürüm 4.12 arayüzü ebeveynler için sadeleştirir: günlük dört
kısa soruya bölündü, jargonlu etiketler günlük dile çevrildi ve yazılı adımlar
görselden öne alındı. Sürüm 4.13, etkinlik detayına malzemeye ve yaşa göre değişen
**güvenlik uyarısı kutuları** ekler. Sürüm 4.14, sağ alt köşeye **“Hızlı” adacık
menüsü** koyar: güvenlik rehberi, günlük kurtarıcılar, kısa film ve karnaya tek
dokunuşla ulaşılır. Sürüm 4.15 ile ebeveynler uygulama içindeki formla **kendi
etkinliklerini ekleyebilir**, düzenleyebilir ve silebilir. Sürüm 4.16, kendi
etkinliklerini **paylaşım koduyla** başka velilerle paylaşmayı ve gelen kodu
içe aktarmayı ekler. Sürüm 4.17, uygulama içine çevrimdışı **“Tüm Etkinlikler”**
ekranını ekler: tüm etkinlikler, malzemeleri, adımları, ipuçları ve güvenlik
uyarılarıyla tek listede aranıp filtrelenir. Sürüm 4.18 uygulama içi **otomatik
güncelleme** getirdi; 4.19–4.20 kalıcı imza anahtarı ve CI iyileştirmeleriyle
geldi. Sürüm 4.21, değerlendirme geri
bildirimlerini uygular: duygu filtresi “Duygu ve Ruh Hali” olarak kabul temelli bir
duygu rehberliğiyle yenilenir; bant/ip uyarıları, adımlar ve malzemeler düzeltilir.
Sürüm 4.22, yerleşik etkinliklerin tamamına (6-12 ay, 13-24 ay, 2-3 yaş, 4-5 yaş,
5-6 yaş) **cihaza gömülü adım adım görseller** ekler: kart kapağı, detay başlığı ve
“Aşama aşama” bölümünde çevrimdışı görünür. Sürüm 4.23, görseli olmayan 42 etkinliği
(41 yeni oyun + `n1`) uygulamadan çıkarıp **`docs/YAKINDA_CIKACAK_ETKINLIKLER.md`**
not defterine taşır; uygulamada 59 etkinliğin tamamı görselli olarak kalır.

> KVKK anonim mod: isim, fotoğraf, konum veya hesap istenmez. Tüm veriler yalnızca
> cihazdaki `SharedPreferences` alanında tutulur, sunucuya hiçbir şey gönderilmez.

---

## 1. Projeyi çalıştırma

```powershell
# Android Studio ile: File > Open > ekransizcocuk klasörü
# veya komut satırından:
$env:JAVA_HOME = "C:\path\to\jdk-21"
.\gradlew.bat :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

**Önemli:** Bu proje **JDK 17–21** ile derlenir. Makinedeki JDK 25 ile Gradle'ın
Kotlin betik derleyicisi hata veriyor (`java.lang.IllegalArgumentException: 25.0.4`),
bu yüzden derleme JDK 21 ile yapıldı. Android Studio kendi JBR'sini kullandığı için
genellikle sorun çıkmaz.

Testler:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

84 birim testi (filtreler, güvenlik kuralı, günlük kaydı, seri/streak, CSV, geri navigasyon, katalog ayrıştırma/doğrulama, ruh hali notları, otomatik senkron, yedek kaynak, yedekleme/geri yükleme, tanıtım akışı, hatırlatıcı ve video gezinmesi) geçiyor.

---

## 2. Ekranlar

| Sekme | Ne yapar |
|---|---|
| İlk açılış | 3 adımlı tanıtım: reklamsız/çevrimdışı/gizlilik özeti ve yaş grubu seçimi |
| 🏠 **Ana ekran** | Yaş grubu + ruh hali seçimi, regülasyon modu, oyun listesi, sürpriz oyun, **günün etkinliği**, favoriler |
| 🎯 **Etkinlikler** | Arama, 3 hızlı filtre, gelişim alanı + ruh hali filtresi, **🧠 Sana özel** dahil 5 sıralama modu, günün etkinliği, **liste/galeri görünümü**, dış katalog girişi, **kendi etkinliğini ekleme** |
| 🧺 **Malzemeler** | "Evde ne var?" tersine filtre, "bir malzeme eksik" önerileri |
| ⏱️ **Kurtarıcı** | Mutfak / ev işi / yol / yorgunluk oyunları, **“Ekran yerine sen” kısa filmi**, 60 sn nefes molası, **6 konulu çocuk güvenliği rehberi (dokununca açıklama)**, oyuncak rotasyonu, krizsiz kapatma rehberi |
| 📊 **Karne** | Haftalık halka, süre/puan/seri kartları, **radar grafiği**, **oyun takvimi ısı haritası**, **günlük süre sütunları**, rozetler, **öğrenen öneriler**, CSV dışa aktarma, **JSON yedekleme/geri yükleme**, **günlük hatırlatıcı** |
| Etkinlik detayı | Malzemeler, **büyük numaralı adım kartları**, **malzeme ve yaşa göre güvenlik uyarıları**, sayfa sonunda **Kazanım** ve **Ebeveyn İpucu** kartları, kök değer, **yaşa göre odaklanma sayacı**, WhatsApp'ta eşe gönder |
| Güvenlik detayı | Listeden dokununca açılan açıklama sayfası: konuya özel **Canvas çizimi**, başlıklar, **önemli güvenlik uyarısı**, kaynak notu ve “kontrolü tamamladım” işareti |
| Etkinlik günlüğü | Ruh hali + tasarruf edilen dakika + etkileşim gözlemleri + **ebeveyn geri bildirimi (zorluk, tekrar, gözlem)** → +30 puan ve öneriler güncellenir |
| 📡 **Katalog** | Bulut kataloğu durumu + elle güncelle; ileri düzeyde URL/dosya/pano/şablon |

---

## 3. Etkinlikler bölümüne eklenen geliştirmeler

- **Metin araması**: başlık, kazanım, kök değer ve malzeme adı üzerinden (Türkçe küçük/büyük harf uyumlu).
- **Hızlı filtreler**: Tümü / ⭐ Favoriler / 🆕 Bugün oynanmadı.
- **Ruh hali filtresi**: etkinlik listesinde de çalışır (ana ekrandan bağımsız).
- **Sıralama**: Akıllı sıra (ruh hali + oynanma + hazırlık), en kısa hazırlık, en çok oynanan, A-Z.
- **Günün etkinliği**: gün numarasına göre deterministik seçim, gün içinde sabit kalır.
- **"Bugün ✓" ve "🔁 n" etiketleri**: kart üzerinde oynanma geçmişi.
- **Favori butonu** artık kart üzerinde tek dokunuşla.
- **Yaşa göre odaklanma sayacı**: 6-12 ay 4 dk, 13-24 ay 5 dk, 2-3 yaş 7 dk, 4-5 yaş 12 dk, 6 yaş 18 dk. Süre dolunca "mola verin" uyarısı.
- **Adım ilerleme çubuğu** ve adım tikleri (önce prototipte vardı, artık kalıcı durumla uyumlu).
- **14 yeni etkinlik** eklendi (toplam 59): battaniye salıncağı, sabun köpüğü, el feneri gölge avı, ipe boncuk dizme, yumuşak topla duvara atma, blok kulesi, tülbent dansı, doğa hazinesi, denge taklidi, duygu maskesi, buz küpü renk avı, mutfak orkestrası, çamaşır sepeti eşleştirme, sırt üstü hikâye.
- **8 yeni malzeme**: battaniye, tülbent, sabun köpüğü, ip, top, blok, el feneri, doğal malzeme.
- **3,17 cm boğulma kuralı** tek yerde: `Activity.isSafeFor()` + `Material.smallPart`.

---

## 4. Dış katalog: etkinlikler uzaktan, kullanıcı hiçbir şey yapmadan

Etkinliklerin bir kısmı uygulamaya gömülü değil, **uzak bir JSON dosyasından** gelir.
Kullanıcı ne adres girer, ne dosya seçer: uygulama açılışta kataloğu kendisi indirir ve
etkinlikleri menüye yerleştirir.

- **Gömülü adres** (`data/DefaultCatalogSources.kt`): GitHub'da barındırılan herkese açık bir
  JSON dosyası; ikinci bir CDN adresi yedek olarak sırayla denenir.
- **Otomatik güncelleme:** açılışta ve 6 saatte bir; ayrıca elle “⟳ Güncelle”.
- **Akıllı birleştirme:** aynı `id` yerleşik etkinliği günceller, `hiddenIds` gizler,
  6-24 ay için küçük parçalı oyunlar gizlenir.
- **Çevrimdışı:** son indirilen liste cihazda saklanır; internet yoksa o kullanılır ve
  kullanıcıya sessizce “çevrimdışı katalog” durumu gösterilir.
- **Kullanıcıya görünen:** Etkinlikler ekranında tek satır durum kartı
  (“📡 Bulut kataloğu bağlı · 23 bulut etkinliği · güncellendi 2 saat önce”) + güncelle düğmesi.

Katalog içeriği yalnızca yayındaki dosya değiştirilerek güncellenir; uygulama güncellemesi
gerekmez. Yerel kaynak: [`catalog/uzak-katalog.json`](catalog/uzak-katalog.json) ·
yayın kopyası: iki ayrı GitHub Gist (`raw` bağlantısı her zaman en son sürümü verir).
İkinci gist yedek: CDN önbelleği eski sürümü tutabildiği için ayrı bir gist kullanılıyor.

### İçerik kapsamı (rev 2 · 60 etkinlik)

Etkinlikler CDC gelişim kilometre taşları (2 ay, 18 ay, 4 yaş, 5 yaş) ve WHO 0-5 yaş
hareket/ekran kılavuzu esas alınarak seçildi. Her etkinliğin detayında “📚 Dayanak” satırı
ve **ruh haline özgü yorum** bulunur.

| Yaş | ⚡ Enerjik | 🌊 Hırçın | ☁️ Sıkılmış | Benzersiz toplam |
|---|---|---|---|---|
| 6-12 Ay | 9 | 11 | 7 | 23 |
| 13-24 Ay | 14 | 14 | 12 | 34 |
| 2-3 Yaş | 15 | 12 | 16 | 36 |
| 4-5 Yaş | 12 | 12 | 21 | 37 |
| 6 Yaş | 15 | 10 | 21 | 36 |

Benzersiz toplam 119 etkinlik (59 yerleşik + 60 bulut). Her yaş × ruh hali hücresinde
en az 7 seçenek var; 6-24 ay için küçük parçalı (mandal/bakliye) etkinlikler otomatik gizlenir.

Kendi kaynağını yayınlamak isteyenler için “İleri düzey” bölümü: URL, dosya, pano, örnek
katalog, şablon. Bir adres girildiğinde otomatik güncelleme durur ve o kaynak kullanılır.
Şema ve yayınlama seçenekleri: **[docs/KATALOG.md](docs/KATALOG.md)**.

Yerleşik 59 etkinliğin tamamının açıklaması, malzemeleri, adımları ve güvenlik uyarıları
tek dosyada: **[docs/ETKINLIKLER.md](docs/ETKINLIKLER.md)**. Aynı içeriğin arama ve
filtreli HTML sürümü: **[docs/etkinlikler.html](docs/etkinlikler.html)**
(çevrimiçi: https://omurdinez.github.io/ekransiz-cocuk/etkinlikler.html).
Görseli olmadığı için uygulamadan çıkarılan 42 etkinlik ise
**[docs/YAKINDA_CIKACAK_ETKINLIKLER.md](docs/YAKINDA_CIKACAK_ETKINLIKLER.md)** not defterinde.

---

## 5. Etkinlik görselleri (uzaktan)

Her etkinliğin bir kapak görseli var. Görseller uygulamaya gömülü değil; **public bir
depodan** yüklenir:

`https://raw.githubusercontent.com/ege-kilavuz/ekransiz-cocuk-assets/main/covers/<id>.png`

- Katalogdaki `images` haritası 119 etkinlik kimliğini görsele bağlar (yerleşikler dahil)
- Kart ve detay ekranı görseli indirir; başarısızsa Canvas çizimine döner
- **Çevrimdışı önbellek:** indirilen görseller `cacheDir/covers` altında saklanır
  (en fazla 40 MB, en eski dosyalar temizlenir); internet kesilse de son görseller açılır
- **Kullanıcı fotoğrafı:** detay ekranında “🖼 Kendi fotoğrafımı ekle” ile cihazdan
  fotoğraf seçilir, 1400 px'e küçültülüp JPEG olarak saklanır ve o cihazda öncelik alır
- Görseli değiştirmek için aynı adla dosyayı güncellemek yeterli (6 saat içinde yansır)

## 6. Görselleştirme

- **Canvas çizimleri:** her etkinliğin malzemesine/gelişim alanına göre çizilen 17 sahne
  (su, blok, fener, ayna, kâğıt, köpük, minder, kavanoz, kumaş, doğa, konuşma, yapboz…).
  Fotoğraf veya internet gerekmez; koyu modda da okunur. `visual` alanıyla dış katalogdan
  sahne seçilebilir.
- **Galeri görünümü:** etkinlik listesi tek dokunuşla büyük görselli 2 sütunlu ızgaraya döner.
- **Ruh haline özgü yorum:** her etkinliğin detayında, ana ekranda seçilen ruh haline
  (enerjik / hırçın / sıkılmış) göre “bu hâle neden uygun, nasıl ayarlanır” notu ve
  dayanak kaynağı (CDC / WHO) gösterilir.
- **Karne grafikleri:** haftalık gelişim **radar grafiği** (motor/dil/bilişsel dengesi ve
  “en az çalışılan alan” ipucu), **oyun takvimi ısı haritası** (son 8 hafta) ve
  **günlük ekransız süre** sütun grafiği.
- **Detay ekranı:** etkinliğin sahnesi başlık görseli olarak kullanılır.



---

## 7. Mimari

```
app/src/main/java/com/ekransizcocuk/
├── MainActivity.kt              # Compose girişi + ViewModel fabrikası
├── data/
│   ├── Models.kt                # Domain, Mood, Material, Context, AgeGroup, Activity, LogEntry, UserState
│   ├── ActivityCatalog.kt       # 59 yerleşik etkinlik (tamamı görselli)
│   ├── ActivityRegistry.kt      # yerleşik + dış katalog birleştirme (override/hide)
│   ├── DefaultCatalogSources.kt # gömülü katalog adresleri (birincil + CDN yedeği)
│   ├── CatalogImport.kt         # JSON/CSV ayrıştırma, doğrulama, şablon üretimi
│   ├── RemoteCatalogClient.kt   # URL'den indirme (15 sn zaman aşımı, 2 MB sınır)
│   ├── ReminderContent.kt       # günün hatırlatıcısı için deterministik etkinlik seçimi
│   ├── UserBackup.kt            # sürümlü JSON yedek/geri yükleme, doğrulama ve sınırlar
│   └── UserRepository.kt        # UserStateStore + SharedPreferences (JSON) — dış katalog dahil
├── notification/
│   └── ReminderScheduler.kt     # WorkManager günlük hatırlatıcı + kanal + bildirim
└── ui/
    ├── App.kt                   # iskelet: onboarding kapısı, ekran geçişleri, hatırlatıcı eşitleme
    ├── AppViewModel.kt          # durum + filtreleme + sayaç + karne + yedekleme + tanıtım
    ├── components/
    │   ├── Components.kt        # ActivityCard, MoodPicker, AgePicker, HeroCard, PrimaryButton...
    │   ├── ActivityArt.kt       # Canvas ile 17 etkinlik sahnesi + küçük görsel
    │   ├── ActivityCover.kt     # uzak görsel + bellek/disk önbelleği + cihaz fotoğrafı
    │   └── Charts.kt            # radar, ısı haritası, sütun grafiği
    ├── theme/Theme.kt           # açık/koyu palet (HTML'deki renklerin Compose karşılığı)
    └── screens/                 # Home, Activities, Materials, Daily, Stats, Detail, Journal, CatalogSource, Onboarding, Video
```

Ek kaynaklar: `res/mipmap-anydpi-v26/` adaptive icon, `res/drawable/ic_notification.xml`
bildirim simgesi, `res/raw/ekran_yerine_sen.mp4` gömülü sesli kısa film (~8,2 MB),
`keystore.properties.example` release imza örneği.

- **Tek yönlü durum akışı**: `AppViewModel` içindeki `mutableStateOf` alanları; ekranlar
  yalnızca olay gönderir (`vm.toggleMood(...)`), durumu okur.
- **Kalıcılık**: her değişiklikte `UserRepository.save()`; JSON şeması sürümlenmiş anahtar
  (`user_state_v1`) ile tutulur.
- **Tema**: HTML prototipindeki teal/indigo/amber paleti, `ExtraColors` composition local'i ile
  gelişim alanı renklerine kadar taşındı. Koyu mod sistem ayarından gelir.

---

## 8. İçerik ekleme

`data/ActivityCatalog.kt` içindeki listeye yeni blok eklemek yeterli:

```kotlin
Activity(
    id = "n15",                     // benzersiz
    title = "Yeni oyun",
    ages = listOf(2, 3),            // 0..4 = AgeGroup sırası
    moods = listOf(Mood.HIRCIN),
    context = null,                 // Context.MUTFAK vb. sadece kurtarıcı oyunlarında
    domain = Domain.BIL,
    materials = listOf(Material.KAP, Material.SU),
    prepMinutes = 1,
    gains = listOf("Neden-sonuç", "Odaklanma"),
    value = "Merak",
    steps = listOf("Birinci adım", "İkinci adım"),
    tip = "Ebeveyne süreç odaklı iletişim ipucu."
)
```

Testler yeni içeriği otomatik doğrular (benzersiz id, boş adım/ipucu yok, geçerli yaş indeksi).

---

## 9. Sürüm 4.6 geliştirmeleri

### İlk açılış tanıtımı
Yeni kurulumlarda 3 adımlı tanıtım gösterilir: uygulamanın ne yaptığı, reklamsız /
çevrimdışı çalıştığı ve verilerin cihazda kaldığı anlatılır; son adımda yaş grubu
seçilir. Güncelleme alan eski kullanıcılar tanıtımı tekrar görmez
(`UserState.onboardingDone`, eski kayıtlarda varsayılan `true`).

### JSON yedekleme ve geri yükleme
Karne ekranındaki **Yedekleme** bölümünden tüm kullanıcı verisi tek JSON dosyasına
yazılır ve geri yüklenir. Yedek `schema`, `exportedAt` ve sürüm alanları içerir;
4 MB sınırı, alan doğrulama ve güvenli aralığa çekme uygulanır. Geri yükleme önce
onay diyaloğu gösterir; cihazdan eklenen kapak fotoğrafları korunur.

### Günlük hatırlatıcı
Karne ekranından açılıp kapatılır; saat 09:00 / 12:00 / 19:00 / 21:00 arasından
seçilir. Android 13+ için bildirim izni istenir. Zamanlama WorkManager
`PeriodicWorkRequest` ile yapılır; uygulama kapalıyken de günde bir kez, o günün
yaşa uygun ve küçük parça güvenliği olan etkinliğini hatırlatır. Bildirimde reklam
veya kişisel veri yoktur.

### Çevrimdışı görsel önbelleği
Uzak kapak ve adım görselleri indirildikten sonra `cacheDir/covers` altında saklanır.
Önbellek 40 MB ile sınırlıdır; sınır aşılırsa en eski dosyalar silinir. Böylece
internet yokken son görülen görseller açılmaya devam eder.

### Play Store hazırlığı
Adaptive icon ve `roundIcon`, sürüm `4.23` / `versionCode 24`, isteğe bağlı
`keystore.properties` tabanlı release imzası eklendi. Ayrıntılı kontrol listesi:
**[docs/MAGAZA.md](docs/MAGAZA.md)** · gizlilik politikası:
**[docs/GIZLILIK.md](docs/GIZLILIK.md)**.

---

## 10. “Ekran yerine sen” filmi (4.7–4.9)

Kurtarıcı ekranındaki **🎬 Ekran yerine sen** kartı, uygulama içinde sesli, dikey bir
film açar. İçerik, her ağlamada ekran verildiğinde çocuğun sakinleşmeyi değil ekrana
kaçmayı öğrendiğini; gerçek ihtiyacın ekran değil ebeveyn olduğunu anlatır.

- **4.7:** Uygulamanın paletiyle kodla üretilmiş 24 sn'lik sessiz motion-graphic
  (1080×1920, 24 fps, H.264); Türkçe altyazılar videoya gömülüydü.
- **4.8:** Aynı film seslendirildi: `tr-TR-EmelNeural` ile Türkçe anlatım ve kodla
  üretilen telifsiz müzik (F#m–D–Bm–A–E–A); anlatım sırasında müzik otomatik alçalır,
  çıkış −16 LUFS.
- **4.9:** Film, sahibinin izniyle 65 sn'lik dikey sürümle değiştirildi. Kaynak
  WhatsApp kopyası olduğu için 360×640 çözünürlükteydi; 1080×1920'ye ölçeklendi
  (hafif keskinleştirme ve gürültü azaltma). Alt-ortadaki `@createdbyderya` ibaresi
  kapatılıp yerine **“Ekransız Çocuk”** rozeti yerleştirildi; ses −16 LUFS'a
  normalize edildi.
- **Çevrimdışı:** Dosya `res/raw/ekran_yerine_sen.mp4` içinde APK'ya gömülüdür;
  internet gerekmez, izlenme verisi toplanmaz. Ses de cihazdan çalar.
- **Oynatıcı:** Media3 ExoPlayer + Compose denetimleri (oynat/duraklat, zaman çizelgesi,
  tekrar izle, sesi kapat/aç). Ses odağı istenir; başka bir uygulama ses çalıyorsa
  duraklatılır. Uygulama arka plana geçince video durur; ekrandan çıkınca oynatıcı
  kaynakları bırakır. Geri tuşu Kurtarıcı sekmesine döner.
- **Video altı not:** Üç maddelik özet, videonun ana fikrini yazılı olarak da verir;
  sesi kapatan veya sessiz ortamda izleyen ebeveyn için altyazılar her zaman görünür.

Yeniden üretmek gerekirse üretim betiği depo dışında tutuldu; video tamamen statik bir
kaynak olduğu için uygulama derlemesi için gerekli değildir.

---

## 11. Etkinlik açıklamaları ve güvenlik rehberi (4.10)

Kartlar artık “Açıklamayı gör ›” ipucuyla, dokununca ne olacağını açıkça söyler.
Etkinlik detayı üç görseldeki okuma düzenine yaklaştırıldı:

- **Büyük adım kartları:** her adım 46 dp numaralı daire, 17 sp metin ve
  “tamamlamak için dokun” durumu ile gösterilir; tamamlanan adım yumuşak yeşil zemine
  geçer ve ilerleme çubuğu güncellenir.
- **Etkinlik özeti:** sayfanın sonunda yan yana **Kazanım** ve **Ebeveyn İpucu**
  kartları; kazanımlar tek cümlede birleştirilir, kök değer ve dayanak altlarında kalır.
- **Güvenlik rehberi:** Kurtarıcı sekmesindeki liste 6 konuya dönüştürüldü —
  Evde Güvenli Oyun Alanı, Küçük Parça ve Boğulma Riski, Su ve Duyusal Oyun Güvenliği,
  Oyuncak ve Malzeme Güvenliği, Güvenli Keşif Kontrol Listesi, Yetişkin Gözetimi.
- **Dokununca açıklama:** her konu kendi sayfasında başlıklara ayrılır; üstte konuya
  özel çizim, “Önemli güvenlik uyarısı” kutusu ve kaynak notu gösterilir. Sayfa
  sonundaki düğme maddeyi kontrol listesinde tamamlandı olarak işaretler; listedeki
  ilerleme ve ✓ işareti cihazda saklanır.
- **Çizimler cihazda:** güvenlik görselleri fotoğraf değil, Compose Canvas ile çizilir;
  internet, izin veya ek dosya gerektirmez.
- **Çevrimdışı ve reklamsız:** tüm metinler uygulama içindedir; güvenlik rehberi
  internet gerektirmez, hiçbir veri toplamaz.
- **Navigasyon:** güvenlik detayından geri tuşu Kurtarıcı sekmesine döner; alt sekme
  çubuğu Kurtarıcı’yı seçili tutar.

---

## 12. Ebeveyn geri bildiriminden öğrenme (4.11)

Etkinlik günlüğünün sonuna **“Ebeveyn geri bildirimi”** bölümü eklendi. Kayıt
sırasında verilen yanıtlar cihazda saklanır ve öneri motorunu besler:

- **Zorluk:** “Çok kolay geldi / Tam kararında / Zorlandı”. Zorlanılan etkinlikler
  geri plana düşer, tam kararında olanlar öne çıkar.
- **Tekrar isteği:** “🔁 Bu etkinliği tekrar oynarız” işareti güçlü olumlu sinyaldir.
- **Gözlemler:** Çok sevdi, sakinleşti, kendiliğinden başladı, malzeme zorladı,
  dikkati kısa sürdü.
- **Puanlama:** her yanıt küçük bir puan üretir; etkinlik puanı −10…15 arasında
  sınırlandırılır. Tek bir kötü deneyim etkinliği silmez, tekrarlanan olumlu
  deneyim öne çıkarır.
- **Alan ve malzeme eğilimi:** olumlu geçen etkinliklerin gelişim alanı ve
  malzemeleri, benzer etkinliklere küçük bir avantaj taşır.
- **Öğrenen öneriler:** Karne ekranında en uygun 3 etkinlik, nedeniyle birlikte
  listelenir (“Tekrar oynamak istediğiniz bir etkinlik”, “Motor etkinliklerinde iyi
  sonuç alıyorsunuz” gibi). Karta dokununca etkinlik açılır.
- **Sıralama:** Etkinlikler ekranına **🧠 Sana özel** sıralaması eklendi; “Akıllı
  sıra” ve “Günün etkinliği” de öğrenilen puanı kullanır. Bugün oynanan etkinlikler
  önerilerde geri plana atılır.
- **Gizlilik:** Geri bildirimler yalnızca cihazdaki `SharedPreferences` alanında
  tutulur, JSON yedeğine dahildir; hiçbir sunucuya gönderilmez. Öneri motoru
  uygulamanın içinde, açıklanabilir kurallarla çalışır; indirilen model yoktur.

---

## 13. Ebeveyn dostu sadeleştirme (4.12)

Uygulamayı çoğunlukla yorgun, eli meşgul ebeveynler kullanıyor. Bu sürümde:

- **Jargon kaldırıldı:** “Regülasyon filtresi” → “Ona göre oyun seçelim”,
  “Regülasyon modu” → “Sakinleşme önerisi”.
- **Günlük dört kısa soruya bölündü:** “1. Şu an nasıl?” · “2. Ekrandan kaç dakika
  kazandınız?” · “3. Birlikte neler yaptınız?” · “4. Size nasıl geldi?”. Her sorunun
  altında tek cümlelik yönerge var; başlıkta “yaklaşık 30 saniye” bilgisi verilir.
- **Neden soruyoruz kartı:** yanıtların önerileri kişiselleştirdiği ve cihazda
  kaldığı kaydın en başında açıklanır.
- **Adımlar öne alındı:** etkinlik detayında yazılı adımlar, 4 panelli görselden önce
  gelir; görsel “Aşama aşama görsel · yazılı adımların resmi” olarak altta kalır.
- **Varsayılan sıralama:** Etkinlikler ekranı “🧠 Sana özel” ile açılır; geri bildirim
  yokken davranış önceki akıllı sırayla aynıdır.
- **Daha büyük dokunma alanları:** günlükteki gözlem satırları ve güvenlik kartları
  tüm satır üzerinden dokunulabilir.

---

## 14. Güvenlik uyarıları (4.13)

Etkinlik detayında, “Nasıl oynanır?” adımlarının hemen ardından **⚠ Güvenlik**
bölümü gelir. Uyarılar etkinliğin malzemelerine ve çocuğun yaşına göre üretilir;
güvenlik rehberindeki uyarı kutusuyla aynı görünümü kullanır.

- **Küçük parça:** nohut, mandal gibi malzemelerde 3 yaş altı için daha güçlü
  boğulma uyarısı; daha büyük yaşlarda “yakından izleyin, oyun sonunda toplayın”.
- **Su:** 2-3 cm sınırı ve “asla yalnız bırakmayın” uyarısı.
- **Sabun köpüğü:** göze kaçma ve kaygan zemin riski.
- **Kuru bakliyat:** ağza götürme riski ve oyun sonunda eksiksiz toplama.
- **İp / kâğıt bant:** boyna veya parmağa dolanma riski.
- **Yastık / battaniye:** yüz kapanması; 1 yaş altı için daha güçlü uyarı.
- **El feneri:** doğrudan göze tutmama.
- **Ayna:** kırılabilir yüzey kullanmama.
- **Top:** cam eşyaları kaldırma.
- **Genel:** riskli malzeme yoksa “çocuğu görüş ve işitme alanınızda tutun”
  gözetim uyarısı gösterilir.

Uyarılar `SafetyWarnings` nesnesinde tek yerde tanımlıdır; testler her yerleşik
etkinliğin en az bir uyarı ürettiğini doğrular.

---

## 15. Hızlı erişim adacığı (4.14)

Sağ alt köşede, alt menü çubuğunun üzerinde duran **“✦ Hızlı”** hap düğmesi
uygulamanın her ana ekranında görünür. Dokununca yukarı doğru dört kısayol açılır:

| Kısayol | Ne açar? |
|---|---|
| 🛡 **Güvenlik rehberi** | Tam ekran “Çocuk Güvenliği” listesi: 6 konu, ilerleme sayacı, her konuya özel açıklama sayfası |
| ⏱ **Günlük kurtarıcılar** | Kurtarıcı sekmesi (mutfak, yol, yorgunluk oyunları) |
| 🎬 **Ekran yerine sen** | 65 saniyelik kısa film |
| 💾 **Karne ve yedekleme** | Gelişim karnesi, yedekleme ve hatırlatıcı ayarları |

- **Davranış:** menü açıkken geri tuşu kapatır; ekran değişince kendiliğinden
  kapanır. Günlük formunda, etkinlik detayında ve tam ekran filmde gizlenir, böylece
  formu veya oynatıcıyı kapatmaz.
- **Görünüm:** kapalıyken yalnızca “✦ Hızlı” yazar; açıkken “✦” simgesi 45° döner ve
  “Kapat” olur. Kısayollar yumuşak fade + slide animasyonuyla belirir.
- **Ortak bileşenler:** güvenlik başlığı ve satırları (`SafetyGuideBanner`,
  `SafetyTopicRow`) hem Kurtarıcı sekmesinde hem tam ekran listede kullanılır; metin
  ve ilerleme tek yerden yönetilir.

---

## 16. Kendi etkinliğini ekleme (4.15)

Ebeveynler, evde yaptıkları bir oyunu uygulama içindeki formla kütüphaneye ekleyebilir.
Etkinlikler ekranındaki **“➕ Kendi etkinliğini ekle”** kartıyla açılır.

- **Form alanları:** başlık (zorunlu), yaş grupları (çoklu seçim, zorunlu), gelişim
  alanı, malzemeler (çoklu seçim), adımlar (her satır bir adım, en az bir adım
  zorunlu), kazanımlar (virgülle), kök değer ve ebeveyn ipucu.
- **Akıllı varsayılanlar:** kazanım, kök değer ve ipucu boş bırakılırsa çocuğa uygun
  sade metinler atanır.
- **Güvenlik:** 1 yaş altı seçildiğinde küçük parçalı malzemeler formdan gizlenir ve
  kayıtta dışarıda bırakılır. Malzemeye göre uyarılar (su, ip, bakliyat vb.) kendi
  etkinliklerinde de otomatik gösterilir.
- **Kullanım:** kaydedilen etkinlik listede, günün etkinliğinde, favorilerde,
  günlükte ve öğrenen önerilerde yer alır. Detayda **“✏️ Kendi etkinliğin”** etiketi,
  **düzenle** ve **sil** düğmeleri bulunur.
- **Cihazda kalır:** `custom-` önekli kimliklerle `SharedPreferences` alanında
  saklanır, JSON yedeğine dahildir; silinen etkinlik favorilerden de temizlenir.
  Yerleşik ve dış katalog etkinlikleri silinemez.

---

## 17. Paylaşım koduyla etkinlik paylaşma (4.16)

Bir veli kendi etkinliğini başka bir veliyle **sunucusuz** paylaşabilir:

- **Kod üretme:** Kendi etkinliğinizin detayında **“📤 Etkinliği paylaş (kod)”** veya
  **“📋 Paylaşım kodunu kopyala”** düğmesi kullanılır. Kod biçimi:
  `EC-ETKINLIK1:` + URL-güvenli base64 (etkinliğin JSON'u). WhatsApp, e-posta, SMS
  gibi herhangi bir mesajlaşma uygulamasıyla gönderilebilir.
- **İçe aktarma:** Etkinlikler ekranındaki **“📥 Paylaşılan etkinlik kodunu içe aktar”**
  bağlantısı yapıştırma ekranını açar. **“Panodan yapıştır”** düğmesi panoyu okur;
  **“Etkinliği içe aktar”** kodu çözer, doğrular ve yeni bir `custom-` kimliğiyle
  cihazın kişisel etkinliklerine ekler.
- **Kabul edilen biçimler:** `EC-ETKINLIK1:...` kodu (satır sonu/boşluk toleranslı),
  öneksiz base64, ham JSON nesnesi veya tek elemanlı JSON dizisi.
- **Tekrar koruması:** Başlık ve adımları aynı olan bir etkinlik zaten varsa içe
  aktarma reddedilir ve hangi etkinlik olduğu söylenir.
- **Gizlilik:** Kodun içinde yalnızca etkinlik içeriği vardır; kimlik, cihaz veya
  kişisel veri taşınmaz. Paylaşım için sunucu, hesap ya da internet gerekmez; kod
  kullanıcının seçtiği uygulamayla iletilir.
- **Güvenlik:** İçe aktarılan etkinlik de en az başlık, yaş grubu ve adım ister;
  1 yaş altı için küçük parçalı malzemeler otomatik çıkarılır, güvenlik uyarıları
  uygulamanın kendi kurallarıyla üretilir.

---

## 18. Uygulama içi “Tüm Etkinlikler” ekranı (4.17)

Dokümanlardaki (`docs/ETKINLIKLER.md` ve `docs/etkinlikler.html`) içeriğin tamamı artık
uygulamanın içinde, çevrimdışı bir ekran olarak da var. Açılış yolları:

- Adacık menüsündeki **📚 Tüm etkinlikler** kısayolu,
- Etkinlikler ekranındaki **📚 Tüm etkinlikler ve malzemeler (N)** bağlantısı.

Ekranda neler var:

- **Tek liste:** yerleşik katalog, dış katalog ve ebeveynin kişisel etkinlikleri bir arada.
- **Arama:** başlık, yaş, alan, ruh hâli, malzeme, kazanım, kök değer, adımlar, ipucu ve
  güvenlik uyarılarının tamamında; Türkçe büyük/küçük harf duyarsız, birden çok kelime
  ayrı ayrı aranır.
- **Filtreler:** tür (Hepsi / Oyunlar / Günlük hayat), yaş grubu ve gelişim alanı;
  “N / M etkinlik gösteriliyor” sayacı.
- **Her etkinlik kartı:** yaş, tür, hazırlık süresi, malzeme etiketleri, kazanımlar,
  kök değer; açılır bölümde numaralı adımlar, ebeveyn ipucu ve malzeme/yaşa göre
  güvenlik uyarıları; “Açıklamayı gör ›” ile tam detay sayfası.
- **Malzeme dizini:** her malzemenin hangi etkinliklerde kullanıldığı + “malzeme gerekmez”.
- **Genel güvenlik ilkeleri:** küçük parça, su, ip, yastık, fener, ayna, sabun köpüğü.
- **Geri dönüş:** detaydan geri → Tüm Etkinlikler; oradan geri → geldiği ekran
  (`allActivitiesReturn` ayrı tutulur, önceki ekran ezilmez).
- Tüm mantık `ActivityBrowser` nesnesinde saf fonksiyonlar olarak durur ve birim
  testleriyle doğrulanır (`ActivityBrowserTest`).

---

## 19. Uygulama içi otomatik güncelleme (4.18)

Uygulama artık yeni sürümü **kendi içinden** bulup kurabiliyor:

- **Denetim:** açılışta günde en fazla 2 kez, GitHub'daki en son sürüm (`releases/latest`)
  sessizce okunur; sürüm `versionName` ile karşılaştırılır (`4.18 > 4.17`).
- **Bildirim:** yeni sürüm varsa “Yeni sürüm hazır: v4.18” penceresi açılır; sürüm notları,
  boyut ve “İndir ve kur” düğmesi görünür. “Şimdi değil” denirse o sürüm için bir daha sorulmaz.
- **İndirme:** APK `cache/updates/` altına indirilir, ilerleme çubuğu gösterilir ve
  **SHA-256 özeti** doğrulanır (GitHub varlık `digest` alanı ya da sürüm notlarındaki satır).
- **Kurulum:** Android'in paket yükleyicisi açılır. “Bilinmeyen kaynaklardan yükleme”
  izni yoksa ayarlara yönlendirilir; izin verilip geri dönülünce “Kur”a tekrar basılır.
- **Elle denetim:** sağ alttaki **Hızlı** adacık menüsü → “⬆️ Güncelleme”.
- **Çevrimdışı / hata:** pencere hata mesajı ve “Tekrar dene” / “Sürüm sayfasını aç” sunar;
  uygulamayı kesintiye uğratmaz.

İlgili dosyalar: `data/AppUpdate.kt` (sürüm karşılaştırma + release ayrıştırma),
`data/UpdateDownloader.kt` (indirme + SHA-256), `ui/update/UpdateController.kt` (durum makinesi),
`ui/update/UpdateDialog.kt` (arayüz), `res/xml/file_paths.xml` + `FileProvider` (güvenli kurulum).
Testler: `AppUpdateTest` (sürüm karşılaştırma, JSON ayrıştırma, SHA-256, canlı API testi).

### İmza anahtarı (4.19+)

Daha önce CI her çalışmada yeni bir **geçici debug anahtarı** üretiyordu; Android aynı
uygulamanın farklı sertifikayla güncellenmesine izin vermediği için “Uygulama yüklenemedi”
hatası çıkıyordu. Artık tüm sürümler **kalıcı bir release anahtarıyla** imzalanır:

- Anahtar: `Documents/ekransiz-cocuk-keystore/keystore.jks` (depoda değil, yedekle!)
- GitHub Actions sırları: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
- Workflow sır varsa `assembleRelease`, yoksa eski davranışla `assembleDebug` çalıştırır.
- Sertifika özeti: `F4:60:B3:1F:…:C8:2D:49` — tüm yeni sürümlerde aynıdır.

4.18 ve öncesi sürümler eski geçici anahtarla imzalı olduğu için **4.19'a geçişte bir kez**
uygulamayı silip yeniden kurmak gerekir; sonraki güncellemeler uygulama içinden sorunsuz kurulur.

---

## 20. Değerlendirme geri bildirimlerinin uygulanması (4.21)

Bağımsız değerlendirme raporundaki 23 madde uygulandı; ayrıntılı madde-madde yanıt
**[docs/GERI_BILDIRIM_YANITI.md](docs/GERI_BILDIRIM_YANITI.md)** dosyasında.

- **Geri bildirimle 42 yeni etkinlik yazıldı:** 41 yeni oyun (`y1`–`y41`) ve `y42`
  **Battaniyede Oyuncak Ayı**. Görselleri olmayan 42 etkinlik (41 yeni oyun + `n1`)
  4.23’te **`docs/YAKINDA_CIKACAK_ETKINLIKLER.md`** not defterine taşındı; görseliyle
  birlikte eklenen `y42` katalogda kaldı. Not defterindekiler: **Şekil Hafıza Kartları**
  (4-5 ve 6 yaş), baba-çocuk oyunları (**Babayla Tamir Atölyesi**, **Baba ile Uçak
  Oyunu**, **Baba ile Yön ve Harita Oyunu**, **Babayla Sandviç Ustası**, **Baba ile
  Otopark Gözlemi**) ve 6-12 ay için aynasız **Yüz Yüze Beden Parçaları**.
- **Duygu dili:** “Ruh hali” başlıkları **“Duygu ve Ruh Hali”** oldu. Bir duygu
  seçilince çıkan kart artık **Duygu rehberi**: önce duyguyu kabul etme, etiketleme ve
  anladığını ifade etme (sözel ve sözel olmayan) adımlarını, ardından oyun önerisini
  verir. Öfke için rapor örneğindeki metin kullanıldı.
- **Güvenlik uyarıları:** kâğıt bant artık “ip boyna dolanır” uyarısı üretmiyor;
  kendine özel zemin/cilt uyarısı var. Mandal + bakliyat etkinliğinde tek uyarı
  gösteriliyor.
- **İçerik düzeltmeleri:** 1, 2, 8, 9, 10, 14, 19, 27, 28, 30, 31, 34, 40, 43, 46, 47,
  49, 51, 56, 58 numaralı maddelerde başlık, adım, ipucu, yaş aralığı ve malzeme
  güncellemeleri. Makarna için yeni `MAKARNA` malzemesi eklendi; `BLOK` etiketi
  “Bloklar / boş kutular” oldu; 58 numaralı etkinlik 18 ile benzerliği kaldırılarak
  “Çamaşır Sepeti Sıralama” olarak yeniden yazıldı.
- **Dokümanlar:** `docs/ETKINLIKLER.md` ve `docs/etkinlikler.html` 59 katalog etkinliğiyle
  yeniden üretildi; çıkarılan 42 etkinlik `docs/YAKINDA_CIKACAK_ETKINLIKLER.md` dosyasında.
- **Açık madde — “Ekran Yerine Sen” filmi:** Video, depo dışındaki bir üretim
  betiğiyle hazırlanan statik bir medya dosyasıdır; bu sürümde içeriği yeniden
  kurgulanmadı. Rapordaki baba/anne temsili ve “çocuk kendi kendine sakinleşsin”
  mesajına dair geri bildirim, videonun yeniden çekilmesi/kurgulanması gereken bir
  sonraki adım olarak kayda geçti (`docs/GERI_BILDIRIM_YANITI.md`).

---

## 21. Gömülü etkinlik görselleri (4.22) ve görselsizlerin ayrılması (4.23)

Yerleşik **59 etkinliğin tamamına** hazırlanan adım adım görseller (900×1350 WebP)
APK içine gömüldü (`res/drawable-nodpi/ec_*.webp`). Eşleme `ActivityImages.kt`
içindeki `storyboards` haritasındadır; internet, izin veya indirme gerekmez.

Görseller üç yerde görünür:

- **Kart kapağı:** `ActivityCover` cihazdan eklenen fotoğraf ve uzak `imageUrl`
  yoksa gömülü görseli kullanır.
- **Detay başlığı:** `ActivityHero` gömülü görseli gösterir.
- **“Aşama aşama görsel”:** `ActivitySteps` görseli kırpmadan gösterir.

Görseller 4 panelli şeritlere ek olarak 3 adımlı infografik sayfası biçimindedir;
altyazıda etkinlik adı, yaş grubu, kazanım ve ebeveyn ipucu yer alır.

- **6-12 ay (17):** a1, a2, a3, b1, b2, b3, b4, d1, d3, d5, d7, d9, d11, d13, d15,
  n6, y42
- **13-24 ay (8):** a4, a5, a6, b5, b6, n2, n7, n14
- **2-3 yaş (21):** a7, a8, a9, b7, b8, b9, d2, d4, d6, d8, d10, d12, d14, d16, n3,
  n5, n8, n9, n11, n12, n13
- **4-5 yaş (8):** a10, a11, a12, b10, b11, b12, n4, n10
- **5-6 yaş (5):** a13, a14, b13, b14, b15

Görsellerle uyum için bazı etkinlikler güncellendi:

- **n4** → “İpe Halka Dizme” (kısa bağ + büyük oyuncak halkalar; yeni `HALKA` malzemesi)
- **a10** → “Renkli Mandal ve Kart Ayıklama” (kartondan kesilen büyük şekiller + büyük
  mandal; küçük parça riski kalktı)
- **a11, a12, b10, b11, b12, n10** adım/ipuçları görsellerle hizalandı
- **a14** adımı görseldeki “yolu yürüsün, sonra durup ezberden tarif etsin” biçimine
  getirildi

### Yakında çıkacak etkinlikler (4.23)

Görseli olmayan 42 etkinlik uygulamadan çıkarıldı; silinmedi, not defterinde saklanıyor:

- **Dosya:** **[docs/YAKINDA_CIKACAK_ETKINLIKLER.md](docs/YAKINDA_CIKACAK_ETKINLIKLER.md)**
- **İçerik:** 42 etkinlik (`y1`–`y41` + `n1`) — hızlı bakış tablosu, ayrıntılı açıklamalar
  ve geri eklemek için kopyalanabilir `Activity(...)` Kotlin blokları.
- **Uygulamada kalan:** 59 etkinlik; hepsinin gömülü görseli var.
- Görselleri hazırlanınca ilgili blok katalogdaki listeye geri kopyalanır, `ActivityImages.kt`
  eşlemesi eklenir ve testlerdeki etkinlik sayısı güncellenir.
