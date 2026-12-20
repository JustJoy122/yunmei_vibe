/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI-Itos 引擎（实验）。
 *
 * 首页的 Itos 实现：结构对齐 Material 版（状态 Banner → 开门 → 打卡 → 取码），
 * 但容器、进度环与文字全部换成 Itos 引擎的组件与配色。
 * 开门/打卡/取码合并进同一个 `AppCard` 卡片组，卡片间距与行间分隔线
 * 分别交给 `AppCard`（左右 16、下 16）与卡片组容器。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.yunmei.vibe.R
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppConfirmDialog
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.dialog.confirmDialogVisuals
import com.yunmei.vibe.ui.engine.coui.itos.ItosBasicComponent
import com.yunmei.vibe.ui.engine.coui.itos.ItosCompleteState
import com.yunmei.vibe.ui.engine.coui.itos.ItosCompleteStateType
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosRoundCorner
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.home.HomeActions
import com.yunmei.vibe.ui.screen.home.HomeUiState
import com.yunmei.vibe.ui.screen.home.LockStatusCardMiuix
import com.yunmei.vibe.ui.screen.home.UnlockResult
import com.yunmei.vibe.ui.screen.home.signLocationLabel

/**
 * 首页的 Itos 渲染。
 *
 * 与 Material 版保持同一信息结构（状态 Banner → 开门 → 打卡 → 取码）。
 * 普通卡片走 [AppCard]；状态 Banner 复用 Miuix 的 LockStatusCardMiuix（与 Miuix 版同一套样式），
 * 进度环用 Canvas 自绘，颜色取强调色。
 */
@Composable
fun HomePagerItos(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    val topBar = rememberAppTopBarState()

    ItosScreenTemplate(
        title = stringResource(R.string.app_name),
        topBar = topBar,
        extraBottomPadding = bottomInnerPadding,
        // 打卡确认弹窗组合在模板内部的 overlay 槽里：弹层宿主在模板内部，
        // 写在模板外就找不到宿主，点了不会显示。
        overlayContent = {
            // 常驻挂载：signAsk 清空后仍保留节点，播完退场动画。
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
                .padding(LocalItosPageContentPadding.current),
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
            // 其它行的交互状态与动画子树也不会被重建。分隔线由卡片组负责：
            // 三行都走 ItosBasicComponent（官方行语义），组才会在 Head/Middle 行下方画线。
            AppCard {
                item(key = "unlock") { ItosUnlockCard(state = state, actions = actions) }
                if (state.showSignButton) {
                    item(key = "sign") { ItosSignCard(state = state, actions = actions) }
                }
                if (state.showCodeButton) {
                    item(key = "code") { ItosCodeCard(state = state, actions = actions) }
                }
            }
        }
    }
}

/**
 * 开门行：未设置默认门锁时整行禁用，外层卡片由 [AppCard] 统一提供。
 *
 * 进行中显示进度环；拿到终态后切到 Itos [ItosCompleteState] 播一次成功/失败动画。
 * 整行可点，点击即重试 —— 重试时 ViewModel 把 `lastResult` 清回 None，于是又回到进度环。
 */
@Composable
private fun ItosUnlockCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val context = LocalContext.current

    // 卡片组只给登记到列表行语义的行画分隔线；登记入口是 ItosBasicComponent。
    // 裸 Column 收不到，所以整行改用 ItosBasicComponent 自由内容重载，
    // 由它负责点击反馈与行位置；insideMargin 的起始 16dp 也是分隔线的起点。
    ItosBasicComponent(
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
                    UnlockResult.Success -> ItosCompleteState(
                        title = stringResource(R.string.unlock_success),
                        subtitle = state.defaultLock
                            ?.let { it.label.ifBlank { it.mac } },
                        type = ItosCompleteStateType.Success,
                    )

                    UnlockResult.Failed -> ItosCompleteState(
                        title = stringResource(R.string.unlock_failed),
                        subtitle = state.statusText.ifBlank { null },
                        type = ItosCompleteStateType.Failed,
                    )

                    UnlockResult.None -> ItosUnlockIdle(state = state, enabled = enabled)
                }
            }
        }
    }
}

