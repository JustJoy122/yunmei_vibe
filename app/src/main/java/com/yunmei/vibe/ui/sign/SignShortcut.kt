package com.yunmei.vibe.ui.sign

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.edit
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.yunmei.vibe.R
import com.yunmei.vibe.data.local.SecureStore
import com.yunmei.vibe.data.preferences.SettingsPrefs
import java.util.UUID

/**
 * 「打卡」动态快捷方式。
 *
 * 与「开门」快捷方式是同构实现（同一个可用性判据：是否存在默认门锁）。
 * 图标使用 drawable/ic_shortcut_check_in_dynamic.xml：底色/主体色引用 @color/ic_shortcut_*，
 * 由 values-v31 / values-night-v31 映射到系统动态色，低版本回退品牌固定色。
 */
object SignShortcut {

    const val ID = "sign"
    const val ACTION = "com.yunmei.vibe.action.SIGN"
    const val EXTRA_TOKEN = "sign_shortcut_token"

    private const val TAG = "SignShortcut"

    /** 加密存储中的打卡快捷方式令牌键（与开门的不共用）。 */
    private const val KEY_TOKEN = "sign_shortcut_token"

    /** 按默认门锁是否存在，同步快捷方式可用状态（需在主线程调用）。 */
    fun sync(context: Context, hasDefaultLock: Boolean) {
        runCatching {
            val shortcut = buildShortcut(context)
            if (hasDefaultLock) {
                ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
                ShortcutManagerCompat.enableShortcuts(context, listOf(shortcut))
            } else {
                ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
                ShortcutManagerCompat.disableShortcuts(
                    context,
                    listOf(ID),
                    context.getString(R.string.shortcut_unlock_disabled),
                )
            }
        }.onFailure { error ->
            Log.w(TAG, "sync sign shortcut failed", error)
        }
    }

    /** 与「开门」快捷方式共用同一个校验令牌，防止第三方直接启动跳板 Activity。 */
    fun token(context: Context): String {
        // 安全：令牌存加密存储，与开门快捷方式各自独立（旧版共用的明文令牌由开门侧负责清理）。
        val store = SecureStore.get(context)
        val saved = store.getString(KEY_TOKEN)
        if (saved.isNotBlank()) return saved
        val generated = UUID.randomUUID().toString().replace("-", "") +
            UUID.randomUUID().toString().replace("-", "")
        store.putString(KEY_TOKEN, generated)
        SettingsPrefs.of(context).edit { remove(SettingsPrefs.SHORTCUT_TOKEN) }
        return generated
    }

    private fun buildShortcut(context: Context): ShortcutInfoCompat {
        val intent = Intent(context, SignShortcutActivity::class.java).apply {
            action = ACTION
            putExtra(EXTRA_TOKEN, token(context))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return ShortcutInfoCompat.Builder(context, ID)
            .setShortLabel(context.getString(R.string.shortcut_sign_short))
            .setLongLabel(context.getString(R.string.shortcut_sign_long))
            // 图标配色引用资源，跟随系统壁纸取色（与主应用图标同一套映射）。
            .setIcon(IconCompat.createWithResource(context, R.drawable.ic_shortcut_check_in_dynamic))
            .setIntent(intent)
            .setRank(0)
            .build()
    }
}
