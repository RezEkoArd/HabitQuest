package com.rezekoard.habitquest.data

import android.Manifest
import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.graphics.Rect
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rezekoard.habitquest.MainActivity
import com.rezekoard.habitquest.domain.FreeDayCounter
import com.rezekoard.habitquest.notifications.HabitReminderManager
import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HabitFeatureUiTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private fun nodes(node: AccessibilityNodeInfo?): List<AccessibilityNodeInfo> = buildList {
        if (node == null) return@buildList
        add(node)
        repeat(node.childCount) { addAll(nodes(node.getChild(it))) }
    }
    private fun tree(): List<AccessibilityNodeInfo> {
        // UiAutomation caches nodes; content scrolled into view inside a tall list item can otherwise stay missing.
        if (Build.VERSION.SDK_INT >= 34) instrumentation.uiAutomation.clearCache()
        return nodes(instrumentation.uiAutomation.rootInActiveWindow)
    }
    private suspend fun label(text: String, forward: Boolean = true, allowScroll: Boolean = true): AccessibilityNodeInfo {
        delay(300)
        return withTimeout(15_000) {
            var found: AccessibilityNodeInfo? = null
            while (found == null) {
                val all = tree()
                found = all.firstOrNull { it.isVisibleToUser && (it.text?.toString() == text || it.contentDescription?.toString() == text) }
                if (found == null && allowScroll) {
                    val scroll = all.firstOrNull { candidate ->
                        val rect = Rect().also(candidate::getBoundsInScreen)
                        candidate.isScrollable && !candidate.isEditable && candidate.isVisibleToUser && rect.height() > 250
                    } ?: instrumentation.uiAutomation.rootInActiveWindow
                    if (scroll != null) swipe(scroll, forward)
                    delay(200)
                }
                if (found == null) delay(150)
            }
            found
        }
    }
    private suspend fun tap(text: String, forward: Boolean = true) {
        println("UI tap: $text")
        val node = label(text, forward)
        click(node)
        delay(150)
    }
    private fun click(node: AccessibilityNodeInfo) {
        var actionable = node
        while (!actionable.isClickable && actionable.parent != null) actionable = actionable.parent
        if (actionable.isClickable && actionable.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
        val bounds = Rect().also(node::getBoundsInScreen)
        val at = SystemClock.uptimeMillis()
        listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP).forEach { action ->
            val event = MotionEvent.obtain(at, at + if (action == MotionEvent.ACTION_UP) 40 else 0, action, bounds.exactCenterX(), bounds.exactCenterY(), 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            instrumentation.uiAutomation.injectInputEvent(event, true)
            event.recycle()
        }
    }
    private fun swipe(node: AccessibilityNodeInfo, forward: Boolean) {
        val rect = Rect().also(node::getBoundsInScreen)
        val start = rect.top + rect.height() * if (forward) .75f else .25f
        val end = rect.top + rect.height() * if (forward) .25f else .75f
        val at = SystemClock.uptimeMillis()
        for (i in 0..12) {
            val action = if (i == 0) MotionEvent.ACTION_DOWN else if (i == 12) MotionEvent.ACTION_UP else MotionEvent.ACTION_MOVE
            val event = MotionEvent.obtain(at, SystemClock.uptimeMillis(), action, rect.exactCenterX(), start + (end - start) * i / 12f, 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            instrumentation.uiAutomation.injectInputEvent(event, true)
            event.recycle()
            SystemClock.sleep(16)
        }
    }
    private suspend fun replace(value: String, replacement: String) {
        withTimeout(10_000) {
            while (true) {
                val input = tree().firstOrNull { it.isEditable && it.text?.toString() == value }
                if (input != null) {
                    check(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                        putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, replacement)
                    }))
                    delay(400)
                    break
                }
                delay(150)
            }
        }
    }
    private suspend fun fillFirstField(text: String) = withTimeout(5_000) {
        while (true) {
            val input = tree().firstOrNull { it.isEditable }
            if (input != null) {
                check(input.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
                }))
                delay(400)
                break
            }
            delay(100)
        }
    }
    private fun monitor(action: String, file: File) = object : Instrumentation.ActivityMonitor() {
        override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult? =
            if (intent.action == action) Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(Uri.fromFile(file))) else null
    }

    @Test fun profileNameAndBackupRestoreWorkThroughUi(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = HabitDatabase.getInstance(context)
        val repo = HabitRepository(db)
        // Remove only stale fixtures from an interrupted earlier run of this test.
        db.habitDao().allHabits().filter { it.name in listOf("Habit uji UI", "Habit uji diperbarui") }.forEach {
            db.withTransaction { db.openHelper.writableDatabase.execSQL("DELETE FROM habits WHERE id = ?", arrayOf(it.id)) }
        }
        val originalName = db.habitDao().profile()?.displayName
        val file = File(context.cacheDir, "habitquest-feature-ui-backup.json")
        var id: Long? = null
        val export = monitor(Intent.ACTION_CREATE_DOCUMENT, file)
        val restore = monitor(Intent.ACTION_OPEN_DOCUMENT, file)
        var monitoring = false
        try {
            if (originalName == null) repo.completeOnboarding("Pengujian UI")
            val habitId = repo.addHabit("Habit uji UI", "Olahraga", 3, "km", null)
            id = habitId
            repo.correctProgress(habitId, LocalDate.now(), 1)
            context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            tap("Habit uji UI, 1 dari 3 km")
            tap("Tambah catatan")
            fillFirstField("Lari santai di taman")
            tap("Simpan catatan")
            withTimeout(5_000) { while (db.habitDao().allNotes().none { it.habitId == habitId && it.body == "Lari santai di taman" }) delay(100) }
            tap("Kembali")
            tap("Progres")
            label("Progres semua habit", allowScroll = false)
            tap("Bulan")
            tap("Minggu")
            tap("Habit uji UI")
            label("Edit habit", allowScroll = false)
            tap("Kembali")
            label("Per habit")
            tap("Profil")
            tap("Pengaturan", forward = false)
            tap("Nama panggilan")
            replace(originalName ?: "Pengujian UI", "Nama uji")
            tap("Simpan nama")
            withTimeout(5_000) { while (db.habitDao().profile()?.displayName != "Nama uji") delay(100) }

            // The document contracts receive cache-file URIs, so no user files or provider accounts are touched.
            instrumentation.addMonitor(export)
            instrumentation.addMonitor(restore)
            monitoring = true
            tap("Buat backup")
            withTimeout(8_000) { while (!file.exists() || file.length() == 0L) delay(100) }
            val backup = BackupCodec.decode(file.readText())
            assertEquals("Nama uji", backup.profile?.displayName)
            assertTrue(backup.habits.any { it.id == habitId })
            assertTrue(backup.notes.any { it.habitId == habitId && it.body == "Lari santai di taman" })
            tap("Pulihkan backup")
            label("Ganti dengan backup ini?", allowScroll = false)
            tap("Batal")
            repo.editProfileName("Nama setelah backup")
            tap("Pulihkan backup")
            tap("Ganti dan pulihkan")
            label("Backup berhasil dipulihkan", allowScroll = false)
            tap("Mengerti")
            assertEquals("Nama uji", db.habitDao().profile()?.displayName)
            assertEquals(1, db.habitDao().progress(habitId, LocalDate.now().toEpochDay())?.amount)
            assertTrue(db.habitDao().allNotes().any { it.habitId == habitId && it.body == "Lari santai di taman" })
        } catch (error: Throwable) {
            println("UI failure tree: " + tree().filter { it.isVisibleToUser }.mapNotNull { it.text ?: it.contentDescription }.joinToString(" | "))
            throw error
        } finally {
            if (monitoring) { instrumentation.removeMonitor(export); instrumentation.removeMonitor(restore) }
            id?.let { key ->
                HabitReminderManager(context).cancelAll(listOf(key))
                db.withTransaction { db.openHelper.writableDatabase.execSQL("DELETE FROM habits WHERE id = ?", arrayOf(key)) }
            }
            if (originalName == null) db.withTransaction { db.openHelper.writableDatabase.execSQL("DELETE FROM user_profile WHERE id = 1 AND displayName IN ('Pengujian UI','Nama uji','Nama setelah backup')") }
            else repo.editProfileName(originalName)
            HabitReminderManager(context).reconcileAll()
            file.delete()
        }
    }

    @Test fun habitIsPlantedLoggedEditedAndArchivedThroughTheNewScreens(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = HabitDatabase.getInstance(context)
        val dao = db.habitDao()
        val repo = HabitRepository(db)
        val today = LocalDate.now().toEpochDay()
        val fixtures = listOf("Habit uji awal", "Habit uji alur")
        suspend fun removeFixtures() = dao.allHabits().filter { it.name in fixtures }.forEach { habit ->
            HabitReminderManager(context).cancelAll(listOf(habit.id))
            db.withTransaction { db.openHelper.writableDatabase.execSQL("DELETE FROM habits WHERE id = ?", arrayOf(habit.id)) }
        }
        suspend fun planted() = dao.allHabits().find { it.name == "Habit uji alur" }
        suspend fun until(condition: suspend () -> Boolean) = withTimeout(5_000) { while (!condition()) delay(100) }
        // Saving a reminder would otherwise open the system permission dialog over the app.
        if (Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        removeFixtures()
        val hadProfile = dao.profile() != null
        val hadCompletion = dao.allProgress().any { it.xpEarned > 0 }
        try {
            if (!hadProfile) repo.completeOnboarding("Pengujian UI")
            repo.addHabit("Habit uji awal", "Personal", 1, "kali", null)
            context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))

            if (db.freeDayDao().counter() == null) { tap("Tambah"); tap("Habit baru") } else tap("Tambah habit")
            label("Kategori", allowScroll = false)
            fillFirstField("Habit uji alur")
            tap("Belajar")
            tap("Jam berikutnya, 08")
            tap("Tanam habit ini")
            until { planted() != null }
            val created = checkNotNull(planted())
            assertEquals(listOf("Belajar", 3, "halaman", "08:00", 127), listOf(created.category, created.target, created.unit, created.reminderTime, created.weekdays))

            tap("Habit uji alur, 0 dari 3 halaman, pengingat 08.00")
            tap("Catat progres", forward = false)
            tap("Tambah satu")
            tap("Simpan progres")
            until { dao.progress(created.id, today)?.amount == 2 }
            tap("Selesaikan", forward = false)
            until { dao.progress(created.id, today)?.amount == 3 }
            assertEquals(20, dao.progress(created.id, today)?.xpEarned)
            // The very first completion opens a badge; the undo stays reachable above its celebration.
            if (!hadCompletion) label("Langkah awal!", allowScroll = false)
            tap("Batalkan")
            until { dao.progress(created.id, today)?.amount == 2 }
            assertEquals(0, dao.progress(created.id, today)?.xpEarned)

            tap("Edit habit")
            tap("Tambah target")
            tap("Simpan perubahan")
            until { planted()?.target == 4 }
            assertEquals("Today keeps its target", 3, dao.planAt(created.id, today)?.target)

            tap("Arsipkan habit")
            tap("Arsipkan")
            until { planted()?.archived == true }
            tap("Kembali")
            label("Rencana hari ini")
            assertEquals(2, dao.progress(created.id, today)?.amount)

            tap("Kelola", forward = false)
            label("Kelola habit", allowScroll = false)
            val archivedCount = dao.allHabits().count { it.archived }
            tap("Arsip ($archivedCount)")
            label("Habit uji alur")
        } catch (error: Throwable) {
            println("UI failure tree: " + tree().filter { it.isVisibleToUser }.mapNotNull { it.text ?: it.contentDescription }.joinToString(" | "))
            throw error
        } finally {
            removeFixtures()
            if (!hadProfile) db.withTransaction { db.openHelper.writableDatabase.execSQL("DELETE FROM user_profile WHERE id = 1 AND displayName = 'Pengujian UI'") }
            HabitReminderManager(context).reconcileAll()
        }
    }

    @Test fun freeDayCounterIsStartedRecordedHiddenAndDeletedThroughUi(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = HabitDatabase.getInstance(context)
        val habits = HabitRepository(db)
        val freeDays = FreeDayRepository(db)
        // This test starts from no counter and puts back whatever the device had.
        val existing = freeDays.snapshot()
        val hadProfile = db.habitDao().profile() != null
        suspend fun removeFixture() = db.withTransaction { db.openHelper.writableDatabase.execSQL("DELETE FROM habits WHERE name = 'Habit uji awal'") }
        suspend fun until(condition: suspend () -> Boolean) = withTimeout(5_000) { while (!condition()) delay(100) }
        try {
            freeDays.deleteAll()
            removeFixture()
            if (!hadProfile) habits.completeOnboarding("Pengujian UI")
            habits.addHabit("Habit uji awal", "Personal", 1, "kali", null)
            context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            tap("Tambah")
            tap("Hitung hari bebas")
            tap("Mulai menghitung")
            until { freeDays.snapshot() != null }
            label("Catat relapse", forward = false)
            label("Bunga pertamamu")

            val started = Instant.now().truncatedTo(ChronoUnit.MINUTES).minus(Duration.ofDays(20))
            db.withTransaction { FreeDayRepository.replace(db.freeDayDao(), StoredFreeDays(FreeDayCounter("Jaga diri", started, locked = false), emptyList())) }
            label("10 hari lagi menuju 30 hari", forward = false)
            val totalBefore = 19
            label("$totalBefore hari")

            tap("Catat relapse", forward = false)
            tap("Larut malam")
            tap("Simpan")
            until { freeDays.snapshot()?.relapses?.size == 1 }
            label("20 hari itu tetap milikmu", allowScroll = false)
            label("$totalBefore hari", allowScroll = false)
            tap("Salah catat, batalkan")
            until { freeDays.snapshot()?.relapses?.isEmpty() == true }
            tap("Catat relapse", forward = false)
            tap("Simpan")
            until { freeDays.snapshot()?.relapses?.size == 1 }
            tap("Lanjut")
            tap("Riwayat dan pola")
            label("Jarak antar relapse", allowScroll = false)
            label("Catatan relapse")
            tap("Kembali")

            tap("Privasi")
            tap("Tampilkan di Hari Ini")
            until { freeDays.snapshot()?.counter?.onToday == false }
            tap("Kembali")
            tap("Kembali")
            label("Rencana hari ini", allowScroll = false)
            assertTrue(tree().none { it.text?.toString() == "Jaga diri" })
            tap("Profil")
            tap("Jaga diri")
            tap("Privasi")
            tap("Hapus semua data penghitung")
            tap("Hapus semua")
            until { freeDays.snapshot() == null }
            assertTrue(db.habitDao().allHabits().any { it.name == "Habit uji awal" })
        } catch (error: Throwable) {
            println("UI failure tree: " + tree().filter { it.isVisibleToUser }.mapNotNull { it.text ?: it.contentDescription }.joinToString(" | "))
            throw error
        } finally {
            freeDays.deleteAll()
            if (existing != null) db.withTransaction { FreeDayRepository.replace(db.freeDayDao(), existing) }
            removeFixture()
            if (!hadProfile) db.withTransaction { db.openHelper.writableDatabase.execSQL("DELETE FROM user_profile WHERE id = 1 AND displayName = 'Pengujian UI'") }
        }
    }
}
