package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Modifier
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.basic.Slider as CouiSlider
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedSliderItem
import com.yunmei.vibe.ui.LocalUiMode
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

/**
 * 滑块的统一中间件。
 *
 * Material 走 [SegmentedSliderItem]（分段卡片里的一行，滑轨内嵌在行内，跨步与松手由组件自己播触感）；
 * Miuix 走 `ArrowPreference + Slider`（行内只有标题与数值，滑轨挂在 bottomAction 里）。
 *
 * 两边参数并不完全对称，这里按「宁多给几个可选参数、也不在调用方写 when」的原则做了处理：
 * - [holdDownState]：仅 Miuix 有意义，表示滑轨处于「按下并展开」的取值态（通常是数值输入弹窗开着）；
 * - [keyPoints] / [magnetThreshold]：仅 Miuix 有意义，用于刻度点与吸附；Material 的分段滑轨没有对应能力，
 *   传进来会被忽略——但**不要**因为忽略就传空，页面缩放这类需要 80/90/100/110 吸附的地方必须传，
 *   否则 Miuix 侧会丢掉刻度点。
 */
@Composable
fun AppSlider(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChangeFinished: (Float) -> Unit,
    valueText: String,
    icon: ImageVector? = null,
    summary: String? = null,
    steps: Int = 0,
    enabled: Boolean = true,
    onClickValue: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    keyPoints: List<Float> = emptyList(),
    magnetThreshold: Float = 0f,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedSliderItem(
            icon = icon,
            title = title,
            summary = summary,
            value = value,
            valueRange = valueRange,
            steps = steps,
            valueText = valueText,
            enabled = enabled,
            onClickValue = onClickValue,
            onValueChangeFinished = onValueChangeFinished,
        )

        UiMode.Coui -> {
            var sliderValue by remember(value) {
                mutableFloatStateOf(value.coerceIn(valueRange.start, valueRange.endInclusive))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    icon?.let {
                        CouiIcon(
                            imageVector = it,
                            contentDescription = title,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        CouiText(text = title)
                        summary?.let {
                            CouiText(
                                text = it,
                                modifier = Modifier.padding(top = 2.dp),
                                fontSize = 12.sp,
                            )
                        }
                    }
                    CouiText(text = valueText, modifier = Modifier.padding(start = 8.dp))
                }
                CouiSlider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = { onValueChangeFinished(sliderValue) },
                    valueRange = valueRange,
                    steps = steps,
                    enabled = enabled,
                    showKeyPoints = keyPoints.isNotEmpty(),
                    keyPoints = keyPoints.ifEmpty { null },
                    magnetThreshold = magnetThreshold,
                )
            }
        }

        else -> {
            // 拖动期间只改本地值，松手才回写偏好，避免每一帧都写盘 + 整屏重组。
            var sliderValue by remember(value) {
                mutableFloatStateOf(value.coerceIn(valueRange.start, valueRange.endInclusive))
            }
            val context = LocalContext.current
            ArrowPreference(
                title = title,
                summary = summary,
                startAction = icon?.let {
                    {
                        Icon(
                            imageVector = it,
                            contentDescription = title,
                            tint = colorScheme.onBackground,
                        )
                    }
                },
                endActions = {
                    Text(
                        text = valueText,
                        color = colorScheme.onSurfaceVariantActions,
                    )
                },
                enabled = enabled,
                onClick = { onClickValue?.invoke() },
                holdDownState = holdDownState,
                bottomAction = {
                    Slider(
                        value = sliderValue,
                        onValueChange = { sliderValue = it },
                        onValueChangeFinished = { onValueChangeFinished(sliderValue) },
                        valueRange = valueRange,
                        showKeyPoints = keyPoints.isNotEmpty(),
                        keyPoints = keyPoints,
                        magnetThreshold = magnetThreshold,
                        hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                        enabled = enabled,
                    )
                },
            )
        }
    }
}

/** 保留给需要自定义行内数值渲染的调用方使用的占位类型（当前未使用，勿删以免未来签名变化）。 */
@Suppress("unused")
private typealias AppSliderRowScope = RowScope
