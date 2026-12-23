package com.ekransizcocuk

import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.data.SafetyWarnings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Değerlendirme geri bildirimindeki düzeltmelerin katalogda korunduğunu doğrular.
 * Numaralar docs/ETKINLIKLER.md ve web sürümündeki 59'luk listedeki sıradır.
 */
class CatalogFeedbackTest {

    private val all = Catalog.activities

    private fun byId(id: String) = Catalog.find(id)

    @Test
    fun `katalogda 101 etkinlik var ve kimlikler benzersiz`() {
        assertEquals(101, all.size)
        assertEquals(101, all.map { it.id }.toSet().size)
        assertEquals(101, all.map { it.title }.toSet().size)
    }

    @Test
    fun `bant kullanan etkinliklerde ip uyarisi cikmaz`() {
        val tapeOnly = listOf(byId("a7")!!, byId("a14")!!, byId("b7")!!, byId("y19")!!, byId("y29")!!)
        tapeOnly.forEach { activity ->
            assertTrue(activity.id, Material.BANT in activity.materials)
            val warnings = SafetyWarnings.forActivity(activity, activity.ages.first())
                .joinToString(" ")
            assertFalse(activity.id, warnings.contains("boyna"))
            assertTrue(activity.id, warnings.contains("bant", ignoreCase = true))
        }
        // İp gerçekten kullanılan etkinlikte dolanma uyarısı korunur.
        val rope = SafetyWarnings.forActivity(byId("n4")!!, 3).joinToString(" ")
        assertTrue(rope.contains("boyna"))
    }

    @Test
    fun `mandal ve bakliyat etkinliginde tek guvenlik uyarisi vardir`() {
        val a10 = byId("a10")!!
        val warnings = SafetyWarnings.forActivity(a10, a10.ages.first())
        assertEquals(1, warnings.size)
        assertTrue(warnings.first().contains("Küçük parçalar"))
    }

    @Test
    fun `bant malzemesi olan her etkinlik adimlarinda banttan bahseder`() {
        all.filter { Material.BANT in it.materials }.forEach { activity ->
            val text = activity.steps.joinToString(" ").lowercase()
            assertTrue(activity.id + " bant adımda yok", text.contains("bant"))
        }
    }

    @Test
    fun `a9 ipucu sen ne hissediyorsun diye sorar`() {
        assertTrue(byId("a9")!!.tip.contains("sen ne hissediyorsun"))
    }

    @Test
    fun `a8 basligi icerikle uyumlu ve kopukten soz etmez`() {
        val a8 = byId("a8")!!
        assertFalse(a8.title.contains("Köpüklü"))
        assertTrue(a8.title.contains("Sünger"))
    }

    @Test
    fun `a2 bebek oyuncakla ve emekleme odagiyla guncellendi`() {
        val a2 = byId("a2")!!
        val text = a2.steps.joinToString(" ") + " " + a2.tip
        assertTrue(text.contains("oyuncak"))
        assertTrue(text.contains("emekle"))
        assertFalse(text.contains("bez koyun"))
    }

    @Test
    fun `bebek oyunlari sekiz on ayi da kapsar`() {
        assertTrue(byId("a1")!!.steps.any { it.contains("8-10") })
        // Yüz yüze beden parçaları 6-12 ay için aynasız bir seçenek sunar.
        val y3 = byId("y3")!!
        assertTrue(0 in y3.ages)
        assertTrue(y3.materials.isEmpty())
    }

    @Test
    fun `yas araligi genisletilen etkinlikler dogru`() {
        assertTrue(byId("b5")!!.ages.containsAll(listOf(1, 2, 3, 4)))
        assertTrue(byId("b8")!!.ages.contains(4))
        assertTrue(byId("b9")!!.ages.containsAll(listOf(3, 4)))
    }

    @Test
    fun `a14 adim ikinci kisimda net`() {
        val step = byId("a14")!!.steps[1]
        assertTrue(step.contains("ezberden tarif etsin"))
    }

    @Test
    fun `parmak sarkilari oyununda ornek parmak oyunu var`() {
        val step = byId("d5")!!.steps[1]
        assertTrue(step.contains("Örneğin"))
        assertTrue(step.contains("Örümcek"))
    }

    @Test
    fun `b12 ornek sekil verir`() {
        assertTrue(byId("b12")!!.steps[0].contains("örneğin"))
    }

