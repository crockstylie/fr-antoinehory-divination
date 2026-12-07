package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.data.database.dao.UserProfileDao
import fr.antoinehory.divination.data.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-backed implementation of [UserProfileRepository].
 */
@Singleton
class UserProfileRepositoryImpl @Inject constructor(
    private val userProfileDao: UserProfileDao
) : UserProfileRepository {

    override fun getAllProfiles(): Flow<List<UserProfileEntity>> =
        userProfileDao.getAllProfiles()

    override suspend fun getProfileById(id: Long): UserProfileEntity? =
        userProfileDao.getProfileById(id)

    override suspend fun saveProfile(profile: UserProfileEntity): Long {
        if (profile.isPrimary) {
            userProfileDao.clearPrimaryFlags()
        }
        return if (profile.id == 0L) {
            userProfileDao.insertProfile(profile)
        } else {
            userProfileDao.updateProfile(profile)
            profile.id
        }
    }

    override suspend fun deleteProfile(id: Long) {
        userProfileDao.deleteProfileById(id)
    }

    override suspend fun setPrimaryProfile(id: Long) {
        userProfileDao.setPrimaryProfile(id)
    }

    override suspend fun deleteAllProfiles() {
        userProfileDao.deleteAllProfiles()
    }
}
