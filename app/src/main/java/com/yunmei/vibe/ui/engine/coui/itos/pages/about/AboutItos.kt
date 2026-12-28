/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的「关于」页。
 *
 * 业务状态/回调与 *Coui 版共用同一份 AboutUiState / AboutScreenActions，结构逐层对齐：
 * 顶部 Hero 卡（渐变 + 左上柔光，内含应用名 / 版本 / 「查看源代码」胶囊按钮，
 * 不放 App Logo——与官方 AboutHero 一致）→ 开源与许可 → 官方服务条款 → 备案号。
 * 官方 Hero 的「查看源代码」只出现在卡片里，下方卡片不再重复该入口。
 * 页面骨架由 ItosScreenTemplate 提供，字阶一律取 ItosTheme.textStyles，
 * 图标映射到 ItosIcons（ItosColorScheme 的 violet/cyan 由 Material 语义色派生）。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosButtonDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTextButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.about.AboutScreenActions
import com.yunmei.vibe.ui.screen.about.AboutUiState

// ColorOS 17 Settings「关于设备」OTA 卡尺寸（官方 AboutPage.kt:73-81）：240dp 高、24dp 圆角；
// 文字顶端 66dp、构建号与 40dp 胶囊按钮间距 32dp。
private val HeroHeight = 240.dp
private val HeroCornerRadius = 24.dp
private val HeroLogoTop = 66.dp
private val HeroButtonGap = 32.dp
// 官方 52sp 字标沿用默认 bodyXL 行高（1.158 × 1.1719 em）＝约 70.56sp。
// 应用名改用 displayM（36sp）后原生行高只有 50.24sp，会让后面的版本号与按钮整体上移 20.3dp；
// 这里固定为官方字标的行盒高度，版本号与按钮仍落在官方位置，36sp 字形在行盒内居中。
private val HeroWordmarkLineHeight = 70.56.sp

// 官方 AboutHero 的文字坐在固定渐变底图上，用固定白色而非主题色。
private val HeroTextColor = Color.White
private val HeroBuildNumberColor = Color(0xD9FFFFFF)

@Composable
fun AboutScreenItos(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    val topBar = rememberAppTopBarState()

    ItosScreenTemplate(
        title = state.title,
        topBar = topBar,
        onBack = actions.onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current)
        ) {
            AboutHero(
                appName = state.appName,
                versionInfo = state.versionInfo,
                onViewSource = actions.onOpenSource,
            )

            AppCard(title = stringResource(R.string.about_group_open_source)) {
                item(key = "license") {
                    AppSettingRow(
                        icon = ItosIcons.Info,
                        title = stringResource(R.string.about_open_source_license),
                        summary = stringResource(R.string.about_open_source_license_summary),
                        onClick = actions.onOpenLicense,
                    )
                }
            }

            AppCard(title = stringResource(R.string.about_group_official_terms)) {
                item(key = "service_agreement") {
                    AppSettingRow(
                        icon = ItosIcons.File,
                        title = stringResource(R.string.about_service_agreement),
                        summary = stringResource(R.string.about_service_agreement_summary),
                        onClick = actions.onOpenServiceAgreement,
                    )
                }
                item(key = "privacy_policy") {
                    AppSettingRow(
                        icon = ItosIcons.Lock,
                        title = stringResource(R.string.about_privacy_policy),
                        summary = stringResource(R.string.about_privacy_policy_summary),
                        onClick = actions.onOpenPrivacyPolicy,
                    )
                }
            }

            ItosText(
                text = stringResource(R.string.about_icp_notice),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                style = ItosTheme.textStyles.bodyXS,
                color = ItosTheme.colorScheme.labelTertiary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 路由层按页面名 `*Itos` 查找时的别名，等价于 [AboutScreenItos]。 */
@Composable
fun AboutItos(
    state: AboutUiState,
    actions: AboutScreenActions,
) = AboutScreenItos(state, actions)

/**
 * 顶部 Hero 卡（抄官方 `AboutPage.kt` 的 `AboutHero`，含 logo 已按用户要求去掉）：
 * 240dp 高、24dp 圆角、主题 accent 渐变 + 左上柔光；
 * Itos 字阶 displayM（36sp SemiBold）应用名 → 16sp Medium 版本号 → 40dp 胶囊「查看源代码」。
 */
@Composable
private fun AboutHero(
    appName: String,
    versionInfo: String,
    onViewSource: () -> Unit,
) {
    val colors = ItosTheme.colorScheme
    // Official COUI keeps saturated brand colours on the hero in both themes.
    // Kit's dark Material roles are pastel, so darken the gradient with the
    // theme background to keep the fixed white hero text readable.
    val gradientColors = if (colors.isDark) {
        listOf(
            lerp(colors.violet, colors.background, 0.55f),
            lerp(colors.primary, colors.background, 0.55f),
            lerp(colors.cyan, colors.background, 0.55f),
        )
    } else {
        listOf(colors.violet, colors.primary, colors.cyan)
    }
    val background = Brush.linearGradient(
        gradientColors,
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .fillMaxWidth()
            .height(HeroHeight)
            .clip(RoundedCornerShape(HeroCornerRadius))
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
            // 保持官方字标的行盒（HeroWordmarkLineHeight）：行盒在字形上方多出约 20dp，
            // 减掉后字形落在官方 logo 的位置（官方注释）；行盒高度不变，版本号与按钮位置也不变。
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = HeroLogoTop - 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 官方 52sp 英文字标对中文改走字阶 displayM（36sp SemiBold）：
            // 52sp 的中文字形过重且行盒过高，改用主题字阶后字号/行高随 ItosTheme 统一。
            // lineHeight 显式对齐官方 52sp 字标的行盒高度，避免下游元素随字阶缩小而上移。
            ItosText(
                text = appName,
                color = HeroTextColor,
                style = ItosTheme.textStyles.displayM,
                lineHeight = HeroWordmarkLineHeight,
                textAlign = TextAlign.Center,
            )
            ItosText(
                text = versionInfo,
                color = HeroBuildNumberColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
            ItosTextButton(
                text = stringResource(R.string.about_view_source_code),
                onClick = onViewSource,
                // 减掉版本号字形下方的行距（官方注释）。
                modifier = Modifier.padding(top = HeroButtonGap - 12.dp),
                minHeight = 40.dp,
                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                colors = ItosButtonDefaults.textButtonColorsTransparent(textColor = HeroTextColor),
                textStyle = ItosTheme.textStyles.buttonM,
            )
        }
    }
}
