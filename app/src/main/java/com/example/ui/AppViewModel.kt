package com.example.ui

import android.app.Application
import android.app.AppOpsManager
import android.content.Context
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.service.BlockerAccessibilityService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository
    
    val blockedApps: StateFlow<List<BlockedApp>>
    val focusSessions: StateFlow<List<FocusSession>>
    val userSettings: StateFlow<UserSettings>
    val usageLogs: StateFlow<List<AppUsageLog>>

    private val _showLockoutTrigger = MutableStateFlow<String?>(null)
    val showLockoutTrigger = _showLockoutTrigger.asStateFlow()

    // Screen timer state
    private val _timerSecondsRemaining = MutableStateFlow(0)
    val timerSecondsRemaining = _timerSecondsRemaining.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.appDao())

        blockedApps = repository.allBlockedApps.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        focusSessions = repository.allFocusSessions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        userSettings = repository.userSettings
            .filterNotNull()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = UserSettings()
            )

        usageLogs = repository.allUsageLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Observe accessibility service triggers
        viewModelScope.launch {
            BlockerAccessibilityService.blockedPackageTrigger.collect { pkg ->
                if (pkg != null) {
                    _showLockoutTrigger.value = pkg
                }
            }
        }

        // Initialize user settings row
        viewModelScope.launch {
            repository.getOrCreateSettings()
        }

        // Background timer tick task if focus is active
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(1000)
                val currentSettings = repository.getOrCreateSettings()
                if (currentSettings.isFocusActive) {
                    val remaining = ((currentSettings.focusEndTime - System.currentTimeMillis()) / 1000).toInt()
                    if (remaining > 0) {
                        _timerSecondsRemaining.value = remaining
                    } else {
                        // Focus completed successfully
                        stopFocus(success = true)
                    }
                }
            }
        }
    }

    fun triggerLockout(packageName: String) {
        _showLockoutTrigger.value = packageName
    }

    fun clearLockoutTrigger() {
        _showLockoutTrigger.value = null
        BlockerAccessibilityService.clearTrigger()
    }

    // Settings actions
    fun toggleStrictMode(enabled: Boolean) {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            repository.updateSettings(s.copy(isStrictMode = enabled))
        }
    }

    fun updateWallpaper(wallpaper: String) {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            repository.updateSettings(s.copy(selectedWallpaper = wallpaper))
        }
    }

    fun finishIntro() {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            repository.updateSettings(s.copy(isIntroFinished = true))
        }
    }

    fun signInUser(email: String) {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            repository.updateSettings(s.copy(isUserSignedIn = true, userEmail = email))
        }
    }

    fun signOutUser() {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            repository.updateSettings(s.copy(isUserSignedIn = false, userEmail = null))
        }
    }

    // Block apps actions
    fun toggleBlockedApp(packageName: String, appName: String) {
        viewModelScope.launch {
            val existing = blockedApps.value.find { it.packageName == packageName }
            if (existing != null) {
                repository.updateBlockedApp(existing.copy(isBlockedSetting = !existing.isBlockedSetting))
            } else {
                repository.insertBlockedApp(BlockedApp(packageName = packageName, appName = appName, isBlockedSetting = true))
            }
        }
    }

    fun addNewBlockedApp(packageName: String, appName: String) {
        viewModelScope.launch {
            repository.insertBlockedApp(BlockedApp(packageName = packageName, appName = appName, isBlockedSetting = true))
        }
    }

    fun updateDailyLimit(packageName: String, limitMinutes: Int) {
        viewModelScope.launch {
            val existing = blockedApps.value.find { it.packageName == packageName }
            if (existing != null) {
                repository.updateBlockedApp(existing.copy(dailyLimitMinutes = limitMinutes))
            }
        }
    }

    fun deleteBlockedApp(app: BlockedApp) {
        viewModelScope.launch {
            repository.deleteBlockedApp(app)
        }
    }

    // Focus controls
    fun startFocus(durationMinutes: Int) {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            val now = System.currentTimeMillis()
            val endTime = now + (durationMinutes * 60 * 1000)
            repository.updateSettings(
                s.copy(
                    isFocusActive = true,
                    focusEndTime = endTime,
                    focusDurationMinutes = durationMinutes,
                    focusStartedTime = now
                )
            )
            _timerSecondsRemaining.value = durationMinutes * 60
        }
    }

    fun stopFocus(success: Boolean) {
        viewModelScope.launch {
            val s = repository.getOrCreateSettings()
            if (s.isFocusActive) {
                val duration = s.focusDurationMinutes
                repository.updateSettings(
                    s.copy(
                        isFocusActive = false,
                        focusEndTime = 0,
                        focusDurationMinutes = 0,
                        focusStartedTime = 0
                    )
                )
                repository.insertFocusSession(
                    FocusSession(
                        startTime = s.focusStartedTime,
                        durationMinutes = duration,
                        isSuccess = success
                    )
                )
                _timerSecondsRemaining.value = 0
            }
        }
    }

    // Permission Helpers
    fun hasAccessibilityPermission(context: Context): Boolean {
        val expectedServiceName = context.packageName + "/" + BlockerAccessibilityService::class.java.canonicalName
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(expectedServiceName)
    }

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            appOps.noteOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun hasOverlayPermission(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }
}
