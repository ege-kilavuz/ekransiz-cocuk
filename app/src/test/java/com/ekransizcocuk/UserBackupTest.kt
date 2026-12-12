package com.ekransizcocuk

import com.ekransizcocuk.data.AgeGroup
import com.ekransizcocuk.data.Domain
import com.ekransizcocuk.data.LogEntry
import com.ekransizcocuk.data.UserBackup
import com.ekransizcocuk.data.UserState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserBackupTest {

    private fun sampleState() = UserState(
        ageIndex = 3,
        favorites = setOf("a1", "n2"),
        logs = listOf(
            LogEntry(
                day = 20_000,
                activityId = "a1",
                domain = Domain.DIL,
                value = "Sabır",
                moodAfter = "sakin",
                minutes = 45,
                eyeContact = true,
                processPraise = true,
                laughed = false,
                wasHircin = true
            ),
            LogEntry(
                day = 20_001,
                activityId = "n2",
                domain = Domain.MOTOR,
                value = "Merak",
                moodAfter = "iyi",
                minutes = 30,
                eyeContact = false,
                processPraise = false,
                laughed = true,
                wasHircin = false
            )
        ),
        checklist = setOf("Priz kapakları takılı"),
        lastRotationDay = 19_990,
        externalCatalogRaw = "{\"activities\":[]}",
        externalSourceLabel = "Test katalog",
        externalSourceUrl = "https://example.com/katalog.json",
        externalSyncedAt = 123_456_789L,
        autoSyncAt = 123_456_999L,
        remoteRev = 7,
        onboardingDone = true,
        remindersEnabled = true,
        reminderHour = 21,
        localCovers = mapOf("a1" to "kapak.jpg")
    )

    @Test
    fun `encode ve decode tum kullanici verisini korur`() {
        val original = sampleState()
        val text = UserBackup.encode(original, exportedAt = 987_654_321L)
        val restored = UserBackup.decode(text)

        assertTrue(restored.error, restored.ok)
        val expected = original.copy(localCovers = emptyMap())
        assertEquals(expected, restored.state)
        assertEquals(987_654_321L, restored.exportedAt)
        assertEquals(2, restored.logCount)
        assertEquals(2, restored.favoriteCount)
    }

    @Test
    fun `bos metin hata dondurur`() {
        val result = UserBackup.decode("   ")
        assertNull(result.state)
        assertNotNull(result.error)
    }

    @Test
    fun `gecersiz json hata dondurur`() {
        val result = UserBackup.decode("{ bu json degil")
        assertFalse(result.ok)
        assertNotNull(result.error)
    }

    @Test
    fun `daha yeni sema reddedilir`() {
        val text = """{"schema":99,"state":{"ageIndex":1,"logs":[]}}"""
        val result = UserBackup.decode(text)
        assertFalse(result.ok)
        assertTrue(result.error!!.contains("güncelleyin"))
    }

    @Test
    fun `eski sema kabul edilir`() {
        val text = """{"schema":0,"state":{"ageIndex":2,"logs":[]}}"""
        val result = UserBackup.decode(text)
        assertTrue(result.ok)
        assertEquals(2, result.state!!.ageIndex)
    }

    @Test
    fun `gecersiz degerler guvenli araliga cekilir`() {
        val text = """
            {
              "state": {
                "ageIndex": 99,
                "logs": [
                  {"day": 1, "activityId": "a1", "domain": "BILINMEYEN", "minutes": 9999},
                  {"day": 2, "activityId": "  ", "minutes": 10},
                  {"day": 3, "activityId": "a2", "domain": "DIL", "minutes": -5}
                ]
              }
            }
        """.trimIndent()
        val result = UserBackup.decode(text)
        val state = result.state!!

        assertEquals(AgeGroup.entries.lastIndex, state.ageIndex)
        assertEquals(2, state.logs.size)
        assertEquals(Domain.MOTOR, state.logs[0].domain)
        assertEquals(1_440, state.logs[0].minutes)
        assertEquals(Domain.DIL, state.logs[1].domain)
        assertEquals(0, state.logs[1].minutes)
    }

    @Test
    fun `sarmalayicisiz state nesnesi de okunur`() {
        val text = """{"ageIndex":4,"favorites":["a1"],"logs":[]}"""
        val result = UserBackup.decode(text)
        assertTrue(result.ok)
        assertEquals(4, result.state!!.ageIndex)
        assertEquals(setOf("a1"), result.state!!.favorites)
    }

    @Test
    fun `alakasiz json reddedilir`() {
        val result = UserBackup.decode("""{"hello":"world"}""")
        assertFalse(result.ok)
        assertNotNull(result.error)
    }

    @Test
    fun `cok buyuk dosya reddedilir`() {
        val text = "x".repeat(UserBackup.MAX_CHARS + 1)
        val result = UserBackup.decode(text)
        assertFalse(result.ok)
        assertNotNull(result.error)
    }
}
