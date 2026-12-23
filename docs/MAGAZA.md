# Google Play Yayın Rehberi

Bu belge, EkransızÇocuk uygulamasını Google Play'e hazırlarken izlenecek adımları
ve mağaza formlarında verilecek yanıtları özetler.

---

## 1. Sürüm bilgisi

| Alan | Değer |
|---|---|
| Uygulama kimliği | `com.ekransizcocuk` |
| Sürüm | `4.23` (versionCode `24`) |
| minSdk / targetSdk | 24 / 35 |
| Dil | Türkçe |
| Fiyat | Ücretsiz |
| Reklam | Yok |
| Uygulama içi satın alma | Yok |

Her yeni yüklemede `versionCode` **mutlaka artırılmalıdır**. Dosya:
`app/build.gradle.kts`.

---

## 2. İmzalı sürüm üretme

Release imzası yalnızca `keystore.properties` dosyası varsa devreye girer; dosya
`.gitignore` içindedir ve depoya eklenmez.

1. Anahtar oluşturun (bir kez, güvenli bir yerde saklayın):

   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot"
   & "$env:JAVA_HOME\bin\keytool.exe" -genkeypair -v -keystore keystore.jks `
     -alias ekransizcocuk -keyalg RSA -keysize 2048 -validity 10000
   ```

2. `keystore.properties.example` dosyasını `keystore.properties` olarak kopyalayın
   ve parolaları doldurun:

   ```properties
   storeFile=keystore.jks
   storePassword=...
   keyAlias=ekransizcocuk
   keyPassword=...
   ```

3. Android App Bundle üretin:

   ```powershell
   .\gradlew.bat :app:bundleRelease
   ```

   Çıktı: `app/build/outputs/bundle/release/app-release.aab`

4. İsteğe bağlı olarak imzalı APK:

   ```powershell
   .\gradlew.bat :app:assembleRelease
   ```

> **Önemli:** `keystore.jks` ve `keystore.properties` dosyalarını kaybetmeyin.
> Play, ilk yüklemeden sonra aynı imzayı zorunlu tutar. Anahtar kaybolursa
> uygulama yeni kimlikle yayınlanmak zorunda kalır. Bu dosyaları depoya veya
> herkese açık bir yere koymayın.

---

## 3. Play Console kontrol listesi

- [ ] Play Console'da uygulama oluştur: ad **EkransızÇocuk**, tür **Uygulama**,
      ücretsiz.
- [ ] Varsayılan dil **Türkçe (tr-TR)**.
- [ ] Uygulama kategorisi: **Ebeveynlik** (Parenting) veya **Eğitim**.
- [ ] İçerik derecelendirmesi anketini doldur: reklam yok, şiddet yok, kullanıcı
      verisi toplanmıyor, çocuklara yönelik reklam yok.
- [ ] **Hedef kitle:** 6 ay–6 yaş çocukların ebeveynleri. Uygulama çocuklara
      doğrudan hitap etmez; veri toplamaz.
- [ ] **Aileler için uygulama politikası:** yalnızca ebeveynlere yönelik olduğunu
      ve reklam/analitik içermediğini belirtin.
- [ ] **Veri güvenliği formu:** aşağıdaki yanıtları kullanın.
- [ ] Gizlilik politikası adresi: `docs/GIZLILIK.md` içeriğini herkese açık bir
      adreste yayınlayın (GitHub Pages, kurumsal site veya gist) ve bağlantıyı
      Play Console'a girin.
- [ ] Mağaza girişi, açıklama ve görselleri ekleyin (Bölüm 4).
- [ ] Dahili test → kapalı test → üretim aşamalarını tamamlayın.

### Veri güvenliği formu yanıtları

| Soru | Yanıt |
|---|---|
| Kullanıcı verisi topluyor mu? | **Hayır** |
| Veri paylaşıyor mu? | **Hayır** |
| Veriler aktarım sırasında şifreleniyor mu? | Uygulama kullanıcı verisi göndermiyor. |
| Veriler silinebilir mi? | **Evet** — uygulama içinden “Tüm kayıtları sil” ve yedek dosyasını kullanıcı siler. |
| Toplanan veri türleri | **Hiçbiri** |
| Reklam / analitik | **Yok** |
| Üçüncü taraf SDK | **Yok** (yalnızca AndroidX / WorkManager) |

Uygulama yalnızca iki izin kullanır:

- `INTERNET`: herkese açık katalog ve görselleri indirmek için.
- `POST_NOTIFICATIONS`: kullanıcı açarsa günlük hatırlatıcı bildirimi için.

---

## 4. Mağaza girişi örneği

### Kısa açıklama (80 karakter)

> 6 ay–6 yaş için ekransız, reklamsız oyun rehberi. Veriler cihazda kalır.

