/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI-Itos 引擎（实验）。
 *
 * 首页的 Itos 实现：结构与配色对齐参考 KernelSU-ItosEO `HomeCoui.kt`
 * （`StatusCard` 的语义容器色 Surface + Kit 官方 `Item` 行 + 行间 `Divider`）：
 *   - 状态卡：就绪走 `secondaryContainer`，未就绪走 `errorContainer`（文字色取主题映射的
 *     `onSecondaryContainer` / `onErrorContainer`，等价于参考的 `contentColorFor`），
 *     容器由 `Surface` 提供，行由 Kit `Item` 提供
 *     （标题 + 摘要 + 尾部箭头/图标）；不再调用 Miuix 的 `LockStatusCardMiuix`；
 *   - 开门 / 打卡 / 取码：一个无标题的 Kit `Group`，行间 `Divider`；打卡、取码走
 *     Kit `Item`，开门进度区保留 `ItosBasicComponent` 点击反馈 + `ItosCompleteState`；
 *   - 页内节奏：内容 Column `spacedBy(13.dp)`，组左右 16dp、底部 13dp
 *     （与参考 `CouiListGroup` 的 `padding(start=16,end=16,bottom=13)` 等价）。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.home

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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider as KitDivider
import com.itos.coui.layout.Group as KitGroup
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.scroll.couiVerticalScroll
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.yunmei.vibe.R
import com.yunmei.vibe.core.AppHaptics
import com.yunmei.vibe.core.HapticType
import com.yunmei.vibe.data.model.UnitCodes
import com.yunmei.vibe.ui.component.common.AppConfirmDialog
import com.yunmei.vibe.ui.component.dialog.confirmDialogVisuals
import com.yunmei.vibe.ui.engine.coui.itos.ItosBasicComponent
import com.yunmei.vibe.ui.engine.coui.itos.ItosCardShape
import com.yunmei.vibe.ui.engine.coui.itos.ItosCompleteState
import com.yunmei.vibe.ui.engine.coui.itos.ItosCompleteStateType
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.screen.home.HomeActions
import com.yunmei.vibe.ui.screen.home.HomeUiState
import com.yunmei.vibe.ui.screen.home.UnlockResult
import com.yunmei.vibe.ui.screen.home.signLocationLabel

// 参考 HomeCoui.kt:170 / CouiList.kt：卡片间纵向 13dp；SettingsCoui 组外 padding(start=16,end=16,bottom=13)。
private val ContentGap = 13.dp
private val GroupHorizontalPadding = 16.dp
private val GroupBottomSpacing = 13.dp

/**
 * 首页的 Itos 渲染。
 *
 * 与 Material 版保持同一信息结构（状态 Banner → 开门 → 打卡 → 取码）。
 * 状态 Banner 用参考 HomeCoui.kt:166-292 的语义容器色 Surface + Kit Item 行；
 * 开门 / 打卡 / 取码共用一个无标题的 Kit Group（参考 SettingsCoui.kt:76-99 的行节奏）。
 */
