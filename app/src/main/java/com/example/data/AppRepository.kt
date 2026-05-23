package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AppRepository(private val appDao: AppDao) {
    val allBlockedApps: Flow<List<BlockedApp>> = appDao.getAllBlockedApps()
    val allFocusSessions: Flow<List<FocusSession>> = appDao.getAllFocusSessions()
    val userSettings: Flow<UserSettings?> = appDao.getUserSettingsFlow()
    val allUsageLogs: Flow<List<AppUsageLog>> = appDao.getAllUsageLogsFlow()

    suspend fun getOrCreateSettings(): UserSettings {
        val existing = appDao.getUserSettingsDirect()
        if (existing == null) {
            val defaultSettings = UserSettings()
            appDao.insertUserSettings(defaultSettings)
            return defaultSettings
        }
        return existing
    }

    suspend fun updateSettings(settings: UserSettings) {
        appDao.insertUserSettings(settings)
    }

    suspend fun insertBlockedApp(app: BlockedApp) {
        appDao.insertBlockedApp(app)
    }

    suspend fun updateBlockedApp(app: BlockedApp) {
        appDao.updateBlockedApp(app)
    }

    suspend fun deleteBlockedApp(app: BlockedApp) {
        appDao.deleteBlockedApp(app)
    }

    suspend fun isAppBlocked(packageName: String): Boolean {
        val app = appDao.getBlockedAppByPackage(packageName)
        return app?.isBlockedSetting == true
    }

    suspend fun insertFocusSession(session: FocusSession) {
        appDao.insertFocusSession(session)
    }

    suspend fun logAppUsageOrBlock(packageName: String, appName: String, isBlockEvent: Boolean) {
        val dateToday = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val existingLog = appDao.getUsageLog(packageName, dateToday)

        if (existingLog != null) {
            val updatedLog = existingLog.copy(
                usageDurationMinutes = existingLog.usageDurationMinutes + if (isBlockEvent) 0 else 1,
                blockCounter = existingLog.blockCounter + if (isBlockEvent) 1 else 0
            )
            appDao.updateUsageLog(updatedLog)
        } else {
            val newLog = AppUsageLog(
                packageName = packageName,
                appName = appName,
                dateString = dateToday,
                usageDurationMinutes = if (isBlockEvent) 0 else 1,
                blockCounter = if (isBlockEvent) 1 else 0
            )
            appDao.insertUsageLog(newLog)
        }
    }
}
