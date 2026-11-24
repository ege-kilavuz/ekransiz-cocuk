# Ekransız Çocuk — Kotlin / Jetpack Compose

HTML + WebView sürümünün native Kotlin karşılığı. Aynı ürün fikri korunuyor:
çocuğu ekrandan uzaklaştıran kısa görevler, ekransız mola sayacı, XP / seviye /
rozet / çıkartma ilerlemesi, aile panosu ve ana ekran widget'ı.

- Paket: `com.minikkasif.app`
- Sürüm: 2.0-kotlin (versionCode 8)
- minSdk 23 · targetSdk 34 · compileSdk 35
- Kotlin 2.0.20 · Compose BOM 2024.09.03 · AGP 8.5.2 · Gradle 8.7
- İnternet izni yok, reklam yok, analitik yok. Tüm veri cihazda.

## Nasıl derlenir

1. Android Studio (Ladybug veya daha yeni) ile bu klasörü aç.
2. Studio `local.properties` içine `sdk.dir` satırını kendi SDK yolunla ekler.
3. İlk açılışta Gradle bağımlılıkları indirir (internet gerekir).
4. `Run ▶` ile emülatör/cihaza kur veya `Build > Build APK(s)`.

Komut satırı:

```powershell
# Android Studio'nun gömülü JDK 17'si ile:
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

> **Durum: derlendi.** JDK 17 (Temurin) + Android SDK 35 ile
> `assembleDebug` başarıyla tamamlandı (36 görev, hata yok; yalnızca iki
> `statusBarColor` deprecation uyarısı).
>
> APK: `app/build/outputs/apk/debug/app-debug.apk` (~9,4 MB)
>
> Cihaz/emülatör bağlı olmadığı için kurulum ve canlı test yapılmadı.
>
> **Önemli — Türkçe karakterli yol:** Proje yolu `Varsayılan Proje` gibi
> non-ASCII karakter içeriyorsa komut satırındaki Gradle wrapper Java
> classpath'ini bulamaz (`ClassNotFoundException: GradleWrapperMain`).
> Çözüm: ASCII bir junction üzerinden derleyin:
>
> ```powershell
> New-Item -ItemType Junction -Path C:\ekbuild `
>   -Target "C:\Users\Ege\Documents\Varsayılan Proje\ekransiz-cocuk-kotlin"
> cd C:\ekbuild
> .\gradlew.bat assembleDebug
> ```
>
> Çıktı yine gerçek proje klasörüne yazılır. Android Studio bu sorundan
> genellikle etkilenmez; komut satırı için geçerlidir.

## Ekranlar

| Sekme | İçerik |
|---|---|
| Ana | Kaşif kartı, seviye çubuğu, hafta şeridi, mola sayacı, günün 2 görevi, aile rutinleri |
| Görev | 8 aktivite, kategori filtresi, durum (açık / onay bekliyor / tamam) |
| Yolculuk | 5 seviye, keşif yarışı eşikleri, son 7 gün raporu, istatistikler |
| Ödüller | 13 başarım, 4 çıkartma |
| Pano | Aile notları (silme yalnızca kendi notunda) |
| Ayarlar | 6 tema, yazı boyutu, yüksek kontrast, ses, ebeveyn onayı, hedef, rutinler, profiller |
| Ebeveyn alanı | PIN kapısı, görev onay/red, PIN belirleme/kaldırma, yedek dışa/içe aktarma |

Mola bitince uygulama içinde kutlama diyaloğu + isteğe bağlı Türkçe TTS;
arka plandaysa bildirim (5 dk daha / Tamam aksiyonlarıyla).

## Mimari

```
data/
  Models.kt        AppState, Profile, DayData, TimerState, Badge...
  Content.kt       Rules + 8 aktivite, seviye, rozet, çıkartma, rutin, avatar
  DateUtils.kt     Calendar tabanlı gün anahtarları, biçimlendirme
  Progression.kt   XP, seviye, seri, rozet/çıkartma, haftalık rapor (saf Kotlin)
  PinHasher.kt     rastgele tuz + SHA-256
  StateCodec.kt    JSON kalıcılık + eski HTML yedeği okuyucu
  Backup.kt        dışa/içe aktarma zarfı (PIN'siz)
  AppRepository.kt TEK doğruluk kaynağı: StateFlow<AppState> + tüm mutasyonlar
timer/
  TimerScheduler.kt  AlarmManager, kanal, bildirim
  TimerReceiver.kt   alarm / hızlı başlat / uzat / kapat (dışa kapalı)
  BootReceiver.kt    açılışta krediyi işle + alarmı yeniden kur
widget/
  WidgetUpdater.kt   RemoteViews, doğrudan repository durumundan
  ScreenFreeWidget.kt
ui/
  Theme.kt        6 palet, yüksek kontrast, yazı ölçeği, sistem çubukları
  Components.kt   kart, görev satırı, seviye, rozet, rapor, tema seçici
  Screens.kt      tüm ekranlar ve diyaloglar
  AppRoot.kt      iskelet, alt menü, sayaç, PIN kapısı, kutlamalar
speech/Speaker.kt Türkçe TTS (yoksa İngilizce)
MainActivity.kt   Compose host, bildirim izni, onResume telafisi
```