/** 待机/进行中：进度环 + 百分比 + 状态文字 + 电量。 */
@Composable
private fun ItosUnlockIdle(
    state: HomeUiState,
    enabled: Boolean,
) {
    val scheme = ItosTheme.colorScheme
    val shownBattery = state.battery ?: state.lock?.lockElectricity

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(124.dp)) {
            if (enabled) {
                ItosProgressRing(progress = state.progress / 100f)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (enabled) {
                    ItosText(
                        text = state.progress.toString() + "%",
                        style = ItosTheme.textStyles.headlineM,
                        color = scheme.labelPrimary,
                    )
                }
                ItosText(
                    text = stringResource(R.string.unlock_open),
                    style = ItosTheme.textStyles.bodyS,
                    color = scheme.labelSecondary,
                )
            }
        }
        ItosText(
            text = state.statusText.ifBlank { stringResource(R.string.unlock_ready) },
            style = ItosTheme.textStyles.bodyL,
            color = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
            modifier = Modifier.padding(top = 12.dp),
        )
        if (shownBattery != null) {
            ItosText(
                text = stringResource(R.string.unlock_battery) + "：" + shownBattery + "%",
                style = ItosTheme.textStyles.bodyS,
                color = scheme.labelSecondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** 自绘进度环：没有现成的环形进度，用 Canvas 画轨道 + 弧，颜色全取主题。 */
@Composable
private fun ItosProgressRing(progress: Float) {
    val scheme = ItosTheme.colorScheme
    Canvas(modifier = Modifier.size(124.dp)) {
        val stroke = 8.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = scheme.outlineVariant,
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
private fun ItosSignCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val scheme = ItosTheme.colorScheme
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

    ItosRow(
        enabled = enabled,
        onClick = {
            AppHaptics.perform(context, HapticType.TAP)
            actions.onSign()
        },
        icon = ItosIcons.Location,
        titleContent = {
            ItosText(
                text = stringResource(R.string.unlock_sign),
                style = ItosTheme.textStyles.bodyL,
                color = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
            )
            if (status != null) {
                Spacer(Modifier.width(8.dp))
                ItosBadge(signed = status.signed, enabled = enabled)
            }
        },
        supporting = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                windowText?.let {
                    ItosMeta(icon = ItosIcons.Timer, text = it, enabled = enabled)
                    Spacer(Modifier.width(10.dp))
                }
                ItosMeta(
                    icon = ItosIcons.Location,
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
private fun ItosCodeCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val scheme = ItosTheme.colorScheme
    val context = LocalContext.current

    ItosRow(
        enabled = enabled,
        onClick = {
            AppHaptics.perform(context, HapticType.TAP)
            actions.onGetCode()
        },
        icon = ItosIcons.Lock,
        titleContent = {
            ItosText(
                text = stringResource(R.string.unlock_get_code),
                style = ItosTheme.textStyles.bodyL,
                color = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
            )
        },
        supporting = {
            ItosText(
                text = state.code ?: state.codeError ?: stringResource(R.string.unlock_code_hint),
                style = ItosTheme.textStyles.bodyS,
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
 * Itos 的行：图标 + 标题 + 副标题，整行可点。
 *
 * 外层走 [ItosBasicComponent] 自由内容重载：卡片组只给 `ItosBasicComponent` 行画分隔线，
 * 裸 `Row` 不登记列表行语义，组里永远不会为它画线。
 *
 * 图标不交给 `startAction`：官方只在 `startAction == null && !hasEnd` 时把 `dividerStart`
 * 设为 `insideMargin` 的起始；给了 `startAction` 时起点会推到
 * 「insideMargin 起始 + 图标宽 + StartActionSpacing」，
 * 导致开门行与打卡/取码行的线起点不一致。这里把图标放进 content 的 Row：图标 22dp +
 * 间距 16dp，文字起点、行高与点击区不变，分隔线从卡片左 16dp（insideMargin start）起。
 */
@Composable
private fun ItosRow(
    enabled: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    titleContent: @Composable () -> Unit,
    supporting: @Composable () -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    ItosBasicComponent(
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        enabled = enabled,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ItosIcon(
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
private fun ItosBadge(signed: Boolean, enabled: Boolean) {
    val scheme = ItosTheme.colorScheme
    val container = when {
        !enabled -> scheme.container.copy(alpha = 0.5f)
        signed -> scheme.primary.copy(alpha = 0.15f)
        else -> scheme.container
    }
    val content = when {
        !enabled -> scheme.labelTertiary
        signed -> scheme.primary
        else -> scheme.labelSecondary
    }
    Box(
        modifier = Modifier
            .background(container, RoundedCornerShape(ItosRoundCorner.Full))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        ItosText(
            text = stringResource(
                if (signed) R.string.unlock_sign_badge_signed else R.string.unlock_sign_badge_unsigned
            ),
            style = ItosTheme.textStyles.caption,
            color = content,
        )
    }
}

/** 副标题里的小图标 + 小字，超出一行省略。 */
@Composable
private fun ItosMeta(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = ItosTheme.colorScheme
    val tint = if (enabled) scheme.labelSecondary else scheme.labelTertiary
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        ItosIcon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        ItosText(
            text = text,
            style = ItosTheme.textStyles.bodyS,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
        )
    }
}
