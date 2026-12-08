/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的个人中心页。
 *
 * 只读档案 + 本机账号管理：头像块对齐 Material 版（点头像右下角角标换头像），
 * 信息分组统一用 AppCard + 文本行；账号操作与安全入口用 AppSettingRow（自带右箭头）。
 * 字段为空时整行/整组不渲染，与另外两套保持一致。
 */

package com.yunmei.vibe.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.local.StoredUser
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.profile.ProfileAvatar
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.IconButton as CouiIconButton
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun ProfileScreenCoui(state: ProfileUiState, actions: ProfileActions) {
    val topBar = rememberAppTopBarState()
    val colorScheme = COUITheme.colorScheme
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

    Column(modifier = Modifier.fillMaxSize().background(COUITheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .appTopBarNestedScroll(topBar)
        ) {
            AppTopBar(
                title = stringResource(R.string.profile_title),
                state = topBar,
                onBack = actions.onBack,
            )

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                CouiProfileIdentity(
                    avatarUrl = state.avatarUrl,
                    name = state.displayName,
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    onEditAvatar = actions.onEditAvatar,
                )

                val error = state.error
                if (error != null) {
                    AppWarningCard(
                        message = error,
                        modifier = Modifier.padding(vertical = 8.dp),
                        level = WarningLevel.Error,
                        onClick = actions.onRetry,
                    )
                }

                CouiBasicGroup(state, actions)
                CouiInfoGroup(
                    title = stringResource(R.string.profile_group_education),
                    rows = educationRows(state),
                )
                CouiInfoGroup(
                    title = stringResource(R.string.profile_group_dorm),
                    rows = dormRows(state),
                )
                CouiAccountGroup(state, actions)
                CouiSecurityGroup(state, actions)

                Spacer(modifier = Modifier.height(24.dp))
                Spacer(modifier = Modifier.height(navBarPadding.calculateBottomPadding()))
            }
        }
    }
}

/** 顶部身份块：头像 + 右下角换头像角标 + 姓名。 */
@Composable
private fun CouiProfileIdentity(
    avatarUrl: String,
    name: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    onEditAvatar: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            ProfileAvatar(
                url = avatarUrl,
                fallback = name,
                size = 80.dp,
                containerColor = containerColor,
                contentColor = contentColor,
                fontSize = 32,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(COUITheme.colorScheme.primary)
                    .clickable(onClick = onEditAvatar),
                contentAlignment = Alignment.Center,
            ) {
                CouiIcon(
                    imageVector = Icons.Rounded.PhotoCamera,
                    contentDescription = stringResource(R.string.profile_avatar_change),
                    tint = COUITheme.colorScheme.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        CouiText(
            text = name.ifBlank { stringResource(R.string.profile_account_entry) },
            fontSize = 22.sp,
        )
    }
}

/** 一行「标签 + 值」的只读信息行，值空时由调用方过滤。 */
@Composable
private fun CouiInfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        CouiText(
            text = label,
            fontSize = 13.sp,
            color = COUITheme.colorScheme.labelSecondary,
        )
        CouiText(text = value, fontSize = 15.sp)
    }
}

@Composable
private fun CouiBasicGroup(state: ProfileUiState, actions: ProfileActions) {
    val rows = basicRows(state)
    val tel = state.displayTel
    if (rows.isEmpty() && tel.isBlank()) return
    AppCard(
        title = stringResource(R.string.profile_group_basic),
        items = buildList {
            rows.forEach { row ->
                add { CouiInfoRow(row.label, row.value) }
            }
            if (tel.isNotBlank()) {
                add {
                    AppSettingRow(
                        title = stringResource(R.string.profile_mobile),
                        summary = tel,
                        onClick = actions.onChangePhone,
                    )
                }
            }
        },
    )
}

@Composable
private fun CouiInfoGroup(title: String, rows: List<ProfileRow>) {
    if (rows.isEmpty()) return
    AppCard(
        title = title,
        items = rows.map { row ->
            { CouiInfoRow(row.label, row.value) }
        },
    )
}

@Composable
private fun CouiAccountGroup(state: ProfileUiState, actions: ProfileActions) {
    AppCard(
        title = stringResource(R.string.profile_group_account),
        items = buildList {
            state.accounts.forEach { account ->
                add { CouiAccountRow(account, state, actions) }
            }
            add {
                AppSettingRow(
                    title = stringResource(R.string.profile_add_account),
                    onClick = actions.onAddAccount,
                )
            }
        },
    )
}

/** 账号行：当前账号带「当前」小字与勾，右侧垃圾桶是直接动作。 */
@Composable
private fun CouiAccountRow(
    account: StoredUser,
    state: ProfileUiState,
    actions: ProfileActions,
) {
    val colorScheme = COUITheme.colorScheme
    val isCurrent = account.usernameMd5 == state.currentUsernameMd5
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isCurrent) { actions.onSwitchAccount(account) }
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            CouiText(text = account.username, fontSize = 15.sp)
            if (isCurrent) {
                CouiText(
                    text = stringResource(R.string.profile_current_account),
                    fontSize = 12.sp,
                    color = colorScheme.labelSecondary,
                )
            }
        }
        CouiIconButton(onClick = { actions.onRemoveAccount(account) }) {
            CouiIcon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.profile_remove_account),
                tint = colorScheme.error,
            )
        }
    }
}

@Composable
private fun CouiSecurityGroup(state: ProfileUiState, actions: ProfileActions) {
    AppCard(
        title = stringResource(R.string.profile_group_security),
        items = listOf(
            {
                AppSettingRow(
                    title = stringResource(R.string.profile_reset_password),
                    summary = stringResource(R.string.profile_reset_password_summary),
                    icon = Icons.Rounded.Lock,
                    onClick = actions.onResetPassword,
                )
            },
            {
                AppSettingRow(
                    title = stringResource(R.string.profile_destroy_account),
                    summary = stringResource(R.string.profile_destroy_account_summary),
                    icon = Icons.Outlined.DeleteForever,
                    enabled = !state.destroying,
                    onClick = actions.onDestroyAccount,
                )
            },
        ),
    )
}
