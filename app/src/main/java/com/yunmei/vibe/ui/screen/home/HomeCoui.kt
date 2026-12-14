/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI 主题分支（实验）。
 *
 * 首页的 COUI 实现：结构对齐 Material 版（状态 Banner → 开门 → 打卡 → 取码），
 * 但容器、进度环与文字全部换成 COUI 的组件与配色。
 * 卡片间距不再由页面手写，全部交给 `AppCard`（左右 16、下 16）。
 */

package com.yunmei.vibe.ui.screen.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.icon.extended.Location
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Report
import io.github.suqi8.coui.kmp.icon.extended.Timer
import com.yunmei.vibe.R
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.data.model.UnitCodes
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppStatusTag
import com.yunmei.vibe.ui.component.common.AppConfirmDialog
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import com.yunmei.vibe.ui.component.dialog.confirmDialogVisuals
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CompleteState
import io.github.suqi8.coui.kmp.basic.CompleteStateType
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 首页的 COUI 渲染。
 *
 * 与 Material 版保持同一信息结构（状态 Banner → 开门 → 打卡 → 取码），
 * 差异只在容器与配色：普通卡片走 [AppCard]，状态 Banner 是彩色底所以仍用
 * COUI [Card] 自定 `colors`；进度环用 Canvas 自绘，颜色取强调色。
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
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalCouiPageContentPadding.current),
        ) {
            CouiLockStatusCard(state = state, actions = actions)
            CouiUnlockCard(state = state, actions = actions)
            if (state.showSignButton) {
                CouiSignCard(state = state, actions = actions)
            }
            if (state.showCodeButton) {
                CouiCodeCard(state = state, actions = actions)
            }
        }
    }

    state.signAsk?.let { ask ->
        val visuals = confirmDialogVisuals(
            title = stringResource(R.string.unlock_sign_ask_title),
            content = stringResource(
                R.string.unlock_sign_ask_msg,
                ask.lastLocation.ifBlank { "—" },
            ),
            dismiss = stringResource(R.string.cancel),
        )
        val showDialog = androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateOf(true)
        }
        AppConfirmDialog(
            visuals = visuals,
            confirm = { actions.onDismissSignAsk() },
            dismiss = { actions.onDismissSignAsk() },
            showDialog = showDialog,
        )
    }
}

/** 顶部状态 Banner：默认门锁就绪 / 未设置默认 / 无门锁。彩色底，所以不套 AppCard。 */
@Composable
private fun CouiLockStatusCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val default = state.defaultLock
    val ready = default != null
    val scheme = COUITheme.colorScheme

    val title = when {
        ready -> stringResource(R.string.home_status_ready_title)
        state.lockCount == 0 -> stringResource(R.string.home_status_empty_title)
        else -> stringResource(R.string.home_status_no_default_title)
    }
    val summary = when {
        ready -> default!!.schoolName.ifBlank {
            UnitCodes.name(default!!.schoolNo) ?: default!!.schoolNo
        }
        state.lockCount == 0 -> stringResource(R.string.home_status_add_action)
        else -> stringResource(R.string.home_status_set_default_action)
    }
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        cornerRadius = COUIRoundCorner.XXL,
        colors = CardDefaults.defaultColors(color = scheme.cardBackground),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    AppHaptics.perform(context, HapticType.TAP)
                    if (default != null) actions.onOpenDetail(default) else actions.onOpenLocks()
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CouiIcon(
                imageVector = if (ready) COUIIcons.Ok else COUIIcons.Report,
                contentDescription = null,
                tint = if (ready) scheme.primary else scheme.error,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(
                    text = title,
                    style = COUITheme.textStyles.bodyL,
                    color = scheme.labelPrimary,
                )
                CouiText(
                    text = summary,
                    style = COUITheme.textStyles.bodyS,
                    color = scheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            if (ready) {
                AppStatusTag(
                    label = default!!.label.ifBlank { default.mac },
                    backgroundColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                )
            } else {
                CouiIcon(
                    imageVector = COUIIcons.ChevronForward,
                    contentDescription = null,
                    tint = scheme.labelSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * 开门卡：未设置默认门锁时整卡禁用。
 *
 * 进行中显示进度环；拿到终态后切到 COUI [CompleteState] 播一次成功/失败动画。
 * 整卡可点，点击即重试 —— 重试时 ViewModel 把 `lastResult` 清回 None，于是又回到进度环。
 */
@Composable
private fun CouiUnlockCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val context = LocalContext.current

    AppCard {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled) {
                        AppHaptics.perform(context, HapticType.TAP)
                        actions.onOpenDoor()
                    }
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

/** 打卡卡：标题 + 状态徽章，副标题给时段/已打时间与定位方式。 */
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

    AppCard {
        item {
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
    }
}

/** 取码卡：点一下向服务端要一个当前可用的开门密码。 */
@Composable
private fun CouiCodeCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val scheme = COUITheme.colorScheme
    val context = LocalContext.current

    AppCard {
        item {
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
    }
}

/** COUI 的行：图标 + 标题 + 副标题，整行可点。 */
@Composable
private fun CouiRow(
    enabled: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    titleContent: @Composable () -> Unit,
    supporting: @Composable () -> Unit,
) {
    val scheme = COUITheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CouiIcon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) { titleContent() }
            Box(modifier = Modifier.padding(top = 3.dp)) { supporting() }
        }
    }
}

/** 打卡状态小徽章：已打卡走强调色，未打卡走中性面。 */
@Composable
private fun CouiBadge(signed: Boolean, enabled: Boolean) {
    val scheme = COUITheme.colorScheme
    val container = when {
        !enabled -> scheme.containerSolid.copy(alpha = 0.5f)
        signed -> scheme.primary.copy(alpha = 0.15f)
        else -> scheme.containerSolid
    }
    val content = when {
        !enabled -> scheme.labelTertiary
        signed -> scheme.primary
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
