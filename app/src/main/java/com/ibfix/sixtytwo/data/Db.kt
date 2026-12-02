package com.ibfix.sixtytwo.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Index
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "shifts", indices = [Index("date")])
data class ShiftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** yyyy-MM-dd */
    val date: String,
    val start: Long,
    val end: Long?,
)

@Entity(tableName = "day_types")
data class DayTypeEntity(
    @PrimaryKey val date: String,
    val type: String,
)

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts ORDER BY start")
    fun observeAll(): Flow<List<ShiftEntity>>

    @Query("SELECT * FROM shifts ORDER BY start")
    suspend fun all(): List<ShiftEntity>

    @Query("SELECT * FROM shifts WHERE `end` IS NULL ORDER BY start DESC")
    suspend fun open(): List<ShiftEntity>

    @Query("SELECT * FROM shifts WHERE date = :date ORDER BY start")
    suspend fun forDate(date: String): List<ShiftEntity>

    @Query("SELECT * FROM shifts WHERE id = :id")
    suspend fun byId(id: Long): ShiftEntity?

    @Insert
    suspend fun insert(s: ShiftEntity): Long

    @Insert
    suspend fun insertAll(s: List<ShiftEntity>)

    @Query("UPDATE shifts SET start = :start, `end` = :end, date = :date WHERE id = :id")
    suspend fun update(id: Long, date: String, start: Long, end: Long?)

    @Query("DELETE FROM shifts WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM shifts WHERE date = :date")
    suspend fun deleteDate(date: String)

    @Query("DELETE FROM shifts")
    suspend fun deleteAll()
}

@Dao
interface DayTypeDao {
    @Query("SELECT * FROM day_types")
    fun observeAll(): Flow<List<DayTypeEntity>>

    @Query("SELECT * FROM day_types")
    suspend fun all(): List<DayTypeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(e: DayTypeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putAll(e: List<DayTypeEntity>)

    @Query("DELETE FROM day_types WHERE date = :date")
    suspend fun delete(date: String)

    @Query("DELETE FROM day_types")
    suspend fun deleteAll()
}

@Database(entities = [ShiftEntity::class, DayTypeEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shifts(): ShiftDao
    abstract fun dayTypes(): DayTypeDao

    @Transaction
    open suspend fun replaceAll(shifts: List<ShiftEntity>, days: List<DayTypeEntity>) {
        shifts().deleteAll()
        dayTypes().deleteAll()
        shifts().insertAll(shifts)
        dayTypes().putAll(days)
    }

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "sixtytwo.db")
                .build().also { instance = it }
        }
    }
}
