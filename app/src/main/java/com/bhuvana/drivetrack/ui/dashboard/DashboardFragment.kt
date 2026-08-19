package com.bhuvana.drivetrack.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bhuvana.drivetrack.R
import com.bhuvana.drivetrack.database.MockTripDao
import com.bhuvana.drivetrack.repository.CarRepository
import com.bhuvana.drivetrack.viewmodel.DashboardViewModel
import com.bhuvana.drivetrack.viewmodel.DashboardViewModelFactory

/**
 * DashboardFragment shows live car data — the main screen of the app.
 *
 * It observes LiveData from DashboardViewModel and updates the UI.
 * The Fragment never touches data directly — that's the MVVM pattern.
 *
 * Layout file: res/layout/fragment_dashboard.xml
 * (You will create this XML file separately — see the guide)
 */
class DashboardFragment : Fragment() {

    private lateinit var viewModel: DashboardViewModel

    // UI references — matched to your XML layout IDs
    private lateinit var tvSpeed: TextView
    private lateinit var tvRpm: TextView
    private lateinit var tvEngineTemp: TextView
    private lateinit var tvFuelLevel: TextView
    private lateinit var tvThrottle: TextView
    private lateinit var ivOverheatWarning: ImageView
    private lateinit var ivFuelWarning: ImageView
    private lateinit var btnStartTrip: Button
    private lateinit var tvTripDistance: TextView
    private lateinit var tvTripMaxSpeed: TextView
    private lateinit var tvTripDuration: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViews(view)
        setupViewModel()
        setupClickListeners()
    }

    private fun setupViews(view: View) {
        tvSpeed = view.findViewById(R.id.tvSpeed)
        tvRpm = view.findViewById(R.id.tvRpm)
        tvEngineTemp = view.findViewById(R.id.tvEngineTemp)
        tvFuelLevel = view.findViewById(R.id.tvFuelLevel)
        tvThrottle = view.findViewById(R.id.tvThrottle)
        ivOverheatWarning = view.findViewById(R.id.ivOverheatWarning)
        ivFuelWarning = view.findViewById(R.id.ivFuelWarning)
        btnStartTrip = view.findViewById(R.id.btnStartTrip)
        tvTripDistance = view.findViewById(R.id.tvTripDistance)
        tvTripMaxSpeed = view.findViewById(R.id.tvTripMaxSpeed)
        tvTripDuration = view.findViewById(R.id.tvTripDuration)
    }

    private fun setupViewModel() {
        // Use MockTripDao instead of Room database to avoid kapt compilation issues
        val tripDao = MockTripDao()
        val repository = CarRepository(tripDao)
        val factory = DashboardViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[DashboardViewModel::class.java]

        // ...existing code...
        viewModel.carData.observe(viewLifecycleOwner) { data ->
            tvSpeed.text = "${data.speedKmh}"
            tvRpm.text = "${data.rpm} RPM"
            tvEngineTemp.text = "${data.engineTempC}°C"
            tvFuelLevel.text = "${data.fuelLevelPercent}%"
            tvThrottle.text = "${data.throttlePercent}%"

            // Show/hide warning icons
            ivOverheatWarning.visibility =
                if (data.isEngineOverheating) View.VISIBLE else View.GONE
            ivFuelWarning.visibility =
                if (data.isFuelLow) View.VISIBLE else View.GONE

            // Change speed text color red when very fast
            tvSpeed.setTextColor(
                if (data.speedKmh > 130)
                    ContextCompat.getColor(requireContext(), R.color.warning_red)
                else
                    ContextCompat.getColor(requireContext(), R.color.speed_normal)
            )
        }

        // Trip state
        viewModel.isTripActive.observe(viewLifecycleOwner) { isActive ->
            btnStartTrip.text = if (isActive) "End Trip" else "Start Trip"
            btnStartTrip.backgroundTintList = ContextCompat.getColorStateList(
                requireContext(),
                if (isActive) R.color.warning_red else R.color.trip_green
            )
        }

        // Trip stats
        viewModel.tripDistanceKm.observe(viewLifecycleOwner) { distance ->
            tvTripDistance.text = "%.1f km".format(distance)
        }

        viewModel.tripMaxSpeed.observe(viewLifecycleOwner) { maxSpeed ->
            tvTripMaxSpeed.text = "$maxSpeed km/h"
        }

        viewModel.tripDurationSeconds.observe(viewLifecycleOwner) { seconds ->
            val mins = seconds / 60
            val secs = seconds % 60
            tvTripDuration.text = "%02d:%02d".format(mins, secs)
        }
    }

    private fun setupClickListeners() {
        btnStartTrip.setOnClickListener {
            if (viewModel.isTripActive.value == true) {
                viewModel.endTrip()
            } else {
                viewModel.startTrip()
            }
        }
    }
}
