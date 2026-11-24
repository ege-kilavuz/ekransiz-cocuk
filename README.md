# Ekransız Çocuk — Ebeveyn Paneli

Çocukların ekran süresini azaltmak isteyen **ebeveynler** için tasarlanmış,
tamamen çevrimdışı bir Android uygulaması. Çocuğa değil, çocuğun ekran
alışkanlığını yöneten yetişkine hitap eder: birlikte yapılacak etkinlikler,
ekransız süre takibi, haftalık rapor, yaşa göre rehber ve gözlem notları.

- Paket: `com.minikkasif.app`
- Sürüm: **3.0-ebeveyn** (versionCode 9)
- minSdk 23 · targetSdk 34 · compileSdk 35
- Kotlin 2.0.20 · Jetpack Compose Material3
- **İnternet izni yok**, reklam yok, analitik yok. Tüm veri cihazda kalır.

## Ne işe yarar?

| Sekme | Ebeveyne sağladığı |
|---|---|
| **Panel** | Seçili çocuğun günlük özeti, ekransız süre başlatma, günün etkinlik önerileri, aile kuralları, günün ipucu |
| **Etkinlikler** | 8 ekransız etkinlik; kategori ve yaş filtresi, malzemeler, adımlar, kazanım ve güvenlik notu |
| **Rapor** | Son 7/30 gün; toplam ekransız süre, etkinlik sayısı, aktif gün, günlük dağılım, raporu paylaşma |
| **Rehber** | Yaşa göre genel ekran çerçevesi ve 6 kısa ebeveyn makalesi (kapatma geçişi, planlama, birlikte izleme, aile sözleşmesi) |
| **Notlar** | Çocuğunuzun ekran alışkanlıklarına dair gözlem günlüğü |
| **Ayarlar** | Çocuk profilleri, 6 tema, yazı boyutu, kontrast, günlük hedef, aile kuralları, bildirimler, PIN kilidi, yedekleme |

Ekransız süre bitince uygulama içinde bilgi penceresi ve isteğe bağlı Türkçe
sesli bildirim; arka plandaysa "5 dk daha / Kapat" aksiyonlu bildirim gelir.
Ana ekran widget'ı bugünkü süreyi ve hedefi gösterir, dokununca 10 dakikalık
süre başlatır.

## Ebeveyn odağında alınan kararlar

- **Oyunlaştırma arayüzden kaldırıldı.** XP, seviye, rozet, çıkartma ve
  "kaşif" dili artık gösterilmiyor. Bu alanlar yalnızca eski yedeklerle veri
  uyumluluğu için içeride tutuluyor.
- **Onay akışı kaldırıldı.** Uygulamayı zaten ebeveyn kullandığı için
  "görevi onaya gönder / onayla" adımı yok; etkinlik doğrudan kaydedilir.
- **PIN artık ayarları korur.** Eski sürümdeki ayrı "ebeveyn alanı" yerine,
  PIN etkinse dişli simgesine basıldığında PIN sorulur.
- **Dil yetişkinlere hitap eder.** "Çocuğunuzla birlikte...", "Kazanım:",
  "Güvenlik notu", "Gözlem notu" gibi ifadeler kullanılır.
- **Rehber içeriği bilgilendiricidir.** Tıbbi tavsiye değildir; metinlerde
  uzmana danışma notu bulunur.

## Nasıl derlenir

Android Studio (Ladybug veya daha yeni) ile klasörü açıp `Run ▶` demek yeterli.

Komut satırı:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

