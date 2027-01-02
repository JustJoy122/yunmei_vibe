package com.yunmei.vibe.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.twotone.History
import androidx.compose.material.icons.twotone.Key
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.twotone.LocationOn
import androidx.compose.material.icons.twotone.Save
import androidx.compose.material.icons.twotone.TaskAlt
import androidx.compose.material.icons.twotone.Warning
import androidx.compose.material.icons.twotone.WhereToVote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.UnitCodes
import com.yunmei.vibe.ui.component.material.LocalListItemShapes
import com.yunmei.vibe.ui.component.material.SegmentedColumn
import com.yunmei.vibe.ui.component.material.SegmentedListItem
import com.yunmei.vibe.ui.component.common.AppStatusTag
import top.yukonga.miuix.kmp.nav.gesture.WindowNavigationEventBridge

@Composable
fun HomePagerMaterial(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = { TopBar(scrollBehavior = scrollBehavior) },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LockStatusCard(state, actions)
            // 开门/打卡/取码合并为一个分段卡片组，只把可见项放进 content。
            SegmentedColumn(
                content = buildList {
                    add { UnlockActionSection(state, actions) }
                    // 保持原有顺序：开门 → 打卡 → 获取密码；只把可见项放进分段组。
                    if (state.showSignButton) {
                        add { SignActionItem(state, actions) }
                    }
                    if (state.showCodeButton) {
                        add { CodeActionItem(state, actions) }
                    }
                }
            )
            Spacer(Modifier.height(bottomInnerPadding))
        }
    }

    state.signAsk?.let { ask ->
        SignAskDialog(
            ask = ask,
            onChoice = actions.onResolveSignAsk,
            onDismiss = actions.onDismissSignAsk,
        )
    }
}

@Composable
private fun TopBar(
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    LargeFlexibleTopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        scrollBehavior = scrollBehavior
    )
}

