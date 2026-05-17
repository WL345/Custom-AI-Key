package com.example.aikeydnd

import android.accessibilityservice.AccessibilityService
import android.app.NotificationManager
import android.content.Context
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class AIKeyAccessibilityService : AccessibilityService() {

    private val TAG = "AIKeyService"

    // The Motorola AI app package name
    private val TRIGGER_APP_PACKAGE = "com.motorola.uxcore"

    private var lastTriggerTime = 0L
    private val DEBOUNCE_MS = 1000 // Prevent multiple triggers within 1 second

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "AI Key Accessibility Service Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!MainActivity.monitoringEnabledGlobal) {
            return
        }
        if (event == null) return

        // Detect when the trigger app opens
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString()

            Log.d(TAG, "Window changed: $packageName")

            // Check if this is our trigger app
            if (packageName == TRIGGER_APP_PACKAGE) {
                val currentTime = System.currentTimeMillis()

                // Debounce to prevent multiple triggers
                if (currentTime - lastTriggerTime > DEBOUNCE_MS) {
                    lastTriggerTime = currentTime

                    Log.e(TAG, "AI BUTTON DETECTED!")

                    // Toggle DND
                    toggleDND()

                    // Close the app - press back twice to fully close Moto AI
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    performGlobalAction(GLOBAL_ACTION_BACK)

//                    val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
//                    activityManager.killBackgroundProcesses("com.example.targetpackage")
                }
            }
        }
    }

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        return false
    }

    private fun toggleDND() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (!notificationManager.isNotificationPolicyAccessGranted) {
            Log.e(TAG, "No DND permission granted")
            return
        }

        val currentFilter = notificationManager.currentInterruptionFilter

        val newFilter = if (currentFilter == NotificationManager.INTERRUPTION_FILTER_ALL) {
            NotificationManager.INTERRUPTION_FILTER_PRIORITY
        } else {
            NotificationManager.INTERRUPTION_FILTER_ALL
        }

        notificationManager.setInterruptionFilter(newFilter)

        val message = if (newFilter == NotificationManager.INTERRUPTION_FILTER_PRIORITY) {
            "DND Enabled"
        } else {
            "DND Disabled"
        }

        Log.d(TAG, message)
    }

    override fun onInterrupt() {
        Log.d(TAG, "Service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "AI Key Accessibility Service Destroyed")
    }
}