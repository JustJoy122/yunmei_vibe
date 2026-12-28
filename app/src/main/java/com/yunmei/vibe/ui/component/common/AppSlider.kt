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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.slider.Slider as KitSlider
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedSliderItem
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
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
                onClickValue = onClickValue,
                holdDownState = holdDownState,
                keyPoints = keyPoints,
                magnetThreshold = magnetThreshold,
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
 * Itos 引擎的滑块行：滑轨改用 Kit 官方 `com.itos.coui.slider.Slider`（走 [ItosTheme] 的
 * accent/controlAccent 配色与跟手材质）；标题/摘要/数值按 Kit 行规范用
 * `CouiText(kind = ItemTitle/ItemSummary/ItemValue)`，图标用 [ItosIcon]；
 * 行容器对齐 Kit `Item`：水平 16dp 内边距、最小高 48dp、图标后 16dp 间距。
 *
 * Kit `Slider` 公开签名没有 Miuix/suqi8 的 `keyPoints` / `magnetThreshold` / `holdDownState`：
 * - `keyPoints` + `magnetThreshold`：在 [KitSlider] 的 onValueChange 里按相同语义本地吸附
 *   （距任一 keyPoint 不超过阈值就落到该点），不改变松手回调；
 * - `holdDownState`：Kit 没有「按住展开数值输入」状态，仅保留参数以兼容调用方（登记为 Kit 缺口）；
 * - `onClickValue`：挂在右侧数值文本上（胶囊点击区），点击仍可打开数值输入。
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
    onClickValue: (() -> Unit)?,
    holdDownState: Boolean,
    keyPoints: List<Float>,
    magnetThreshold: Float,
) {
    val scheme = ItosTheme.colorScheme
    val dark = ItosTheme.isDark
    val valueInteraction = remember { MutableInteractionSource() }
    var sliderValue by remember(value) {
        mutableFloatStateOf(value.coerceIn(valueRange.start, valueRange.endInclusive))
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    ItosIcon(
                        imageVector = icon,
                        contentDescription = title,
                        modifier = Modifier.size(24.dp),
                        tint = scheme.onSurfaceVariant,
                    )
                }
                Column(modifier = Modifier.padding(start = if (icon != null) 16.dp else 0.dp)) {
                    KitText(
                        text = title,
                        kind = CouiTextKind.ItemTitle,
                        color = scheme.onSurface,
                    )
                    if (summary != null) {
                        KitText(
                            text = summary,
                            kind = CouiTextKind.ItemSummary,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
            KitText(
                text = valueText,
                kind = CouiTextKind.ItemValue,
                color = scheme.onSurfaceVariant,
                modifier = if (onClickValue != null) {
                    Modifier
                        .clip(CouiCapsuleShape)
                        .couiButtonFeedback(dark = dark, interactionSource = valueInteraction)
                        .clickable(
                            interactionSource = valueInteraction,
                            indication = null,
                            enabled = enabled,
                            role = Role.Button,
                            onClick = onClickValue,
                        )
                } else {
                    Modifier
                },
            )
        }
        KitSlider(
            value = sliderValue,
            onValueChange = { raw ->
                val snapped = if (keyPoints.isEmpty() || magnetThreshold <= 0f) {
                    raw
                } else {
                    keyPoints.firstOrNull { kotlin.math.abs(it - raw) <= magnetThreshold } ?: raw
                }
                sliderValue = snapped.coerceIn(valueRange.start, valueRange.endInclusive)
            },
            onValueChangeFinished = { onValueChangeFinished(sliderValue) },
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
    }
}
