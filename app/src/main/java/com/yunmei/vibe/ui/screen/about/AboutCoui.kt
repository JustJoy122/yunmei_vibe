/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的「关于」页。
 *
 * 结构对照官方 Demo `example/shared/.../page/AboutPage.kt`：
 * 顶部 Hero 卡（渐变 + 左上柔光，内含 App Logo / 应用名 / 版本 / 「查看源代码」胶囊按钮）
 * → 开源与许可 → 官方服务条款 → 备案号。
 * 官方 Hero 的「查看源代码」只出现在卡片里，下方卡片不再重复该入口。
 * 页面骨架由 CouiScreenTemplate 提供，字阶一律取 COUITheme.textStyles。
 */

package com.yunmei.vibe.ui.screen.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.File
import io.github.suqi8.coui.kmp.icon.extended.Info
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText

// ColorOS 17 Settings「关于设备」OTA 卡尺寸（官方 AboutPage.kt:73-81）：240dp 高、24dp 圆角。
private val HeroHeight = 240.dp

// 官方 AboutHero 的文字坐在固定渐变底图上，用固定白色而非主题色。
private val HeroTextColor = Color.White
private val HeroBuildNumberColor = Color.White.copy(alpha = 0.85f)

// 桌面图标矢量（ic_launcher_monochrome，108×108 视口）按自适应图标安全区留白：
// 图形实际只占视口 31%（变换后 x 35.6..69.1、y 33.8..67.6），直接当 56dp 图标几乎看不见。
// 这里在固定 56dp 布局框（不改变排版高度）里把绘制放大 2.7 倍（图形约 47dp），
// 并把图形因略微偏左上而放大的位移补回中心（2.28dp / 4.63dp，由图形包围盒算得）。
private const val LauncherGlyphScale = 2.7f
private val HeroLogoBox = 56.dp
private val LauncherGlyphShiftX = 2.28.dp
private val LauncherGlyphShiftY = 4.63.dp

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
                onViewSource = actions.onOpenSource,
            )

            AppCard(title = stringResource(R.string.about_group_open_source)) {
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
 * 顶部 Hero 卡（抄官方 `AboutPage.kt` 的 `AboutHero`）：
 * 240dp 高、24dp 圆角、主题 accent 渐变 + 左上柔光。
 *
 * 与官方的差异只有一处：官方在 52sp 的「COUI」字标下放版本号，
 * 云莓把自己 Logo 搬到了顶部并保留应用名。官方字标 52sp 是四个拉丁字母的宽度，
 * 四个汉字用 `displayM`（36sp SemiBold）刚好接近同样的比例，不会溢出卡片。
 * 其余层次、间距、按钮形式（transparent 胶囊 + buttonM）照抄官方。
 */
@Composable
private fun AboutHero(
    appName: String,
    versionInfo: String,
    onViewSource: () -> Unit,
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
                .padding(top = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CouiIcon(
                painter = painterResource(R.drawable.ic_launcher_monochrome),
                contentDescription = appName,
                modifier = Modifier
                    .size(HeroLogoBox)
                    .graphicsLayer {
                        scaleX = LauncherGlyphScale
                        scaleY = LauncherGlyphScale
                        translationX = LauncherGlyphShiftX.toPx()
                        translationY = LauncherGlyphShiftY.toPx()
                    },
                tint = HeroTextColor,
            )
            CouiText(
                text = appName,
                color = HeroTextColor,
                style = COUITheme.textStyles.displayM,
                textAlign = TextAlign.Center,
            )
            CouiText(
                text = versionInfo,
                color = HeroBuildNumberColor,
                style = COUITheme.textStyles.headlineXS,
                textAlign = TextAlign.Center,
            )
            TextButton(
                text = stringResource(R.string.about_view_source_code),
                onClick = onViewSource,
                modifier = Modifier.padding(top = 8.dp),
                minHeight = 40.dp,
                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                colors = ButtonDefaults.textButtonColorsTransparent(textColor = HeroTextColor),
                textStyle = COUITheme.textStyles.buttonM,
            )
        }
    }
}