### Tek doğruluk kaynağı

HTML sürümünde `localStorage` (WebView) ile `SharedPreferences` (widget) iki ayrı
gerçek tutuyordu. Burada her şey `AppRepository.state` üzerinden akıyor:

- Compose ekranları `collectAsState()` ile okur.
- Widget her güncellemede `AppRepository` anlık durumunu okur; kendi sayacı yok.
- Sayaç kredisi tek bir `settleTimer()` fonksiyonunda işlenir.

`settleTimer()` idempotenttir: timer'ı `null` yapar, tekrar çağrılırsa `null`
döner. UI, alarm alıcısı, boot alıcısı ve `onResume` aynı yolu kullanır.
Süre bitmişse XP/dakika/rozet hiçbir yolda kaybolmaz.

## HTML sürümünden geçiş

Ebeveyn alanı → Yedekleme → **İçe aktar**:

- Yeni JSON yedeği (`{"data": {...}}`) okunur.
- Eski HTML dökümünün yedeği de kısmen okunur: `profiles`, `days`,
  `timerDays`, `timerEnd`, `timerMinutes`, `done`, `board`.
- Eski `days` kayıtları dizi (`["color", ...]`) veya nesne
  (`{a: [...], m: 30, s: 2, x: 15}`) biçiminde olabilir.
- İçe aktarımda **mevcut PIN korunur**, yedekte PIN yoktur.
- Süren mola iptal edilir; eski timer yeni veriye sarkmaz.

## HTML sürümüne göre düzeltilenler

1. **Timer XP kaybı** — arka planda süre bitince `finishTimer` çağrılmıyordu.
   Artık alarm ve `onResume` aynı idempotent `settleTimer()`'ı çağırır.
2. **Widget çift durumu** — widget kendi `WidgetStats`'ını tutmuyor; repository
   okuyor. Gece yarısı rollover hatası ortadan kalktı.
3. **`tick` sızıntısı** — Compose `LaunchedEffect(timer.endAt)` ile tek sayaç;
   timer bitince etki kapanır.
4. **İsim sıfırlanması** — isim `Profile` içinde kalıcı; `remember` anahtarı
   profil kimliği.
5. **Sabit 30 dk hedef** — hedef 15/30/45 seçilebilir; widget ve ayarlar aynı
   `goalMinutes` değerini kullanır.
6. **Düz metin PIN** — rastgele tuz + SHA-256; doğrulama sabit zamanlı.
7. **Google Fonts / çevrimiçi kaynak** — hiç yok; sistem fontu ve yerel varlıklar.
8. **`USE_EXACT_ALARM`** — yalnızca `SCHEDULE_EXACT_ALARM`; izin yoksa
   `setAndAllowWhileIdle`'a düşer, ayarlarda izin bağlantısı gösterilir.
9. **İnternet izni** — kaldırıldı.
10. **Bozuk yedek koruması** — tüm alanlar sınırlandırılır, geçersiz kayıt atlanır.

## Bilinçli olarak kapsam dışı

- Dosya seçici ile `.json` yazma/okuma (şimdilik panoya kopyala + paylaş).
- Adaptive icon / Play Store görselleri (vektör `ic_launcher` var, çalışır).
- Birim testleri (saf Kotlin katmanı test edilebilir yapıda bırakıldı).
- Gece modu otomatik zamanlaması, bildirim susturma saatleri.

## Yeni özellik eklerken

1. Veriyi `Models.kt` içine ekle, `StateCodec` encode/decode çiftini güncelle.
2. Mutasyonu `AppRepository` içinde yaz; UI'da doğrudan state değiştirme.
3. Sayaç/rozet hesabını `Progression` içinde saf fonksiyon olarak tut.
4. Widget'a yansıyacaksa `WidgetUpdater` içinde oku; ayrı sayaç açma.
