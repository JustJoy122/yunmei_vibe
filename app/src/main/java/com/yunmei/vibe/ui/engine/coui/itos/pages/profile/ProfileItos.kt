/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的个人中心页。
 *
 * 只读档案 + 本机账号管理：头像块对齐 Material 版（点头像右下角角标换头像），
 * 信息分组统一用 AppCard；账号操作与安全入口用 AppSettingRow（自带右箭头）。
 * 字段为空时整行/整组不渲染，与另外两套保持一致。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.local.StoredUser
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.profile.ProfileAvatar
import com.yunmei.vibe.ui.engine.coui.itos.ItosBasicComponent
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIconButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosMarkPreference
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.profile.ProfileUiState
import com.yunmei.vibe.ui.screen.profile.ProfileActions
import com.yunmei.vibe.ui.screen.profile.ProfileRow
import com.yunmei.vibe.ui.screen.profile.basicRows
import com.yunmei.vibe.ui.screen.profile.educationRows
import com.yunmei.vibe.ui.screen.profile.dormRows

@Composable
fun ProfileScreenItos(
    state: ProfileUiState,
    actions: ProfileActions,
    overlayContent: @Composable () -> Unit = {},
) {
    val topBar = rememberAppTopBarState()
    val colorScheme = ItosTheme.colorScheme

    ItosScreenTemplate(
        title = stringResource(R.string.profile_title),
        topBar = topBar,
        onBack = actions.onBack,
        overlayContent = overlayContent,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current),
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            ItosProfileIdentity(
                avatarUrl = state.avatarUrl,
                name = state.displayName,
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
                onEditAvatar = actions.onEditAvatar,
            )

            Spacer(modifier = Modifier.height(16.dp))

            val error = state.error
            if (error != null) {
                AppWarningCard(
                    message = error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    level = WarningLevel.Error,
                    onClick = actions.onRetry,
                )
            }

            ItosBasicGroup(state, actions)
            ItosInfoGroup(
                title = stringResource(R.string.profile_group_education),
                rows = educationRows(state),
            )
            ItosInfoGroup(
                title = stringResource(R.string.profile_group_dorm),
                rows = dormRows(state),
            )
            ItosAccountGroup(state, actions)
            ItosSecurityGroup(state, actions)

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** 顶部身份块：头像 + 右下角换头像角标 + 姓名。 */
@Composable
private fun ItosProfileIdentity(
    avatarUrl: String,
    name: String,
    containerColor: Color,
    contentColor: Color,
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
                    .background(ItosTheme.colorScheme.primary)
                    .clickable(onClick = onEditAvatar),
                contentAlignment = Alignment.Center,
            ) {
                ItosIcon(
                    imageVector = ItosIcons.Photos,
                    contentDescription = stringResource(R.string.profile_avatar_change),
                    tint = ItosTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        ItosText(
            text = name.ifBlank { stringResource(R.string.profile_account_entry) },
            style = ItosTheme.textStyles.headlineS,
        )
    }
}

/**
 * 一行「标签 + 值」的只读信息行，值空时由调用方过滤。
 *
 * 用 COUI 的 [ItosBasicComponent] 自由内容重载承载内容：`CardListGroup` 只给
 * `ItosBasicComponent` 行画分割线，裸 `Column` 拿不到，所以这里必须走它。
 * 标签用 `bodyS` + `labelSecondary`，值用 `bodyM` + `labelPrimary`，
 * 与官方 StatusPreference 的字阶关系一致；可选 [onClick] 走整行点击态，不加箭头。
 */
@Composable
private fun ItosInfoRow(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
) {
    ItosBasicComponent(
        insideMargin = PaddingValues(0.dp),
        onClick = onClick ?: {},
        enabled = onClick != null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            ItosText(
                text = label,
                style = ItosTheme.textStyles.bodyS,
                color = ItosTheme.colorScheme.labelSecondary,
            )
            ItosText(
                text = value,
                style = ItosTheme.textStyles.bodyM,
                color = ItosTheme.colorScheme.labelPrimary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun ItosBasicGroup(state: ProfileUiState, actions: ProfileActions) {
    val rows = basicRows(state)
    val tel = state.displayTel
    if (rows.isEmpty() && tel.isBlank()) return
    AppCard(title = stringResource(R.string.profile_group_basic)) {
        rows.forEach { row ->
            item { ItosInfoRow(row.label, row.value) }
        }
        if (tel.isNotBlank()) {
            item {
                ItosInfoRow(
                    label = stringResource(R.string.profile_mobile),
                    value = tel,
                    onClick = actions.onChangePhone,
                )
            }
        }
    }
}

@Composable
private fun ItosInfoGroup(title: String, rows: List<ProfileRow>) {
    if (rows.isEmpty()) return
    AppCard(title = title) {
        rows.forEach { row ->
            item { ItosInfoRow(row.label, row.value) }
        }
    }
}

@Composable
private fun ItosAccountGroup(state: ProfileUiState, actions: ProfileActions) {
    AppCard(title = stringResource(R.string.profile_group_account)) {
        state.accounts.forEach { account ->
            item { ItosAccountRow(account, state, actions) }
        }
        item {
            AppSettingRow(
                title = stringResource(R.string.profile_add_account),
                onClick = actions.onAddAccount,
            )
        }
    }
}

/** 账号行：当前账号带「当前」小字，右侧垃圾桶是直接动作。 */
@Composable
private fun ItosAccountRow(
    account: StoredUser,
    state: ProfileUiState,
    actions: ProfileActions,
) {
    val colorScheme = ItosTheme.colorScheme
    val isCurrent = account.usernameMd5 == state.currentUsernameMd5
    ItosMarkPreference(
        title = account.username,
        checked = isCurrent,
        onClick = if (isCurrent) null else ({ actions.onSwitchAccount(account) }),
        summary = if (isCurrent) stringResource(R.string.profile_current_account) else null,
        modifier = Modifier.fillMaxWidth(),
        endActions = {
            ItosIconButton(onClick = { actions.onRemoveAccount(account) }) {
                ItosIcon(
                    imageVector = ItosIcons.Delete,
                    contentDescription = stringResource(R.string.profile_remove_account),
                    tint = colorScheme.error,
                )
            }
        },
    )
}

@Composable
private fun ItosSecurityGroup(state: ProfileUiState, actions: ProfileActions) {
    AppCard(title = stringResource(R.string.profile_group_security)) {
        item {
            AppSettingRow(
                title = stringResource(R.string.profile_reset_password),
                summary = stringResource(R.string.profile_reset_password_summary),
                icon = ItosIcons.Lock,
                onClick = actions.onResetPassword,
            )
        }
        item {
            AppSettingRow(
                title = stringResource(R.string.profile_destroy_account),
                summary = stringResource(R.string.profile_destroy_account_summary),
                icon = ItosIcons.Delete,
                enabled = !state.destroying,
                onClick = actions.onDestroyAccount,
            )
        }
    }
}
