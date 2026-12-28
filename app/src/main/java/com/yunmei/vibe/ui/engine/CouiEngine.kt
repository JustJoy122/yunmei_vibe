package com.yunmei.vibe.ui.engine

import androidx.compose.runtime.staticCompositionLocalOf
import com.yunmei.vibe.ui.CouiLibrary
import com.yunmei.vibe.ui.UiMode

/**
 * Resolved rendering engine for the current frame.
 *
 * [UiMode.Coui] is split into two completely independent engines. Material and
 * Miuix never read [CouiLibrary], so a stale COUI sub-preference cannot affect
 * those themes.
 */
sealed interface CouiEngine {
    data object Material : CouiEngine
    data object Miuix : CouiEngine
    data object CouiSuqi8 : CouiEngine
    data object CouiItos : CouiEngine

    val isItos: Boolean get() = this == CouiItos
    val isSuqi8: Boolean get() = this == CouiSuqi8

    companion object {
        fun resolve(mode: UiMode, library: CouiLibrary): CouiEngine = when (mode) {
            UiMode.Material -> Material
            UiMode.Miuix -> Miuix
            UiMode.Coui -> when (library) {
                CouiLibrary.Suqi8 -> CouiSuqi8
                CouiLibrary.Itos -> CouiItos
            }
        }
    }
}

val LocalCouiEngine = staticCompositionLocalOf<CouiEngine> { CouiEngine.CouiSuqi8 }
