package com.bhuvana.drivetrack.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bhuvana.drivetrack.model.TripEntity

@Dao
interface TripDao {

    // Insert a completed trip
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity)

    // Get all trips, newest first — returns LiveData so UI updates automatically
    @Query("SELECT * FROM trips ORDER BY startTime DESC")
    fun getAllTrips(): LiveData<List<TripEntity>>

    // Get single trip by id
    @Query("SELECT * FROM trips WHERE id = :id")
    suspend fun getTripById(id: Int): TripEntity?

    // Delete a trip
    @Delete
    suspend fun deleteTrip(trip: TripEntity)

    // Total number of trips
    @Query("SELECT COUNT(*) FROM trips")
    suspend fun getTripCount(): Int
}