package com.ekransizcocuk.data

/**
 * Etkinliğe ve yaş grubuna göre gösterilecek güvenlik uyarıları.
 *
 * Metinler kısa ve eyleme dönüktür: ebeveyn etkinliğe başlamadan önce neye dikkat
 * etmesi gerektiğini tek bakışta görür. Tıbbi tavsiye yerine geçmez.
 */
object SafetyWarnings {

    /**
     * Etkinliğin malzemelerine ve çocuğun yaşına göre uyarı listesi döndürür.
     * Liste boşsa etkinlik için özel bir risk tespit edilmemiştir.
     */
    fun forActivity(activity: Activity, ageIndex: Int): List<String> {
        val warnings = linkedSetOf<String>()
        val materials = activity.materials

        if (activity.hasSmallPart) {
            if (ageIndex <= 1) {
                warnings += "Nohut, mandal, makarna gibi küçük parçalar 3 yaş altı çocuklar için ciddi " +
                    "boğulma riski taşır. Parçaları ağzına götürmesine izin vermeyin ve oyun " +
                    "boyunca kol boyu mesafede kalın."
            } else if (Material.BAKLIYAT in materials) {
                warnings += "Küçük parçaları (nohut, fasulye, mandal vb.) ağza veya burna götürme " +
                    "riskine karşı çocuğu yakından izleyin; oyun sonunda tüm parçaları eksiksiz " +
                    "toplayın."
            } else {
                warnings += "Küçük parçaları ağza veya burna götürme riskine karşı çocuğu yakından " +
                    "izleyin; oyun sonunda hepsini toplayın."
            }
        }

        if (Material.SU in materials) {
            warnings += "Su yüksekliği 2-3 cm'yi geçmemelidir. Çocuğu suyun içinde veya yanında " +
                "yalnız bırakmayın; boğulma sessiz olur, sıçrama sesi her zaman duyulmaz."
        }

        if (Material.KOPUK in materials) {
            warnings += "Sabun köpüğü göze kaçarsa bol suyla yıkayın. Köpük yapılan zemin kayganlaşır; " +
                "çocuğun ayakta koşmasına izin vermeyin."
        }

        if (Material.IP in materials) {
            warnings += "İp ve kurdela boyna veya parmağa dolanabilir. Uzun ip kullanmayın, " +
                "oyun bitince hemen kaldırın."
        }

        if (Material.BANT in materials) {
            warnings += "Kâğıt bant zemine yapıştırıldığında kayganlaşabilir ve cilde yapıştırılırsa " +
                "iz bırakabilir. Bandı yalnızca zemine ya da kâğıda yapıştırın; oyun bitince söküp atın."
        }

        if (Material.MINDER in materials || Material.BATTANIYE in materials) {
            warnings += if (ageIndex == 0) {
                "Yastık ve battaniyeyle oynarken yüzünün kapanmasına izin vermeyin. " +
                    "1 yaş altı çocuklarda yumuşak yüzeyler boğulma riski taşır."
            } else {
                "Yastık ve battaniyeyle oynarken çocuğun yüzünü kapatmasına izin vermeyin; " +
                    "oyunu yumuşak ve boş bir zeminde sürdürün."
            }
        }

        if (Material.FENER in materials) {
            warnings += "El fenerini doğrudan göze tutmayın; ışığı duvara veya yere yansıtın."
        }

        if (Material.AYNA in materials) {
            warnings += "Kırılabilir ayna kullanmayın. Kırılmaz yüzeyli ayna seçin ve kenarlarını " +
                "kontrol edin."
        }

        if (Material.TOP in materials) {
            warnings += "Yumuşak top bile hızlı fırlatıldığında cam eşyalara zarar verebilir. " +
                "Oyun alanındaki kırılabilir eşyaları kaldırın."
        }

        // Etkinliğe özel bir risk yoksa genel gözetim uyarısı gösterilir; böylece her
        // etkinlikte en az bir uyarı olur ama tekrar eden metin kalabalığı oluşmaz.
        if (warnings.isEmpty()) {
            warnings += "Etkinlik boyunca çocuğu görüş ve işitme alanınızda tutun; telefon gibi " +
                "dikkat dağıtıcıları kenara bırakın."
        }

        return warnings.toList()
    }

    /** Uyarı sayısı. */
    fun count(activity: Activity, ageIndex: Int): Int = forActivity(activity, ageIndex).size

    /** Liste kartlarında gösterilecek kısa özet: “⚠ 2 güvenlik uyarısı” gibi. */
    fun label(activity: Activity, ageIndex: Int): String {
        val total = count(activity, ageIndex)
        return if (total == 1) "⚠ 1 güvenlik uyarısı" else "⚠ $total güvenlik uyarısı"
    }
}
