/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的重设密码页。
 *
 * 手机号只读（官方不允许在已登录态改绑定号码）；验证码与「获取验证码」同一行，
 * 新密码下方常驻规则文案；倒计时逻辑直接读 state.countdown，与 Material 版同源。
 */

package com.yunmei.vibe.ui.screen.resetpassword

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.twotone.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppTextField
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import io.github.suqi8.coui.kmp.basic.Button as CouiButton
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun ResetPasswordCoui(
    state: ResetPasswordUiState,
    actions: ResetPasswordActions,
) {
    val topBar = rememberAppTopBarState()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

    Column(modifier = Modifier.fillMaxSize().background(COUITheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .appTopBarNestedScroll(topBar)
        ) {
            AppTopBar(
                title = stringResource(R.string.reset_password_title),
                state = topBar,
                onBack = actions.onBack,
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

                AppCard(
                    items = listOf(
                        {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                AppTextField(
                                    label = stringResource(R.string.reset_password_tel),
                                    value = state.tel,
                                    onValueChange = {},
                                    readOnly = true,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                    ),
                                )
                            }
                        },
                        {
                            // 验证码输入区占满剩余宽度，「获取验证码」固定在右侧。
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    AppTextField(
                                        label = stringResource(R.string.reset_password_code),
                                        value = state.code,
                                        onValueChange = actions.onCodeChange,
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                        ),
                                    )
                                }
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
                                        fontSize = 13.sp,
                                    )
                                }
                            }
                        },
                        {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                AppTextField(
                                    label = stringResource(R.string.reset_password_new_password),
                                    value = state.password,
                                    onValueChange = actions.onPasswordChange,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                    ),
                                    visualTransformation = if (state.showPassword) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                )
                                CouiText(
                                    text = stringResource(R.string.reset_password_rule),
                                    modifier = Modifier.padding(top = 4.dp),
                                    fontSize = 12.sp,
                                    color = COUITheme.colorScheme.labelSecondary,
                                )
                            }
                        },
                        {
                            AppSettingItem(
                                icon = Icons.TwoTone.Visibility,
                                title = stringResource(R.string.reset_password_show),
                                checked = state.showPassword,
                                onCheckedChange = { actions.onToggleShowPassword() },
                            )
                        },
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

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
                )
            }
            Spacer(modifier = Modifier.height(navBarPadding.calculateBottomPadding()))
        }
    }
}
