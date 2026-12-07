package fr.antoinehory.divination.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Local birth profile shared between Astrology (Lot D5) and Numerology (Lot D6).
 * Stored 100% offline in Room (`user_profiles` table, v5).
 */
@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val displayName: String,
    val fullBirthName: String = "",
    val birthDateIso: String,
    val birthTimeIso: String? = null,
    val cityName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timeZoneId: String = "UTC",
    val isPrimary: Boolean = false,
    val createdAt: Date = Date()
)
