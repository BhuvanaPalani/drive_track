package com.bhuvana.drivetrack

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.bhuvana.drivetrack.ui.dashboard.DashboardFragment
import com.bhuvana.drivetrack.ui.triphistory.TripHistoryFragment
import com.bhuvana.drivetrack.ui.info.InfoFragment

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // Show Dashboard by default
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, DashboardFragment())
                .commit()
            bottomNav.selectedItemId = R.id.nav_dashboard
        }

        // Handle navigation
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, DashboardFragment())
                        .commit()
                    true
                }
                R.id.nav_trip_history -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, TripHistoryFragment())
                        .commit()
                    true
                }
                R.id.nav_info -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, InfoFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
    }
}