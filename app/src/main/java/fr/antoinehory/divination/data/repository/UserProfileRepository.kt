package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for local birth profiles shared across Astrology and Numerology.
 */
interface UserProfileRepository {
    fun getAllProfiles(): Flow<List<UserProfileEntity>>
    suspend fun getProfileById(id: Long): UserProfileEntity?
    suspend fun saveProfile(profile: UserProfileEntity): Long
    suspend fun deleteProfile(id: Long)
    suspend fun setPrimaryProfile(id: Long)
    suspend fun deleteAllProfiles()
}
