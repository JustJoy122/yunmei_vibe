/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「关于」页。
 *
 * 结构：顶部 Hero 卡（对齐官方 AboutPage 的 AboutHero）→ 开源与许可 → 官方服务条款 → 备案号。
 * Hero 卡用主题 accent 渐变 + 左上柔光做底，居中的 App Logo 与大字用同一个白色；
 * 官方 Hero 里的「查看源代码」按钮在云莓由下方「开源与许可」卡片承载，这里不重复。
 * 页面骨架由 CouiScreenTemplate 提供，正文以外的字阶一律取 COUITheme.textStyles。
 */

package com.yunmei.vibe.ui.screen.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.File
import io.github.suqi8.coui.kmp.icon.extended.Info
import io.github.suqi8.coui.kmp.icon.extended.Link
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme

// ColorOS 17 Settings「关于设备」OTA 卡尺寸（官方 AboutPage.kt:73-81）：240dp 高、24dp 圆角；
// 60dp logo 距卡片顶部 66dp。
private val HeroHeight = 240.dp
private val HeroLogoTop = 66.dp

// 官方 AboutHero 的文字坐在固定渐变底图上，用固定白色而非主题色。
private val HeroTextColor = Color.White
private val HeroBuildNumberColor = Color.White.copy(alpha = 0.85f)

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
            AboutHero(
                appName = state.appName,
                versionInfo = state.versionInfo,
            )

            AppCard(title = stringResource(R.string.about_group_open_source)) {
                item(key = "source_code") {
                    AppSettingRow(
                        icon = COUIIcons.Link,
                        title = stringResource(R.string.about_view_source_code),
                        summary = stringResource(R.string.about_view_source_code_summary),
                        onClick = actions.onOpenSource,
                    )
                }
                item(key = "license") {
                    AppSettingRow(
                        icon = COUIIcons.Info,
                        title = stringResource(R.string.about_open_source_license),
                        summary = stringResource(R.string.about_open_source_license_summary),
                        onClick = actions.onOpenLicense,
                    )
                }
            }

            AppCard(title = stringResource(R.string.about_group_official_terms)) {
                item(key = "service_agreement") {
                    AppSettingRow(
                        icon = COUIIcons.File,
                        title = stringResource(R.string.about_service_agreement),
                        summary = stringResource(R.string.about_service_agreement_summary),
                        onClick = actions.onOpenServiceAgreement,
                    )
                }
                item(key = "privacy_policy") {
                    AppSettingRow(
                        icon = COUIIcons.Lock,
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

/**
 * 顶部 Hero 卡（抄官方 AboutPage.kt 的 AboutHero）：
 * 渐变底 + 左上柔光；顶部居中的 App Logo 用与大字一致的白色；
 * 官方这里的「查看源代码」按钮在云莓已有同语义入口，不重复放置。
 */
@Composable
private fun AboutHero(
    appName: String,
    versionInfo: String,
) {
    val colors = COUITheme.colorScheme
    val background = Brush.linearGradient(
        listOf(colors.violet, colors.primary, colors.cyan),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .fillMaxWidth()
            .height(HeroHeight)
            .clip(RoundedCornerShape(COUIRoundCorner.Normal.XL))
            .background(background),
    ) {
        // 左上角柔光（官方 AboutPage.kt:206-217）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = 900f,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = HeroLogoTop),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CouiIcon(
                painter = painterResource(R.drawable.ic_launcher_monochrome),
                contentDescription = appName,
                modifier = Modifier.size(60.dp),
                tint = HeroTextColor,
            )
            CouiText(
                text = appName,
                color = HeroTextColor,
                fontSize = 52.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            CouiText(
                text = versionInfo,
                color = HeroBuildNumberColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }
}