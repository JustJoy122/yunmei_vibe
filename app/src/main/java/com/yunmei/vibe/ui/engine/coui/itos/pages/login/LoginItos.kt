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

package com.yunmei.vibe.ui.engine.coui.itos.pages.login

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.itos.coui.scroll.couiVerticalScroll
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.navigation.Route
import com.yunmei.vibe.ui.engine.coui.itos.ItosButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosButtonDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosInputPreference
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.login.LoginUiState
import com.yunmei.vibe.ui.screen.login.LoginActions

@Composable
fun LoginScreenItos(
    state: LoginUiState,
    actions: LoginActions,
) {
    val navigator = LocalNavigator.current

    // 返回/跳过：多级栈出栈回主界面；登录页孤立在栈底时强清栈，与 Material 版一致。
    val backToMain = {
        if (navigator.backStackSize() > 1) {
            navigator.pop()
        } else {
            navigator.replaceAll(listOf(Route.Main))
        }
    }

    ItosScreenTemplate(
        title = stringResource(R.string.login_title),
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
                ItosButton(
                    onClick = actions.onLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !state.loading,
                    colors = ItosButtonDefaults.buttonColorsPrimary(),
                ) {
                    ItosText(
                        text = if (state.loading) {
                            stringResource(R.string.login_logging_in)
                        } else {
                            stringResource(R.string.login_submit)
                        },
                        style = ItosTheme.textStyles.buttonL,
                    )
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .couiVerticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current),
        ) {
            // 对齐 suqi8 LoginCoui：正文首行之前空 8dp。
            Spacer(modifier = Modifier.height(8.dp))

            state.message?.let { message ->
                AppWarningCard(
                    message = message,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    level = WarningLevel.Error,
                )
            }

            // AppCard 不再自带 Kit Group 的顶部间距：正文首行（无提示时即上面的 8dp 留白，
            // 有提示时是 AppWarningCard 的 bottom 8dp）之后补 13dp，对齐 ItosEO 顶层项间距。
            Spacer(modifier = Modifier.height(13.dp))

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

            // 用户名/密码输入卡：两行都没有行首图标，分隔线保持 AppCard 默认缩进
            // （与 suqi8 LoginCoui.kt:160-182 一致；56dp 只用于整组 24dp 图标行，对照 ItosEO SettingsCoui.kt:46-47）。
            AppCard {
                item {
                    ItosInputPreference(
                        value = state.username,
                        onValueChange = actions.onUsernameChange,
                        title = stringResource(R.string.login_username),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    )
                }
                item {
                    ItosInputPreference(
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

            AppCard(dividerStartIndent = 56.dp) {
                item {
                    AppSettingItem(
                        // 显示密码：本地化 suqi8 extended/Show.kt，与 suqi8 对应入口的 Show 语义一致。
                        icon = ItosIcons.Show,
                        title = stringResource(R.string.login_show_password),
                        checked = state.showPassword,
                        onCheckedChange = actions.onToggleShowPassword,
                    )
                }
                item {
                    AppSettingItem(
                        // 保存此账号：与 suqi8 LoginCoui.kt:195 COUIIcons.Contacts 对应（通讯录语义）。
                        icon = ItosIcons.Contacts,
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