    @Test
    fun `sepete atma oyununda bez top haline getirilir`() {
        val text = byId("d11")!!.steps.joinToString(" ")
        assertTrue(text.contains("top hâline"))
    }

    @Test
    fun `d14 soru sorma yonergesi netlesti`() {
        val step = byId("d14")!!.steps[1]
        assertTrue(step.contains("sorular sorsun"))
        assertTrue(step.contains("cevaplarınızla ipuçları verin"))
    }

    @Test
    fun `n1 cumlesi duzgun ve n2 kopuk cubugu aciklandi`() {
        assertTrue(byId("n1")!!.steps[0].startsWith("İki yetişkin"))
        assertTrue(byId("n2")!!.steps[0].contains("çubuk") || byId("n2")!!.steps[0].contains("pipet"))
    }

    @Test
    fun `n4 buyuk halkalarla oynanir`() {
        val n4 = byId("n4")!!
        assertTrue(Material.HALKA in n4.materials)
        assertFalse(Material.BAKLIYAT in n4.materials)
        assertTrue(n4.steps.joinToString(" ").contains("halka"))
    }

    @Test
    fun `a10 kartondan kesilen sekillerle oynanir`() {
        val a10 = byId("a10")!!
        assertTrue(Material.KAGIT in a10.materials)
        assertTrue(Material.MANDAL in a10.materials)
        assertFalse(Material.BAKLIYAT in a10.materials)
        assertTrue(a10.steps.joinToString(" ").contains("kartondan"))
    }

    @Test
    fun `n6 evde bulunan blok ya da kutu kullanir`() {
        val n6 = byId("n6")!!
        assertTrue(n6.steps.joinToString(" ").contains("kutu"))
        assertTrue(Material.BLOK.label.contains("kutu"))
    }

    @Test
    fun `n11 renkli suyun nasil yapilacagi anlatilir`() {
        val step = byId("n11")!!.steps[0]
        assertTrue(step.contains("gıda boyası") || step.contains("sulu boya"))
    }

    @Test
    fun `n13 ile d4 artik benzer degil`() {
        val d4 = byId("d4")!!
        val n13 = byId("n13")!!
        assertTrue(d4.title != n13.title)
        val overlap = d4.steps.toSet().intersect(n13.steps.toSet())
        assertTrue(overlap.isEmpty())
        assertTrue(n13.steps.joinToString(" ").contains("renk"))
    }

    @Test
    fun `geri bildirimde istenen yeni etkinlikler katalogda var`() {
        // Basit sekilli hafiza oyunu: 4-5 ve 6 yaş
        val memory = byId("y1")
        assertNotNull(memory)
        assertTrue(memory!!.ages.containsAll(listOf(3, 4)))
        assertTrue(memory.title.contains("Hafıza"))

        // Baba-çocuk tamir oyunu: 4-5 ve 6 yaş
        val repair = byId("y2")
        assertNotNull(repair)
        assertTrue(repair!!.ages.containsAll(listOf(3, 4)))
        assertTrue(repair.title.contains("Baba"))

        // Baba ile başka oyunlar da var
        assertTrue(all.count { it.title.contains("Baba") } >= 3)
        assertTrue(all.count { it.title.contains("Babayla") } >= 2)
    }

    @Test
    fun `battaniyede oyuncak ayi 6-12 ay icin guvenli sekilde eklenir`() {
        val y42 = byId("y42")!!
        assertEquals(listOf(0, 1), y42.ages)
        assertTrue(y42.tip.contains("bebeğinizi battaniyeye koymayın"))
    }

    @Test
    fun `duygu rehberi metinleri kabul ve etiketlemeyi vurgular`() {
        listOf(com.ekransizcocuk.data.Mood.ENERJIK, com.ekransizcocuk.data.Mood.HIRCIN,
            com.ekransizcocuk.data.Mood.SIKILMIS).forEach { mood ->
            val text = mood.regulation
            assertTrue(mood.name, text.contains("kabul", ignoreCase = true))
            assertTrue(mood.name, text.contains("anladığınızı", ignoreCase = true))
        }
        assertTrue(com.ekransizcocuk.data.Mood.HIRCIN.regulation.contains("öfkeli hissetmesini"))
    }
}
