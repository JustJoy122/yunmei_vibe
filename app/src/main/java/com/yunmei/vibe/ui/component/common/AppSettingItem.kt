/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于「统一组件」层：对外只暴露一套参数，内部按当前界面模式
 * 使用该模式原生的设置行组件，不做外观抹平。
 */

package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.component.material.SegmentedSwitchItem
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.itos.coui.switch.Switch as KitSwitch
import com.itos.coui.icon.Icon as KitIcon
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.preference.SwitchPreference as CouiSwitchPreference
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 通用「带开关的设置行」。
 *
 * 对外参数与调用姿势固定：图标 + 标题 + 说明 + 选中态 + 切换回调。
 * 内部不做任何自绘：
 * - Material 下走 [SegmentedSwitchItem]，由它负责分段卡片外观、行高与触感；
 * - COUI 下走 COUI 原生 `SwitchPreference`，由它负责行内边距、按下态与触感；
 * - Miuix 下走 miuix 的 [SwitchPreference]，由它负责卡片行、开关动画与内边距。
 *
 * 三种模式下「点行任意位置」都能切换，这是原生组件本来就有的行为，
 * 不是本层额外加的。
 */
@Composable
fun AppSettingItem(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    title: String,
    summary: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    hapticScene: HapticType? = HapticType.TOGGLE,
    onCheckedChange: (Boolean) -> Unit,
) {
    if (LocalCouiEngine.current == CouiEngine.CouiItos) {
        // 整行拥有唯一的 Switch 语义与点击手势，开关只负责外观和拖动；
        // 与 ItosEO SegmentedSwitchItem 相同，避免行与开关成为两个可点节点。
        // 按 Kit `couiButtonFeedback` 的契约：同一个 interactionSource 交给唯一的 toggleable owner，
        // 反馈本身不创建点击/提交业务（此前 KitItem 走 onClick=null 路径，整行没有任何 list 按下反馈）。
        val context = androidx.compose.ui.platform.LocalContext.current
        val interactionSource = remember { MutableInteractionSource() }
        val edges = LocalItosListEdges.current
        val iconScale = LocalItosListIconScale.current
        val scheme = ItosTheme.colorScheme
        val titleColor = if (enabled) scheme.labelPrimary else scheme.disabledContent
        val summaryColor = if (enabled) scheme.labelSecondary else scheme.disabledContent
        KitItem(
            modifier = edges.applyMinHeight(modifier)
                .couiButtonFeedback(
                    interactionSource = interactionSource,
                    enabled = enabled,
                    list = true,
                )
                .toggleable(
                    value = checked,
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = { next ->
                        if (hapticScene != null) {
                            AppHaptics.perform(context, hapticScene)
                        }
                        onCheckedChange(next)
                    },
                ),
            contentPadding = edges.contentPadding,
            title = { KitText(text = title, kind = CouiTextKind.ItemTitle, color = titleColor) },
            summary = summary?.let {
                { KitText(text = it, kind = CouiTextKind.ItemSummary, color = summaryColor) }
            },
            icon = icon?.let {
                {
                    // 与 ItosEO CouiListItem 同口径：图标 contentDescription 用行标题；
                    // 图标缩放跟随 ItosEO LocalCouiListIconScale（设置页 0.95f，其余页面 1f），只缩放绘制不占布局。
                    val content: @Composable () -> Unit = {
                        KitIcon(
                            imageVector = it,
                            contentDescription = title,
                            tint = titleColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    if (iconScale == 1f) content() else Box(Modifier.scale(iconScale)) { content() }
                }
            },
            trailing = {
                KitSwitch(
                    checked = checked,
                    onCheckedChange = null,
                    enabled = enabled,
                    interactionSource = interactionSource,
                    onDragCheckedChange = onCheckedChange,
                    hapticFeedbackEnabled = hapticScene != null,
                )
            },
            onClick = null,
            enabled = enabled,
        )
        return
    }
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedSwitchItem(
            icon = icon,
            title = title,
            summary = summary,
            checked = checked,
            enabled = enabled,
            // SegmentedSwitchItem 自带一次触感且无法关闭，这里按默认档原样传。
            hapticScene = hapticScene ?: HapticType.TOGGLE,
            onCheckedChange = onCheckedChange,
        )

        // COUI 的 SwitchPreference 内部已调用 rememberCouiHaptic()，
        // 这里不能再播 AppHaptics，否则一次点击会震两下。
        UiMode.Coui -> CouiSwitchPreference(
            checked = checked,
            onCheckedChange = onCheckedChange,
            title = title,
            modifier = modifier,
            summary = summary,
            startAction = icon?.let {
                {
                    CouiIcon(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
            enabled = enabled,
        )

        else -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            SwitchPreference(
                title = title,
                modifier = modifier,
                summary = summary,
                startAction = icon?.let {
                    {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp),
                            tint = MiuixTheme.colorScheme.onBackground,
                        )
                    }
                },
                checked = checked,
                enabled = enabled,
                onCheckedChange = { next ->
                    if (hapticScene != null) {
                        AppHaptics.perform(context, hapticScene)
                    }
                    onCheckedChange(next)
                },
            )
        }
    }
}
