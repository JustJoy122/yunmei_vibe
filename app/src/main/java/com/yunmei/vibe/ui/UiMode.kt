package com.yunmei.vibe.ui

import androidx.compose.runtime.staticCompositionLocalOf

enum class UiMode(val value: String) {
    Miuix("miuix"),
    Material("material"),

    /** 实验分支：suqi8 的 compose-coui-ui（COUI）主题。 */
    Coui("coui");

    companion object {
        fun fromValue(value: String): UiMode = when (value) {
            Material.value -> Material
            Coui.value -> Coui
            else -> Miuix
        }

        val DEFAULT_VALUE = Miuix.value
    }
}

val LocalUiMode = staticCompositionLocalOf { UiMode.Miuix }

/**
 * COUI 组件库实现。仅在 [UiMode.Coui] 下生效；其它主题始终沿用各自原有实现。
 *
 * 默认值是 suqi8/coui，既有用户的偏好与行为保持不变。
 */
enum class CouiLibrary(val value: String) {
    Suqi8("suqi8"),
    CouiKit("coui_kit");

    companion object {
        const val DEFAULT_VALUE = "suqi8"

        fun fromValue(value: String): CouiLibrary = entries.firstOrNull { it.value == value } ?: Suqi8
    }
}

val LocalCouiLibrary = staticCompositionLocalOf { CouiLibrary.Suqi8 }
