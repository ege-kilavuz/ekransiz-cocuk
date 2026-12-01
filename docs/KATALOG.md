# Dış Katalog Rehberi

Etkinlikleri uygulamanın içine gömmek yerine, dışarıda tuttuğunuz bir JSON/CSV
dosyasından yükleyebilirsiniz. Dosyayı güncellediğinizde uygulamada
**Etkinlikler → Dış katalog → Bağlan ve getir** dediğinizde yeni liste gelir.

Bu rehberdeki örnek dosya: [`catalog/ornek-katalog.json`](../catalog/ornek-katalog.json)

---

## 1. Hızlı başlangıç

1. Uygulamada **Etkinlikler → 📡 Dış katalog → “Şablonu kopyala”** deyin.
2. Kopyaladığınız metni bir `.json` dosyasına yapıştırıp düzenleyin.
3. Dosyayı herkese açık bir adrese koyun (aşağıya bakın).
4. Adresi uygulamaya yapıştırıp **Bağlan ve getir** deyin.

İnternet ve sunucu olmadan denemek için **“Örnek kataloğu dene”** düğmesi,
uygulamanın içindeki 4 örnek etkinliği yükler.

---

## 2. JSON biçimi

```json
{
  "version": 1,
  "activities": [
    {
      "id": "ext-kagit-kopru",
      "title": "Kâğıt Köprü",
      "ages": [2, 3],
      "moods": ["enerjik"],
      "context": "ev",
      "domain": "motor",
      "materials": ["kagit", "bant"],
      "prepMinutes": 2,
      "gains": ["Denge", "Hayal gücü"],
      "value": "Sabır",
      "steps": [
        "İki sandalyeyi aralıklı koyun.",
        "Kâğıtları bantla köprü yapın.",
        "Oyuncakları köprüden geçirin."
      ],
      "tip": "Düştüğünde “Yeniden deneyelim” deyin.",
      "visual": "paper"
    }
  ],
  "hiddenIds": ["a5"]
}
```

### Alanlar

| Alan | Zorunlu | Açıklama |
|---|---|---|
| `id` | Hayır | Boşsa başlıktan üretilir. Aynı id, yerleşik etkinliği **günceller**. |
| `title` | **Evet** | Etkinlik adı (en fazla 120 karakter). |
| `ages` | **Evet** | `[0]`…`[4]` veya `"13-24 Ay"`, `"4-5 Yaş"`, `"6 Yaş"` gibi metinler. |
| `domain` | **Evet** | `motor`, `dil`, `bil` (Türkçe etiketler de kabul edilir). |
| `steps` | **Evet** | En az bir adım. Metin dizisi veya `|` ile ayrılmış tek metin. |
| `moods` | Hayır | `enerjik`, `hircin`, `sikilmis`. |
| `context` | Hayır | `mutfak`, `ev`, `yol`, `yorgun`. Kurtarıcı oyunları için. |
| `materials` | Hayır | `su`, `kap`, `kasik`, `bant`, `kagit`, `minder`, `ayna`, `kavanoz`, `mandal`, `bakliyat`, `battaniye`, `tulbent`, `kopuk`, `ip`, `top`, `blok`, `fener`, `dogal`. |
| `prepMinutes` | Hayır | 0–90 arası hazırlık süresi (dakika). |
| `gains` | Hayır | Kazanım listesi (en fazla 6). |
| `value` | Hayır | Kök değer (Sabır, Empati, Merak…). |
| `tip` | Hayır | Ebeveyne süreç odaklı iletişim ipucu. |
| `visual` | Hayır | Çizim sahnesi: `water`, `blocks`, `ball`, `light`, `mirror`, `paper`, `bubbles`, `tape`, `pillow`, `jar`, `peg`, `string`, `cloth`, `nature`, `talk`, `puzzle`, `sprout`. |

### Kurallar

- **Yaş:** `0` = 6-12 ay, `1` = 13-24 ay, `2` = 2-3 yaş, `3` = 4-5 yaş, `4` = 6 yaş.
- **Küçük parça güvenliği:** `mandal` veya `bakliyat` içeren etkinlikler 6-24 ay
  seçildiğinde **otomatik gizlenir** (3,17 cm kuralı). Bu kural dış kaynak için de geçerlidir.
- **Aynı id:** Dış kayıt, aynı kimlikli yerleşik etkinliğin üzerine yazar. Böylece
  metin düzeltmesi yapabilirsiniz.
- **Gizleme:** `hiddenIds` listesine eklenen kimlikler listeden çıkarılır (silinmez).
- **Sınır:** En fazla 2 MB, en fazla 500 etkinlik önerilir.

---

## 3. CSV biçimi

Başlık satırı zorunludur; listeler `|` ile ayrılır.

```csv
id,title,ages,moods,domain,materials,prepMinutes,gains,value,steps,tip
ext-ucak,Kâğıt Uçak,4-5 Yaş,enerjik,motor,kagit|bant,2,Uçma|Denge,Azim,Uçak yapın|Uçurun,Çabayı övün
```

---

## 4. Dosyayı nerede yayınlayabilirsiniz?

Uygulama yalnızca **herkese açık, kimlik doğrulama istemeyen HTTP(S)** adreslerini
okuyabilir. Seçenekler:

1. **GitHub Gist (önerilen):** Gist oluşturup **Raw** bağlantısını kullanın.
   `github.com/.../blob/...` bağlantıları uygulamada otomatik `raw`'a çevrilir.
2. **GitHub deposu:** Public bir repoda dosya; **Raw** bağlantısını kopyalayın.
3. **Supabase / Firebase Storage:** Public bucket'taki dosyanın indirme bağlantısı.
4. **Kendi sunucunuz:** `https://alanadiniz.com/etkinlikler.json`
5. **Google Apps Script:** `doGet` ile JSON döndüren web uygulaması.
6. **Google E-Tablolar:** “Dosya → Paylaş → Web'e yayınla → CSV” bağlantısı
   (CSV biçimi desteklenir).

> Özel (private) depo bağlantıları çalışmaz; uygulama sizin GitHub hesabınıza giriş yapmaz.

---

## 5. Cihazda saklama ve gizlilik

- İçe aktarılan katalog, ham hâliyle **yalnızca cihazda** (SharedPreferences) saklanır.
- Uygulama sizin adınıza hiçbir sunucuya veri göndermez; yalnızca girdiğiniz adresi indirir.
- **Dış kataloğu kaldır** dediğinizde içerik silinir; oyun kayıtlarınız ve favorileriniz korunur.
- Kayıtlar yeni katalogda bulunmayan bir etkinliğe aitse, karne ekranında etkinlik adı
  yerine kimliği gösterilir; veri kaybı olmaz.

---

## 6. İçe aktarma raporu

Yükleme sonunda uygulama kaç etkinlik okunduğunu, kaç kaydın gizlendiğini ve varsa
sorunları gösterir. Örnek mesajlar:

- `#3 — “title” (başlık) zorunlu.` → kayıt atlanır.
- `#5 — Malzeme tanınmadı: “pamuk”, atlandı.` → etkinlik yüklenir, malzeme yok sayılır.
- `“dup” kimliği tekrar ediyor, atlandı.` → ilk kayıt korunur.
