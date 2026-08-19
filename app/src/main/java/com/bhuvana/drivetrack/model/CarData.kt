package com.bhuvana.drivetrack.model

/**
 * Represents a single snapshot of live car sensor data.
 * In a real OBD-II app, these values come from the Bluetooth adapter.
 * In this project, they come from OBDSimulator.
 */
data class CarData(
    val speedKmh: Int,          // Vehicle speed (0–220 km/h)
    val rpm: Int,               // Engine RPM (0–7000)
    val engineTempC: Int,       // Engine coolant temperature (°C)
    val fuelLevelPercent: Int,  // Fuel tank level (0–100%)
    val throttlePercent: Int,   // Throttle position (0–100%)
    val timestamp: Long = System.currentTimeMillis()
) {
    // Computed warnings — used by UI to show alert icons
    val isEngineOverheating: Boolean get() = engineTempC > 100
    val isFuelLow: Boolean get() = fuelLevelPercent < 15
    val isHighRpm: Boolean get() = rpm > 5500
}