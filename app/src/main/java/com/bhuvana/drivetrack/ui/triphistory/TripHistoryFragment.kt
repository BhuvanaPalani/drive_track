package com.bhuvana.drivetrack.ui.triphistory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bhuvana.drivetrack.R
import com.bhuvana.drivetrack.database.TripDataStore
import com.bhuvana.drivetrack.model.TripEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * TripHistoryFragment displays all completed trips
 */
class TripHistoryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateText: TextView
    private lateinit var adapter: TripAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_trip_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewTrips)
        emptyStateText = view.findViewById(R.id.tvEmptyState)

        adapter = TripAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Observe trip data
        TripDataStore.allTrips.observe(viewLifecycleOwner) { trips ->
            if (trips.isEmpty()) {
                emptyStateText.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyStateText.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                adapter.submitList(trips.reversed()) // Show newest first
            }
        }
    }
}

/**
 * RecyclerView adapter for displaying trips
 */
class TripAdapter : androidx.recyclerview.widget.ListAdapter<TripEntity, TripViewHolder>(TripDiffCallback()) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TripViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_trip, parent, false)
        return TripViewHolder(view)
    }

    override fun onBindViewHolder(holder: TripViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class TripViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val tvDate: TextView = itemView.findViewById(R.id.tvTripDate)
    private val tvDistance: TextView = itemView.findViewById(R.id.tvTripDistanceHistory)
    private val tvSpeed: TextView = itemView.findViewById(R.id.tvTripSpeedHistory)
    private val tvDuration: TextView = itemView.findViewById(R.id.tvTripDurationHistory)
    private val tvFuel: TextView = itemView.findViewById(R.id.tvTripFuelHistory)

    fun bind(trip: TripEntity) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        tvDate.text = dateFormat.format(Date(trip.startTime))
        tvDistance.text = "%.1f km".format(trip.distanceKm)
        tvSpeed.text = "${trip.maxSpeedKmh} km/h"
        
        val duration = (trip.endTime - trip.startTime) / 1000
        val mins = duration / 60
        val secs = duration % 60
        tvDuration.text = "%02d:%02d".format(mins, secs)
        
        tvFuel.text = "%.2f L".format(trip.fuelUsedLiters)
    }
}

class TripDiffCallback : androidx.recyclerview.widget.DiffUtil.ItemCallback<TripEntity>() {
    override fun areItemsTheSame(oldItem: TripEntity, newItem: TripEntity): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: TripEntity, newItem: TripEntity): Boolean {
        return oldItem == newItem
    }
}

