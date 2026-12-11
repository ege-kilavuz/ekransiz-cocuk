package com.ekransizcocuk

import com.ekransizcocuk.data.ReminderContent
import com.ekransizcocuk.data.UserState
import com.ekransizcocuk.notification.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ReminderTest {

    private fun localMillis(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int = 0,
        second: Int = 0
    ): Long = Calendar.getInstance().apply {
        set(year, month, day, hour, minute, second)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    @Test
    fun `gelecek saat bugune planlanir`() {
        val now = localMillis(2026, Calendar.JANUARY, 15, 10)
        assertEquals(9 * 60 * 60 * 1000L, ReminderScheduler.initialDelayMillis(19, now))
    }

    @Test
    fun `gecmis saat yarina ertelenir`() {
        val now = localMillis(2026, Calendar.JANUARY, 15, 20)
        assertEquals(23 * 60 * 60 * 1000L, ReminderScheduler.initialDelayMillis(19, now))
    }

    @Test
    fun `gecersiz saat guvenli araliga cekilir`() {
        val now = localMillis(2026, Calendar.JANUARY, 15, 10)
        val delay = ReminderScheduler.initialDelayMillis(99, now)
        assertTrue(delay > 0)
        assertTrue(delay <= 24 * 60 * 60 * 1000L)
    }

    @Test
    fun `cok kisa gecikme en az bir dakikaya yukseltilir`() {
        val now = localMillis(2026, Calendar.JANUARY, 15, 18, 59, 30)
        assertEquals(60_000L, ReminderScheduler.initialDelayMillis(19, now))
    }

    @Test
    fun `ayni gun ayni etkinligi onerir`() {
        val state = UserState(ageIndex = 3)
        val first = ReminderContent.pickActivity(state, day = 20_000)
        val second = ReminderContent.pickActivity(state, day = 20_000)

        assertNotNull(first)
        assertEquals(first, second)
    }

    @Test
    fun `ertesi gun farkli etkinlige gecer`() {
        val state = UserState(ageIndex = 3)
        val first = ReminderContent.pickActivity(state, day = 20_000)
        val second = ReminderContent.pickActivity(state, day = 20_001)

        assertNotNull(second)
        assertTrue(first != second)
    }

    @Test
    fun `secim yasa uygun ve kucuk parca guvenli`() {
        for (ageIndex in 0..4) {
            val state = UserState(ageIndex = ageIndex)
            for (day in 20_000..20_020) {
                val activity = ReminderContent.pickActivity(state, day)
                assertNotNull("Yaş $ageIndex gün $day için etkinlik yok", activity)
                val picked = activity!!
                assertTrue(picked.isAgeAppropriate(ageIndex))
                assertTrue(picked.isSafeFor(ageIndex))
                // Günlük hatırlatıcı bağlama özel değil, her an oynanabilen bir oyun önerir.
                assertEquals(null, picked.context)
            }
        }
    }

    @Test
    fun `negatif gun indeksi guvenli calisir`() {
        val activity = ReminderContent.pickActivity(UserState(ageIndex = 2), day = -7)
        assertNotNull(activity)
    }
}
