/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「关于」页。
 *
 * 结构：应用信息卡 → 开源组 → 官方条款组 → 备案号。
 * COUI 没有 ElevatedCard + 流体背景那套，信息卡退化成普通卡片：图标 / 名称 / 版本三行居中。
 * 页面骨架由 CouiScreenTemplate 提供，字阶一律取 COUITheme.textStyles，不用裸 sp。
 */

package com.yunmei.vibe.ui.screen.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Code
import androidx.compose.material.icons.twotone.Copyright
import androidx.compose.material.icons.twotone.Description
import androidx.compose.material.icons.twotone.PrivacyTip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun AboutScreenCoui(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    val topBar = rememberAppTopBarState()

    CouiScreenTemplate(
        title = state.title,
        topBar = topBar,
        onBack = actions.onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalCouiPageContentPadding.current)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            AppCard {
                item(key = "app_info") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CouiIcon(
                            painter = painterResource(R.drawable.ic_launcher_monochrome),
                            contentDescription = state.appName,
                            modifier = Modifier.size(56.dp),
                            tint = COUITheme.colorScheme.primary,
                        )
                        CouiText(
                            text = state.appName,
                            style = COUITheme.textStyles.headlineM,
                        )
                        CouiText(
                            text = state.versionInfo,
                            style = COUITheme.textStyles.bodyS,
                            color = COUITheme.colorScheme.labelSecondary,
                        )
                    }
                }
            }

            AppCard(title = stringResource(R.string.about_group_open_source)) {
                item(key = "source_code") {
                    AppSettingRow(
                        icon = Icons.TwoTone.Code,
                        title = stringResource(R.string.about_view_source_code),
                        summary = stringResource(R.string.about_view_source_code_summary),
                        onClick = actions.onOpenSource,
                    )
                }
                item(key = "license") {
                    AppSettingRow(
                        icon = Icons.TwoTone.Copyright,
                        title = stringResource(R.string.about_open_source_license),
                        summary = stringResource(R.string.about_open_source_license_summary),
                        onClick = actions.onOpenLicense,
                    )
                }
            }

            AppCard(title = stringResource(R.string.about_group_official_terms)) {
                item(key = "service_agreement") {
                    AppSettingRow(
                        icon = Icons.TwoTone.Description,
                        title = stringResource(R.string.about_service_agreement),
                        summary = stringResource(R.string.about_service_agreement_summary),
                        onClick = actions.onOpenServiceAgreement,
                    )
                }
                item(key = "privacy_policy") {
                    AppSettingRow(
                        icon = Icons.TwoTone.PrivacyTip,
                        title = stringResource(R.string.about_privacy_policy),
                        summary = stringResource(R.string.about_privacy_policy_summary),
                        onClick = actions.onOpenPrivacyPolicy,
                    )
                }
            }

            CouiText(
                text = stringResource(R.string.about_icp_notice),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                style = COUITheme.textStyles.bodyXS,
                color = COUITheme.colorScheme.labelTertiary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
