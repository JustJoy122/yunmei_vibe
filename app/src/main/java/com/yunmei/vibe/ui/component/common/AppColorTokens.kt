package com.yunmei.vibe.ui.component.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.itos.coui.theme.CouiTheme
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 跨主题的语义色桥。
 *
 * 这两套主题都提供 `onBackground` / `onSurfaceVariant` 这类同名语义色，只是挂在不同的主题对象上。
 * 页面里出现「只是想拿一个前景色、却被迫写一个 `if (LocalUiMode.current == ...)`」时，用它把
 * 分派收进组件层——一个色值不值得为它保留一处 `when`。
 *
 * 注意：只覆盖两套主题都**存在且语义一致**的角色。某一侧没有的角色（例如 Material 的
 * `surfaceContainerHigh`）不要往这里加，加了就是在掩盖真实差异。
 */
@Composable
fun appOnBackground(): Color = when {
    LocalUiMode.current == UiMode.Material -> MaterialTheme.colorScheme.onBackground
    // Itos 引擎：前景色直接取 Kit 方案的 onSurface（ItosTemplateTheme 以云莓取色写入 CouiTheme）。
    LocalUiMode.current == UiMode.Coui && LocalCouiEngine.current == CouiEngine.CouiItos ->
        CouiTheme.colorScheme.onSurface
    else -> colorScheme.onBackground
}

/**
 * 非莫奈模式（Miuix 关闭「莫奈取色」）下首页「默认门锁已就绪」横幅的固定配色。
 *
 * 这里不是主题色：莫奈开启时用 `colorScheme.primary` / `secondaryContainer`，
 * 关闭后需要一组不随壁纸变化的品牌绿，故集中在此处而不是散落在页面里。
 */
object AppBannerColors {
    /** 成功图标（浅色 / 深色通用）。 */
    val okIcon = Color(0xFF36D167)

    /** 成功横幅底色（深色）。 */
    val okContainerDark = Color(0xFF1A3825)

    /** 成功横幅底色（浅色）。 */
    val okContainerLight = Color(0xFFDFFAE4)
}
