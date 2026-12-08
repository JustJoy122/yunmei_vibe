/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的登录页。
 *
 * 与 Material 版同序：提示条 → 单位选择 → 门锁选择 → 账号 / 密码 → 显示密码 → 保存账号。
 * 两处刻意的差异：
 * - 登录按钮固定在底部（COUI 的 Button 是它的主按钮形态，塞进卡片会变成普通行按钮，
 *   丢掉按下反馈与强调色）；
 * - COUI 没有「分段复选行」，显示密码 / 保存账号都用开关行。
 */

package com.yunmei.vibe.ui.screen.login

import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Person
import androidx.compose.material.icons.twotone.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppTextField
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.navigation.Route
import io.github.suqi8.coui.kmp.basic.Button as CouiButton
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Text as CouiText

@Composable
fun LoginScreenCoui(
    state: LoginUiState,
    actions: LoginActions,
) {
    val topBar = rememberAppTopBarState()
    val navigator = LocalNavigator.current
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

    // 返回/跳过：多级栈出栈回主界面；登录页孤立在栈底时强清栈，与 Material 版一致。
    val backToMain = {
        if (navigator.backStackSize() > 1) {
            navigator.pop()
        } else {
            navigator.replaceAll(listOf(Route.Main))
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(COUITheme.colorScheme.background)) {
        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .appTopBarNestedScroll(topBar)
            ) {
                AppTopBar(
                    title = stringResource(R.string.login_title),
                    state = topBar,
                    onBack = backToMain,
                )

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    state.message?.let { message ->
                        AppWarningCard(
                            message = message,
                            modifier = Modifier.padding(vertical = 8.dp),
                            level = WarningLevel.Error,
                        )
                    }

                    state.schoolChoices?.let { schools ->
                        AppCard(
                            title = stringResource(R.string.login_choose_school),
                            items = buildList {
                                schools.forEach { school ->
                                    add {
                                        AppSettingRow(
                                            title = school.school?.schoolName
                                                ?: school.schoolNo.orEmpty(),
                                            onClick = { actions.onPickSchool(school) },
                                        )
                                    }
                                }
                                add {
                                    AppSettingRow(
                                        title = stringResource(R.string.login_skip_selection),
                                        summary = stringResource(R.string.login_skip_selection_hint),
                                        onClick = actions.onSkipSelection,
                                    )
                                }
                            },
                        )
                    }

                    state.lockChoices?.let { locks ->
                        AppCard(
                            title = stringResource(R.string.login_choose_lock),
                            items = buildList {
                                locks.forEach { lock ->
                                    add {
                                        AppSettingRow(
                                            title = lock.label.ifBlank {
                                                stringResource(R.string.home_status_empty_title)
                                            },
                                            onClick = { actions.onPickLock(lock) },
                                        )
                                    }
                                }
                                add {
                                    AppSettingRow(
                                        title = stringResource(R.string.login_skip_selection),
                                        summary = stringResource(R.string.login_skip_selection_hint),
                                        onClick = actions.onSkipSelection,
                                    )
                                }
                            },
                        )
                    }

                    AppCard(
                        items = listOf(
                            {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                    AppTextField(
                                        label = stringResource(R.string.login_username),
                                        value = state.username,
                                        onValueChange = actions.onUsernameChange,
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                        ),
                                    )
                                }
                            },
                        )
                    )

                    AppCard(
                        items = listOf(
                            {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                    AppTextField(
                                        label = stringResource(R.string.login_password),
                                        value = state.password,
                                        onValueChange = actions.onPasswordChange,
                                        singleLine = true,
                                        visualTransformation = if (state.showPassword) {
                                            VisualTransformation.None
                                        } else {
                                            PasswordVisualTransformation()
                                        },
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Password,
                                        ),
                                    )
                                }
                            },
                        )
                    )

                    AppCard(
                        items = listOf(
                            {
                                AppSettingItem(
                                    icon = Icons.TwoTone.Visibility,
                                    title = stringResource(R.string.login_show_password),
                                    checked = state.showPassword,
                                    onCheckedChange = actions.onToggleShowPassword,
                                )
                            },
                            {
                                AppSettingItem(
                                    icon = Icons.TwoTone.Person,
                                    title = stringResource(R.string.login_save_current),
                                    checked = state.saveCurrent,
                                    onCheckedChange = actions.onSaveCurrentChange,
                                )
                            },
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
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
                )
            }
            Spacer(modifier = Modifier.height(navBarPadding.calculateBottomPadding()))
        }
    }
}
