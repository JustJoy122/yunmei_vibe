/*
 * 云莓氛围 (YunmeiVibe)
 *
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的换绑手机号页。
 *
 * 当前号码只读展示，新号码与验证码可编辑；换绑成功后需要重新登录，
 * 所以页面底部常驻一句安全提示（Android 版官方也是这样做的）。
 */

package com.yunmei.vibe.ui.screen.changephone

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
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
fun ChangePhoneCoui(
    state: ChangePhoneUiState,
    actions: ChangePhoneActions,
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
                title = stringResource(R.string.change_phone_title),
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
                                    label = stringResource(R.string.change_phone_current_tel),
                                    value = state.currentTel.ifBlank {
                                        stringResource(R.string.change_phone_current_tel_missing)
                                    },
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
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                AppTextField(
                                    label = stringResource(R.string.change_phone_new_tel),
                                    value = state.newTel,
                                    onValueChange = actions.onNewTelChange,
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                    ),
                                )
                            }
                        },
                        {
                            // 验证码与「获取验证码」同一行：输入区占满剩余宽度，按钮固定在右侧。
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    AppTextField(
                                        label = stringResource(R.string.change_phone_code),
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
                                                R.string.change_phone_resend,
                                                state.countdown,
                                            )
                                        } else {
                                            stringResource(R.string.change_phone_get_code)
                                        },
                                        fontSize = 13.sp,
                                    )
                                }
                            }
                        },
                    )
                )

                CouiText(
                    text = stringResource(R.string.change_phone_notice),
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp),
                    fontSize = 12.sp,
                    color = COUITheme.colorScheme.labelSecondary,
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
                        stringResource(R.string.change_phone_submitting)
                    } else {
                        stringResource(R.string.change_phone_submit)
                    },
                )
            }
            Spacer(modifier = Modifier.height(navBarPadding.calculateBottomPadding()))
        }
    }
}
