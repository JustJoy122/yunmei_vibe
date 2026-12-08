/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI 主题分支（实验）。
 *
 * 首页的 COUI 实现：结构对齐 Material 版（状态 Banner → 开门 → 打卡 → 取码），
 * 但容器、进度环与文字全部换成 COUI 的组件与配色。
 */

package com.yunmei.vibe.ui.screen.home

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.twotone.TaskAlt
import androidx.compose.material.icons.twotone.Warning
import androidx.compose.material.icons.twotone.WhereToVote
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.data.model.UnitCodes
import com.yunmei.vibe.ui.component.common.AppConfirmDialog
import com.yunmei.vibe.ui.component.dialog.confirmDialogVisuals
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 首页的 COUI 渲染。
 *
 * 与 Material 版保持同一信息结构（状态 Banner → 开门 → 打卡 → 取码），
 * 差异只在容器与配色：COUI 的 `Card` 自带走圆角与卡片色，进度环用 Canvas 自绘，
 * 保证在 COUI 的取景（背景 / 卡片 / 强调色）下仍是同一套色板。
 */
@Composable
fun HomePagerCoui(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    val topBar = rememberAppTopBarState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(COUITheme.colorScheme.surface)
            .appTopBarNestedScroll(topBar),
    ) {
        AppTopBar(
            title = stringResource(R.string.app_name),
            state = topBar,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CouiLockStatusCard(state = state, actions = actions)
            CouiUnlockCard(state = state, actions = actions)
            if (state.showSignButton) {
                CouiSignCard(state = state, actions = actions)
            }
            if (state.showCodeButton) {
                CouiCodeCard(state = state, actions = actions)
            }
            Spacer(Modifier.height(bottomInnerPadding + 12.dp))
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

/** 顶部状态 Banner：默认门锁就绪 / 未设置默认 / 无门锁。 */
@Composable
private fun CouiLockStatusCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val default = state.defaultLock
    val ready = default != null
    val scheme = COUITheme.colorScheme
    val context = LocalContext.current

    val container = if (ready) scheme.primary.copy(alpha = 0.12f) else scheme.error.copy(alpha = 0.10f)
    val content = if (ready) scheme.primary else scheme.error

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

    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        colors = CardDefaults.defaultColors(color = container),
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
                imageVector = if (ready) Icons.TwoTone.TaskAlt else Icons.TwoTone.Warning,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(text = title, fontSize = 15.sp, color = content, fontWeight = FontWeight(600))
                Spacer(Modifier.height(2.dp))
                CouiText(
                    text = summary,
                    fontSize = 12.sp,
                    color = content.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (ready) {
                Box(
                    modifier = Modifier
                        .background(scheme.primary, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    CouiText(
                        text = default!!.label.ifBlank { default.mac },
                        fontSize = 11.sp,
                        color = scheme.onPrimary,
                        maxLines = 1,
                    )
                }
            } else {
                CouiIcon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/** 开门卡：进度环 + 主按钮，未设置默认门锁时整卡禁用。 */
@Composable
private fun CouiUnlockCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val scheme = COUITheme.colorScheme
    val context = LocalContext.current
    val shownBattery = state.battery ?: state.lock?.lockElectricity

    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        colors = CardDefaults.defaultColors(color = scheme.cardBackground),
    ) {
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
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(124.dp)) {
                if (enabled) {
                    CouiProgressRing(progress = state.progress / 100f)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (enabled) {
                        CouiText(
                            text = "${state.progress}%",
                            fontSize = 28.sp,
                            fontWeight = FontWeight(700),
                            color = scheme.labelPrimary,
                        )
                    }
                    CouiText(
                        text = stringResource(R.string.unlock_open),
                        fontSize = 12.sp,
                        color = scheme.labelSecondary,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            CouiText(
                text = state.statusText.ifBlank { stringResource(R.string.unlock_ready) },
                fontSize = 15.sp,
                fontWeight = FontWeight(600),
                color = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
            )
            if (shownBattery != null) {
                Spacer(Modifier.height(4.dp))
                CouiText(
                    text = stringResource(R.string.unlock_battery) + "：$shownBattery%",
                    fontSize = 12.sp,
                    color = scheme.labelSecondary,
                )
            }
        }
    }
}

/** 自绘进度环：COUI 没有现成的线性/环形进度，用 Canvas 画轨道 + 弧。 */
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        colors = CardDefaults.defaultColors(color = scheme.cardBackground),
    ) {
        CouiRow(
            enabled = enabled,
            onClick = {
                AppHaptics.perform(context, HapticType.TAP)
                actions.onSign()
            },
            icon = Icons.TwoTone.WhereToVote,
            titleContent = {
                CouiText(
                    text = stringResource(R.string.unlock_sign),
                    fontSize = 15.sp,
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
                        CouiMeta(icon = Icons.Outlined.Schedule, text = it, enabled = enabled)
                        Spacer(Modifier.width(10.dp))
                    }
                    CouiMeta(
                        icon = Icons.Outlined.LocationOn,
                        text = state.signMessage ?: signLocationLabel(state.settings.signLocationMode),
                        enabled = enabled,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            },
        )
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

    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        colors = CardDefaults.defaultColors(color = scheme.cardBackground),
    ) {
        CouiRow(
            enabled = enabled,
            onClick = {
                AppHaptics.perform(context, HapticType.TAP)
                actions.onGetCode()
            },
            icon = Icons.TwoTone.Key,
            titleContent = {
                CouiText(
                    text = stringResource(R.string.unlock_get_code),
                    fontSize = 15.sp,
                    color = if (enabled) scheme.labelPrimary else scheme.labelTertiary,
                )
            },
            supporting = {
                CouiText(
                    text = state.code ?: state.codeError ?: stringResource(R.string.unlock_code_hint),
                    fontSize = 12.sp,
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
            Spacer(Modifier.height(3.dp))
            supporting()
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
            .background(container, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        CouiText(
            text = stringResource(
                if (signed) R.string.unlock_sign_badge_signed else R.string.unlock_sign_badge_unsigned
            ),
            fontSize = 11.sp,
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
            fontSize = 12.sp,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
        )
    }
}