@Composable
fun HomePagerItos(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    ItosScreenTemplate(
        title = stringResource(R.string.app_name),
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
                .couiVerticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current),
            verticalArrangement = Arrangement.spacedBy(ContentGap),
        ) {
            // 状态卡：外层只补左右 16dp（参考 HomeCoui 的卡片左右边距），纵向节奏交给 spacedBy(13dp)。
            Box(modifier = Modifier.padding(horizontal = GroupHorizontalPadding)) {
                ItosLockStatusCard(state = state, actions = actions)
            }
            // 开门 / 打卡 / 取码共用一个无标题的 Kit Group 卡片组。
            // 行间用 KitDivider（默认 startIndent = rowPadding 16dp，与行内 16dp 文字起点一致）。
            ItosGroup {
                ItosUnlockCard(state = state, actions = actions)
                if (state.showSignButton) {
                    KitDivider()
                    ItosSignCard(state = state, actions = actions)
                }
                if (state.showCodeButton) {
                    KitDivider()
                    ItosCodeCard(state = state, actions = actions)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 状态卡（参考 HomeCoui.kt:166-292 StatusCard + ManagerPlainListItem）
// ---------------------------------------------------------------------------

/**
 * 首页状态卡：语义容器色（就绪 secondaryContainer / 未就绪 errorContainer）的 Surface
 * 包一个 Kit 官方 `Item` 行；语义与旧 Miuix Banner 一致：
 *   - 已设默认门锁：标题 home_status_ready_title，摘要 学校名，底部 门锁名（label/mac），点进门锁详情；
 *   - 无门锁 / 未设默认：标题对应状态，摘要为下一步动作文案，尾部箭头，点进门锁页。
 */
@Composable
private fun ItosLockStatusCard(
    state: HomeUiState,
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    val ready = state.defaultLock != null
    val default = state.defaultLock
    val containerColor = if (ready) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    // 与参考 contentColorFor(containerColor) 等价：Itos 主题把 onSecondaryContainer 映射为
    // onSurface、onErrorContainer 映射为 error 色（见 ItosTheme.kt 的 toItosMaterialScheme）。
    val contentColor = if (ready) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    val title: String
    val subtitle: String?
    val footer: String?
    val icon: ImageVector
    val onClick: () -> Unit
    when {
        default != null -> {
            title = stringResource(R.string.home_status_ready_title)
            subtitle = default.schoolName.ifBlank {
                UnitCodes.name(default.schoolNo) ?: default.schoolNo
            }.takeIf { it.isNotBlank() }
            footer = default.label.ifBlank { default.mac }.takeIf { it.isNotBlank() }
            icon = ItosIcons.Ok
            onClick = { actions.onOpenDetail(default) }
        }

        state.lockCount == 0 -> {
            title = stringResource(R.string.home_status_empty_title)
            subtitle = stringResource(R.string.home_status_add_action)
            footer = null
            icon = ItosIcons.Report
            onClick = actions.onOpenLocks
        }

        else -> {
            title = stringResource(R.string.home_status_no_default_title)
            subtitle = stringResource(R.string.home_status_set_default_action)
            footer = null
            icon = ItosIcons.Report
            onClick = actions.onOpenLocks
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ItosCardShape,
        color = containerColor,
        contentColor = contentColor,
        onClick = onClick,
    ) {
        KitItem(
            modifier = Modifier.fillMaxWidth(),
            icon = {
                KitIcon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(CouiPageDefaults.iconSize),
                    tint = contentColor,
                )
            },
            title = {
                KitText(
                    text = title,
                    kind = CouiTextKind.ItemTitle,
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            summary = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    subtitle?.let { line ->
                        KitText(
                            text = line,
                            kind = CouiTextKind.ItemSummary,
                            color = contentColor.copy(alpha = 0.7f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    footer?.let { line ->
                        KitText(
                            text = line,
                            kind = CouiTextKind.ItemSummary,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            // 参考 StatusCard 的右侧槽位（workingMode 标签 / 动作按钮）；云莓未就绪态的语义
            // 等价物是旧 Banner 的 "可点进" 箭头（参考 HomeCoui.kt:212-222 的 trailing 槽）。
            trailing = {
                if (!ready) {
                    KitIcon(
                        imageVector = ItosIcons.ChevronForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = contentColor,
                    )
                }
            },
        )
    }
}

// ---------------------------------------------------------------------------
// 开门行
// ---------------------------------------------------------------------------

/**
 * 开门行：未设置默认门锁时整行禁用。
 *
 * 进行中显示进度环；拿到终态后切到 Itos [ItosCompleteState] 播一次成功/失败动画。
 * 整行可点，点击即重试 —— 重试时 ViewModel 把 `lastResult` 清回 None，于是又回到进度环。
 * 大号进度区没有对应的 Kit 行形态，保留 [ItosBasicComponent]（官方点击反馈 + 无指示器）。
 */
@Composable
private fun ItosUnlockCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val context = LocalContext.current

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

/**
 * 自绘进度环：没有现成的环形进度，用 Canvas 画轨道 + 弧。
 * 轨道色对齐 suqi8 `HomeCoui.kt` 的 `sliderBackground`：浅色为 12% onSurface、深色为 20% onSurface
 * （等价于 suqi8 的 0x1F000000 / 0x33FFFFFF）；进度弧取主题 primary。
 */
@Composable
private fun ItosProgressRing(progress: Float) {
    val scheme = ItosTheme.colorScheme
    val trackColor = scheme.onSurface.copy(alpha = if (scheme.isDark) 0.20f else 0.12f)
    Canvas(modifier = Modifier.size(124.dp)) {
        val stroke = 8.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = trackColor,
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

// ---------------------------------------------------------------------------
// 打卡行 / 取码行（Kit Item 行）
// ---------------------------------------------------------------------------

/** 打卡行：Kit Item——图标 + 标题（+ 状态徽章）+ 摘要（时段 / 已打时间与定位方式）。 */
@Composable
private fun ItosSignCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val scheme = ItosTheme.colorScheme
    val context = LocalContext.current
    val status = state.signStatus
    val titleColor = if (enabled) scheme.labelPrimary else scheme.labelTertiary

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

    KitItem(
        modifier = Modifier.fillMaxWidth(),
        icon = {
            KitIcon(
                imageVector = ItosIcons.Location,
                contentDescription = null,
                modifier = Modifier.size(CouiPageDefaults.iconSize),
                tint = titleColor,
            )
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                KitText(
                    text = stringResource(R.string.unlock_sign),
                    modifier = Modifier.weight(1f, fill = false),
                    kind = CouiTextKind.ItemTitle,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (status != null) {
                    ItosBadge(signed = status.signed, enabled = enabled)
                }
            }
        },
        summary = {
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
        onClick = if (enabled) {
            {
                AppHaptics.perform(context, HapticType.TAP)
                actions.onSign()
            }
        } else {
            null
        },
    )
}

/** 取码行：Kit Item——图标 + 标题 + 摘要（取到的码 / 错误 / 提示，颜色区分状态）。 */
@Composable
private fun ItosCodeCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val scheme = ItosTheme.colorScheme
    val context = LocalContext.current
    val titleColor = if (enabled) scheme.labelPrimary else scheme.labelTertiary

    KitItem(
        modifier = Modifier.fillMaxWidth(),
        icon = {
            KitIcon(
                imageVector = ItosIcons.Lock,
                contentDescription = null,
                modifier = Modifier.size(CouiPageDefaults.iconSize),
                tint = titleColor,
            )
        },
        title = {
            KitText(
                text = stringResource(R.string.unlock_get_code),
                kind = CouiTextKind.ItemTitle,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        summary = {
            KitText(
                text = state.code ?: state.codeError ?: stringResource(R.string.unlock_code_hint),
                kind = CouiTextKind.ItemSummary,
                color = when {
                    state.codeError != null -> scheme.error
                    state.code != null -> scheme.primary
                    else -> scheme.labelSecondary
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        onClick = if (enabled) {
            {
                AppHaptics.perform(context, HapticType.TAP)
                actions.onGetCode()
            }
        } else {
            null
        },
    )
}

// ---------------------------------------------------------------------------
// 小徽章 / 元信息小字
// ---------------------------------------------------------------------------

/**
 * 打卡状态小徽章：参考 ItosEO `StatusTagCoui.kt:15-39` 的原样组合——
 * `CouiShape(6.dp)` 底 + `labelSmallEmphasized` + 内边距 4/2dp + 右外边距 4dp。
 * 已打卡走强调色底，未打卡走中性面。
 */
@Composable
private fun ItosBadge(signed: Boolean, enabled: Boolean) {
    val scheme = ItosTheme.colorScheme
    val container = when {
        !enabled -> scheme.container.copy(alpha = 0.5f)
        signed -> scheme.primary
        else -> scheme.container
    }
    val content = when {
        !enabled -> scheme.labelTertiary
        signed -> scheme.onPrimary
        else -> scheme.labelSecondary
    }
    Box(
        modifier = Modifier
            .padding(start = 8.dp, end = 4.dp)
            .clip(CouiShape(6.dp))
            .background(container)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        MaterialText(
            text = stringResource(
                if (signed) R.string.unlock_sign_badge_signed else R.string.unlock_sign_badge_unsigned
            ),
            color = content,
            style = MaterialTheme.typography.labelSmallEmphasized,
            maxLines = 1,
        )
    }
}

/** 副标题里的小图标 + 小字，超出一行省略；颜色跟随行启用状态。 */
@Composable
private fun ItosMeta(
    icon: ImageVector,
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

// ---------------------------------------------------------------------------
// 无标题组（参考 CouiList.kt:63-84 的 CouiListGroup 同款实现）
// ---------------------------------------------------------------------------

/**
 * Kit `Group` 自带 16dp 横向外边距与 16dp 组顶距；参考页在组外统一给
 * `padding(start=16,end=16,bottom=13)` 的节奏，因此用 layout 把内置边距裁掉
 * （与参考 `CouiListGroup` 逐行等价）。
 */
@Composable
private fun ItosGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    KitGroup(
        modifier = modifier
            .padding(
                start = GroupHorizontalPadding,
                end = GroupHorizontalPadding,
                bottom = GroupBottomSpacing,
            )
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val margin = CouiPageDefaults.horizontalMargin.roundToPx()
                val top = CouiPageDefaults.groupSpacing.roundToPx()
                val group = measurable.measure(
                    constraints.offset(horizontal = margin * 2, vertical = top),
                )
                layout(group.width - margin * 2, group.height - top) {
                    group.placeRelative(-margin, -top)
                }
            },
        content = content,
    )
}
