package fr.antoinehory.divination.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import fr.antoinehory.divination.data.repository.BackupRepository
import fr.antoinehory.divination.data.repository.DivinationReadingRepository
import fr.antoinehory.divination.data.repository.DivinationReadingRepositoryImpl
import fr.antoinehory.divination.data.repository.LaunchLogRepository
import fr.antoinehory.divination.data.repository.LaunchLogRepositoryImpl
import fr.antoinehory.divination.data.repository.LocalBackupRepositoryImpl
import fr.antoinehory.divination.data.repository.OfflineCityRepository
import fr.antoinehory.divination.data.repository.OfflineCityRepositoryImpl
import fr.antoinehory.divination.data.repository.UserPreferencesRepository
import fr.antoinehory.divination.data.repository.UserPreferencesRepositoryImpl
import fr.antoinehory.divination.data.repository.UserProfileRepository
import fr.antoinehory.divination.data.repository.UserProfileRepositoryImpl
import fr.antoinehory.divination.data.audio.AndroidChillAudioEngine
import fr.antoinehory.divination.data.sensors.SensorEntropyCollector
import fr.antoinehory.divination.domain.audio.ChillAudioPlayer
import fr.antoinehory.divination.domain.entropy.EntropyCollector
import fr.antoinehory.divination.ui.common.AndroidStringProvider
import fr.antoinehory.divination.ui.common.StringProvider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLaunchLogRepository(
        launchLogRepositoryImpl: LaunchLogRepositoryImpl
    ): LaunchLogRepository

    @Binds
    @Singleton
    abstract fun bindDivinationReadingRepository(
        divinationReadingRepositoryImpl: DivinationReadingRepositoryImpl
    ): DivinationReadingRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        userPreferencesRepositoryImpl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(
        userProfileRepositoryImpl: UserProfileRepositoryImpl
    ): UserProfileRepository

    @Binds
    @Singleton
    abstract fun bindOfflineCityRepository(
        offlineCityRepositoryImpl: OfflineCityRepositoryImpl
    ): OfflineCityRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(
        localBackupRepositoryImpl: LocalBackupRepositoryImpl
    ): BackupRepository

    @Binds
    @Singleton
    abstract fun bindStringProvider(
        androidStringProvider: AndroidStringProvider
    ): StringProvider

    @Binds
    @Singleton
    abstract fun bindEntropyCollector(
        sensorEntropyCollector: SensorEntropyCollector
    ): EntropyCollector

    @Binds
    @Singleton
    abstract fun bindChillAudioPlayer(
        androidChillAudioEngine: AndroidChillAudioEngine
    ): ChillAudioPlayer
}
