package com.rezekoard.habitquest.data

import androidx.room.*
import com.rezekoard.habitquest.domain.FreeDayCounter
import com.rezekoard.habitquest.domain.Relapse
import com.rezekoard.habitquest.domain.RelapseTrigger
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** At most one row; its tables have no link to habits, so either side can change without the other. */
@Entity(tableName = "free_day_counter")
data class FreeDayCounterEntity(@PrimaryKey val id: Int = 1, val alias: String, val startedAt: Long, val locked: Boolean, val onToday: Boolean, val hideCount: Boolean, val inBackup: Boolean)

@Entity(tableName = "relapses")
data class RelapseEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val at: Long, val triggers: String, val note: String)

@Dao
interface FreeDayDao {
    @Query("SELECT * FROM free_day_counter WHERE id = 1") fun observeCounter(): Flow<FreeDayCounterEntity?>
    @Query("SELECT * FROM relapses ORDER BY at, id") fun observeRelapses(): Flow<List<RelapseEntity>>
    @Query("SELECT * FROM free_day_counter WHERE id = 1") suspend fun counter(): FreeDayCounterEntity?
    @Query("SELECT * FROM relapses ORDER BY at, id") suspend fun relapses(): List<RelapseEntity>
    @Query("SELECT * FROM relapses WHERE id = :id") suspend fun relapse(id: Long): RelapseEntity?
    @Insert suspend fun insertCounter(counter: FreeDayCounterEntity)
    @Update suspend fun updateCounter(counter: FreeDayCounterEntity)
    @Insert suspend fun insertRelapse(relapse: RelapseEntity): Long
    @Insert suspend fun insertRelapses(relapses: List<RelapseEntity>)
    @Update suspend fun updateRelapse(relapse: RelapseEntity)
    @Query("DELETE FROM relapses WHERE id = :id") suspend fun deleteRelapse(id: Long)
    @Query("DELETE FROM relapses") suspend fun deleteRelapses()
    @Query("DELETE FROM free_day_counter") suspend fun deleteCounter()
}

data class StoredFreeDays(val counter: FreeDayCounter, val relapses: List<Relapse>)

private fun FreeDayCounterEntity.toDomain() = FreeDayCounter(alias, Instant.ofEpochMilli(startedAt), locked, onToday, hideCount, inBackup)
private fun FreeDayCounter.toEntity() = FreeDayCounterEntity(1, alias, startedAt.toEpochMilli(), locked, onToday, hideCount, inBackup)
private fun RelapseEntity.toDomain() = Relapse(id, Instant.ofEpochMilli(at), triggers.split(',').mapNotNull { name -> RelapseTrigger.entries.find { it.name == name } }.toSet(), note)
private fun Relapse.toEntity() = RelapseEntity(id, at.toEpochMilli(), triggers.sorted().joinToString(",") { it.name }, note)

class FreeDayRepository(private val database: HabitDatabase, private val now: () -> Instant = Instant::now) {
    private val dao = database.freeDayDao()

    fun observe(): Flow<StoredFreeDays?> = combine(dao.observeCounter(), dao.observeRelapses()) { counter, relapses ->
        counter?.let { StoredFreeDays(it.toDomain(), relapses.map(RelapseEntity::toDomain)) }
    }

    suspend fun snapshot(): StoredFreeDays? = database.withTransaction { dao.counter()?.let { StoredFreeDays(it.toDomain(), dao.relapses().map(RelapseEntity::toDomain)) } }

    suspend fun start(alias: String, startedAt: Instant, locked: Boolean, onToday: Boolean) = database.withTransaction {
        check(dao.counter() == null) { "Penghitung sudah ada." }
        // Times are chosen by the minute, so a relapse in the starting minute must not fall before the start.
        val start = startedAt.truncatedTo(ChronoUnit.MINUTES)
        require(start <= now()) { "Waktu mulai belum tiba." }
        dao.insertCounter(FreeDayCounter(cleanAlias(alias), start, locked, onToday).toEntity())
    }

    suspend fun update(change: (FreeDayCounter) -> FreeDayCounter) = database.withTransaction {
        val current = checkNotNull(dao.counter()).toDomain()
        val next = change(current)
        dao.updateCounter(next.copy(alias = cleanAlias(next.alias), startedAt = current.startedAt).toEntity())
    }

    /** Adds a relapse when [id] is null, otherwise replaces that one. Returns its id. */
    suspend fun saveRelapse(id: Long?, at: Instant, triggers: Set<RelapseTrigger>, note: String): Long = database.withTransaction {
        val counter = checkNotNull(dao.counter()) { "Penghitung belum dibuat." }.toDomain()
        val time = at.truncatedTo(ChronoUnit.MINUTES)
        require(time <= now() && time >= counter.startedAt) { "Waktu relapse tidak valid." }
        require(note.length <= NOTE_MAX)
        val entity = Relapse(id ?: 0, time, triggers, note.trim()).toEntity()
        if (id == null) dao.insertRelapse(entity)
        else { checkNotNull(dao.relapse(id)) { "Catatan tidak ditemukan." }; dao.updateRelapse(entity); id }
    }

    suspend fun deleteRelapse(id: Long) = dao.deleteRelapse(id)

    suspend fun deleteAll() = database.withTransaction { dao.deleteRelapses(); dao.deleteCounter() }

    private fun cleanAlias(alias: String): String = alias.trim().replace(Regex("\\s+"), " ").also { require(it.isNotBlank() && it.length <= ALIAS_MAX) }

    companion object {
        const val ALIAS_MAX = 30
        const val NOTE_MAX = 2_000

        /** Runs inside the caller's restore transaction. */
        internal suspend fun replace(dao: FreeDayDao, data: StoredFreeDays) {
            dao.deleteRelapses()
            dao.deleteCounter()
            dao.insertCounter(data.counter.toEntity())
            dao.insertRelapses(data.relapses.map { it.copy(id = 0).toEntity() })
        }
    }
}
