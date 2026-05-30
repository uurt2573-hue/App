package com.example.bledetector

import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Intent
import android.media.RingtoneManager
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class BLEScannerService : Service() {
    
    private val TAG = "BLEScanner"
    private val TARGET_OUI = "0025DF" // Axon/Taser OUI
    private lateinit var bluetoothAdapter: BluetoothAdapter
    private var bluetoothLeScanner: BluetoothLeScanner? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isScanning = false
    private var currentScanCallback: ScanCallback? = null
    
    companion object {
        const val SCAN_INTERVAL_MS = 12000L
        const val ACTION_DEVICE_DETECTED = "com.example.bledetector.DEVICE_DETECTED"
    }
    
    override fun onCreate() {
        super.onCreate()
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        bluetoothLeScanner = bluetoothAdapter.bluetoothLeScanner
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startScanning()
        return START_STICKY
    }
    
    private fun startScanning() {
        if (isScanning) return
        isScanning = true
        
        val scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                super.onScanResult(callbackType, result)
                val deviceAddress = result.device.address.uppercase()
                
                if (deviceAddress.replace(":", "").startsWith(TARGET_OUI)) {
                    val currentTime = getCurrentTime()
                    val message = "LAW ENFORCEMENT NEARBY: $deviceAddress (Time: $currentTime)"
                    
                    Log.w(TAG, message)
                    logEvent(message)
                    playAlertSound()
                    
                    // Send notification to UI
                    sendBroadcast(Intent(ACTION_DEVICE_DETECTED).apply {
                        putExtra("device_address", deviceAddress)
                        putExtra("timestamp", currentTime)
                    })
                }
            }
            
            override fun onScanFailed(errorCode: Int) {
                super.onScanFailed(errorCode)
                Log.e(TAG, "Scan failed with error code: $errorCode")
            }
        }
        
        currentScanCallback = scanCallback
        bluetoothLeScanner?.startScan(scanCallback)
        
        // Schedule next scan
        handler.postDelayed({
            bluetoothLeScanner?.stopScan(scanCallback)
            isScanning = false
            handler.postDelayed({ startScanning() }, 500)
        }, SCAN_INTERVAL_MS)
    }
    
    private fun getCurrentTime(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }
    
    private fun logEvent(event: String) {
        try {
            val logsDir = File(getExternalFilesDir(null), "logs")
            logsDir.mkdirs()
            val logFile = File(logsDir, "cops.log")
            
            logFile.appendText("$event (Logged: ${getCurrentTime()})\n")
        } catch (e: Exception) {
            Log.e(TAG, "Error logging event", e)
        }
    }
    
    private fun playAlertSound() {
        try {
            val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            val ringtone = RingtoneManager.getRingtone(applicationContext, notification)
            ringtone.play()
        } catch (e: Exception) {
            Log.e(TAG, "Error playing sound", e)
        }
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        isScanning = false
        currentScanCallback?.let { bluetoothLeScanner?.stopScan(it) }
    }
}