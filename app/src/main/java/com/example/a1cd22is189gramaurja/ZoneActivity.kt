package com.example.a1cd22is189gramaurja

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.SharedPreferences
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class ZoneActivity : AppCompatActivity() {

    private lateinit var tvCurrentZone: TextView
    private lateinit var prefs: SharedPreferences

    // List of all zones
    private val zones = listOf(
        "Village_A",
        "Village_B",
        "Village_C",
        "Village_D",
        "Village_E"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_zone)

        // SharedPreferences saves the selected zone
        // even after the app is closed
        prefs = getSharedPreferences("GramaUrjaPrefs", MODE_PRIVATE)

        tvCurrentZone = findViewById(R.id.tvCurrentZone)
        findViewById<Button>(R.id.btnBackHome).setOnClickListener {
            finish()
        }

        // Show currently saved zone
        val savedZone = prefs.getString("selectedZone", "None")
        tvCurrentZone.text = "Currently selected: $savedZone"

        // Zone button click listeners
        findViewById<Button>(R.id.btnZone1).setOnClickListener {
            selectZone(zones[0])
        }
        findViewById<Button>(R.id.btnZone2).setOnClickListener {
            selectZone(zones[1])
        }
        findViewById<Button>(R.id.btnZone3).setOnClickListener {
            selectZone(zones[2])
        }
        findViewById<Button>(R.id.btnZone4).setOnClickListener {
            selectZone(zones[3])
        }
        findViewById<Button>(R.id.btnZone5).setOnClickListener {
            selectZone(zones[4])
        }
    }

    private fun selectZone(zoneName: String) {

        // Save selected zone
        prefs.edit().putString("selectedZone", zoneName).apply()

        // Update UI
        tvCurrentZone.text = "Currently selected: $zoneName"

        // Toast
        Toast.makeText(this, "Zone set to $zoneName", Toast.LENGTH_SHORT).show()

        // Restart MainActivity with new zone
        tvCurrentZone.postDelayed({

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

        }, 1000)
    }
}