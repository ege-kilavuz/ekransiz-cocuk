# Dış Katalog Rehberi

Etkinliklerin bir kısmı uygulamaya gömülü değil, **uzak bir JSON dosyasından** gelir.
Uygulama açılışta dosyayı kendisi indirir ve etkinlikleri menüye yerleştirir;
kullanıcı hiçbir adres girmez.

Bu rehberdeki örnek dosyalar:
[`catalog/uzak-katalog.json`](../catalog/uzak-katalog.json) (yayındaki katalog) ·
[`catalog/ornek-katalog.json`](../catalog/ornek-katalog.json) (4 kayıtlık mini örnek)

---

## 1. Hızlı başlangıç

**Kullanıcı için:** hiçbir şey yapmanız gerekmez. Uygulama açılınca bulut kataloğunu
kendisi indirir, yeni etkinlikleri listeye ekler. Etkinlikler ekranındaki “⟳ Güncelle”
düğmesi yalnızca elle tazelemek isteyenler içindir.

**Katalog yayınlayan ekip için:** uygulamaya gömülü adres `data/DefaultCatalogSources.kt`
içinde tanımlıdır (GitHub Gist → `raw` bağlantısı + CDN yedeği). İçeriği güncellemek için
yalnızca yayındaki JSON dosyasını düzenlemek yeterlidir; uygulama güncellemesi gerekmez.

Dosyayı kendiniz yayınlamak isterseniz aşağıdaki adımlar geçerlidir:

1. Uygulamada **Etkinlikler → Katalog → İleri düzey → “📋 Şablon”** ile başlangıç JSON'unu alın.
2. Kopyaladığınız metni bir `.json` dosyasına yapıştırıp düzenleyin.
3. Dosyayı herkese açık bir adrese koyun (aşağıya bakın).
4. Adresi uygulamaya yapıştırıp **Bağlan ve getir** deyin (yalnızca “İleri düzey” bölümünde).

Uygulamanın varsayılan olarak kullandığı yayın: **GitHub Gist**.
Gist'i güncellediğinizde `raw` bağlantısı her zaman en son sürümü verir; uygulama 6 saat
içinde (ya da “⟳ Güncelle” ile hemen) yeni içeriği alır.

---

## 2. JSON biçimi

```json
{
  "version": 1,
  "rev": 3,
  "activities": [
    {
      "id": "ext-kagit-kopru",
      "title": "Kâğıt Köprü",
      "ages": [2, 3],
      "moods": ["enerjik", "sikilmis"],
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
      "visual": "paper",
      "moodNotes": {
        "enerjik": "Ayakta kurulan parkur, enerjik çocuğu oturtmadan meşgul eder.",
        "sikilmis": "İnşa etme hedefi sıkıntıyı somut bir göreve çevirir."
      },
      "evidence": "CDC Milestones 4 yaş"
    }
  ],
  "hiddenIds": ["a5"],
  "images": {
    "a1": "https://raw.githubusercontent.com/ege-kilavuz/ekransiz-cocuk-assets/main/covers/a1.png",
    "ext-kagit-kopru": "https://.../covers/ext-kagit-kopru.png"
  }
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
| `moodNotes` | Hayır | Ruh haline özgü yorum: `{"hircin": "Öfke anında…", "enerjik": "…"}`. Uygulama, ana ekranda seçilen ruh haline göre ilgili notu detayda gösterir. |
| `evidence` | Hayır | Dayanak etiketi (ör. `CDC Milestones 18 ay · WHO 0-5 yaş`). Detayda “📚 Dayanak” satırı olarak görünür. |
| `image` | Hayır | Etkinliğe özel kapak görseli (yalnızca `https://`). |
| `images` (kök) | Hayır | Etkinlik kimliği → görsel adresi haritası. **Yerleşik etkinliklere de** görsel bağlar; dosyayı 119 kayıt için tek tek doldurmaktan kolaydır. |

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
- Uygulama sizin adınıza hiçbir sunucuya veri göndermez; yalnızca gömülü/verilen adresi indirir.
- **Varsayılana dön** dediğinizde özel kaynak silinir; oyun kayıtlarınız ve favorileriniz korunur.
- Kayıtlar yeni katalogda bulunmayan bir etkinliğe aitse, karne ekranında etkinlik adı
  yerine kimliği gösterilir; veri kaybı olmaz.

---

## 6. Otomatik güncelleme davranışı

| Durum | Davranış |
|---|---|
| İlk açılış | Gömülü birincil adres denenir, olmazsa CDN yedeği |
| Son güncelleme 6 saatten eski | Arka planda sessizce yenilenir |
| Ağ hatası | Kayıtlı katalog korunur, kullanıcıya sessiz “çevrimdışı” durumu |
| Kullanıcı özel adres girdi | Otomatik güncelleme **durur**, yalnızca o kaynak kullanılır |
| `rev` değişmedi | Liste yeniden yazılmaz; “yeni etkinlik” sayacı 0 kalır |

---

## 7. İçe aktarma raporu

Yükleme sonunda uygulama kaç etkinlik okunduğunu, kaç kaydın gizlendiğini ve varsa
sorunları gösterir. Örnek mesajlar:

- `#3 — “title” (başlık) zorunlu.` → kayıt atlanır.
- `#5 — Malzeme tanınmadı: “pamuk”, atlandı.` → etkinlik yüklenir, malzeme yok sayılır.
- `“dup” kimliği tekrar ediyor, atlandı.` → ilk kayıt korunur.


---

## 8. Görseller

Kapak görselleri ayrı bir **public** depoda durur (gist ikili dosya tutamaz):

`https://raw.githubusercontent.com/ege-kilavuz/ekransiz-cocuk-assets/main/covers/<etkinlik-id>.png`

- Her etkinlik kimliği için 600×600 PNG
- `images` haritası katalogda tanımlıdır; uygulama kartta ve detayda bu görseli yükler
- Yükleme başarısız olursa (çevrimdışı) yerleşik Canvas çizimine döner
- Kullanıcı cihazdan kendi fotoğrafını eklerse **o öncelik alır** (yalnızca o cihazda)

Görsel değiştirmek için aynı adla dosyayı güncellemek yeterlidir; 6 saat içinde yansır.
