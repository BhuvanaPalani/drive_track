package com.bhuvana.drivetrack.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A completed driving trip saved to Room database.
 * Each time the user presses "Start Trip" and "End Trip",
 * one TripEntity is created and saved.
 */
@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val startTime: Long,            // Unix timestamp ms
    val endTime: Long,              // Unix timestamp ms
    val distanceKm: Float,          // Total distance driven
    val avgSpeedKmh: Int,           // Average speed during trip
    val maxSpeedKmh: Int,           // Top speed reached
    val fuelUsedLiters: Float,      // Estimated fuel consumption
    val avgEngineTemp: Int          // Average engine temperature
) {
    // Computed duration in minutes — used in TripHistoryFragment
    val durationMinutes: Int
        get() = ((endTime - startTime) / 1000 / 60).toInt()
}