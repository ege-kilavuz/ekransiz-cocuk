package com.ekransizcocuk.data

/**
 * Uygulamaya gömülü katalog kaynakları.
 *
 * Kullanıcı hiçbir adres girmez: uygulama açılışta bu adreslerden birini deneyip
 * etkinlikleri menüye kendiliğinden ekler. Sıra önemlidir; ilk başarılı kaynak kullanılır.
 *
 * Kataloğu güncellemek için yalnızca yayındaki JSON dosyalarını değiştirmek yeterlidir
 * (GitHub Gist → “raw” bağlantısı her zaman en son sürümü verir).
 */
object DefaultCatalogSources {

    data class Source(val label: String, val url: String)

    /** Birincil kaynak: GitHub Gist raw (her zaman en güncel sürüm). */
    const val PRIMARY_URL =
        "https://gist.githubusercontent.com/ege-kilavuz/" +
            "caaf289c3153c8e9f7f8398c46ecf832/raw/activities.json"

    /**
     * Yedek kaynak: aynı içeriğin ikinci gist kopyası.
     * Ayrı bir gist kullanılıyor çünkü CDN önbelleği eski sürümü uzun süre tutabiliyor;
     * iki gist raw adresi de her zaman güncel içerik döndürür.
     */
    const val MIRROR_URL =
        "https://gist.githubusercontent.com/ege-kilavuz/" +
            "5a320b360f42489a5a6fbc5496b72b2a/raw/activities.json"

    val sources: List<Source> = listOf(
        Source("Bulut kataloğu", PRIMARY_URL),
        Source("Yedek katalog", MIRROR_URL)
    )

    val urls: Set<String> = sources.map { it.url }.toSet()

    /** Otomatik güncelleme aralığı: 6 saat. */
    const val AUTO_SYNC_INTERVAL_MS: Long = 6 * 60 * 60 * 1000L

    /** Arayüzde “yerleşik bulut kataloğu” olarak gösterilen etiket. */
    const val DISPLAY_LABEL: String = "EkransızÇocuk bulut kataloğu"
}
