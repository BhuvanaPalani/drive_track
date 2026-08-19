package com.bhuvana.drivetrack.simulator

import com.bhuvana.drivetrack.model.CarData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * OBDSimulator generates realistic car sensor data every second.
 *
 * In a real OBD-II app, this class would be replaced by a
 * BluetoothOBDAdapter that connects to a physical ELM327 dongle
 * plugged into the car's OBD-II port (under the dashboard).
 *
 * The data it produces is identical in structure — so swapping
 * real data in later requires no changes to ViewModel or UI.
 *
 * How it simulates realistically:
 * - Speed ramps up and down smoothly (not random jumps)
 * - Engine warms up slowly from cold start (like a real engine)
 * - Fuel decreases gradually over time
 * - RPM is tied to speed (higher speed = higher RPM)
 */
class OBDSimulator {

    // Internal state — persists between each emission
    private var currentSpeed = 0
    private var targetSpeed = 0
    private var engineTemp = 20      // Starts cold (ambient temp)
    private var fuelLevel = 85       // Start at 85% full
    private var throttle = 0
    private var tick = 0             // Counts seconds since start

    // How often we change the target speed (simulates acceleration/deceleration)
    private var speedChangeCountdown = 0

    /**
     * Returns a Flow of CarData emitted every [intervalMs] milliseconds.
     * Collect this in your ViewModel using viewModelScope.
     *
     * Usage in ViewModel:
     *   simulator.dataFlow().collect { carData ->
     *       _carData.postValue(carData)
     *   }
     */
    fun dataFlow(intervalMs: Long = 1000L): Flow<CarData> = flow {
        while (true) {
            tick++
            emit(nextReading())
            delay(intervalMs)
        }
    }

    private fun nextReading(): CarData {
        updateSpeed()
        updateEngineTemp()
        updateFuel()
        updateThrottle()

        // RPM is proportional to speed + some engine noise
        val rpm = calculateRpm()

        return CarData(
            speedKmh = currentSpeed,
            rpm = rpm,
            engineTempC = engineTemp,
            fuelLevelPercent = fuelLevel,
            throttlePercent = throttle
        )
    }

    private fun updateSpeed() {
        // Every 8–15 seconds, pick a new target speed
        if (speedChangeCountdown <= 0) {
            targetSpeed = when (Random.nextInt(5)) {
                0 -> 0                           // stopped at light
                1 -> Random.nextInt(30, 60)      // city driving
                2 -> Random.nextInt(60, 90)      // suburban
                3 -> Random.nextInt(90, 130)     // highway
                else -> Random.nextInt(10, 40)   // slow street
            }
            speedChangeCountdown = Random.nextInt(8, 15)
        }
        speedChangeCountdown--

        // Smoothly move toward target (max 8 km/h change per second)
        when {
            currentSpeed < targetSpeed -> currentSpeed = min(currentSpeed + Random.nextInt(3, 8), targetSpeed)
            currentSpeed > targetSpeed -> currentSpeed = max(currentSpeed - Random.nextInt(3, 10), targetSpeed)
        }
        currentSpeed = currentSpeed.coerceIn(0, 220)
    }

    private fun updateEngineTemp() {
        // Engine warms up from cold (20°C) to normal (88–92°C) over ~5 minutes
        val targetTemp = if (currentSpeed > 0) 90 else 85
        engineTemp = when {
            engineTemp < targetTemp -> min(engineTemp + Random.nextInt(0, 3), targetTemp)
            engineTemp > targetTemp + 5 -> engineTemp - 1  // slight cooling
            else -> engineTemp + Random.nextInt(-1, 2)     // small fluctuation
        }
        // Occasionally simulate a warm engine spike (e.g. sitting in traffic)
        if (currentSpeed < 10 && engineTemp > 85 && Random.nextInt(20) == 0) {
            engineTemp += Random.nextInt(1, 4)
        }
        engineTemp = engineTemp.coerceIn(20, 115)
    }

    private fun updateFuel() {
        // Fuel decreases based on speed — faster driving uses more fuel
        // Average car: ~8L/100km. At 100km/h that's ~0.0022% per second
        val consumption = when {
            currentSpeed == 0 -> 0.001f    // idle
            currentSpeed < 60 -> 0.003f    // city
            currentSpeed < 100 -> 0.004f   // suburban
            else -> 0.006f                 // highway (more consumption)
        }
        fuelLevel = (fuelLevel - consumption).toInt().coerceIn(0, 100)
    }

    private fun updateThrottle() {
        // Throttle is high when accelerating, low when cruising or braking
        throttle = when {
            currentSpeed < targetSpeed -> Random.nextInt(40, 80)   // accelerating
            currentSpeed > targetSpeed -> Random.nextInt(0, 10)    // braking/coasting
            else -> Random.nextInt(10, 30)                         // cruising
        }
    }

    private fun calculateRpm(): Int {
        // Real RPM depends on gear + speed. Simplified formula:
        // Idle: ~800 RPM, scales with speed up to ~4500 at 130km/h
        val baseRpm = if (currentSpeed == 0) 800 else {
            800 + (currentSpeed * 28)
        }
        // Add engine noise
        val noise = Random.nextInt(-150, 150)
        return (baseRpm + noise).coerceIn(600, 7000)
    }

    fun reset() {
        currentSpeed = 0
        targetSpeed = 0
        engineTemp = 20
        fuelLevel = 85
        throttle = 0
        tick = 0
        speedChangeCountdown = 0
    }
}
