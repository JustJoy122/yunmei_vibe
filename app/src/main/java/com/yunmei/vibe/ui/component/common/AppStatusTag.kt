package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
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
        UiMode.Material -> AppStatusTagMaterial(label, backgroundColor, contentColor, modifier)
        UiMode.Miuix -> AppStatusTagMiuix(label, backgroundColor, contentColor, modifier)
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
