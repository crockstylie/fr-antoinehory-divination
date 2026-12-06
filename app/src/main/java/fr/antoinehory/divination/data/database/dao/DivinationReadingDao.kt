package fr.antoinehory.divination.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.antoinehory.divination.data.database.entity.DivinationReadingEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for [DivinationReadingEntity] rows in `divination_readings`.
 */
@Dao
interface DivinationReadingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: DivinationReadingEntity): Long

    @Query("SELECT * FROM divination_readings WHERE systemType = :systemType ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentReadingsBySystem(systemType: String, limit: Int): Flow<List<DivinationReadingEntity>>

    @Query("SELECT * FROM divination_readings WHERE systemType = :systemType ORDER BY timestamp DESC")
    fun getAllReadingsBySystem(systemType: String): Flow<List<DivinationReadingEntity>>

    @Query("SELECT * FROM divination_readings ORDER BY timestamp DESC")
    fun getAllReadings(): Flow<List<DivinationReadingEntity>>

    @Query("SELECT * FROM divination_readings WHERE id = :id")
    suspend fun getReadingById(id: Long): DivinationReadingEntity?

    @Query("DELETE FROM divination_readings WHERE systemType = :systemType")
    suspend fun deleteReadingsBySystem(systemType: String)

    @Query("DELETE FROM divination_readings")
    suspend fun deleteAllReadings()
}
