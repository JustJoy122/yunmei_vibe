/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的「关于」页。
 *
 * 业务状态/回调与 *Coui 版共用同一份 AboutUiState / AboutScreenActions。
 * 结构对齐 ItosEO `AboutCoui.kt`：
 *   - 顶部是云莓品牌 Hero（参考无对应项，按 ItosEO 卡面/字阶/颜色 token 重写，
 *     不再写死 White / 0xD9FFFFFF / 70.56sp / 16sp / RoundedCornerShape(24.dp)）；
 *   - Hero 之后是**一个**无标题的 Kit Group，三行纯文本链接（开源许可 / 服务协议 /
 *     隐私政策）：Kit `Item(title = ItemTitle)`，无图标、无摘要、无箭头（参考 AboutCoui
 *     的 `SegmentedListItem(headlineContent = Text(fullText))`）；
 *   - 备案号文案保留为页脚。
 *
 * 页面骨架由 ItosScreenTemplate 提供（LargeTopAppBar + backdrop + 底部安全区），
 * 正文用 COUI `couiVerticalScroll`，组间距/左右边距按参考 `padding(start=16,end=16,bottom=13)`。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider as KitDivider
import com.itos.coui.layout.Group as KitGroup
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.scroll.couiVerticalScroll
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.engine.coui.itos.ItosButtonDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTextButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.screen.about.AboutScreenActions
import com.yunmei.vibe.ui.screen.about.AboutUiState

// ColorOS 17 Settings「关于设备」OTA 卡尺寸（官方 AboutPage.kt:73-81）：240dp 高、24dp 圆角；
// 文字顶端 66dp、构建号与 40dp 胶囊按钮间距 32dp。参考没有渐变 Hero（云莓品牌区块，保留），
// 颜色 / 行高 / 字号一律取 ItosTheme token（见 AboutHero）。
private val HeroHeight = 240.dp
private val HeroCornerRadius = 24.dp
private val HeroLogoTop = 66.dp
private val HeroButtonGap = 32.dp

// 参考 AboutCoui.kt:98-108 的链接组：SegmentedColumn(padding(start=16,end=16,bottom=13))，
// 无分组标题、无图标、无摘要、无箭头。分割线用 Kit `Divider` 默认缩进（rowPadding 16dp）。
private val GroupHorizontalPadding = 16.dp
private val GroupBottomSpacing = 13.dp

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

            ItosGroup(
                modifier = Modifier.padding(
                    start = GroupHorizontalPadding,
                    end = GroupHorizontalPadding,
                    bottom = GroupBottomSpacing,
                ),
            ) {
                ItosLinkRow(
                    text = stringResource(R.string.about_open_source_license),
                    onClick = actions.onOpenLicense,
                )
                KitDivider()
                ItosLinkRow(
                    text = stringResource(R.string.about_service_agreement),
                    onClick = actions.onOpenServiceAgreement,
                )
                KitDivider()
                ItosLinkRow(
                    text = stringResource(R.string.about_privacy_policy),
                    onClick = actions.onOpenPrivacyPolicy,
                )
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

/**
 * 参考 ItosEO `component/coui/CouiList.kt:63-84` 的 `CouiListGroup`：
 * Kit `Group` 自带 16dp 横向外边距与 16dp 组顶距；参考页面在组外统一给
 * `padding(start=16,end=16,bottom=13)` 的节奏，因此这里用 layout 把内置边距裁掉
 * （与参考实现同款做法，逐行等价）。
 */
@Composable
private fun ItosGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    KitGroup(
        modifier = modifier.layout { measurable, constraints ->
            val margin = CouiPageDefaults.horizontalMargin.roundToPx()
            val top = CouiPageDefaults.groupSpacing.roundToPx()
            val group = measurable.measure(
                constraints.offset(horizontal = margin * 2, vertical = top),
            )
            layout(group.width - margin * 2, group.height - top) {
                group.placeRelative(-margin, -top)
            }
        },
        content = content,
    )
}

/** 参考 AboutCoui 的纯文本链接行：`SegmentedListItem(headlineContent = { Text(fullText) })`。 */
@Composable
private fun ItosLinkRow(
    text: String,
    onClick: () -> Unit,
) {
    KitItem(
        modifier = Modifier.fillMaxWidth(),
        title = { KitText(text = text, kind = CouiTextKind.ItemTitle) },
        onClick = onClick,
    )
}

@Composable
private fun AboutHero(
    appName: String,
    versionInfo: String?,
    onViewSource: () -> Unit,
) {
    val scheme = ItosTheme.colorScheme
    val textStyles = ItosTheme.textStyles
    val onHero = scheme.onPrimary
    // 渐变底仍用云莓 violet→primary→cyan；暗色与页面背景混合 0.55，避免高饱和块刺眼。
    val gradientColors = if (ItosTheme.isDark) {
        listOf(scheme.violet, scheme.primary, scheme.cyan).map { lerp(it, scheme.background, 0.55f) }
    } else {
        listOf(scheme.violet, scheme.primary, scheme.cyan)
    }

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
        // 左上柔光：白色高光属于装饰，用 onPrimary 派生透明度，跟随主题。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(onHero.copy(alpha = 0.28f), androidx.compose.ui.graphics.Color.Transparent),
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
            ItosText(
                text = appName,
                color = onHero,
                style = textStyles.displayM,
                lineHeight = textStyles.displayM.lineHeight,
                textAlign = TextAlign.Center,
            )
            ItosText(
                text = versionInfo.orEmpty(),
                color = onHero.copy(alpha = 0.85f),
                style = textStyles.bodyL,
                textAlign = TextAlign.Center,
            )
            ItosTextButton(
                text = stringResource(R.string.about_view_source_code),
                onClick = onViewSource,
                modifier = Modifier.padding(top = HeroButtonGap - 12.dp),
                minHeight = 40.dp,
                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                colors = ItosButtonDefaults.textButtonColorsTransparent(textColor = onHero),
                textStyle = textStyles.buttonM,
            )
        }
    }
}
