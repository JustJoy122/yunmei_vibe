/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的门锁列表页。
 *
 * COUI 的 Card 是「整块圆角 + 无内部分割线」的形态（CardDefaults.CornerRadius = 16.1dp，
 * InsideMargin = 0），所以门锁卡片用 Card + 自己排的 Column 组合：
 * 标题/单位/电量 → 默认标签 → HorizontalDivider → 底部三个动作按钮。
 * 分隔线用 COUI 自己的 HorizontalDivider（它按 Dp 画 Canvas，和 Material 的 Hairline 不同），
 * 这样在 COUI 下线条粗细与系统一致。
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.Lock
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.profile.ProfileAvatar
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.IconButton as CouiIconButton
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun LocksPagerCoui(
    state: LocksUiState,
    actions: LocksActions,
    bottomInnerPadding: Dp,
) {
    val topBar = rememberAppTopBarState()
    val colorScheme = COUITheme.colorScheme

    Column(modifier = Modifier.fillMaxSize().background(COUITheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .appTopBarNestedScroll(topBar)
        ) {
            AppTopBar(
                title = stringResource(R.string.locks),
                state = topBar,
                actions = {
                    CouiIconButton(onClick = actions.onOpenRecords) {
                        CouiIcon(
                            imageVector = Icons.AutoMirrored.Outlined.Article,
                            contentDescription = stringResource(R.string.unlock_records),
                        )
                    }
                },
            )

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                if (state.locks.isEmpty()) {
                    CouiEmptyCard()
                } else {
                    state.locks.forEach { lock ->
                        CouiLockCard(
                            lock = lock,
                            isDefault = lock.label == state.defaultLabel,
                            actions = actions,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                CouiAccountCard(state, actions)
                Spacer(modifier = Modifier.height(8.dp))
                CouiAddLockCard(actions)

                Spacer(modifier = Modifier.height(bottomInnerPadding))
            }
        }
    }
}

/** 空态：COUI 没有 Material 的 TonalCard，用普通 Card + 48dp 内边距表达同样的留白。 */
@Composable
private fun CouiEmptyCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(24.dp),
    ) {
        CouiText(
            text = stringResource(R.string.locks_empty),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(6.dp))
        CouiText(
            text = stringResource(R.string.locks_empty_hint),
            fontSize = 14.sp,
            color = COUITheme.colorScheme.labelSecondary,
        )
    }
}

/**
 * 门锁卡片。
 *
 * 结构照 KernelSU 的 ModuleItem：信息区（标题/单位/电量）+ 默认标签 + 分隔线 + 动作行。
 * COUI 的 Card 没有分块圆角，所以分隔线用组件自带的 [HorizontalDivider]，
 * 左右不留额外内缩，与该系统卡片列表的分割线一致。
 */
@Composable
private fun CouiLockCard(
    lock: Lock,
    isDefault: Boolean,
    actions: LocksActions,
) {
    val colorScheme = COUITheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(0.dp),
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 6.dp)
        ) {
            CouiText(
                text = lock.label.ifBlank { stringResource(R.string.home_status_empty_title) },
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
            CouiText(
                text = lock.schoolName,
                fontSize = 13.sp,
                color = colorScheme.labelSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CouiText(
                text = stringResource(R.string.unlock_battery) + "：" +
                    (lock.lockElectricity?.let { "$it%" } ?: stringResource(R.string.lock_label_unknown)),
                fontSize = 14.sp,
                color = colorScheme.labelSecondary,
            )
            if (isDefault) {
                Spacer(modifier = Modifier.height(6.dp))
                CouiDefaultTag()
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    CouiIconButton(onClick = { actions.onOpenDetail(lock) }) {
                        CouiIcon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = stringResource(R.string.locks),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    CouiIconButton(onClick = { actions.onOpenMembers(lock) }) {
                        CouiIcon(
                            imageVector = Icons.Outlined.People,
                            contentDescription = stringResource(R.string.dorm_members),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                CouiIconButton(onClick = { actions.onDelete(lock) }) {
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

/** 「默认」标签：COUI 的 Chip 偏大，这里用 4dp 圆角 + 主色底的小标签，与另外两套同尺寸。 */
@Composable
private fun CouiDefaultTag() {
    Box(
        modifier = Modifier.background(
            color = COUITheme.colorScheme.primary,
            shape = RoundedCornerShape(4.dp),
        )
    ) {
        CouiText(
            text = stringResource(R.string.locks_default_tag),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = COUITheme.colorScheme.onPrimary,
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
    Card(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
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
                    fontSize = 15.sp,
                )
                CouiText(
                    text = accountSubtitle,
                    fontSize = 12.sp,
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

/** 添加门锁：扫码与粘贴链接两个同级入口，扫码会唤起 `ScanAddLockMenu`。 */
@Composable
private fun CouiAddLockCard(actions: LocksActions) {
    AppCard(
        items = listOf(
            {
                AppSettingRow(
                    title = stringResource(R.string.locks_add_scan),
                    summary = stringResource(R.string.locks_add_scan_hint),
                    icon = Icons.TwoTone.QrCodeScanner,
                    onClick = actions.onAddScan,
                )
            },
            {
                AppSettingRow(
                    title = stringResource(R.string.scan_paste_link),
                    summary = stringResource(R.string.scan_paste_link_hint),
                    icon = Icons.TwoTone.ContentPaste,
                    onClick = actions.onPasteLink,
                )
            },
        ),
    )
}
