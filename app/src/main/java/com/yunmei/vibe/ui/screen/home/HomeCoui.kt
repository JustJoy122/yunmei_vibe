/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI 主题分支（实验）。
 *
 * 首页的 COUI 实现：结构对齐 Material 版（状态 Banner → 开门 → 打卡 → 取码），
 * 但容器、进度环与文字全部换成 COUI 的组件与配色。
 * 开门/打卡/取码合并进同一个 `AppCard` 卡片组，卡片间距与行间分隔线
 * 分别交给 `AppCard`（左右 16、下 16）与 COUI 的 `CardListGroup`。
 */

package com.yunmei.vibe.ui.screen.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import io.github.suqi8.coui.kmp.icon.COUIIcons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.icon.extended.Location
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Report
import io.github.suqi8.coui.kmp.icon.extended.Timer
import com.yunmei.vibe.R
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppConfirmDialog
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import com.yunmei.vibe.ui.component.dialog.confirmDialogVisuals
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.CompleteState
import io.github.suqi8.coui.kmp.basic.CompleteStateType
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 首页的 COUI 渲染。
 *
 * 与 Material 版保持同一信息结构（状态 Banner → 开门 → 打卡 → 取码）。
 * 普通卡片走 [AppCard]；状态 Banner 复用 Miuix 的 LockStatusCardMiuix（与 Miuix 版同一套样式），
 * 进度环用 Canvas 自绘，颜色取强调色。
 */
@Composable
fun HomePagerCoui(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    val topBar = rememberAppTopBarState()

    CouiScreenTemplate(
        title = stringResource(R.string.app_name),
        topBar = topBar,
        extraBottomPadding = bottomInnerPadding,
        // 打卡确认弹窗组合在模板内部的 overlay 槽里：COUI 的 OverlayDialog 往最近的
        // Scaffold 的弹层列表注册，写在模板外就找不到宿主，点了不会显示。
        overlayContent = {
            // 常驻挂载：signAsk 清空后仍保留节点，由 COUI 的 OverlayDialog 自己播完退场动画。
            // 用最近一次非空的 signAsk 渲染内容，show 状态由 signAsk 是否为空驱动。
            var lastSignAsk by remember { mutableStateOf(state.signAsk) }
            val signAskShowDialog = remember { mutableStateOf(state.signAsk != null) }
            LaunchedEffect(state.signAsk) {
                val ask = state.signAsk
                if (ask != null) lastSignAsk = ask
                signAskShowDialog.value = ask != null
            }
            lastSignAsk?.let { ask ->
                val visuals = confirmDialogVisuals(
                    title = stringResource(R.string.unlock_sign_ask_title),
                    content = stringResource(
                        R.string.unlock_sign_ask_msg,
                        ask.lastLocation.ifBlank { "—" },
                    ),
                    dismiss = stringResource(R.string.cancel),
                )
                AppConfirmDialog(
                    visuals = visuals,
                    confirm = { actions.onDismissSignAsk() },
                    dismiss = { actions.onDismissSignAsk() },
                    showDialog = signAskShowDialog,
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalCouiPageContentPadding.current),
        ) {
            // Banner 用 Miuix 原生实现（用户拍板的回退样式），它自己铺满父宽度，
            // 外层要补齐和 AppCard 一致的左右 16dp 与底部 16dp，否则会顶到屏幕边缘。
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
            ) {
                LockStatusCardMiuix(state = state, actions = actions, dynamicColor = true)
            }
            // 开门/打卡/取码共用一个 AppCard 卡片组。key 保持稳定：
            // unlock 恒有，sign/code 只在对应按钮出现时加入，条件行增减不会错位，
            // 其它行的交互状态与动画子树也不会被重建。分隔线由 CardListGroup 负责：
            // 三行都走 BasicComponent（官方行语义），组才会在 Head/Middle 行下方画线。
            AppCard {
                item(key = "unlock") { CouiUnlockCard(state = state, actions = actions) }
                if (state.showSignButton) {
                    item(key = "sign") { CouiSignCard(state = state, actions = actions) }
                }
                if (state.showCodeButton) {
                    item(key = "code") { CouiCodeCard(state = state, actions = actions) }
                }
            }
        }
    }
}

/**
 * 开门行：未设置默认门锁时整行禁用，外层卡片由 [AppCard] 统一提供。
 *
 * 进行中显示进度环；拿到终态后切到 COUI [CompleteState] 播一次成功/失败动画。
 * 整行可点，点击即重试 —— 重试时 ViewModel 把 `lastResult` 清回 None，于是又回到进度环。
 */
