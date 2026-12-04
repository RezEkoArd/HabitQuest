package com.rezekoard.habitquest.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rezekoard.habitquest.domain.RelapseTrigger
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FreeDayRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private var now = Instant.parse("2026-11-18T10:30:45Z")
    private val start = Instant.parse("2026-10-05T01:00:00Z")

    private fun withDatabase(block: suspend (HabitDatabase, FreeDayRepository) -> Unit): Unit = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, HabitDatabase::class.java).build()
        try { block(db, FreeDayRepository(db) { now }) } finally { db.close() }
    }
    private suspend fun rejected(block: suspend () -> Unit) {
        try { block() } catch (_: IllegalArgumentException) { return } catch (_: IllegalStateException) { return }
        fail("Expected the change to be refused")
    }

    @Test fun counterIsSingleAndRelapsesCanBeAddedEditedAndRemoved() = withDatabase { _, repo ->
        assertNull(repo.observe().first())
        rejected { repo.saveRelapse(null, now, emptySet(), "") }
        rejected { repo.start("Jaga diri", now.plusSeconds(120), locked = true, onToday = true) }
        repo.start("  Jaga   diri ", start, locked = true, onToday = true)
        rejected { repo.start("Kedua", start, locked = true, onToday = true) }
        assertEquals("Jaga diri", repo.observe().first()?.counter?.alias)
        assertFalse("Backups leave the counter out until asked", checkNotNull(repo.snapshot()).counter.inBackup)

        val id = repo.saveRelapse(null, now, setOf(RelapseTrigger.STRESS, RelapseTrigger.LATE_NIGHT), "  Sendirian  ")
        val older = repo.saveRelapse(null, start.plus(Duration.ofDays(3)), emptySet(), "")
        val stored = checkNotNull(repo.observe().first()).relapses
        assertEquals(listOf(older, id), stored.map { it.id })
        assertEquals(setOf(RelapseTrigger.LATE_NIGHT, RelapseTrigger.STRESS), stored.last().triggers)
        assertEquals("Sendirian" to Instant.parse("2026-11-18T10:30:00Z"), stored.last().note to stored.last().at)

        repo.saveRelapse(id, now.minusSeconds(3600), setOf(RelapseTrigger.BORED), "")
        assertEquals(setOf(RelapseTrigger.BORED), checkNotNull(repo.snapshot()).relapses.last().triggers)
        rejected { repo.saveRelapse(null, now.plusSeconds(120), emptySet(), "") }
        rejected { repo.saveRelapse(null, start.minusSeconds(120), emptySet(), "") }
        repo.deleteRelapse(older)
        assertEquals(listOf(id), checkNotNull(repo.snapshot()).relapses.map { it.id })
    }

    @Test fun aRelapseInTheStartingMinuteIsAccepted() = withDatabase { _, repo ->
        repo.start("Jaga diri", now, locked = false, onToday = true)
        repo.saveRelapse(null, now, emptySet(), "")
        assertEquals(1, checkNotNull(repo.snapshot()).relapses.size)
    }

    @Test fun settingsChangeWithoutMovingTheStartAndDeletingKeepsHabits() = withDatabase { db, repo ->
        val habits = HabitRepository(db) { LocalDate.of(2026, 11, 18) }
        habits.completeOnboarding("Sari")
        val habit = habits.addHabit("Baca", "Belajar", 5, "halaman", null)
        habits.advance(habit, 5)
        val before = habits.snapshot()
        repo.start("Jaga diri", start, locked = true, onToday = true)
        repo.update { it.copy(alias = "Fokus", locked = false, onToday = false, hideCount = true, startedAt = now) }
        val counter = checkNotNull(repo.snapshot()).counter
        assertEquals(listOf("Fokus", start, false, false, true), listOf(counter.alias, counter.startedAt, counter.locked, counter.onToday, counter.hideCount))
        rejected { repo.update { it.copy(alias = " ") } }
        repo.saveRelapse(null, now, emptySet(), "")
        repo.deleteAll()
        assertNull(repo.snapshot())
        assertTrue(db.freeDayDao().relapses().isEmpty())
        assertEquals(before, habits.snapshot())
    }

    @Test fun backupWithoutTheCounterStaysReadableByOlderVersionsAndLeavesTheCounterAlone() = withDatabase { db, repo ->
        val habits = HabitRepository(db)
        habits.completeOnboarding("Sari")
        val json = BackupCodec.encode(habits.snapshot())
        assertEquals(2, JSONObject(json).getInt("formatVersion"))
        assertFalse(json.contains("relapse"))
        assertFalse(BackupCodec.summary(BackupCodec.decode(json)).hasCounter)
        repo.start("Jaga diri", start, locked = true, onToday = true)
        repo.saveRelapse(null, now, setOf(RelapseTrigger.SAD), "Catatan")
        val counted = repo.snapshot()
        habits.restore(BackupCodec.decode(json))
        assertEquals(counted, repo.snapshot())
    }

    @Test fun backupWithTheCounterReplacesTheOneOnTheDevice() = withDatabase { db, repo ->
        val habits = HabitRepository(db)
        habits.completeOnboarding("Sari")
        repo.start("Jaga diri", start, locked = true, onToday = false)
        repo.update { it.copy(inBackup = true) }
        repo.saveRelapse(null, now, setOf(RelapseTrigger.ALONE, RelapseTrigger.OTHER), "Catatan \"penting\"")
        val saved = checkNotNull(repo.snapshot())
        val json = BackupCodec.encode(habits.snapshot().copy(freeDays = saved))
        assertEquals(3, JSONObject(json).getInt("formatVersion"))
        assertTrue(BackupCodec.summary(BackupCodec.decode(json)).hasCounter)

        repo.deleteAll()
        repo.start("Lain", now, locked = false, onToday = true)
        habits.restore(BackupCodec.decode(json))
        val restored = checkNotNull(repo.snapshot())
        assertEquals(saved.counter, restored.counter)
        assertEquals(saved.relapses.map { it.copy(id = 0) }, restored.relapses.map { it.copy(id = 0) })

        // A relapse before the start would make every total wrong, so the whole file is refused.
        val broken = JSONObject(json).apply { getJSONObject("freeDays").getJSONArray("relapses").getJSONObject(0).put("at", 0) }.toString()
        rejected { habits.restore(BackupCodec.decode(broken)) }
        assertEquals(restored, repo.snapshot())
    }
}
