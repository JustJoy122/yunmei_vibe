/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 使用该模式原生的滑块设置行。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider as MaterialSlider
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedSliderItem
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.preference.SliderPreference as CouiSliderPreference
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
 * COUI 走 COUI 原生 `SliderPreference`（行内只有标题与数值，滑轨由库组件负责，自带刻度与吸附）；
 * Miuix 走 `ArrowPreference + Slider`（行内只有标题与数值，滑轨挂在 bottomAction 里）。
 *
 * 三种模式的参数并不完全对称，这里按「宁多给几个可选参数、也不在调用方写 when」的原则做了处理：
 * - [holdDownState]：仅 Miuix / COUI 有意义，表示滑块处于「按下并展开」的取值态（通常是数值输入弹窗开着）；
 * - [keyPoints] / [magnetThreshold]：Miuix 与 COUI 有意义，用于刻度点与吸附；Material 的分段滑轨没有对应能力，
 *   传进来会被忽略——但**不要**因为忽略就传空，页面缩放这类需要 80/90/100/110 吸附的地方必须传，
 *   否则 Miuix 与 COUI 两侧会丢掉刻度点。
 */
@Composable
fun AppSlider(
    modifier: Modifier = Modifier,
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

        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            AppSliderItos(
                modifier = modifier,
                title = title,
                value = value,
                valueRange = valueRange,
                onValueChangeFinished = onValueChangeFinished,
                valueText = valueText,
                icon = icon,
                summary = summary,
                steps = steps,
                enabled = enabled,
            )
        } else {
            // 拖动期间只改本地值，松手才回调，避免每一帧都写偏好 + 整屏重组。
            var sliderValue by remember(value) {
                mutableFloatStateOf(value.coerceIn(valueRange.start, valueRange.endInclusive))
            }
            CouiSliderPreference(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                modifier = modifier,
                title = title,
                summary = summary,
                startAction = icon?.let {
                    {
                        CouiIcon(
                            imageVector = it,
                            contentDescription = title,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                },
                valueText = valueText,
                onClick = { onClickValue?.invoke() },
                holdDownState = holdDownState,
                enabled = enabled,
                valueRange = valueRange,
                steps = steps,
                onValueChangeFinished = { onValueChangeFinished(sliderValue) },
                showKeyPoints = keyPoints.isNotEmpty(),
                keyPoints = keyPoints.ifEmpty { null },
                magnetThreshold = magnetThreshold,
            )
        }

        else -> {
            // 拖动期间只改本地值，松手才回写偏好，避免每一帧都写盘 + 整屏重组。
            var sliderValue by remember(value) {
                mutableFloatStateOf(value.coerceIn(valueRange.start, valueRange.endInclusive))
            }
            ArrowPreference(
                title = title,
                modifier = modifier,
                summary = summary,
                startAction = icon?.let {
                    {
                        Icon(
                            imageVector = it,
                            contentDescription = title,
                            modifier = Modifier.padding(end = 6.dp),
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

/**
 * Itos 引擎的滑块行：用 Material3 的 [MaterialSlider]（颜色来自 ItosTemplateTheme 提供的
 * MaterialTheme 色板），标题/数值/摘要排成一行放在滑轨上方。
 */
@Composable
private fun AppSliderItos(
    modifier: Modifier,
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChangeFinished: (Float) -> Unit,
    valueText: String,
    icon: ImageVector?,
    summary: String?,
    steps: Int,
    enabled: Boolean,
) {
    var sliderValue by remember(value) {
        mutableFloatStateOf(value.coerceIn(valueRange.start, valueRange.endInclusive))
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    MaterialIcon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(modifier = Modifier.padding(start = if (icon != null) 8.dp else 0.dp)) {
                    MaterialText(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (summary != null) {
                        MaterialText(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            MaterialText(
                text = valueText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        MaterialSlider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onValueChangeFinished(sliderValue) },
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        )
    }
}