### Uzun açıklama

> **Ekranı bırakın, oyun başlasın.**
>
> EkransızÇocuk, 6 ay–6 yaş çocuğu olan ebeveynler için hazırlanmış bir ekransız
> etkinlik rehberidir. Çocuğunuzun yaşına ve o anki ruh haline uygun oyunları
> saniyeler içinde bulun; evdeki malzemelerle hemen başlayın.
>
> • 119 etkinlik: motor, dil ve bilişsel gelişim alanlarına göre
> • “Evde ne var?” tersine malzeme filtresi
> • Adım adım yönergeler ve ebeveyne iletişim ipuçları
> • Dokununca açılan etkinlik açıklamaları ve 6 konulu güvenlik rehberi
> • Yaşa göre odaklanma sayacı
> • Haftalık gelişim karnesi ve oyun takvimi
> • Mutfak, yolculuk ve yorgunluk anları için kurtarıcı oyunlar
> • “Ekran yerine sen” sesli kısa film: ağlama anında ekran yerine ne yapmalı?
> • Günlük hatırlatıcı (isteğe bağlı)
> • Yedekleme ve geri yükleme
>
> **Reklamsız. Çevrimdışı. Hesapsız.**
> İsim, fotoğraf, konum veya hesap istenmez. Tüm veriler yalnızca cihazınızda
> saklanır; sunucuya gönderilmez. İnternet yalnızca yeni etkinlik ve görselleri
> indirmek için kullanılır; indirilen içerik çevrimdışı da açılır.

### Görsel önerileri

- Telefon ekran görüntüleri: ana ekran, etkinlik detayı, kurtarıcı, karne.
- 1024×500 öne çıkan görsel: “Ekransız oyun, mutlu çocuk”.
- Uygulama simgesi: adaptive icon (`mipmap-anydpi-v26`), 512×512 PNG yükleme
  için Play Console simge üreticisi kullanılabilir.

---

## 5. Yayın öncesi teknik kontrol

```powershell
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot"
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:bundleRelease
```

- [ ] Tüm birim testleri geçiyor.
- [ ] `versionCode` bir önceki yüklemeden büyük.
- [ ] `versionName` güncel.
- [ ] Release imzası doğru anahtarla yapıldı.
- [ ] Uygulama simgesi ve `roundIcon` görünüyor.
- [ ] Bildirim izni akışı Android 13+ cihazda deneniyor.
- [ ] Yedek alma / geri yükleme deneniyor.
- [ ] “Ekran yerine sen” videosu açılıyor, sesi duyuluyor; duraklatma/tekrar izleme
      ve sesi kapatma çalışıyor.
- [ ] Uçak modunda uygulama açılıyor, son görseller görünüyor.
- [ ] Gizlilik politikası bağlantısı erişilebilir.
- [ ] Play Console veri güvenliği formu yukarıdakiyle uyumlu.

---

## 6. Sürüm notu şablonu

> **4.23**
> • Görseli olmayan 42 etkinlik uygulamadan çıkarıldı; docs/YAKINDA_CIKACAK_ETKINLIKLER.md not defterine taşındı
> • Uygulamada kalan 59 etkinliğin tamamı gömülü adım adım görselli
> • 6-12 ay için "Battaniyede Oyuncak Ayı" etkinliği (görselli) katalogda kaldı

> **4.22**
> • Yerleşik etkinliklerin 59'una adım adım görseller eklendi (APK içinde, çevrimdışı)
> • Kart kapağı, detay başlığı ve "Aşama aşama" bölümünde aynı görsel kullanılıyor
> • 6-12 ay için "Battaniyede Oyuncak Ayı" etkinliği eklendi
> • n4 "İpe Halka Dizme" ve a10 "Renkli Mandal ve Kart Ayıklama" olarak görsellerle uyumlu güncellendi

> **4.21**
> • 42 yeni etkinlik yazıldı (görselsizler 4.23’te not defterine taşındı)
> • Şekil hafıza kartları (4-5, 6 yaş) ve baba-çocuk tamir/oyun etkinlikleri eklendi
> • "Duygu ve Ruh Hali" adlandırması; duygu filtresinde kabul temelli duygu rehberi
> • Bant ve ip güvenlik uyarıları ayrıldı; mandal+bakliyat etkinliğinde tek uyarı
> • 23 geri bildirim maddesi uygulandı (yaş aralığı, adım, malzeme düzeltmeleri)
> • Tüm etkinlikler dokümanı (MD + HTML) 59 katalog etkinliğiyle yenilendi

