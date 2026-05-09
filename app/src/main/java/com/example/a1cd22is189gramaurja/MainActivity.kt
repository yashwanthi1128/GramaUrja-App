package com.example.a1cd22is189gramaurja

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    // Firebase
    private lateinit var database: DatabaseReference

    // UI elements
    private lateinit var btnPowerStatus: Button
    private lateinit var btnReportOn: Button
    private lateinit var btnReportOff: Button
    private lateinit var tvLastUpdated: TextView
    private lateinit var tvZoneName: TextView
    private lateinit var tvUpdatedBy: TextView
    private lateinit var tvExactTime: TextView

    // Current zone - hardcoded for now, will change later
    lateinit var currentZone: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Connect UI elements
        btnPowerStatus = findViewById(R.id.btnPowerStatus)
        btnReportOn = findViewById(R.id.btnReportOn)
        btnReportOff = findViewById(R.id.btnReportOff)
        tvLastUpdated = findViewById(R.id.tvLastUpdated)
        tvZoneName = findViewById(R.id.tvZoneName)
        tvUpdatedBy = findViewById(R.id.tvUpdatedBy)
        tvExactTime = findViewById(R.id.tvExactTime)

        // 1. Get saved zone FIRST
        val prefs = getSharedPreferences("GramaUrjaPrefs", MODE_PRIVATE)
        currentZone = prefs.getString("selectedZone", null) ?: "Village_A"
        Toast.makeText(this, "Loaded Zone: $currentZone", Toast.LENGTH_LONG).show()
// 2. THEN update UI
        tvZoneName.text = getZoneDisplayName(currentZone)

// 3. THEN connect Firebase
        database = FirebaseDatabase.getInstance()
            .getReference("zones")
            .child(currentZone)
        // When user taps POWER IS ON
        btnReportOn.setOnClickListener {
            reportStatus("ON")
        }

        // When user taps POWER IS OFF
        btnReportOff.setOnClickListener {
            reportStatus("OFF")
        }
        // Go to Zone Selection screen
        findViewById<Button>(R.id.btnSelectZone).setOnClickListener {
            startActivity(android.content.Intent(this, ZoneActivity::class.java))
        }
        findViewById<Button>(R.id.btnPumpTimer).setOnClickListener {
            val intent = android.content.Intent(this, PumpTimerActivity::class.java)
            startActivity(intent)
        }
        // Listen for real-time updates from Firebase
        listenForStatusUpdates()
    }

    private fun reportStatus(status: String) {
        val timestamp = System.currentTimeMillis()
        val update = mapOf(
            "status" to status,
            "timestamp" to timestamp,
            "updatedBy" to "A farmer"
        )
        database.updateChildren(update)
        Toast.makeText(this, "Reported: Power is $status", Toast.LENGTH_SHORT).show()
    }

    private fun listenForStatusUpdates() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val status = snapshot.child("status").getValue(String::class.java) ?: "UNKNOWN"
                val timestamp = snapshot.child("timestamp").getValue(Long::class.java) ?: 0L
                val updatedBy = snapshot.child("updatedBy").getValue(String::class.java) ?: ""

                // Update the big power button
                if (status == "ON") {
                    btnPowerStatus.text = "POWER\nON"
                    btnPowerStatus.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#27AE60")
                        )
                } else {
                    btnPowerStatus.text = "POWER\nOFF"
                    btnPowerStatus.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#E74C3C")
                        )
                }

                // Show how long ago it was updated
                if (timestamp > 0) {
                    tvLastUpdated.text = "Updated ${getTimeAgo(timestamp)}"

                    // Show exact date and time
                    val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
                    val exactTime = sdf.format(java.util.Date(timestamp))
                    tvExactTime.text = "at $exactTime"
                }

                tvUpdatedBy.text = if (updatedBy.isNotEmpty()) "by $updatedBy" else ""
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@MainActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
    private fun getZoneDisplayName(zone: String): String {
        return when (zone) {
            "Village_A" -> "Zone 1"
            "Village_B" -> "Zone 2"
            "Village_C" -> "Zone 3"
            "Village_D" -> "Zone 4"
            "Village_E" -> "Zone 5"
            else -> "Unknown"
        }
    }
    private fun getTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        val minutes = diff / (1000 * 60)
        val hours = diff / (1000 * 60 * 60)

        return when {
            minutes < 1 -> "just now"
            minutes < 60 -> "$minutes mins ago"
            hours < 24 -> "$hours hours ago"
            else -> "more than a day ago"
        }
    }
}