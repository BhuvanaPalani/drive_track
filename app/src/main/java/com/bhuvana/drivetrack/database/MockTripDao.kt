package com.bhuvana.drivetrack.database

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.bhuvana.drivetrack.model.TripEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-memory trip data store to replace Room database
 * This stores trip history in memory so it persists during app runtime
 */
object TripDataStore {
    private val _allTrips = MutableLiveData<List<TripEntity>>(emptyList())
    val allTrips: LiveData<List<TripEntity>> = _allTrips

    suspend fun insertTrip(trip: TripEntity) = withContext(Dispatchers.Default) {
        val currentTrips = _allTrips.value?.toMutableList() ?: mutableListOf()
        currentTrips.add(trip)
        _allTrips.postValue(currentTrips)
    }

    suspend fun getAllTrips(): List<TripEntity> {
        return _allTrips.value ?: emptyList()
    }

    suspend fun getTripById(id: Int): TripEntity? = withContext(Dispatchers.Default) {
        _allTrips.value?.find { it.id == id }
    }

    suspend fun deleteTrip(trip: TripEntity) = withContext(Dispatchers.Default) {
        val currentTrips = _allTrips.value?.toMutableList() ?: mutableListOf()
        currentTrips.remove(trip)
        _allTrips.postValue(currentTrips)
    }

    suspend fun getTripCount(): Int {
        return _allTrips.value?.size ?: 0
    }
}

/**
 * Mock TripDao implementation using in-memory storage
 */
class MockTripDao : TripDao {
    override suspend fun insertTrip(trip: TripEntity) {
        TripDataStore.insertTrip(trip)
    }

    override fun getAllTrips(): LiveData<List<TripEntity>> {
        return TripDataStore.allTrips
    }

    override suspend fun getTripById(id: Int): TripEntity? {
        return TripDataStore.getTripById(id)
    }

    override suspend fun deleteTrip(trip: TripEntity) {
        TripDataStore.deleteTrip(trip)
    }

    override suspend fun getTripCount(): Int {
        return TripDataStore.getTripCount()
    }
}

