package com.example.bledetector

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    
    private val PERMISSION_REQUEST_CODE = 42
    private lateinit var statusText: TextView
    private lateinit var deviceListText: TextView
    private lateinit var deviceScrollView: ScrollView
    private lateinit var toggleButton: Button
    private var isRunning = false
    
    private val deviceReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BLEScannerService.ACTION_DEVICE_DETECTED) {
                val address = intent.getStringExtra("device_address") ?: return
                val timestamp = intent.getStringExtra("timestamp") ?: return
                
                updateDeviceList(address, timestamp)
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        statusText = findViewById(R.id.statusText)
        deviceListText = findViewById(R.id.deviceListText)
        deviceScrollView = findViewById(R.id.deviceScrollView)
        toggleButton = findViewById(R.id.toggleButton)
        
        toggleButton.setOnClickListener {
            if (isRunning) {
                stopScanning()
            } else {
                requestPermissionsAndStart()
            }
        }
        
        val filter = IntentFilter(BLEScannerService.ACTION_DEVICE_DETECTED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(deviceReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(deviceReceiver, filter)
        }
    }
    
    private fun requestPermissionsAndStart() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
        
        val notGranted = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()
        
        if (notGranted.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, notGranted, PERMISSION_REQUEST_CODE)
        } else {
            startScanning()
        }
    }
    
    private fun startScanning() {
        isRunning = true
        statusText.text = "Scanning for BLE devices..."
        toggleButton.text = "Stop Scanning"
        deviceListText.text = ""
        
        startService(Intent(this, BLEScannerService::class.java))
    }
    
    private fun stopScanning() {
        isRunning = false
        statusText.text = "Stopped"
        toggleButton.text = "Start Scanning"
        
        stopService(Intent(this, BLEScannerService::class.java))
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startScanning()
            } else {
                statusText.text = "Permissions denied"
            }
        }
    }
    
    private fun updateDeviceList(address: String, timestamp: String) {
        val newEntry = "[$timestamp] $address\n"
        deviceListText.append(newEntry)
        
        // Auto-scroll to bottom
        deviceScrollView.post {
            deviceScrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(deviceReceiver)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        if (isRunning) {
            stopScanning()
        }
    }
}