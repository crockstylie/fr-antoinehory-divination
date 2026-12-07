package fr.antoinehory.divination.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for local birth profiles (`user_profiles`).
 */
@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profiles ORDER BY isPrimary DESC, displayName ASC, id ASC")
    fun getAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles ORDER BY isPrimary DESC, displayName ASC, id ASC")
    suspend fun getAllProfilesOnce(): List<UserProfileEntity>

    @Query("SELECT * FROM user_profiles WHERE id = :id")
    suspend fun getProfileById(id: Long): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<UserProfileEntity>)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    @Query("DELETE FROM user_profiles")
    suspend fun deleteAllProfiles()

    @Query("UPDATE user_profiles SET isPrimary = 0")
    suspend fun clearPrimaryFlags()

    @Query("UPDATE user_profiles SET isPrimary = 1 WHERE id = :id")
    suspend fun markPrimaryById(id: Long)

    @Transaction
    suspend fun setPrimaryProfile(id: Long) {
        clearPrimaryFlags()
        markPrimaryById(id)
    }
}
