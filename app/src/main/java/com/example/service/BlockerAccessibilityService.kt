package com.example.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.example.MainActivity
import com.example.data.AppDatabase
import com.example.data.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BlockerAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private lateinit var repository: AppRepository

    companion object {
        private val _isServiceRunning = MutableStateFlow(false)
        val isServiceRunning = _isServiceRunning.asStateFlow()

        private val _blockedPackageTrigger = MutableStateFlow<String?>(null)
        val blockedPackageTrigger = _blockedPackageTrigger.asStateFlow()

        fun clearTrigger() {
            _blockedPackageTrigger.value = null
        }
    }

    override fun onCreate() {
        super.onCreate()
        val database = AppDatabase.getDatabase(applicationContext)
        repository = AppRepository(database.appDao())
        _isServiceRunning.value = true
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        _isServiceRunning.value = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            // Ignore system UI and our own app
            if (packageName == "com.android.systemui" || packageName == "com.example" || packageName.startsWith("com.android.launcher")) {
                return
            }

            serviceScope.launch {
                // Check if user has active focus mode or if this app has reached its limit
                val settings = repository.getOrCreateSettings()
                val isBlockedApp = repository.isAppBlocked(packageName)

                val shouldBlock = (settings.isFocusActive && isBlockedApp) || (isBlockedApp && settings.isStrictMode)

                if (shouldBlock) {
                    repository.logAppUsageOrBlock(packageName, getAppNameFromPackage(packageName), isBlockEvent = true)
                    
                    // Trigger block lockout UI
                    _blockedPackageTrigger.value = packageName

                    // Launch MainActivity with lockout
                    val intent = Intent(this@BlockerAccessibilityService, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        putExtra("BLOCKED_PACKAGE", packageName)
                    }
                    startActivity(intent)
                } else {
                    // Just log constructive usage (limit logs to once in a while or per minute)
                    repository.logAppUsageOrBlock(packageName, getAppNameFromPackage(packageName), isBlockEvent = false)
                }
            }
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        _isServiceRunning.value = false
    }

    private fun getAppNameFromPackage(packageName: String): String {
        return try {
            val pm = packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            packageName.substringAfterLast(".")
        }
    }
}
