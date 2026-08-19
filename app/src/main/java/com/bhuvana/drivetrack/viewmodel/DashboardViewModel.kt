package com.bhuvana.drivetrack.viewmodel

import androidx.lifecycle.*
import com.bhuvana.drivetrack.model.CarData
import com.bhuvana.drivetrack.model.TripEntity
import com.bhuvana.drivetrack.repository.CarRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * DashboardViewModel manages all the logic for the live dashboard screen.
 *
 * It:
 * - Collects the OBD data flow from the repository
 * - Exposes LiveData to the UI (Fragment observes these)
 * - Tracks trip stats (max speed, avg speed, distance)
 * - Saves completed trips to Room via repository
 *
 * The Fragment (UI) never touches the repository directly.
 */
class DashboardViewModel(private val repository: CarRepository) : ViewModel() {

    // Current live car data — Fragment observes this
    private val _carData = MutableLiveData<CarData>()
    val carData: LiveData<CarData> = _carData

    // Trip state
    private val _isTripActive = MutableLiveData(false)
    val isTripActive: LiveData<Boolean> = _isTripActive

    // Trip statistics — updated live during a trip
    private val _tripMaxSpeed = MutableLiveData(0)
    val tripMaxSpeed: LiveData<Int> = _tripMaxSpeed

    private val _tripDistanceKm = MutableLiveData(0f)
    val tripDistanceKm: LiveData<Float> = _tripDistanceKm

    private val _tripDurationSeconds = MutableLiveData(0)
    val tripDurationSeconds: LiveData<Int> = _tripDurationSeconds

    // Internal trip tracking
    private var tripStartTime = 0L
    private var tripSpeedSum = 0
    private var tripReadingCount = 0
    private var tripMaxSpeedInternal = 0
    private var tripDistanceInternal = 0f
    private var tripEngineTempSum = 0
    private var dataCollectionJob: Job? = null

    init {
        startCollectingData()
    }

    private fun startCollectingData() {
        dataCollectionJob = viewModelScope.launch {
            repository.getCarDataFlow().collect { data ->
                _carData.postValue(data)

                // Update trip stats if trip is active
                if (_isTripActive.value == true) {
                    updateTripStats(data)
                }
            }
        }
    }

    private fun updateTripStats(data: CarData) {
        tripSpeedSum += data.speedKmh
        tripReadingCount++
        tripEngineTempSum += data.engineTempC

        if (data.speedKmh > tripMaxSpeedInternal) {
            tripMaxSpeedInternal = data.speedKmh
            _tripMaxSpeed.postValue(tripMaxSpeedInternal)
        }

        // Distance = speed (km/h) × time (1 second = 1/3600 hour)
        tripDistanceInternal += data.speedKmh / 3600f
        _tripDistanceKm.postValue(tripDistanceInternal)

        val duration = ((System.currentTimeMillis() - tripStartTime) / 1000).toInt()
        _tripDurationSeconds.postValue(duration)
    }

    fun startTrip() {
        tripStartTime = System.currentTimeMillis()
        tripSpeedSum = 0
        tripReadingCount = 0
        tripMaxSpeedInternal = 0
        tripDistanceInternal = 0f
        tripEngineTempSum = 0
        _tripMaxSpeed.value = 0
        _tripDistanceKm.value = 0f
        _tripDurationSeconds.value = 0
        _isTripActive.value = true
    }

    fun endTrip() {
        if (!(_isTripActive.value == true)) return
        _isTripActive.value = false

        val endTime = System.currentTimeMillis()
        val avgSpeed = if (tripReadingCount > 0) tripSpeedSum / tripReadingCount else 0
        val avgTemp = if (tripReadingCount > 0) tripEngineTempSum / tripReadingCount else 0

        // Estimate fuel used: ~8L per 100km
        val fuelUsed = tripDistanceInternal * 0.08f

        val trip = TripEntity(
            startTime = tripStartTime,
            endTime = endTime,
            distanceKm = tripDistanceInternal,
            avgSpeedKmh = avgSpeed,
            maxSpeedKmh = tripMaxSpeedInternal,
            fuelUsedLiters = fuelUsed,
            avgEngineTemp = avgTemp
        )

        viewModelScope.launch {
            repository.saveTrip(trip)
        }
    }

    override fun onCleared() {
        super.onCleared()
        dataCollectionJob?.cancel()
    }
}

// Factory needed to pass repository into ViewModel
class DashboardViewModelFactory(private val repository: CarRepository) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
