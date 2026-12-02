package com.ibfix.sixtytwo.data

import android.content.Context
import com.ibfix.sixtytwo.domain.AppSettings
import com.ibfix.sixtytwo.domain.Backup
import com.ibfix.sixtytwo.domain.DayType
import com.ibfix.sixtytwo.domain.Shift
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** כל הפעולות על הנתונים. משמש את האפליקציה, את ההתראות ואת הווידג'ט. */
class Repo private constructor(context: Context) {
    private val app = context.applicationContext
    private val db = AppDatabase.get(app)
    val settings = SettingsStore.get(app)

    val shifts: Flow<List<Shift>> = db.shifts().observeAll().map { l -> l.map { it.toShift() } }
    val marks: Flow<Map<LocalDate, DayType>> = db.dayTypes().observeAll().map { l ->
        l.associate { LocalDate.parse(it.date) to DayType.parse(it.type) }
    }

    suspend fun allShifts(): List<Shift> = db.shifts().all().map { it.toShift() }
    suspend fun allMarks(): Map<LocalDate, DayType> =
        db.dayTypes().all().associate { LocalDate.parse(it.date) to DayType.parse(it.type) }

    sealed interface InResult {
        data class Opened(val id: Long) : InResult
        data object AlreadyOpen : InResult
        data class Forgotten(val shift: Shift) : InResult
        data object NeedsConfirm : InResult
    }

    /** כניסה. confirmedExtra=true מאשר משמרת נוספת באותו יום. */
    suspend fun clockIn(now: Long, confirmedExtra: Boolean): InResult {
        val zone = ZoneId.systemDefault()
        val today = date(now, zone)
        val open = db.shifts().open().map { it.toShift() }
        open.firstOrNull { it.date.isBefore(today) }?.let { return InResult.Forgotten(it) }
        if (open.isNotEmpty()) return InResult.AlreadyOpen
        if (!confirmedExtra && db.shifts().forDate(today.toString()).isNotEmpty()) return InResult.NeedsConfirm
        val id = db.shifts().insert(ShiftEntity(date = today.toString(), start = now, end = null))
        return InResult.Opened(id)
    }

    /** יציאה. מחזיר את המשמרת שנסגרה, או null אם לא הייתה פתוחה. */
    suspend fun clockOut(now: Long): Shift? {
        val today = date(now, ZoneId.systemDefault())
        val open = db.shifts().open().firstOrNull { LocalDate.parse(it.date) == today } ?: return null
        val end = maxOf(now, open.start)
        db.shifts().update(open.id, open.date, open.start, end)
        return open.toShift().copy(end = end)
    }

    suspend fun reopen(id: Long) {
        val s = db.shifts().byId(id) ?: return
        db.shifts().update(s.id, s.date, s.start, null)
    }

    suspend fun deleteShift(id: Long) = db.shifts().delete(id)

    suspend fun updateShift(id: Long, start: Long, end: Long?) {
        val s = db.shifts().byId(id) ?: return
        db.shifts().update(id, s.date, start, end)
    }

    suspend fun addShift(date: LocalDate, start: Long, end: Long?): Long =
        db.shifts().insert(ShiftEntity(date = date.toString(), start = start, end = end))

    suspend fun setDayType(date: LocalDate, type: DayType) {
        if (type == DayType.WORK) db.dayTypes().delete(date.toString())
        else db.dayTypes().put(DayTypeEntity(date.toString(), type.name))
    }

    suspend fun deleteDay(date: LocalDate) {
        db.shifts().deleteDate(date.toString())
        db.dayTypes().delete(date.toString())
    }

    suspend fun exportJson(now: Long): String = Backup.encode(settings.current, allShifts(), allMarks(), now)

    suspend fun restore(r: Backup.Restored) {
        db.replaceAll(
            r.shifts.map { ShiftEntity(date = it.date.toString(), start = it.start, end = it.end) },
            r.marks.filter { it.value != DayType.WORK }.map { DayTypeEntity(it.key.toString(), it.value.name) },
        )
        settings.update(r.settings)
    }

    fun updateSettings(f: (AppSettings) -> AppSettings) = settings.update(f)

    companion object {
        @Volatile private var instance: Repo? = null
        fun get(context: Context): Repo = instance ?: synchronized(this) {
            instance ?: Repo(context).also { instance = it }
        }

        fun date(millis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
            Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    }
}

fun ShiftEntity.toShift() = Shift(id, LocalDate.parse(date), start, end)
