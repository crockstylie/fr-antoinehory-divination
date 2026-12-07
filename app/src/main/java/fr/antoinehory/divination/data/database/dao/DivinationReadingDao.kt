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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadings(readings: List<DivinationReadingEntity>)

    @Query("SELECT * FROM divination_readings WHERE systemType = :systemType ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentReadingsBySystem(systemType: String, limit: Int): Flow<List<DivinationReadingEntity>>

    @Query("SELECT * FROM divination_readings WHERE systemType = :systemType ORDER BY timestamp DESC")
    fun getAllReadingsBySystem(systemType: String): Flow<List<DivinationReadingEntity>>

    @Query("SELECT * FROM divination_readings ORDER BY timestamp DESC")
    fun getAllReadings(): Flow<List<DivinationReadingEntity>>

    @Query("SELECT * FROM divination_readings ORDER BY timestamp DESC, id DESC")
    suspend fun getAllReadingsOnce(): List<DivinationReadingEntity>

    @Query("SELECT * FROM divination_readings WHERE id = :id")
    suspend fun getReadingById(id: Long): DivinationReadingEntity?

    @Query("SELECT * FROM divination_readings WHERE id = :id")
    fun observeReadingById(id: Long): Flow<DivinationReadingEntity?>

    @Query(
        """
        SELECT * FROM divination_readings
        WHERE (:systemType IS NULL OR systemType = :systemType)
          AND (:favoritesOnly = 0 OR isFavorite = 1)
          AND (
              :query = ''
              OR questionText LIKE '%' || :query || '%'
              OR personalNote LIKE '%' || :query || '%'
              OR spreadId LIKE '%' || :query || '%'
              OR drawnItemsJson LIKE '%' || :query || '%'
              OR seedHex LIKE '%' || :query || '%'
              OR dominantGroup LIKE '%' || :query || '%'
          )
        ORDER BY timestamp DESC, id DESC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getReadingsPaged(
        systemType: String?,
        favoritesOnly: Boolean,
        query: String,
        limit: Int,
        offset: Int
    ): List<DivinationReadingEntity>

    @Query(
        """
        SELECT COUNT(*) FROM divination_readings
        WHERE (:systemType IS NULL OR systemType = :systemType)
          AND (:favoritesOnly = 0 OR isFavorite = 1)
          AND (
              :query = ''
              OR questionText LIKE '%' || :query || '%'
              OR personalNote LIKE '%' || :query || '%'
              OR spreadId LIKE '%' || :query || '%'
              OR drawnItemsJson LIKE '%' || :query || '%'
              OR seedHex LIKE '%' || :query || '%'
              OR dominantGroup LIKE '%' || :query || '%'
          )
        """
    )
    fun observeReadingsCount(
        systemType: String?,
        favoritesOnly: Boolean,
        query: String
    ): Flow<Int>

    @Query("UPDATE divination_readings SET questionText = :questionText, personalNote = :personalNote WHERE id = :id")
    suspend fun updateQuestionAndNote(id: Long, questionText: String, personalNote: String)

    @Query("UPDATE divination_readings SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM divination_readings WHERE id = :id")
    suspend fun deleteReadingById(id: Long)

    @Query("DELETE FROM divination_readings WHERE systemType = :systemType")
    suspend fun deleteReadingsBySystem(systemType: String)

    @Query("DELETE FROM divination_readings")
    suspend fun deleteAllReadings()
}
