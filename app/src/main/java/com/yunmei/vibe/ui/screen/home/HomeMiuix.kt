package com.yunmei.vibe.ui.screen.home

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WhereToVote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.yunmei.vibe.ui.component.miuix.ActionMenuDialog
import com.yunmei.vibe.ui.theme.LocalEnableBlur
import com.yunmei.vibe.ui.util.BlurredBar
import com.yunmei.vibe.ui.util.rememberBlurBackdrop
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/** 未设置默认门锁时首页卡片的灰显透明度（与顶部 Banner 的「未设置默认门锁」状态一致）。 */
private const val DISABLED_CARD_ALPHA = 0.38f

@Composable
fun HomePagerMiuix(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.surface
    Scaffold(
        topBar = {
            TopBar(
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
                barColor = barColor,
            )
        },
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(horizontal = 12.dp),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                item {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // 状态 Banner + 高频操作（开门/取码/打卡），旧版门锁信息卡已并入 Banner。
                        LockStatusCardMiuix(state, actions)
                        UnlockActionCard(state, actions)
                        // 打卡放在「开门」按钮与「获取密码」之间（原顺序为 获取密码 → 打卡）。
                        if (state.showSignButton) {
                            SignCard(state, actions)
                        }
                        if (state.showCodeButton) {
                            CodeCard(state, actions)
                        }
                    }
                    Spacer(Modifier.height(bottomInnerPadding))
                }
            }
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
    scrollBehavior: ScrollBehavior,
    backdrop: LayerBackdrop?,
    barColor: Color,
) {
    BlurredBar(backdrop) {
        TopAppBar(
            color = barColor,
            title = stringResource(R.string.app_name),
            scrollBehavior = scrollBehavior
        )
    }
}

