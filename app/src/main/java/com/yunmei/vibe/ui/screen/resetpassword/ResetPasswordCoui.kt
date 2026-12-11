/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的重设密码页。
 *
 * 手机号只读（官方不允许在已登录态改绑定号码）；验证码与「获取验证码」同一行，
 * 新密码下方常驻规则文案；倒计时逻辑直接读 state.countdown，与 Material 版同源。
 *
 * 输入行用 COUI 的 InputPreference（自带行内边距与聚焦下划线），
 * 页面骨架由 CouiScreenTemplate 提供，主按钮放 bottomBar 插槽。
 */

package com.yunmei.vibe.ui.screen.resetpassword

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import io.github.suqi8.coui.kmp.basic.Button as CouiButton
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.preference.InputPreference
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun ResetPasswordCoui(
    state: ResetPasswordUiState,
    actions: ResetPasswordActions,
) {
    val topBar = rememberAppTopBarState()

    CouiScreenTemplate(
        title = stringResource(R.string.reset_password_title),
        topBar = topBar,
        onBack = actions.onBack,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                CouiButton(
                    onClick = actions.onSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = state.canSubmit,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    CouiText(
                        text = if (state.submitting) {
                            stringResource(R.string.reset_password_submitting)
                        } else {
                            stringResource(R.string.reset_password_submit)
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
                .padding(LocalCouiPageContentPadding.current)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            state.message?.let { message ->
                AppWarningCard(
                    message = message,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    level = WarningLevel.Error,
                )
            }

            AppCard {
                item(key = "tel") {
                    InputPreference(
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
                        InputPreference(
                            value = state.code,
                            onValueChange = actions.onCodeChange,
                            title = stringResource(R.string.reset_password_code),
                            modifier = Modifier.weight(1f),
                            showClearButton = false,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        CouiButton(
                            onClick = actions.onSendCode,
                            enabled = state.canSendCode,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .height(36.dp),
                            colors = ButtonDefaults.buttonColorsPrimary(),
                        ) {
                            CouiText(
                                text = if (state.countdown > 0) {
                                    stringResource(
                                        R.string.reset_password_resend,
                                        state.countdown,
                                    )
                                } else {
                                    stringResource(R.string.reset_password_get_code)
                                },
                                style = COUITheme.textStyles.buttonS,
                            )
                        }
                    }
                }
                item(key = "password") {
                    InputPreference(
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
                        icon = Icons.TwoTone.Visibility,
                        title = stringResource(R.string.reset_password_show),
                        checked = state.showPassword,
                        onCheckedChange = { actions.onToggleShowPassword() },
                    )
                }
            }

            CouiText(
                text = stringResource(R.string.reset_password_rule),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = COUITheme.textStyles.bodyXS,
                color = COUITheme.colorScheme.labelSecondary,
            )
        }
    }
}
