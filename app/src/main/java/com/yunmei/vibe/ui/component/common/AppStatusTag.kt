package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.shape.CouiShape
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import androidx.compose.material3.Text as MaterialText

/**
 * 状态徽标（门锁卡片上的默认锁名等）。
 *
 * 对外只有 [label] / [backgroundColor] / [contentColor]，两套主题的差异（圆角、字阶、
 * 内边距）封装在内部：调用方不需要知道当前是哪个 UI 模式。
 *
 * 两种实现的外观逐项保留自各自的原始版本：
 * - Material：`RoundedCornerShape(4.dp)` + `labelSmallEmphasized` + 右外边距 4dp；
 * - Miuix：`RoundedCornerShape(6.dp)` + `9.sp / FontWeight(750)`，无右外边距。
 */
@Composable
fun AppStatusTag(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    when (LocalUiMode.current) {
        // 当前唯一调用方 HomeMaterial 只在 Material 下渲染，COUI/Itos 分支为兼容保留。
        // Itos 单独走 EO StatusTagCoui 的语义组合，不再与 suqi8 COUI 共用同一份。
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            AppStatusTagItos(label, backgroundColor, contentColor, modifier)
        } else {
            AppStatusTagCoui(label, backgroundColor, contentColor, modifier)
        }
        UiMode.Material -> AppStatusTagMaterial(label, backgroundColor, contentColor, modifier)
        else -> AppStatusTagMiuix(label, backgroundColor, contentColor, modifier)
    }
}

/**
 * Itos：对齐 ItosEO `component/statustag/StatusTagCoui.kt:15-39` 的原样组合——
 * `CouiShape(6.dp)` 底 + `labelSmallEmphasized` + 内边距 4/2dp + 右外边距 4dp。
 */
@Composable
private fun AppStatusTagItos(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .padding(end = 4.dp)
            .background(color = backgroundColor, shape = CouiShape(6.dp))
    ) {
        MaterialText(
            text = label,
            modifier = Modifier.padding(vertical = 2.dp, horizontal = 4.dp),
            style = MaterialTheme.typography.labelSmallEmphasized,
            color = contentColor,
        )
    }
}

@Composable
private fun AppStatusTagMaterial(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .padding(end = 4.dp)
            .background(color = backgroundColor, shape = RoundedCornerShape(4.dp))
    ) {
        MaterialText(
            text = label,
            modifier = Modifier.padding(vertical = 2.dp, horizontal = 4.dp),
            style = MaterialTheme.typography.labelSmallEmphasized,
            color = contentColor,
        )
    }
}

@Composable
private fun AppStatusTagMiuix(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .background(color = backgroundColor, shape = RoundedCornerShape(6.dp))
    ) {
        MiuixText(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            text = label,
            color = contentColor,
            fontSize = 9.sp,
            fontWeight = FontWeight(750),
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * COUI：coui 2.1.0 尚未发布官方 `TagView`，这里用 COUI 的圆角与文字组件绘制同样式的标签，
 * 颜色由调用方按 COUI 语义色（primary / onPrimary）传入。
 */
@Composable
private fun AppStatusTagCoui(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(COUIRoundCorner.XS))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        CouiText(
            text = label,
            style = COUITheme.textStyles.caption,
            color = contentColor,
            maxLines = 1,
        )
    }
}