> **4.17**
> • Uygulama içi çevrimdışı "Tüm Etkinlikler" ekranı: 59+ etkinlik tek listede
> • Arama; tür, yaş ve gelişim alanı filtreleri
> • Malzeme dizini ve genel güvenlik ilkeleri bölümleri
> • Her etkinlik kartında malzemeler, adımlar, ebeveyn ipucu ve güvenlik uyarıları
> • Adacık menüsüne ve Etkinlikler ekranına "Tüm etkinlikler" kısayolu

> **4.16**
> • Kendi etkinliğini paylaşım koduyla başka velilerle paylaşma
> • "Paylaşılan etkinlik kodunu içe aktar" ekranı; pano desteği ve tekrar koruması
> • Kod içinde yalnızca etkinlik içeriği var; sunucu, hesap veya internet gerekmez

> **4.15**
> • Ebeveynler uygulama içindeki formla kendi etkinliğini ekleyebiliyor
> • Başlık, yaş grubu, malzeme, adımlar, kazanım, kök değer ve ebeveyn ipucu alanları
> • Kendi etkinliklerini düzenleme ve silme; 1 yaş altında küçük parçalar otomatik çıkarılır
> • Kendi etkinlikleri cihazda saklanır ve JSON yedeğine dahildir

> **4.14**
> • Sağ alt köşede "Hızlı" adacık menüsü: Güvenlik rehberi, Günlük kurtarıcılar, film ve Karne
> • Adacıktan açılan tam ekran "Çocuk Güvenliği" listesi: 6 konu, ilerleme ve her konuya özel sayfa
> • Menü ekran değişince kendiliğinden kapanır; geri tuşu da kapatır
> • Kurtarıcı sekmesi ile güvenlik listesi aynı başlık ve satır bileşenlerini paylaşır

> **4.13**
> • Etkinlik detayında malzeme ve yaşa göre "⚠ Önemli güvenlik uyarısı" kutuları
> • Su, küçük parça, ip, yastık, fener, ayna ve top için ayrı uyarı metinleri
> • Güvenlik rehberi ve etkinlik uyarıları aynı görünümü kullanıyor
> • Riskli malzeme yoksa genel gözetim uyarısı gösteriliyor

> **4.12**
> • Ebeveyn dili sadeleştirildi: "regülasyon" yerine "sakinleşme önerisi", "katalog" yerine günlük anlatım
> • Etkinlik sonu günlüğü 4 kısa soruya ayrıldı; ilerleme ve neden sorduğumuz açıklandı
> • Etkinlik detayında yazılı adımlar, 4 panelli görselden önce geliyor
> • Etkinlikler "Sana özel" sıralamasıyla açılıyor

> **4.11**
> • Etkinlik sonunda ebeveyn geri bildirimi: zorluk, "tekrar oynarız" ve gözlem etiketleri
> • Karne ekranına "Öğrenen öneriler": her öneri nedeniyle birlikte gösterilir
> • Etkinliklerde "🧠 Sana özel" sıralaması; akıllı sıra ve günün etkinliği geri bildirimden öğrenir
> • Tüm geri bildirimler yalnızca cihazda saklanır ve JSON yedeğine dahildir

> **4.10**
> • Etkinlik detayı yenilendi: büyük numaralı adım kartları, Kazanım ve Ebeveyn İpucu kartları
> • Kartlara “Açıklamayı gör ›” ipucu eklendi; dokununca açıklama açılıyor
> • Kurtarıcı sekmesine 6 konulu çocuk güvenliği rehberi eklendi
> • Her güvenlik konusu kendi açıklama sayfasını açıyor: başlıklar, uyarı kutusu, kaynak ve “kontrolü tamamladım”

> **4.9**
> • “Ekran yerine sen” filmi, sahibinin izniyle 65 sn'lik dikey sürümle değiştirildi
> • Filmin altındaki kullanıcı adı “Ekransız Çocuk” olarak düzenlendi
> • Ses -16 LUFS'a normalize edildi; oynatıcıdaki sesi kapat/aç düğmesi korundu

> **4.8**
> • “Ekran yerine sen” filmi seslendirildi: Türkçe anlatım + özgün müzik
> • Oynatıcıya sesi kapat/aç düğmesi eklendi
> • Ses odağı: film başlarken müzik/başka uygulama sesi duraklatılıyor

> **4.7**
> • Kurtarıcı ekranına “Ekran yerine sen” kısa filmi (24 sn, çevrimdışı)
> • Video oynatıcı: duraklat, ilerle, tekrar izle

> **4.6**
> • İlk açılışta kısa tanıtım ve yaş seçimi
> • Günlük ekransız oyun hatırlatıcısı (isteğe bağlı)
> • Yedekleme ve geri yükleme (JSON)
> • Görseller çevrimdışı da açılıyor
> • Yeni uygulama simgesi ve küçük iyileştirmeler
