package com.bhuvana.drivetrack.repository

import androidx.lifecycle.LiveData
import com.bhuvana.drivetrack.database.TripDao
import com.bhuvana.drivetrack.model.CarData
import com.bhuvana.drivetrack.model.TripEntity
import com.bhuvana.drivetrack.simulator.OBDSimulator
import kotlinx.coroutines.flow.Flow

/**
 * Repository is the single source of truth for all data.
 * The ViewModel only talks to the Repository — never directly
 * to the simulator or database. This is the MVVM pattern.
 *
 * Later, when you add real Bluetooth OBD support,
 * you only change this file — ViewModel and UI stay the same.
 */
class CarRepository(private val tripDao: TripDao) {

    private val simulator = OBDSimulator()

    // Live car data stream from simulator
    // ViewModel collects this flow
    fun getCarDataFlow(): Flow<CarData> = simulator.dataFlow()

    fun resetSimulator() = simulator.reset()

    // Trip history from Room database
    val allTrips: LiveData<List<TripEntity>> = tripDao.getAllTrips()

    suspend fun saveTrip(trip: TripEntity) {
        tripDao.insertTrip(trip)
    }

    suspend fun deleteTrip(trip: TripEntity) {
        tripDao.deleteTrip(trip)
    }
}
