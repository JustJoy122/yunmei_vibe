/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的登录页。
 *
 * 与 Material 版同序：提示条 → 单位选择 → 门锁选择 → 账号 / 密码 → 显示密码 → 保存账号。
 * 两处刻意的差异：
 * - 登录按钮固定在底部（bottomBar 插槽），进卡片会退化成普通行按钮、丢掉主色强调；
 * - COUI 没有「分段复选行」，显示密码 / 保存账号都用开关行。
 */

package com.yunmei.vibe.ui.screen.login

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import io.github.suqi8.coui.kmp.icon.COUIIcons
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Show
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.navigation.Route
import io.github.suqi8.coui.kmp.basic.Button as CouiButton
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.preference.InputPreference
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun LoginScreenCoui(
    state: LoginUiState,
    actions: LoginActions,
) {
    val topBar = rememberAppTopBarState()
    val navigator = LocalNavigator.current

    // 返回/跳过：多级栈出栈回主界面；登录页孤立在栈底时强清栈，与 Material 版一致。
    val backToMain = {
        if (navigator.backStackSize() > 1) {
            navigator.pop()
        } else {
            navigator.replaceAll(listOf(Route.Main))
        }
    }

    CouiScreenTemplate(
        title = stringResource(R.string.login_title),
        topBar = topBar,
        onBack = backToMain,
        // 登录成功提示由 finishLogin 先发到 UiMessageBus，留给主界面宿主弹出；
        // 登录页自己挂宿主会先消费掉这条消息，返回主界面后便看不到提示。
        messageHostEnabled = false,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                CouiButton(
                    onClick = actions.onLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !state.loading,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    CouiText(
                        text = if (state.loading) {
                            stringResource(R.string.login_logging_in)
                        } else {
                            stringResource(R.string.login_submit)
                        },
                        style = COUITheme.textStyles.buttonL,
                    )
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalCouiPageContentPadding.current),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            state.message?.let { message ->
                AppWarningCard(
                    message = message,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    level = WarningLevel.Error,
                )
            }

            state.schoolChoices?.let { schools ->
                AppCard(title = stringResource(R.string.login_choose_school)) {
                    schools.forEach { school ->
                        item {
                            AppSettingRow(
                                title = school.school?.schoolName ?: school.schoolNo.orEmpty(),
                                onClick = { actions.onPickSchool(school) },
                            )
                        }
                    }
                    item {
                        AppSettingRow(
                            title = stringResource(R.string.login_skip_selection),
                            summary = stringResource(R.string.login_skip_selection_hint),
                            onClick = actions.onSkipSelection,
                        )
                    }
                }
            }

            state.lockChoices?.let { locks ->
                AppCard(title = stringResource(R.string.login_choose_lock)) {
                    locks.forEach { lock ->
                        item {
                            AppSettingRow(
                                title = lock.label.ifBlank {
                                    stringResource(R.string.home_status_empty_title)
                                },
                                onClick = { actions.onPickLock(lock) },
                            )
                        }
                    }
                    item {
                        AppSettingRow(
                            title = stringResource(R.string.login_skip_selection),
                            summary = stringResource(R.string.login_skip_selection_hint),
                            onClick = actions.onSkipSelection,
                        )
                    }
                }
            }

            AppCard {
                item {
                    InputPreference(
                        value = state.username,
                        onValueChange = actions.onUsernameChange,
                        title = stringResource(R.string.login_username),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    )
                }
                item {
                    InputPreference(
                        value = state.password,
                        onValueChange = actions.onPasswordChange,
                        title = stringResource(R.string.login_password),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (state.showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                    )
                }
            }

            AppCard {
                item {
                    AppSettingItem(
                        icon = MiuixIcons.Show,
                        title = stringResource(R.string.login_show_password),
                        checked = state.showPassword,
                        onCheckedChange = actions.onToggleShowPassword,
                    )
                }
                item {
                    AppSettingItem(
                        icon = COUIIcons.Contacts,
                        title = stringResource(R.string.login_save_current),
                        checked = state.saveCurrent,
                        onCheckedChange = actions.onSaveCurrentChange,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
