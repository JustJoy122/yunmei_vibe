/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的门锁列表页。
 *
 * 每张卡都走 `AppCard`（单 item → 卡片级 Full 圆角），卡与卡之间、卡与屏幕边缘的间距
 * 全部由 `AppCard` 提供，页面不再手写 `padding` / `Spacer`。
 * 卡片内部仍是自绘结构：信息区 → 默认标签 → 分隔线 → 动作行，
 * 因为 COUI 的 `CardListGroup` 只负责「一行一个控件」的形态，放不下图标按钮行。
 */

package com.yunmei.vibe.ui.screen.locks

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.twotone.ContentPaste
import androidx.compose.material.icons.twotone.QrCodeScanner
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
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import com.yunmei.vibe.ui.component.profile.ProfileAvatar
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.IconButton as CouiIconButton
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip

@Composable
fun LocksPagerCoui(
    state: LocksUiState,
    actions: LocksActions,
    bottomInnerPadding: Dp,
) {
    val topBar = rememberAppTopBarState()

    CouiScreenTemplate(
        title = stringResource(R.string.locks),
        topBar = topBar,
        extraBottomPadding = bottomInnerPadding,
        actions = {
            CouiIconButton(onClick = actions.onOpenRecords) {
                CouiIcon(
                    imageVector = Icons.AutoMirrored.Outlined.Article,
                    contentDescription = stringResource(R.string.unlock_records),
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
            if (state.locks.isEmpty()) {
                CouiEmptyCard()
            } else {
                state.locks.forEach { lock ->
                    CouiLockCard(
                        lock = lock,
                        isDefault = lock.label == state.defaultLabel,
                        actions = actions,
                    )
                }
            }

            CouiAccountCard(state, actions)
            CouiAddLockCard(actions)

        }
    }
}

/** 空态：单 item 卡片，内容自带 24dp 内边距。 */
@Composable
private fun CouiEmptyCard() {
    AppCard {
        item {
            Column(modifier = Modifier.padding(24.dp)) {
                CouiText(
                    text = stringResource(R.string.locks_empty),
                    style = COUITheme.textStyles.bodyL,
                )
                CouiText(
                    text = stringResource(R.string.locks_empty_hint),
                    style = COUITheme.textStyles.bodyM,
                    color = COUITheme.colorScheme.labelSecondary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

/**
 * 门锁卡片。
 *
 * 结构照 KernelSU 的 ModuleItem：信息区（标题/单位/电量）+ 默认标签 + 分隔线 + 动作行。
 * 外壳交给 [AppCard]，卡片底色与圆角随 COUI 主题走；内部仍用 COUI 自己的 [HorizontalDivider]。
 */
@Composable
private fun CouiLockCard(
    lock: Lock,
    isDefault: Boolean,
    actions: LocksActions,
) {
    val colorScheme = COUITheme.colorScheme

    AppCard {
        item {
            Column(
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 12.dp),
            ) {
                CouiText(
                    text = lock.label.ifBlank { stringResource(R.string.home_status_empty_title) },
                    style = COUITheme.textStyles.bodyL,
                )
                CouiText(
                    text = lock.schoolName,
                    style = COUITheme.textStyles.bodyS,
                    color = colorScheme.labelSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
                CouiText(
                    text = stringResource(R.string.unlock_battery) + "：" +
                        (lock.lockElectricity?.let { "$it%" } ?: stringResource(R.string.lock_label_unknown)),
                    style = COUITheme.textStyles.bodyM,
                    color = colorScheme.labelSecondary,
                    modifier = Modifier.padding(top = 8.dp),
                )
                if (isDefault) {
                    CouiDefaultTag(modifier = Modifier.padding(top = 6.dp))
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
                    CouiActionIconButton(onClick = { actions.onOpenDetail(lock) }) {
                        CouiIcon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = stringResource(R.string.locks),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    CouiActionIconButton(onClick = { actions.onOpenMembers(lock) }) {
                        CouiIcon(
                            imageVector = Icons.Outlined.People,
                            contentDescription = stringResource(R.string.dorm_members),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                CouiActionIconButton(onClick = { actions.onDelete(lock) }) {
                    CouiIcon(
                        imageVector = Icons.Outlined.Delete,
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
 * COUI 的 `IconButton` 没有容器色参数，直接放进卡片会与卡片底色糊在一起；
 * 这里在外面包一层圆形层级色底（`containerSolid`），按钮本身仍走 COUI 原生的
 * 点击态与触感，不自己额外播振动，避免双震。
 */
@Composable
private fun CouiActionIconButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(COUITheme.colorScheme.containerSolid),
        contentAlignment = Alignment.Center,
    ) {
        CouiIconButton(onClick = onClick) { content() }
    }
}

/** 「默认」标签：COUI 的 Chip 偏大，这里用最小圆角 + 主色底的小标签，与另外两套同尺寸。 */
@Composable
private fun CouiDefaultTag(modifier: Modifier = Modifier) {
    val colorScheme = COUITheme.colorScheme
    Box(
        modifier = modifier.background(
            color = colorScheme.primary,
            shape = RoundedCornerShape(COUIRoundCorner.XS),
        )
    ) {
        CouiText(
            text = stringResource(R.string.locks_default_tag),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = COUITheme.textStyles.caption,
            color = colorScheme.onPrimary,
        )
    }
}

/** 账号入口：有账号显示头像 + 姓名 + 学号（点击进个人中心），没有账号则引导登录。 */
@Composable
private fun CouiAccountCard(state: LocksUiState, actions: LocksActions) {
    val colorScheme = COUITheme.colorScheme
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
                    CouiIcon(
                        imageVector = Icons.Rounded.Person,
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
                    CouiText(
                        text = accountName.ifBlank { stringResource(R.string.profile_account_entry) },
                        style = COUITheme.textStyles.bodyL,
                    )
                    CouiText(
                        text = accountSubtitle,
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                }
                CouiIcon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colorScheme.labelSecondary,
                )
            }
        }
    }
}

/** 添加门锁：扫码与粘贴链接两个同级入口，扫码会唤起 `ScanAddLockMenu`。 */
@Composable
private fun CouiAddLockCard(actions: LocksActions) {
    AppCard {
        item {
            AppSettingRow(
                title = stringResource(R.string.locks_add_scan),
                summary = stringResource(R.string.locks_add_scan_hint),
                icon = Icons.TwoTone.QrCodeScanner,
                onClick = actions.onAddScan,
            )
        }
        item {
            AppSettingRow(
                title = stringResource(R.string.scan_paste_link),
                summary = stringResource(R.string.scan_paste_link_hint),
                icon = Icons.TwoTone.ContentPaste,
                onClick = actions.onPasteLink,
            )
        }
    }
}
