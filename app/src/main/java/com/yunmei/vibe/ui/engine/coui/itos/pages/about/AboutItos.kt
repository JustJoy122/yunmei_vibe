/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的「关于」页。
 *
 * 业务状态/回调与 *Coui 版共用同一份 AboutUiState / AboutScreenActions。
 * 内容与 suqi8 `AboutCoui.kt` 等价：
 *   - 顶部是云莓品牌 Hero（240dp 高 / 24dp 圆角，violet → primary → cyan 渐变）；
 *   - Hero 之后是两张带标题的 AppCard：
 *       「开源与许可」一行（开放源代码许可，Info 图标，摘要「第三方开源库与许可证信息」）；
 *       「官方服务条款」两行（服务协议 File 图标 / 隐私政策 Lock 图标，摘要「前往云莓智能官方查看」）；
 *   - 备案号文案保留为页脚。
 *
 * 页面骨架由 ItosScreenTemplate 提供（LargeTopAppBar + backdrop + 底部安全区），
 * 正文用 COUI `couiVerticalScroll`，卡片间距/左右边距由 AppCard（Kit Group）负责。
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.scroll.couiVerticalScroll
import com.itos.coui.shape.CouiShape
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.engine.coui.itos.ItosButtonDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTextButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.screen.about.AboutScreenActions
import com.yunmei.vibe.ui.screen.about.AboutUiState

// 官方 AboutPage / suqi8 AboutCoui 的品牌 Hero 尺寸：240dp 高、24dp 圆角；
// 文字顶端 66dp、构建号与 40dp 胶囊按钮间距 32dp。
private val HeroHeight = 240.dp
private val HeroCornerRadius = 24.dp
private val HeroLogoTop = 66.dp
private val HeroButtonGap = 32.dp

// suqi8 AboutCoui 的字标行盒补偿：displayM 为 36sp，但官方 52sp 字标行高 70.56sp，
// 不补偿会让版本号与按钮整体上移约 20dp。
private val HeroWordmarkLineHeight = 70.56.sp

@Composable
fun AboutScreenItos(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    ItosScreenTemplate(
        title = state.title,
        onBack = actions.onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .couiVerticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current),
        ) {
            AboutHero(
                appName = state.appName,
                versionInfo = state.versionInfo,
                onViewSource = actions.onOpenSource,
            )

            // 带 24dp 行首图标的卡片：分隔线缩进 16 + 24 + 16 = 56dp（对照 ItosEO SettingsCoui.kt:46-47）。
            AppCard(
                title = stringResource(R.string.about_group_open_source),
                dividerStartIndent = 56.dp,
            ) {
                item(key = "license") {
                    AppSettingRow(
                        icon = ItosIcons.Info,
                        title = stringResource(R.string.about_open_source_license),
                        summary = stringResource(R.string.about_open_source_license_summary),
                        onClick = actions.onOpenLicense,
                    )
                }
            }

            // 带 24dp 行首图标的卡片：分隔线缩进 16 + 24 + 16 = 56dp（对照 ItosEO SettingsCoui.kt:46-47）。
            AppCard(
                title = stringResource(R.string.about_group_official_terms),
                dividerStartIndent = 56.dp,
            ) {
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

@Composable
fun AboutItos(
    state: AboutUiState,
    actions: AboutScreenActions,
) = AboutScreenItos(state, actions)

@Composable
private fun AboutHero(
    appName: String,
    versionInfo: String?,
    onViewSource: () -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    val textStyles = ItosTheme.textStyles
    // 官方 AboutCoui 的渐变：violet → primary → cyan，暗色不做与背景的混合。
    val gradientColors = listOf(scheme.violet, scheme.primary, scheme.cyan)

    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
            .fillMaxWidth()
            .height(HeroHeight)
            .clip(CouiShape(HeroCornerRadius))
            .background(
                Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                ),
            ),
    ) {
        // 左上柔光：官方固定白色高光（Color.White 28%，radius 900），不跟随主题色。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = 900f,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = HeroLogoTop - 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 官方在彩色渐变上的文字固定白色（HeroTextColor），不随主题 onPrimary 变化。
            ItosText(
                text = appName,
                color = Color.White,
                style = textStyles.displayM,
                lineHeight = HeroWordmarkLineHeight,
                textAlign = TextAlign.Center,
            )
            // 官方：16sp Medium、#D9FFFFFF（白色 85%）。
            ItosText(
                text = versionInfo.orEmpty(),
                color = Color.White.copy(alpha = 0.85f),
                style = textStyles.bodyL,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
            ItosTextButton(
                text = stringResource(R.string.about_view_source_code),
                onClick = onViewSource,
                modifier = Modifier.padding(top = HeroButtonGap - 12.dp),
                minHeight = 40.dp,
                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                colors = ItosButtonDefaults.textButtonColorsTransparent(textColor = Color.White),
                textStyle = textStyles.buttonM,
            )
        }
    }
}
