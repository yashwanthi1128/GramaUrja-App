package com.example.a1cd22is189gramaurja

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.res.ColorStateList

class PumpTimerActivity : AppCompatActivity() {

    // Selected crop
    private var selectedCrop = ""
    private var cropHoursPerAcre = 0.0

    // UI elements
    private lateinit var etFieldSize: EditText
    private lateinit var resultCard: LinearLayout
    private lateinit var tvCropResult: TextView
    private lateinit var tvTimeResult: TextView
    private lateinit var tvAdvice: TextView

    // All crop buttons
    private lateinit var allCropButtons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pump_timer)

        // Connect UI
        etFieldSize = findViewById(R.id.etFieldSize)
        resultCard = findViewById(R.id.resultCard)
        tvCropResult = findViewById(R.id.tvCropResult)
        tvTimeResult = findViewById(R.id.tvTimeResult)
        tvAdvice = findViewById(R.id.tvAdvice)

        val btnRice = findViewById<Button>(R.id.btnRice)
        val btnWheat = findViewById<Button>(R.id.btnWheat)
        val btnSugarcane = findViewById<Button>(R.id.btnSugarcane)
        val btnVegetables = findViewById<Button>(R.id.btnVegetables)
        val btnCotton = findViewById<Button>(R.id.btnCotton)
        val btnMaize = findViewById<Button>(R.id.btnMaize)
        val btnCalculate = findViewById<Button>(R.id.btnCalculate)

        allCropButtons = listOf(
            btnRice, btnWheat, btnSugarcane,
            btnVegetables, btnCotton, btnMaize
        )

        // Crop selection clicks
        btnRice.setOnClickListener {
            selectCrop("Rice", 2.0, btnRice,
                "Rice needs heavy watering. Ideal in morning hours.")
        }
        btnWheat.setOnClickListener {
            selectCrop("Wheat", 1.0, btnWheat,
                "Wheat needs moderate water. Avoid evening watering.")
        }
        btnSugarcane.setOnClickListener {
            selectCrop("Sugarcane", 3.0, btnSugarcane,
                "Sugarcane needs the most water. Run pump in 2 sessions.")
        }
        btnVegetables.setOnClickListener {
            selectCrop("Vegetables", 0.75, btnVegetables,
                "Vegetables need gentle watering. Use drip if possible.")
        }
        btnCotton.setOnClickListener {
            selectCrop("Cotton", 1.5, btnCotton,
                "Cotton is drought tolerant. Do not overwater.")
        }
        btnMaize.setOnClickListener {
            selectCrop("Maize", 1.25, btnMaize,
                "Maize needs steady water especially during flowering.")
        }

        // Calculate button
        btnCalculate.setOnClickListener {
            calculatePumpTime()
        }
        findViewById<Button>(R.id.btnBackHome).setOnClickListener {
            finish()
        }
    }

    private fun selectCrop(
        cropName: String,
        hoursPerAcre: Double,
        selectedButton: Button,
        advice: String
    ) {
        selectedCrop = cropName
        cropHoursPerAcre = hoursPerAcre

        // Reset all buttons to dark
        allCropButtons.forEach { btn ->
            btn.backgroundTintList = ColorStateList.valueOf(
                android.graphics.Color.parseColor("#16213E")
            )
        }

        // Highlight selected button in gold
        selectedButton.backgroundTintList = ColorStateList.valueOf(
            android.graphics.Color.parseColor("#FFD700")
        )
        selectedButton.setTextColor(
            android.graphics.Color.parseColor("#1A1A2E")
        )

        // Store advice for later
        tvAdvice.text = advice

        Toast.makeText(this, "$cropName selected!", Toast.LENGTH_SHORT).show()
    }

    private fun calculatePumpTime() {
        // Check crop is selected
        if (selectedCrop.isEmpty()) {
            Toast.makeText(this, "Please select a crop first!", Toast.LENGTH_SHORT).show()
            return
        }

        // Check field size is entered
        val fieldSizeText = etFieldSize.text.toString()
        if (fieldSizeText.isEmpty()) {
            Toast.makeText(this, "Please enter your field size!", Toast.LENGTH_SHORT).show()
            return
        }

        val fieldSize = fieldSizeText.toDoubleOrNull()
        if (fieldSize == null || fieldSize <= 0) {
            Toast.makeText(this, "Please enter a valid field size!", Toast.LENGTH_SHORT).show()
            return
        }

        // Calculate total hours
        val totalHours = cropHoursPerAcre * fieldSize
        val hours = totalHours.toInt()
        val minutes = ((totalHours - hours) * 60).toInt()

        // Build result text
        val timeText = when {
            hours == 0 -> "$minutes minutes"
            minutes == 0 -> "$hours hours"
            else -> "$hours hrs $minutes mins"
        }

        // Show result card
        tvCropResult.text = "$selectedCrop — $fieldSize acres"
        tvTimeResult.text = "Run pump for $timeText"
        resultCard.visibility = View.VISIBLE
    }
}