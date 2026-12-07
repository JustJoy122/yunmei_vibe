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
