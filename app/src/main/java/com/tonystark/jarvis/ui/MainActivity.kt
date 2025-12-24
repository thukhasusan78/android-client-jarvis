package com.tonystark.jarvis.ui

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.tonystark.jarvis.R
import com.tonystark.jarvis.service.JarvisService

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnInitialize: Button
    private lateinit var btnVerify: Button

    private val REQUIRED_PERMISSIONS = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.READ_CONTACTS,
        Manifest.permission.READ_PHONE_STATE
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        btnInitialize = findViewById(R.id.btnInitialize)
        btnVerify = findViewById(R.id.btnVerify)

        btnInitialize.setOnClickListener {
            if (!isAccessibilityServiceEnabled()) {
                // ၁။ လက် (Accessibility) အရင်တပ်ဆင်ခိုင်းမယ်
                Toast.makeText(this, "Please Enable 'JARVIS Client' Service first!", Toast.LENGTH_LONG).show()
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                startActivity(intent)
            } else {
                // လက်ရှိပြီးသားဆိုရင် Permission တွေ Auto နှိပ်ဖို့ စမယ်
                startProtocol()
            }
        }

        checkSystemStatus()
    }

    override fun onResume() {
        super.onResume()
        // App ပြန်ပွင့်လာတိုင်း စစ်မယ်
        if (isAccessibilityServiceEnabled() && !allPermissionsGranted()) {
            // လက်လည်းရှိတယ်၊ Permission မစုံသေးဘူးဆိုရင် -> Auto Click ဖို့ တောင်းလိုက်တော့မယ်
            startProtocol()
        }
        checkSystemStatus()
    }

    private fun startProtocol() {
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, 101)
    }

    private fun checkSystemStatus() {
        if (allPermissionsGranted() && isAccessibilityServiceEnabled()) {
            tvStatus.text = "SYSTEM STATUS: ONLINE"
            tvStatus.setTextColor(getColor(android.R.color.holo_green_light))
            btnInitialize.text = "SYSTEMS ACTIVE"
            btnInitialize.isEnabled = false

            // Service Start
            val intent = Intent(this, JarvisService::class.java)
            try { startForegroundService(intent) } catch (e: Exception) {}
        } else {
            tvStatus.text = "SYSTEM STATUS: OFFLINE"
            tvStatus.setTextColor(getColor(android.R.color.holo_red_light))
        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        for (service in enabledServices) {
            if (service.id.contains(packageName)) return true
        }
        return false
    }
}