@Composable
private fun CouiUnlockCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val context = LocalContext.current

    // CardListGroup 只给登记到 LocalCardListItem 的行画分隔线；登记入口是 BasicComponent
    // (Component.kt:288-302)。裸 Column 收不到，所以整行改用 BasicComponent 自由内容重载，
    // 由它负责点击反馈与行位置；insideMargin 的起始 16dp 也是分隔线的起点。
    BasicComponent(
        insideMargin = PaddingValues(horizontal = 16.dp),
        enabled = enabled,
        onClick = {
            AppHaptics.perform(context, HapticType.TAP)
            actions.onOpenDoor()
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedContent(
                targetState = state.lastResult,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith
                        fadeOut(animationSpec = tween(140))
                },
                label = "unlock-result",
            ) { result ->
                when (result) {
                    UnlockResult.Success -> CompleteState(
                        title = stringResource(R.string.unlock_success),
                        subtitle = state.defaultLock
                            ?.let { it.label.ifBlank { it.mac } },
                        type = CompleteStateType.Success,
                    )

                    UnlockResult.Failed -> CompleteState(
                        title = stringResource(R.string.unlock_failed),
                        subtitle = state.statusText.ifBlank { null },
                        type = CompleteStateType.Failed,
                    )

                    UnlockResult.None -> CouiUnlockIdle(state = state, enabled = enabled)
                }
            }
        }
    }
}

