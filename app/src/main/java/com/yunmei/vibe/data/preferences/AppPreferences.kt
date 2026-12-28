package com.yunmei.vibe.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.yunmei.vibe.BuildConfig
import com.yunmei.vibe.data.local.SecureStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

enum class ThemeMode { MATERIAL3, MIUIX }

data class AppSettings(
    val quickConnect: Boolean = true,
    val autoConnect: Boolean = false,
    val autoExit: Boolean = false,
    val autoCode: Boolean = false,
    val alwaysCode: Boolean = false,
    val hideSign: Boolean = false,
    val hideCode: Boolean = false,
    val attemptUpload: Boolean = false,
    val signLocationMode: String = "ask",
)

/**
 * 应用设置（DataStore `settings`）。
 *
 * 演示模式（[BuildConfig.DEMO_MODE]）下全部读写都走进程内 [MutableStateFlow]，
 * **不会创建、读取或写入磁盘上的 DataStore 文件**；普通 debug / release 包行为不变。
 */
class AppPreferences(private val context: Context, private val secureStore: SecureStore) {

    /** 仅演示模式使用：进程内主题与设置状态，默认值与磁盘 DataStore 的缺省值一致。 */
    private val demoThemeMode = MutableStateFlow(ThemeMode.MATERIAL3)
    private val demoSettings = MutableStateFlow(AppSettings())

    val themeMode: Flow<ThemeMode> = if (BuildConfig.DEMO_MODE) {
        demoThemeMode
    } else {
        context.settingsDataStore.data.map { prefs ->
            prefs[KEY_THEME_MODE]
                ?.let { value -> runCatching { ThemeMode.valueOf(value) }.getOrNull() }
                ?: ThemeMode.MATERIAL3
        }
    }

    val settings: Flow<AppSettings> = if (BuildConfig.DEMO_MODE) {
        demoSettings
    } else {
        context.settingsDataStore.data.map { prefs ->
            AppSettings(
                quickConnect = prefs[KEY_QUICK_CONNECT] ?: true,
                autoConnect = prefs[KEY_AUTO_CONNECT] ?: false,
                autoExit = prefs[KEY_AUTO_EXIT] ?: false,
                autoCode = prefs[KEY_AUTO_CODE] ?: false,
                alwaysCode = prefs[KEY_ALWAYS_CODE] ?: false,
                hideSign = prefs[KEY_HIDE_SIGN] ?: false,
                hideCode = prefs[KEY_HIDE_CODE] ?: false,
                attemptUpload = prefs[KEY_ATTEMPT_UPLOAD] ?: false,
                signLocationMode = prefs[KEY_SIGN_LOCATION_MODE] ?: "ask",
            )
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        if (BuildConfig.DEMO_MODE) {
            demoThemeMode.value = mode
        } else {
            context.settingsDataStore.edit { it[KEY_THEME_MODE] = mode.name }
        }
    }

    suspend fun setQuickConnect(value: Boolean) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(quickConnect = value)
        } else {
            context.settingsDataStore.edit { it[KEY_QUICK_CONNECT] = value }
        }
    }

    suspend fun setAutoConnect(value: Boolean) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(autoConnect = value)
        } else {
            context.settingsDataStore.edit { it[KEY_AUTO_CONNECT] = value }
        }
    }

    suspend fun setAutoExit(value: Boolean) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(autoExit = value)
        } else {
            context.settingsDataStore.edit { it[KEY_AUTO_EXIT] = value }
        }
    }

    suspend fun setAutoCode(value: Boolean) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(autoCode = value)
        } else {
            context.settingsDataStore.edit { it[KEY_AUTO_CODE] = value }
        }
    }

    suspend fun setAlwaysCode(value: Boolean) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(alwaysCode = value)
        } else {
            context.settingsDataStore.edit { it[KEY_ALWAYS_CODE] = value }
        }
    }

    suspend fun setHideSign(value: Boolean) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(hideSign = value)
        } else {
            context.settingsDataStore.edit { it[KEY_HIDE_SIGN] = value }
        }
    }

    suspend fun setHideCode(value: Boolean) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(hideCode = value)
        } else {
            context.settingsDataStore.edit { it[KEY_HIDE_CODE] = value }
        }
    }

    suspend fun setAttemptUpload(value: Boolean) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(attemptUpload = value)
        } else {
            context.settingsDataStore.edit { it[KEY_ATTEMPT_UPLOAD] = value }
        }
    }

    suspend fun setSignLocationMode(value: String) {
        if (BuildConfig.DEMO_MODE) {
            demoSettings.value = demoSettings.value.copy(signLocationMode = value)
        } else {
            context.settingsDataStore.edit { it[KEY_SIGN_LOCATION_MODE] = value }
        }
    }

    /** 上次打卡位置属个人数据，改存加密存储（旧版本明文值在首次读取时迁移并清除）。 */
    suspend fun setLastLocation(value: String) = withContext(Dispatchers.IO) {
        secureStore.putString(KEY_LAST_LOCATION_SECURE, value)
    }

    suspend fun getLastLocation(): String = withContext(Dispatchers.IO) {
        val encrypted = secureStore.getString(KEY_LAST_LOCATION_SECURE)
        if (encrypted.isNotBlank()) return@withContext encrypted
        // 演示模式只有进程内存沙盒，绝不回退读取磁盘上可能存在的旧明文位置。
        if (BuildConfig.DEMO_MODE) return@withContext ""
        // 兼容旧版本：DataStore 里的明文位置迁移一次，然后删除明文
        val legacy = context.settingsDataStore.data.first()[KEY_LAST_LOCATION] ?: ""
        if (legacy.isNotBlank()) {
            secureStore.putString(KEY_LAST_LOCATION_SECURE, legacy)
            context.settingsDataStore.edit { it.remove(KEY_LAST_LOCATION) }
        }
        legacy
    }

    /** 还原：把备份中的应用设置写回（缺字段用默认值补齐）。 */
    suspend fun restoreFrom(backup: com.yunmei.vibe.data.backup.DataStoreSettings) {
        setThemeMode(runCatching { ThemeMode.valueOf(backup.themeMode) }.getOrDefault(ThemeMode.MATERIAL3))
        setQuickConnect(backup.quickConnect)
        setAutoConnect(backup.autoConnect)
        setAutoExit(backup.autoExit)
        setAutoCode(backup.autoCode)
        setAlwaysCode(backup.alwaysCode)
        setHideSign(backup.hideSign)
        setHideCode(backup.hideCode)
        setAttemptUpload(backup.attemptUpload)
        setSignLocationMode(backup.signLocationMode)
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_QUICK_CONNECT = booleanPreferencesKey("quick_connect")
        val KEY_AUTO_CONNECT = booleanPreferencesKey("auto_connect")
        val KEY_AUTO_EXIT = booleanPreferencesKey("auto_exit")
        val KEY_AUTO_CODE = booleanPreferencesKey("auto_code")
        val KEY_ALWAYS_CODE = booleanPreferencesKey("always_code")
        val KEY_HIDE_SIGN = booleanPreferencesKey("hide_sign")
        val KEY_HIDE_CODE = booleanPreferencesKey("hide_code")
        val KEY_ATTEMPT_UPLOAD = booleanPreferencesKey("attempt_upload")
        val KEY_SIGN_LOCATION_MODE = stringPreferencesKey("sign_location_mode")
        val KEY_LAST_LOCATION = stringPreferencesKey("last_location")

        /** 加密存储中的上次位置键（与旧 DataStore 键同名，便于理解）。 */
        const val KEY_LAST_LOCATION_SECURE = "last_location"
    }
}
