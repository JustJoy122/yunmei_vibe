/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的重设密码页。
 *
 * 手机号只读（官方不允许在已登录态改绑定号码）；验证码与「获取验证码」同一行，
 * 新密码下方常驻规则文案；倒计时逻辑直接读 state.countdown，与 Material 版同源。
 *
 * 输入行用 COUI 的 ItosInputPreference（自带行内边距与聚焦下划线），
 * 页面骨架由 ItosScreenTemplate 提供，主按钮放 bottomBar 插槽。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.resetpassword

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.engine.coui.itos.ItosButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosButtonDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosInputPreference
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.resetpassword.ResetPasswordUiState
import com.yunmei.vibe.ui.screen.resetpassword.ResetPasswordActions

@Composable
fun ResetPasswordItos(
    state: ResetPasswordUiState,
    actions: ResetPasswordActions,
) {
    ItosScreenTemplate(
        title = stringResource(R.string.reset_password_title),
        onBack = actions.onBack,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                ItosButton(
                    onClick = actions.onSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = state.canSubmit,
                    colors = ItosButtonDefaults.buttonColorsPrimary(),
                ) {
                    ItosText(
                        text = if (state.submitting) {
                            stringResource(R.string.reset_password_submitting)
                        } else {
                            stringResource(R.string.reset_password_submit)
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
                .padding(LocalItosPageContentPadding.current)
        ) {
            // 对齐 suqi8 ResetPasswordCoui：正文首行之前空 8dp。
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

            // tel / code / password 三行没有行首图标，只有「显示密码」带图标：分隔线保持 AppCard
            // 默认缩进（与 suqi8 ResetPasswordCoui.kt:103 一致），不按图标行取 56dp。
            AppCard {
                item(key = "tel") {
                    ItosInputPreference(
                        value = state.tel,
                        onValueChange = {},
                        title = stringResource(R.string.reset_password_tel),
                        readOnly = true,
                        showClearButton = false,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    )
                }
                item(key = "code") {
                    // 验证码输入占满剩余宽度，「获取验证码」固定在右侧。
                    // COUI 没有「行尾按钮」型的输入行，这一处 Row 无法用中间件消掉。
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ItosInputPreference(
                            value = state.code,
                            onValueChange = actions.onCodeChange,
                            title = stringResource(R.string.reset_password_code),
                            modifier = Modifier.weight(1f),
                            showClearButton = false,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        ItosButton(
                            onClick = actions.onSendCode,
                            enabled = state.canSendCode,
                            // 对齐 suqi8 ResetPasswordCoui：「获取验证码」是行尾小按钮，36dp 高 + buttonS。
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .height(36.dp),
                            colors = ItosButtonDefaults.buttonColorsPrimary(),
                        ) {
                            ItosText(
                                text = if (state.countdown > 0) {
                                    stringResource(
                                        R.string.reset_password_resend,
                                        state.countdown,
                                    )
                                } else {
                                    stringResource(R.string.reset_password_get_code)
                                },
                                style = ItosTheme.textStyles.buttonS,
                            )
                        }
                    }
                }
                item(key = "password") {
                    ItosInputPreference(
                        value = state.password,
                        onValueChange = actions.onPasswordChange,
                        title = stringResource(R.string.reset_password_new_password),
                        showClearButton = false,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (state.showPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                    )
                }
                item(key = "show_password") {
                    AppSettingItem(
                        // 显示密码：本地化 suqi8 extended/Show.kt，与 suqi8 对应入口的 Show 语义一致。
                        icon = ItosIcons.Show,
                        title = stringResource(R.string.reset_password_show),
                        checked = state.showPassword,
                        onCheckedChange = { actions.onToggleShowPassword() },
                    )
                }
            }

            ItosText(
                text = stringResource(R.string.reset_password_rule),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = ItosTheme.textStyles.bodyXS,
                color = ItosTheme.colorScheme.labelSecondary,
            )
        }
    }
}
