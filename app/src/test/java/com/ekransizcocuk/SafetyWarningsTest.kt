package com.ekransizcocuk

import com.ekransizcocuk.data.Activity
import com.ekransizcocuk.data.Catalog
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.Material
import com.ekransizcocuk.data.SafetyWarnings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyWarningsTest {

    private fun activity(
        materials: List<Material>,
        ages: List<Int> = listOf(1, 2)
    ) = Activity(
        id = "test",
        title = "Test etkinliği",
        ages = ages,
        domain = Domain.MOTOR,
        materials = materials,
        gains = listOf("Test"),
        value = "Merak",
        steps = listOf("Adım"),
        tip = "İpucu"
    )

    @Test
    fun `su iceren etkinlikte su yuksekligi uyarisi vardir`() {
        val warnings = SafetyWarnings.forActivity(activity(listOf(Material.SU)), 2)
        assertTrue(warnings.any { it.contains("2-3 cm") })
        assertTrue(warnings.any { it.contains("yalnız bırakmayın") })
    }

    @Test
    fun `kucuk parca uc yas altinda daha siddetli uyarir`() {
        val baby = SafetyWarnings.forActivity(activity(listOf(Material.BAKLIYAT)), 0)
        val older = SafetyWarnings.forActivity(activity(listOf(Material.BAKLIYAT)), 3)
        assertTrue(baby.any { it.contains("3 yaş altı") })
        assertTrue(baby.first().isNotBlank())
        assertTrue(older.none { it.contains("3 yaş altı") })
    }

    @Test
    fun `ip ve kurdelede dolanma uyarisi eklenir`() {
        val warnings = SafetyWarnings.forActivity(activity(listOf(Material.IP)), 2)
        assertTrue(warnings.any { it.contains("boyna") })
    }

    @Test
    fun `fener ve aynada kendine ozel uyarilar vardir`() {
        val torch = SafetyWarnings.forActivity(activity(listOf(Material.FENER)), 3)
        val mirror = SafetyWarnings.forActivity(activity(listOf(Material.AYNA)), 3)
        assertTrue(torch.any { it.contains("göze tutmayın") })
        assertTrue(mirror.any { it.contains("Kırılabilir ayna") })
    }

    @Test
    fun `riskli malzeme yoksa genel gozetim uyarisi gosterilir`() {
        val warnings = SafetyWarnings.forActivity(activity(listOf(Material.KASIK)), 3)
        assertEquals(1, warnings.size)
        assertTrue(warnings.first().contains("görüş ve işitme"))
    }

    @Test
    fun `uyari sayisi ve etiketi tutarli`() {
        val risky = activity(listOf(Material.SU, Material.IP))
        val count = SafetyWarnings.count(risky, 2)
        assertEquals(SafetyWarnings.forActivity(risky, 2).size, count)
        assertTrue(SafetyWarnings.label(risky, 2).contains("$count güvenlik uyarısı"))
    }

    @Test
    fun `gömülü katalogdaki her etkinlik en az bir uyari tasir`() {
        Catalog.activities.forEach { activity ->
            val age = activity.ages.first()
            val warnings = SafetyWarnings.forActivity(activity, age)
            assertTrue(activity.id, warnings.isNotEmpty())
            warnings.forEach { warning ->
                assertTrue(activity.id, warning.length > 30)
            }
        }
    }
}
