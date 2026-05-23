package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_apps")
data class BlockedApp(
    @PrimaryKey val packageName: String,
    val appName: String,
    val dailyLimitMinutes: Int = 0, // 0 means no limit, just block during active focus
    val useTimeTodayMinutes: Int = 0,
    val isBlockedSetting: Boolean = true
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val startTime: Long,
    val durationMinutes: Int,
    val isSuccess: Boolean,
    val category: String = "Deep Work"
)

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey val id: Int = 1,
    val isStrictMode: Boolean = false,
    val selectedWallpaper: String = "Deep space",
    val isIntroFinished: Boolean = false,
    val isUserSignedIn: Boolean = false,
    val userEmail: String? = null,
    val isFocusActive: Boolean = false,
    val focusEndTime: Long = 0,
    val focusDurationMinutes: Int = 0,
    val focusStartedTime: Long = 0
)

@Entity(tableName = "app_usage_logs")
data class AppUsageLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val packageName: String,
    val appName: String,
    val dateString: String, // yyyy-MM-dd
    val usageDurationMinutes: Int,
    val blockCounter: Int = 0
)
