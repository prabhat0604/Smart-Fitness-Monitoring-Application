package com.example.smartfitnessmonitoringapplication

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.util.Random
import kotlin.math.abs

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accel: Sensor? = null
    private var gyro: Sensor? = null

    // UI Refs
    private lateinit var accelX: TextView; private lateinit var accelY: TextView; private lateinit var accelZ: TextView
    private lateinit var gyroX: TextView; private lateinit var gyroY: TextView; private lateinit var gyroZ: TextView
    private lateinit var btStatusText: TextView; private lateinit var btLoading: ProgressBar; private lateinit var btIcon: ImageView
    private lateinit var connectButton: MaterialButton; private lateinit var heartRateContainer: View; private lateinit var hrText: TextView
    private lateinit var stepsText: TextView; private lateinit var caloriesText: TextView

    // State
    private var isConnected = false
    private var steps = 8432
    private var calories = 450.2
    private val handler = Handler(Looper.getMainLooper())
    private val random = Random()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        connectButton.setOnClickListener { handleConnect() }
    }

    private fun initViews() {
        accelX = findViewById(R.id.accelX); accelY = findViewById(R.id.accelY); accelZ = findViewById(R.id.accelZ)
        gyroX = findViewById(R.id.gyroX); gyroY = findViewById(R.id.gyroY); gyroZ = findViewById(R.id.gyroZ)
        btStatusText = findViewById(R.id.btStatusText); btLoading = findViewById(R.id.btLoading); btIcon = findViewById(R.id.btIcon)
        connectButton = findViewById(R.id.connectButton); heartRateContainer = findViewById(R.id.heartRateContainer)
        hrText = findViewById(R.id.hrText); stepsText = findViewById(R.id.stepsText); caloriesText = findViewById(R.id.caloriesText)
    }

    private fun handleConnect() {
        if (isConnected) {
            isConnected = false
            btStatusText.text = "Disconnected"
            btIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#88FFFFFF"))
            heartRateContainer.visibility = View.GONE
            connectButton.text = "SCAN & CONNECT WEARABLE"
            connectButton.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00FFC8"))
        } else {
            btLoading.visibility = View.VISIBLE
            btStatusText.text = "Scanning..."
            connectButton.isEnabled = false
            handler.postDelayed({
                isConnected = true
                btLoading.visibility = View.GONE
                btStatusText.text = "Connected to FitBand X9"
                btStatusText.setTextColor(Color.parseColor("#00FFC8"))
                btIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#00FFC8"))
                heartRateContainer.visibility = View.VISIBLE
                connectButton.isEnabled = true
                connectButton.text = "DISCONNECT"
                connectButton.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FF4444"))
                startHeartRateSimulation()
            }, 3000)
        }
    }

    private fun startHeartRateSimulation() {
        handler.post(object : Runnable {
            override fun run() {
                if (isConnected) {
                    hrText.text = "${70 + random.nextInt(40)} BPM"
                    handler.postDelayed(this, 2000)
                }
            }
        })
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                accelX.text = "X: ${"%.2f".format(it.values[0])}"
                accelY.text = "Y: ${"%.2f".format(it.values[1])}"
                accelZ.text = "Z: ${"%.2f".format(it.values[2])}"
                if (abs(it.values[0]) > 12) { // Simulate steps
                    steps++; calories += 0.05
                    stepsText.text = steps.toString()
                    caloriesText.text = "%.1f".format(calories)
                }
            } else if (it.sensor.type == Sensor.TYPE_GYROSCOPE) {
                gyroX.text = "X: ${"%.2f".format(it.values[0])}"
                gyroY.text = "Y: ${"%.2f".format(it.values[1])}"
                gyroZ.text = "Z: ${"%.2f".format(it.values[2])}"
            }
        }
    }

    override fun onAccuracyChanged(s: Sensor?, a: Int) {}

    override fun onResume() {
        super.onResume()
        accel?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        gyro?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }
}