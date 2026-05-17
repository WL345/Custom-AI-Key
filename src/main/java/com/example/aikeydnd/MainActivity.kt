package com.example.aikeydnd

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        var monitoringEnabledGlobal = false
    }

    private lateinit var statusText: TextView
    private lateinit var dndPermissionButton: Button
    private lateinit var accessibilityButton: Button
    private lateinit var startServiceButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        dndPermissionButton = findViewById(R.id.dndPermissionButton)
        accessibilityButton = findViewById(R.id.accessibilityButton)
        startServiceButton = findViewById(R.id.startServiceButton)

        dndPermissionButton.setOnClickListener {
            requestDNDPermission()
        }

        accessibilityButton.setOnClickListener {
            openAccessibilitySettings()
        }

        startServiceButton.setOnClickListener {
            toggleMonitoring()
        }

        updateStatus()
        updateButtonText()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
        updateButtonText()
    }

    private fun toggleMonitoring() {

        if (!hasDNDPermission() || !isAccessibilityServiceEnabled()) {
            Toast.makeText(
                this,
                "Please grant all permissions first",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        monitoringEnabledGlobal = !monitoringEnabledGlobal

        if (monitoringEnabledGlobal) {

            val serviceIntent = Intent(this, MonitoringService::class.java)
            ContextCompat.startForegroundService(this, serviceIntent)

            Toast.makeText(
                this,
                "Monitoring enabled",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            Toast.makeText(
                this,
                "Monitoring disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        updateButtonText()
        updateStatus()
    }

    private fun updateButtonText() {

        if (monitoringEnabledGlobal) {
            startServiceButton.text = "Stop Monitoring"
        } else {
            startServiceButton.text = "Start Monitoring"
        }
    }

    private fun updateStatus() {
        val hasDNDPermission = hasDNDPermission()
        val hasAccessibilityPermission = isAccessibilityServiceEnabled()

        val statusMessage = buildString {

            appendLine("Setup Status:")
            appendLine()

            appendLine("✓ DND Permission: ${if (hasDNDPermission) "Granted" else "Not Granted"}")
            appendLine("✓ Accessibility Service: ${if (hasAccessibilityPermission) "Enabled" else "Disabled"}")
            appendLine()

            if (hasDNDPermission && hasAccessibilityPermission) {

                if (monitoringEnabledGlobal) {

                    appendLine("✅ Monitoring ACTIVE")
                    appendLine()
                    appendLine("Press the AI key to toggle DND.")

                } else {

                    appendLine("⏸ Monitoring DISABLED")
                }

            } else {

                appendLine("⚠️ Please complete setup.")
            }
        }

        statusText.text = statusMessage

        dndPermissionButton.isEnabled = !hasDNDPermission
        accessibilityButton.isEnabled = !hasAccessibilityPermission
    }

    private fun hasDNDPermission(): Boolean {

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        return notificationManager.isNotificationPolicyAccessGranted
    }

    private fun isAccessibilityServiceEnabled(): Boolean {

        val service =
            "${packageName}/${AIKeyAccessibilityService::class.java.canonicalName}"

        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )

        return enabledServices?.contains(service) == true
    }

    private fun requestDNDPermission() {

        if (!hasDNDPermission()) {

            val intent =
                Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)

            startActivity(intent)

            Toast.makeText(
                this,
                "Please grant DND access to this app",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openAccessibilitySettings() {

        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)

        startActivity(intent)

        Toast.makeText(
            this,
            "Enable 'AI Key DND' in accessibility settings",
            Toast.LENGTH_LONG
        ).show()
    }
}