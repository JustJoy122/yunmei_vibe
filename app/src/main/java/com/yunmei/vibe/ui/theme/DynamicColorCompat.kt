package com.yunmei.vibe.ui.theme

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme

/**
 * 系统取色（莫奈）是否可用。
 *
 * `dynamicDarkColorScheme` / `dynamicLightColorScheme` 内部会读 `android.R.color.system_accent1_*`
 * 这类只存在于 Android 12（API 31）及以上的系统资源；应用最低版本为 API 31。
 */
internal val isDynamicColorSupported: Boolean = true

/**
 * 取系统基础色板（莫奈种子色来源）。
 *
 * 调用方拿到结果后照常交给 material-kolor 推导。
 */
@SuppressLint("NewApi")
internal fun dynamicBaseColorScheme(context: Context, dark: Boolean): ColorScheme = when {
    isDynamicColorSupported && dark -> dynamicDarkColorScheme(context)
    else -> dynamicLightColorScheme(context)
}