@Composable
private fun UnlockActionCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    // 仅在存在默认门锁时可用；未就绪时灰显且不响应点击（原因由顶部 Banner 说明）。
    val enabled = state.defaultLock != null
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else DISABLED_CARD_ALPHA),
        onClick = if (enabled) actions.onOpenDoor else null,
        showIndication = enabled,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                // 禁用态不渲染进度环（主题色叠在置灰卡片上会发灰发脏），只留同尺寸占位保持居中。
                if (enabled) {
                    CircularProgressIndicator(
                        progress = { state.progress / 100f },
                        modifier = Modifier.size(112.dp),
                        color = colorScheme.primary,
                        trackColor = colorScheme.secondaryContainer,
                        strokeWidth = 8.dp,
                    )
                } else {
                    Box(modifier = Modifier.size(112.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (enabled) {
                        Text(
                            text = "${state.progress}%",
                            fontSize = MiuixTheme.textStyles.headline1.fontSize,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = stringResource(R.string.unlock_open),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
            Text(
                text = state.statusText.ifBlank { stringResource(R.string.unlock_ready) },
                fontSize = MiuixTheme.textStyles.headline2.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
            )
            // 电量优先用本次蓝牙回传值，没有时退回服务端记录值。
            val shownBattery = state.battery ?: state.lock?.lockElectricity
            if (shownBattery != null) {
                Text(
                    text = stringResource(R.string.unlock_battery) + "：$shownBattery%",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = colorScheme.onSurfaceVariantSummary,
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
    // 复用项目自带的通用弹窗菜单 ActionMenuDialog（ui/component/miuix/ActionMenuDialog.kt，
    // 「发送日志」「扫码添加门锁」用的同一组件）：标题 + 上次位置一行 + 图标操作行 + 底部取消。
    // 颜色全部取自 MiuixTheme.colorScheme，自动适配莫奈开/关两套色板。
    ActionMenuDialog(
        show = true,
        title = stringResource(R.string.unlock_sign_ask_title),
        summary = stringResource(R.string.unlock_sign_ask_msg, ask.lastLocation.ifBlank { "—" }),
        items = listOf(
            ActionMenuItem(Icons.Rounded.History, stringResource(R.string.unlock_sign_use_last)) {
                onChoice(SignAskChoice.USE_LAST)
            },
            ActionMenuItem(Icons.Rounded.LocationOn, stringResource(R.string.unlock_sign_locate)) {
                onChoice(SignAskChoice.LOCATE_ONLY)
            },
            ActionMenuItem(Icons.Rounded.Save, stringResource(R.string.unlock_sign_relocate)) {
                onChoice(SignAskChoice.RELOCATE_SAVE)
            },
        ),
        onDismissRequest = onDismiss,
    )
}

@Composable
private fun CodeCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val enabled = state.defaultLock != null
    // 禁用态与开锁卡同一处理：整卡降透明度，图标额外置灰，三张卡的「不可用」观感一致。
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else DISABLED_CARD_ALPHA)
    ) {
        BasicComponent(
            title = stringResource(R.string.unlock_get_code),
            summary = state.code ?: state.codeError
            ?: stringResource(R.string.unlock_code_hint),
            summaryColor = if (state.codeError != null) {
                top.yukonga.miuix.kmp.basic.BasicComponentDefaults.summaryColor(color = Color.Red)
            } else {
                top.yukonga.miuix.kmp.basic.BasicComponentDefaults.summaryColor()
            },
            startAction = {
                Icon(
                    Icons.Rounded.Key,
                    tint = if (enabled) {
                        colorScheme.onSurface
                    } else {
                        colorScheme.onSurface.copy(alpha = 0.38f)
                    },
                    contentDescription = null,
                )
            },
            enabled = enabled,
            onClick = if (enabled) actions.onGetCode else null,
        )
    }
}

@Composable
private fun SignCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    // 仅在存在默认门锁时可用；未就绪时整卡降透明度且不挂点击，原因由顶部 Banner 说明。
    val enabled = state.defaultLock != null
    val status = state.signStatus
    // 第一行副文本：已打卡给具体时间，否则给时段；都没有（学校未配置时段）时省略该行。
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
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else DISABLED_CARD_ALPHA),
        insideMargin = PaddingValues(0.dp),
        pressFeedbackType = PressFeedbackType.Sink,
        onClick = if (enabled) actions.onSign else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.WhereToVote,
                tint = if (enabled) {
                    colorScheme.onSurface
                } else {
                    colorScheme.onSurface.copy(alpha = 0.38f)
                },
                contentDescription = null,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.unlock_sign),
                        style = MiuixTheme.textStyles.body1,
                        color = if (enabled) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.38f),
                    )
                    if (status != null) {
                        Spacer(Modifier.width(8.dp))
                        SignStatusBadge(signed = status.signed, enabled = enabled)
                    }
                }
                Spacer(Modifier.height(2.dp))
                // 元数据行：时段与定位并排，定位文案可能很长（错误提示），用 weight + 省略号兜底。
                Row(verticalAlignment = Alignment.CenterVertically) {
                    windowText?.let {
                        SignMetaGroup(icon = Icons.Rounded.Schedule, text = it, enabled = enabled)
                        Spacer(Modifier.width(10.dp))
                    }
                    SignMetaGroup(
                        icon = Icons.Rounded.LocationOn,
                        text = state.signMessage ?: signLocationLabel(state.settings.signLocationMode),
                        enabled = enabled,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
    }
}

/** 打卡状态徽章：已打卡走强调色容器，未打卡走中性容器；禁用时整体降低对比度。 */
@Composable
private fun SignStatusBadge(
    signed: Boolean,
    enabled: Boolean,
) {
    val container = when {
        !enabled -> colorScheme.surfaceVariant.copy(alpha = 0.5f)
        signed -> colorScheme.primaryContainer
        else -> colorScheme.surfaceVariant
    }
    val content = when {
        !enabled -> colorScheme.onSurfaceVariantSummary.copy(alpha = 0.38f)
        signed -> colorScheme.onPrimaryContainer
        else -> colorScheme.onSurfaceVariantSummary
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = stringResource(
                if (signed) R.string.unlock_sign_badge_signed else R.string.unlock_sign_badge_unsigned
            ),
            style = MiuixTheme.textStyles.footnote1,
            color = content,
        )
    }
}

/** 打卡卡片的元数据组：小图标 + 次要色小字，超出一行时省略。 */
@Composable
private fun SignMetaGroup(
    icon: ImageVector,
    text: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val tint = if (enabled) {
        colorScheme.onSurfaceVariantSummary
    } else {
        colorScheme.onSurfaceVariantSummary.copy(alpha = 0.38f)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Icon(
            imageVector = icon,
            tint = tint,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MiuixTheme.textStyles.body2,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
