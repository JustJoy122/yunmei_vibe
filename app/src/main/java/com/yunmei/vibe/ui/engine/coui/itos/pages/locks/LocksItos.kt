/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-Itos 引擎下的门锁列表页。
 *
 * 每张卡都走 `AppCard`（单 item → 卡片级 Full 圆角），卡与卡之间、卡与屏幕边缘的间距
 * 全部由 `AppCard` 提供，页面不再手写 `padding` / `Spacer`。
 * 卡片内部仍是自绘结构：信息区 → 默认标签 → 动作行，
 * 因为卡片组只负责「一行一个控件」的形态，放不下图标按钮行。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.locks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.Lock
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.profile.ProfileAvatar
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIconButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosRoundCorner
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.locks.LocksActions
import com.yunmei.vibe.ui.screen.locks.LocksUiState

@Composable
fun LocksPagerItos(
    state: LocksUiState,
    actions: LocksActions,
    bottomInnerPadding: Dp,
    overlayContent: @Composable () -> Unit = {},
) {
    val topBar = rememberAppTopBarState()

    ItosScreenTemplate(
        title = stringResource(R.string.locks),
        topBar = topBar,
        extraBottomPadding = bottomInnerPadding,
        overlayContent = overlayContent,
        actions = {
            ItosIconButton(onClick = actions.onOpenRecords) {
                ItosIcon(
                    imageVector = ItosIcons.Notes,
                    contentDescription = stringResource(R.string.unlock_records),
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
            if (state.locks.isEmpty()) {
                ItosEmptyCard()
            } else {
                state.locks.forEach { lock ->
                    ItosLockCard(
                        lock = lock,
                        isDefault = lock.label == state.defaultLabel,
                        actions = actions,
                    )
                }
            }

            ItosAccountCard(state, actions)
            ItosAddLockCard(actions)

        }
    }
}

/** 空态：单 item 卡片，内容自带 24dp 内边距。 */
@Composable
private fun ItosEmptyCard() {
    AppCard {
        item {
            Column(modifier = Modifier.padding(24.dp)) {
                ItosText(
                    text = stringResource(R.string.locks_empty),
                    style = ItosTheme.textStyles.bodyL,
                )
                ItosText(
                    text = stringResource(R.string.locks_empty_hint),
                    style = ItosTheme.textStyles.bodyM,
                    color = ItosTheme.colorScheme.labelSecondary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

/**
 * 门锁卡片。
 *
 * 结构照 KernelSU 的 ModuleItem：信息区（标题/单位/电量）+ 默认标签 + 动作行。
 * 外壳交给 [AppCard]，卡片底色与圆角随 Itos 主题走；内部仍用引擎自己的分隔语义。
 */
@Composable
private fun ItosLockCard(
    lock: Lock,
    isDefault: Boolean,
    actions: LocksActions,
) {
    val colorScheme = ItosTheme.colorScheme

    AppCard {
        item {
            Column(
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 12.dp),
            ) {
                ItosText(
                    text = lock.label.ifBlank { stringResource(R.string.home_status_empty_title) },
                    style = ItosTheme.textStyles.bodyL,
                )
                ItosText(
                    text = lock.schoolName,
                    style = ItosTheme.textStyles.bodyS,
                    color = colorScheme.labelSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
                ItosText(
                    text = stringResource(R.string.unlock_battery) + "：" +
                        (lock.lockElectricity?.let { "$it%" } ?: stringResource(R.string.lock_label_unknown)),
                    style = ItosTheme.textStyles.bodyM,
                    color = colorScheme.labelSecondary,
                    modifier = Modifier.padding(top = 8.dp),
                )
                if (isDefault) {
                    ItosDefaultTag(modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ItosActionIconButton(onClick = { actions.onOpenDetail(lock) }) {
                        ItosIcon(
                            imageVector = ItosIcons.Info,
                            contentDescription = stringResource(R.string.locks),
                            tint = colorScheme.labelPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    ItosActionIconButton(onClick = { actions.onOpenMembers(lock) }) {
                        ItosIcon(
                            imageVector = ItosIcons.Contacts,
                            contentDescription = stringResource(R.string.dorm_members),
                            tint = colorScheme.labelPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                ItosActionIconButton(onClick = { actions.onDelete(lock) }) {
                    ItosIcon(
                        imageVector = ItosIcons.Delete,
                        contentDescription = stringResource(R.string.locks_delete),
                        tint = colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

/**
 * 卡片内的操作按钮。
 *
 * 材质与页面右上角的「日志」按钮保持完全一致：裸 `ItosIconButton`，无底色、无描边，
 * 按压反馈由引擎自己的 press mask 给出。图标颜色分别由调用方给 `labelPrimary` / `error`。
 */
@Composable
private fun ItosActionIconButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    ItosIconButton(onClick = onClick) {
        content()
    }
}

/** 「默认」标签：用最小圆角 + 主色底的小标签，与另外两套同尺寸。 */
@Composable
private fun ItosDefaultTag(modifier: Modifier = Modifier) {
    val colorScheme = ItosTheme.colorScheme
    Box(
        modifier = modifier.background(
            color = colorScheme.primary,
            shape = RoundedCornerShape(ItosRoundCorner.XS),
        )
    ) {
        ItosText(
            text = stringResource(R.string.locks_default_tag),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = ItosTheme.textStyles.caption,
            color = colorScheme.onPrimary,
        )
    }
}

/** 账号入口：有账号显示头像 + 姓名 + 学号（点击进个人中心），没有账号则引导登录。 */
@Composable
private fun ItosAccountCard(state: LocksUiState, actions: LocksActions) {
    val colorScheme = ItosTheme.colorScheme
    val profile = state.profile
    val accountName = profile?.realName?.takeIf { it.isNotBlank() }
        ?: state.accounts.firstOrNull()?.username.orEmpty()
    val accountSubtitle = when {
        state.accounts.isEmpty() -> stringResource(R.string.locks_add_login)
        !profile?.stuNo.isNullOrBlank() -> profile.stuNo
        else -> state.accounts.firstOrNull()?.username.orEmpty()
    }

    AppCard {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (state.accounts.isEmpty()) actions.onLogin else actions.onOpenProfile()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.accounts.isEmpty()) {
                    ItosIcon(
                        imageVector = ItosIcons.ContactsCircle,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                } else {
                    ProfileAvatar(
                        url = profile?.avatarUrl.orEmpty(),
                        fallback = accountName,
                        size = 40.dp,
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary,
                        fontSize = 18,
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    ItosText(
                        text = accountName.ifBlank { stringResource(R.string.profile_account_entry) },
                        style = ItosTheme.textStyles.bodyL,
                    )
                    ItosText(
                        text = accountSubtitle,
                        style = ItosTheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                }
                ItosIcon(
                    imageVector = ItosIcons.ChevronForward,
                    contentDescription = null,
                    tint = colorScheme.labelSecondary,
                )
            }
        }
    }
}

/** 添加门锁：扫码与粘贴链接两个同级入口，扫码会唤起 `ScanAddLockMenu`。 */
@Composable
private fun ItosAddLockCard(actions: LocksActions) {
    AppCard {
        item {
            AppSettingRow(
                title = stringResource(R.string.locks_add_scan),
                summary = stringResource(R.string.locks_add_scan_hint),
                icon = ItosIcons.Scan,
                onClick = actions.onAddScan,
            )
        }
        item {
            AppSettingRow(
                title = stringResource(R.string.scan_paste_link),
                summary = stringResource(R.string.scan_paste_link_hint),
                icon = ItosIcons.Paste,
                onClick = actions.onPasteLink,
            )
        }
    }
}
