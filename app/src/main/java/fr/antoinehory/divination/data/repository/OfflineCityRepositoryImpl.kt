package fr.antoinehory.divination.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.antoinehory.divination.di.AppDispatchers
import fr.antoinehory.divination.domain.divination.astrology.CityGazetteerParser
import fr.antoinehory.divination.domain.divination.astrology.OfflineCity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Asset-backed offline city repository reading `assets/cities_offline.bin` on IO dispatcher.
 */
@Singleton
class OfflineCityRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val dispatchers: AppDispatchers
) : OfflineCityRepository {

    private val loadMutex = Mutex()
    @Volatile
    private var cachedCities: List<OfflineCity>? = null

    override suspend fun getAllCities(): List<OfflineCity> {
        cachedCities?.let { return it }
        return loadMutex.withLock {
            cachedCities?.let { return@withLock it }
            withContext(dispatchers.io) {
                val loaded = runCatching {
                    context.assets.open(ASSET_FILE_NAME).use { stream ->
                        CityGazetteerParser.parse(stream)
                    }
                }.getOrDefault(emptyList())
                cachedCities = loaded
                loaded
            }
        }
    }

    override suspend fun searchCities(query: String, limit: Int): List<OfflineCity> {
        if (query.isBlank()) return emptyList()
        val all = getAllCities()
        return withContext(dispatchers.default) {
            CityGazetteerParser.search(all, query, limit)
        }
    }

    companion object {
        private const val ASSET_FILE_NAME = "cities_offline.bin"
    }
}
