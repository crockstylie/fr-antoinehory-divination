package fr.antoinehory.divination.data.repository

import fr.antoinehory.divination.domain.divination.astrology.OfflineCity

/**
 * Repository for searching the offline city gazetteer (`assets/cities_offline.bin`).
 */
interface OfflineCityRepository {
    suspend fun searchCities(query: String, limit: Int = 25): List<OfflineCity>
    suspend fun getAllCities(): List<OfflineCity>
}