> **Durum: derlendi.** JDK 17 (Temurin) + Android SDK 35 ile `assembleDebug`
> başarıyla tamamlandı. APK: `app/build/outputs/apk/debug/app-debug.apk`.
>
> **Önemli — Türkçe karakterli yol:** Proje yolu `Varsayılan Proje` gibi
> non-ASCII karakter içeriyorsa komut satırı Gradle'ı
> `ClassNotFoundException: GradleWrapperMain` ile durur. ASCII bir junction
> üzerinden derleyin:
>
> ```powershell
> New-Item -ItemType Junction -Path C:\ekbuild `
>   -Target "C:\Users\Ege\Documents\Varsayılan Proje\ekransiz-cocuk-kotlin"
> cd C:\ekbuild
> .\gradlew.bat assembleDebug
> ```
>
> Çıktı gerçek proje klasörüne yazılır. Android Studio bu sorundan etkilenmez.

## Kurulum

APK'yı telefona kopyalayıp açın; gerekirse "bilinmeyen kaynaklara izin ver"
deyin. GitHub sürümleri: `ege-kilavuz/ekransiz-cocuk` (özel depo).

## Mimari

```
data/
  Models.kt        AppState, Profile, DayData, TimerState, GuideArticle...
  Content.kt       ebeveyn içerikleri: etkinlikler, rehber, rutinler, ipuçları
  DateUtils.kt     takvim tabanlı gün anahtarları ve biçimlendirme
  Progression.kt   süre, seri, rapor hesapları (saf Kotlin)
  PinHasher.kt     rastgele tuz + SHA-256
  StateCodec.kt    JSON kalıcılık + eski HTML yedeği okuyucu
  Backup.kt        dışa/içe aktarma zarfı (PIN'siz)
  AppRepository.kt TEK doğruluk kaynağı: StateFlow<AppState>
timer/
  TimerScheduler.kt  AlarmManager, kanal, bildirim
  TimerReceiver.kt   alarm / hızlı başlat / uzat / kapat
  BootReceiver.kt    açılışta süreyi işle + alarmı yeniden kur
widget/
  WidgetUpdater.kt   RemoteViews, doğrudan repository durumundan
  ScreenFreeWidget.kt
ui/
  Theme.kt        6 palet, yüksek kontrast, yazı ölçeği
  Components.kt   kart, etkinlik satırı, rapor satırı, rehber kartı, tema seçici
  Screens.kt      Panel, Etkinlikler, Rapor, Rehber, Notlar, Ayarlar + diyaloglar
  AppRoot.kt      iskelet, alt menü, sayaç, PIN kapısı
speech/Speaker.kt Türkçe TTS (yoksa İngilizce)
MainActivity.kt   Compose host, bildirim izni, onResume telafisi
```

### Tek doğruluk kaynağı

Tüm ekranlar ve widget aynı `AppRepository.state` akışını okur. Süre kredisi
tek bir `settleTimer()` fonksiyonunda işlenir; UI, alarm, boot ve `onResume`
aynı yolu kullanır. Fonksiyon idempotenttir: ikinci çağrı `null` döner, süre
iki kez sayılmaz.

### Gizlilik

- `INTERNET` izni yok; ağ erişimi teknik olarak mümkün değil.
- `allowBackup="false"` — Android bulut yedeği kapalı.
- Veriler yalnızca yerel `SharedPreferences` içinde.
- Yedek metni PIN içermez; içe aktarımda mevcut PIN korunur.
- İzinler: `POST_NOTIFICATIONS`, `VIBRATE`, `SCHEDULE_EXACT_ALARM`,
  `RECEIVE_BOOT_COMPLETED`.

## Eski sürümden geçiş

Ayarlar → Yedekleme → **İçe aktar** ile:

- 2.x JSON yedeği doğrudan okunur.
- Eski HTML dökümünün yedeği de kısmen okunur (`profiles`, `days`,
  `timerDays`, `timerEnd`, `timerMinutes`, `done`, `board`).
- Süren sayaç iptal edilir; eski timer yeni veriye sarkmaz.

## Kapsam dışı

- Dosya seçici ile `.json` yazma/okuma (pano + paylaşım var).
- Adaptive icon / Play Store görselleri.
- Birim testleri (saf Kotlin katmanı test edilebilir yapıda).
- Otomatik gece modu, bildirim susturma saatleri.

## Yeni özellik eklerken

1. Veriyi `Models.kt` içine ekle, `StateCodec` encode/decode çiftini güncelle.
2. Mutasyonu `AppRepository` içinde yaz; UI'da doğrudan state değiştirme.
3. Süre/seri/rapor hesabını `Progression` içinde saf fonksiyon olarak tut.
4. Widget'a yansıyacaksa `WidgetUpdater` içinde oku; ayrı sayaç açma.