@Composable
private fun LockStatusCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    // 首页状态卡：直接复用 KernelSU（KernelSU-main）HomeMaterial.kt StatusCard 原始实现。
    // 状态映射：已设默认门锁 = ksuActive（绿）；未设默认 / 无门锁 = 红色（errorContainer，两者仅文字不同）。
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        val ready = state.defaultLock != null
        val default = state.defaultLock

        val containerColor = if (ready) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        }
        val contentColor = MaterialTheme.colorScheme.contentColorFor(containerColor)

        val statusIcon = if (ready) Icons.TwoTone.TaskAlt else Icons.TwoTone.Warning
        val statusTitle =
            if (ready) {
                stringResource(R.string.home_status_ready_title)
            } else if (state.lockCount == 0) {
                stringResource(R.string.home_status_empty_title)
            } else {
                stringResource(R.string.home_status_no_default_title)
            }
        val statusSummary =
            if (ready) {
                // 学校域名优先用服务端下发的名称，本地 UnitCodes 只做兜底：
                // 老版本清单里没有的单位（例如新学校）也该显示全名而不是编号。
                default.schoolName.ifBlank { UnitCodes.name(default.schoolNo) ?: default.schoolNo }
            } else if (state.lockCount == 0) {
                stringResource(R.string.home_status_add_action)
            } else {
                stringResource(R.string.home_status_set_default_action)
            }

        val statusTrailing: (@Composable () -> Unit)? = if (ready) {
            {
                AppStatusTag(
                    label = default.label.ifBlank { default.mac },
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    backgroundColor = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            // 未就绪时给一个右箭头：整张卡片可点、点了去门锁页，这里让「可点」可见。
            {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = contentColor,
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = containerColor,
            contentColor = contentColor,
            shape = MaterialTheme.shapes.large,
            onClick = {
                if (default != null) {
                    actions.onOpenDetail(default)
                } else {
                    actions.onOpenLocks()
                }
            }
        ) {
            // 与 Miuix 侧保持同一结构：左侧三段文本，右侧一个巨大圆图标被卡片右边缘裁切。
            // 正常/异常共用这一种版式，只有图标与语义色不同（不再有"小图标 + 扁平"的异常版式）。
            ListItem(
                modifier = Modifier,
                leadingContent = {
                    Icon(statusIcon, contentDescription = statusTitle)
                },
                trailingContent = statusTrailing,
                overlineContent = null,
                supportingContent = {
                    Text(
                        text = statusSummary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    contentColor = contentColor,
                    leadingContentColor = contentColor,
                    trailingContentColor = contentColor,
                    supportingContentColor = contentColor.copy(alpha = 0.7f)
                ),
                elevation = ListItemDefaults.elevation(),
                content = {
                    Text(
                        text = statusTitle,
                        style = MaterialTheme.typography.titleMediumEmphasized
                    )
                },
            )
        }
    }
}

@Composable
private fun UnlockActionSection(
    state: HomeUiState,
    actions: HomeActions,
) {
    // 仅在存在默认门锁时可用；未就绪时置灰且不响应点击（原因由顶部 Banner 说明）。
    val enabled = state.defaultLock != null
    val shape = LocalListItemShapes.current?.shape ?: MaterialTheme.shapes.large
    Card(
        onClick = actions.onOpenDoor,
        enabled = enabled,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceBright,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (enabled) {
                    CircularProgressIndicator(
                        progress = { state.progress / 100f },
                        modifier = Modifier.size(112.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeWidth = 8.dp,
                    )
                } else {
                    // 禁用态直接不画环：环的取色在置灰卡片上怎么调都会发灰/发脏，
                    // 这里只用同尺寸的空白占位，保证卡片高度与「开锁」文字居中不塌陷。
                    Box(modifier = Modifier.size(112.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (enabled) {
                        Text(
                            text = "${state.progress}%",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = stringResource(R.string.unlock_open),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = state.statusText.ifBlank { stringResource(R.string.unlock_ready) },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            // 电量优先用本次蓝牙回传值，没有时退回服务端记录值。
            val shownBattery = state.battery ?: state.lock?.lockElectricity
            if (shownBattery != null) {
                Text(
                    text = stringResource(R.string.unlock_battery) + "：$shownBattery%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SignAskDialog(
    ask: SignAskState,
    onChoice: (SignAskChoice) -> Unit,
    onDismiss: () -> Unit,
) {
    // 复用标准对话框 + 列表行组件，不自绘浮层：
    // 容器是 androidx.compose.material3.AlertDialog（与 ui/component/dialog/DialogMaterial.kt 的
    // ConfirmDialogMaterial 同一组件），操作行是项目自带的 SegmentedColumn / SegmentedListItem
    // （ui/component/material/SegmentedList.kt，取自 KernelSU-Style-UI-Kit）。
    // 圆角、容器色、图标与文字配色全部来自 MaterialTheme.colorScheme，不写死颜色。
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.unlock_sign_ask_title)) },
        text = {
            WindowNavigationEventBridge()
            Column {
                Text(
                    text = stringResource(R.string.unlock_sign_ask_msg, ask.lastLocation.ifBlank { "—" }),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                SegmentedColumn(
                    content = listOf(
                        {
                            SegmentedListItem(
                                onClick = { onChoice(SignAskChoice.USE_LAST) },
                                headlineContent = { Text(stringResource(R.string.unlock_sign_use_last)) },
                                leadingContent = { Icon(Icons.TwoTone.History, null) },
                            )
                        },
                        {
                            SegmentedListItem(
                                onClick = { onChoice(SignAskChoice.LOCATE_ONLY) },
                                headlineContent = { Text(stringResource(R.string.unlock_sign_locate)) },
                                leadingContent = { Icon(Icons.TwoTone.LocationOn, null) },
                            )
                        },
                        {
                            SegmentedListItem(
                                onClick = { onChoice(SignAskChoice.RELOCATE_SAVE) },
                                headlineContent = { Text(stringResource(R.string.unlock_sign_relocate)) },
                                leadingContent = { Icon(Icons.TwoTone.Save, null) },
                            )
                        },
                    )
                )
            }
        },
        confirmButton = {
            // 三个操作都在上面的列表里，这里只留唯一的「取消」按钮。
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun CodeActionItem(
    state: HomeUiState,
    actions: HomeActions,
) {
    // 获取密码：仅在存在默认门锁时可用，未就绪时按 Material 3 禁用配色灰显。
    SegmentedListItem(
        enabled = state.defaultLock != null,
        onClick = actions.onGetCode,
        headlineContent = { Text(stringResource(R.string.unlock_get_code)) },
        supportingContent = {
            Text(
                text = state.code ?: state.codeError
                ?: stringResource(R.string.unlock_code_hint),
                color = if (state.codeError != null) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        },
        leadingContent = {
            Icon(
                imageVector = Icons.TwoTone.Key,
                contentDescription = null,
                tint = if (state.defaultLock != null) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                },
            )
        },
    )
}

@Composable
private fun SignActionItem(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    val status = state.signStatus
    // 第一行副文本：已打卡给具体时间，否则给时段；两者都没有（学校未配置时段）时整行省略。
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
    SegmentedListItem(
        enabled = enabled,
        onClick = actions.onSign,
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.unlock_sign))
                if (status != null) {
                    Spacer(Modifier.width(8.dp))
                    SignStatusBadge(signed = status.signed, enabled = enabled)
                }
            }
        },
        supportingContent = {
            // 元数据行：时段与定位并排，定位文案可能很长（错误提示），用 weight + 省略号兜底。
            Row(verticalAlignment = Alignment.CenterVertically) {
                windowText?.let {
                    SignMetaGroup(icon = Icons.Outlined.Schedule, text = it, enabled = enabled)
                    Spacer(Modifier.width(10.dp))
                }
                SignMetaGroup(
                    icon = Icons.Outlined.LocationOn,
                    text = state.signMessage ?: signLocationLabel(state.settings.signLocationMode),
                    enabled = enabled,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        },
        leadingContent = {
            Icon(
                imageVector = Icons.TwoTone.WhereToVote,
                contentDescription = null,
                tint = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                },
            )
        },
    )
}

/** 打卡状态徽章：已打卡走主题强调色容器，未打卡走中性容器；禁用时整体降低对比度。 */
@Composable
private fun SignStatusBadge(
    signed: Boolean,
    enabled: Boolean,
) {
    val container = when {
        !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        signed -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val content = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
        signed -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = container,
        contentColor = content,
    ) {
        Text(
            text = stringResource(
                if (signed) R.string.unlock_sign_badge_signed else R.string.unlock_sign_badge_unsigned
            ),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

/** 打卡卡片的元数据组：小图标 + 次要色小字，超出一行时省略。 */
@Composable
private fun SignMetaGroup(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val tint = if (enabled) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