/** 待机/进行中：进度环 + 百分比 + 状态文字 + 电量。 */
@Composable
private fun CouiUnlockIdle(
    state: HomeUiState,
    enabled: Boolean,
) {
    val scheme = COUITheme.colorScheme
    val shownBattery = state.battery ?: state.lock?.lockElectricity

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(124.dp)) {
            if (enabled) {
                CouiProgressRing(progress = state.progress / 100f)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (enabled) {
                    CouiText(
                        text = state.progress.toString() + "%",
                        style = COUITheme.textStyles.headlineM,
                        color = scheme.labelPrimary,
                    )
                }
                CouiText(
                    text = stringResource(R.string.unlock_open),
                    style = COUITheme.textStyles.bodyS,
                    color = scheme.labelSecondary,
                )
            }
        }
        CouiText(
            text = state.statusText.ifBlank { stringResource(R.string.unlock_ready) },
            style = COUITheme.textStyles.bodyL,
            color = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
            modifier = Modifier.padding(top = 12.dp),
        )
        if (shownBattery != null) {
            CouiText(
                text = stringResource(R.string.unlock_battery) + "：" + shownBattery + "%",
                style = COUITheme.textStyles.bodyS,
                color = scheme.labelSecondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
/** 自绘进度环：COUI 没有现成的环形进度，用 Canvas 画轨道 + 弧，颜色全取主题。 */
@Composable
private fun CouiProgressRing(progress: Float) {
    val scheme = COUITheme.colorScheme
    Canvas(modifier = Modifier.size(124.dp)) {
        val stroke = 8.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = scheme.sliderBackground,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke),
        )
        drawArc(
            color = scheme.primary,
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

/** 打卡行：标题 + 状态徽章，副标题给时段/已打时间与定位方式；外层卡片由 [AppCard] 统一提供。 */
@Composable
private fun CouiSignCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val scheme = COUITheme.colorScheme
    val context = LocalContext.current
    val status = state.signStatus

    val windowText = when {
        status == null -> null
        status.signed -> stringResource(R.string.unlock_sign_status_signed, status.signTime)
        status.hasWindow -> stringResource(
            R.string.unlock_sign_window,
            status.startTime.ifBlank { "—" },
            status.endTime.ifBlank { "—" },
        )
        else -> null
    }

    CouiRow(
        enabled = enabled,
        onClick = {
            AppHaptics.perform(context, HapticType.TAP)
            actions.onSign()
        },
        icon = COUIIcons.Location,
        titleContent = {
            CouiText(
                text = stringResource(R.string.unlock_sign),
                style = COUITheme.textStyles.bodyL,
                color = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
            )
            if (status != null) {
                Spacer(Modifier.width(8.dp))
                CouiBadge(signed = status.signed, enabled = enabled)
            }
        },
        supporting = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                windowText?.let {
                    CouiMeta(icon = COUIIcons.Timer, text = it, enabled = enabled)
                    Spacer(Modifier.width(10.dp))
                }
                CouiMeta(
                    icon = COUIIcons.Location,
                    text = state.signMessage ?: signLocationLabel(state.settings.signLocationMode),
                    enabled = enabled,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        },
    )
}

/** 取码行：点一下向服务端要一个当前可用的开门密码；外层卡片由 [AppCard] 统一提供。 */
@Composable
private fun CouiCodeCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val scheme = COUITheme.colorScheme
    val context = LocalContext.current

    CouiRow(
        enabled = enabled,
        onClick = {
            AppHaptics.perform(context, HapticType.TAP)
            actions.onGetCode()
        },
        icon = COUIIcons.Lock,
        titleContent = {
            CouiText(
                text = stringResource(R.string.unlock_get_code),
                style = COUITheme.textStyles.bodyL,
                color = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
            )
        },
        supporting = {
            CouiText(
                text = state.code ?: state.codeError ?: stringResource(R.string.unlock_code_hint),
                style = COUITheme.textStyles.bodyS,
                color = when {
                    state.codeError != null -> scheme.error
                    state.code != null -> scheme.primary
                    else -> scheme.labelSecondary
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

/**
 * COUI 的行：图标 + 标题 + 副标题，整行可点。
 *
 * 外层走官方 [BasicComponent] 自由内容重载：`CardListGroup` 只给 `BasicComponent` 行画
 * COUI 分隔线（官方 `CardListGroup.kt:68-76`），裸 `Row` 不登记 `LocalCardListItem`，
 * 组里永远不会为它画线。
 *
 * 图标不交给 `startAction`：官方只在 `startAction == null && !hasEnd` 时把 `dividerStart`
 * 设为 `insideMargin` 的起始（官方 `Component.kt:319-324`）；给了 `startAction` 时起点会推到
 * 「insideMargin 起始 + 图标宽 + StartActionSpacing」（官方 `Component.kt:391,465-466`），
 * 导致开门行与打卡/取码行的线起点不一致。这里把图标放进 content 的 Row：图标 22dp +
 * 间距 16dp（= `BasicComponentDefaults.StartActionSpacing`，官方 `Component.kt:637`），
 * 文字起点、行高与点击区不变，分隔线从卡片左 16dp（insideMargin start）起。
 */
@Composable
private fun CouiRow(
    enabled: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    titleContent: @Composable () -> Unit,
    supporting: @Composable () -> Unit,
) {
    val scheme = COUITheme.colorScheme
    BasicComponent(
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        enabled = enabled,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CouiIcon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) { titleContent() }
                Box(modifier = Modifier.padding(top = 3.dp)) { supporting() }
            }
        }
    }
}

/** 打卡状态小徽章：已打卡走强调色，未打卡走中性面。 */
@Composable
private fun CouiBadge(signed: Boolean, enabled: Boolean) {
    val scheme = COUITheme.colorScheme
    // 容器与文字都取官方语义 token，不再对 primary / containerSolid 自加 alpha：
    // - 已打卡：containerThemeHalftone（COUI couiColorContainerThemeHalftone，浅色 15% / 深色 25%）
    //   + labelTheme（主题色标签，官方「Theme-colored labels」）；
    // - 未打卡：containerSolid（中性容器）+ labelSecondary（次级标签）；
    // - 禁用：container8（官方 Chip 的 disabledContainerColor，半透明容器）+ disabledNeutral
    //   （官方禁用中性内容色）。
    val container = when {
        !enabled -> scheme.container8
        signed -> scheme.containerThemeHalftone
        else -> scheme.containerSolid
    }
    val content = when {
        !enabled -> scheme.disabledNeutral
        signed -> scheme.labelTheme
        else -> scheme.labelSecondary
    }
    Box(
        modifier = Modifier
            .background(container, RoundedCornerShape(COUIRoundCorner.Full))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        CouiText(
            text = stringResource(
                if (signed) R.string.unlock_sign_badge_signed else R.string.unlock_sign_badge_unsigned
            ),
            style = COUITheme.textStyles.caption,
            color = content,
        )
    }
}

/** 副标题里的小图标 + 小字，超出一行省略。 */
@Composable
private fun CouiMeta(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = COUITheme.colorScheme
    val tint = if (enabled) scheme.labelSecondary else scheme.labelTertiary
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        CouiIcon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        CouiText(
            text = text,
            style = COUITheme.textStyles.bodyS,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
        )
    }
}
