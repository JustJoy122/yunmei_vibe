/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 开放源代码许可页（COUI-ItosEO）。
 *
 * 内容与 suqi8 `LicenseCoui.kt` 等价：
 * - 列表一库一卡：每个库一张 [AppCard]，一张卡里一行 [AppSettingRow]（库名 + 「版本号, 许可证名」），
 *   点击打开详情弹窗；
 * - 详情弹窗走 [ItosAlertDialog]（Kit `Dialog`），正文放在 `customContent`；Kit `Dialog` 已把
 *   message 与 content 放进同一个限高滚动区（`Dialog.kt:146-154`），页面不再自套 `verticalScroll`；
 * - 弹窗内容顶部 24dp、横向 24dp、块间 12dp（对齐 suqi8 `LicenseCoui` 弹窗）；
 * - 单许可证块是一张 Kit 卡片（`CouiPageDefaults.shape` + `colorScheme.card`，内边距 16dp）内放一个
 *   Kit `Item`：名称为 `headlineXS`（20sp）的链接文字（仅名称本身可点，链接态用 `link` 色），
 *   正文 `bodyS` + `labelSecondary`；
 * - 卡片内边距 16dp、名称与正文之间 8dp（Kit `Item` 自带 2dp 行距 + 正文顶部 6dp）。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.license

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Item as KitItem
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.util.openUrlWithCustomTab

/**
 * 开放源代码许可页（COUI-ItosEO）。
 *
 * 列表：一库一卡（每库一张 [AppCard]，行标题为库名，说明为「版本号, 许可证名」），点击打开详情弹窗。
 * 详情：标题为库名、摘要为许可证名列表，正文是每个许可证一个 Kit `Group`/`Item` 块，
 * 与弹窗 message 一起在 Kit `Dialog` 的限高滚动区内滚动；按钮条为主页（有网站时）+ 关闭。
 */
@Composable
fun OpenSourceLicensePageItos() {
    val navigator = LocalNavigator.current
    val libraries by produceLibraries(R.raw.aboutlibraries)
    val topBar = rememberAppTopBarState()
    var selectedLibrary by remember { mutableStateOf<Library?>(null) }
    // 最近一次非空的选中库：selectedLibrary 清空后仍用原卡片内容渲染退出动画，避免标题/正文闪空。
    val lastSelectedLibrary = remember { mutableStateOf<Library?>(null) }
    LaunchedEffect(selectedLibrary) {
        if (selectedLibrary != null) lastSelectedLibrary.value = selectedLibrary
    }

    ItosLazyScreenTemplate(
        title = stringResource(id = R.string.about_open_source_license),
        topBar = topBar,
        onBack = { navigator.pop() },
        overlayContent = {
            val library = selectedLibrary ?: lastSelectedLibrary.value
            if (library != null) {
                LicenseDetailDialogItos(
                    library = library,
                    show = selectedLibrary != null,
                    onDismiss = { selectedLibrary = null },
                )
            }
        },
    ) {
        val allLibraries = libraries?.libraries.orEmpty()
        allLibraries.forEach { library ->
            // 对齐 suqi8 LicenseCoui：每个库一张 AppCard（卡片间由 Kit Group 的组顶距分隔）。
            item(key = library.uniqueId) {
                AppCard {
                    item(key = library.uniqueId) {
                        AppSettingRow(
                            title = library.name,
                            summary = librarySummary(library),
                            onClick = { selectedLibrary = library },
                        )
                    }
                }
            }
        }
    }
}

/** 列表行的说明文字：「版本号, 许可证名」（与官方 Demo 的口径一致）。 */
private fun librarySummary(library: Library): String {
    val names = library.licenses.joinToString(", ") { it.name }
    return listOfNotNull(library.artifactVersion, names.takeIf { it.isNotBlank() })
        .filter { it.isNotBlank() }
        .joinToString(", ")
}

/**
 * 许可证详情弹窗（COUI-ItosEO）。
 *
 * Kit `Dialog` 的 `content` 槽没有任何内边距（`ItosDialogs.kt:89-94`），且 message 与 content
 * 已由 Kit 放进同一个可滚动区并受窗口最大高度约束（`Dialog.kt:146-154`）。
 * 这里补顶部 24dp、横向 24dp 与底部 12dp，许可证块之间 12dp（对齐 suqi8 LicenseCoui 弹窗）。
 */
@Composable
private fun LicenseDetailDialogItos(
    library: Library,
    show: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val licenseNames = library.licenses.joinToString(", ") { it.name }
    val visitHomePage = stringResource(id = R.string.visit_home_page)
    val close = stringResource(id = R.string.close)

    ItosAlertDialog(
        show = show,
        title = library.name,
        summary = stringResource(id = R.string.license, licenseNames),
        onDismissRequest = onDismiss,
        actions = buildList {
            library.website?.let { website ->
                add(
                    CouiDialogAction(
                        text = visitHomePage,
                        onClick = { if (show) openUrlWithCustomTab(context, website) },
                        enabled = show,
                    )
                )
            }
            add(
                CouiDialogAction(
                    text = close,
                    onClick = { if (show) onDismiss() },
                    enabled = show,
                    style = CouiButtonStyle.Primary,
                )
            )
        },
        customContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                library.licenses.forEach { license ->
                    LicenseCardItos(license = license, enabled = show)
                }
            }
        },
    )
}

/**
 * 单个许可证块：Kit 卡片容器 + Kit `Item`（对齐 suqi8 LicenseCardCoui 的「名称 + 正文」卡片）。
 *
 * 容器不用 Kit `Group`：`Group` 无论有没有标题都自带组顶距（无标题 16dp / 有标题 12dp），
 * 放进弹窗会把 suqi8 的「顶部 24dp、块间 12dp」顶成「顶部 40dp、块间 28dp」。这里直接用
 * Kit `Group` 的内部同一形状与配色（`CouiPageDefaults.shape` + `colorScheme.card`），
 * 行内容仍由 Kit `Item` 负责。
 *
 * - 名称用 `headlineXS`（20sp），有链接时取主题 `link` 色，否则 `labelPrimary`；只有名称文字本身
 *   可点击（`enabled && url != null`，占满整行宽度，与 suqi8 `fillMaxWidth().clickable` 一致），
 *   反馈用 Kit `couiButtonFeedback` + `Role.Button`；
 * - 正文 `bodyS`（13sp/18）+ `labelSecondary`，长文缺省时用 `no_license_text`；
 * - 卡片内边距 16dp（suqi8 Column padding 16）；名称与正文间距 8dp（Item 自带 2dp + 正文顶部 6dp）。
 */
@Composable
private fun LicenseCardItos(
    license: License,
    enabled: Boolean = true,
) {
    val context = LocalContext.current
    val url = license.url
    val linkColor = ItosTheme.colorScheme.link
    val primaryColor = ItosTheme.colorScheme.labelPrimary
    val interaction = remember { MutableInteractionSource() }
    val linkEnabled = enabled && url != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CouiPageDefaults.shape)
            .background(ItosTheme.colorScheme.card),
    ) {
        KitItem(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            title = {
                ItosText(
                    text = license.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = linkEnabled,
                            role = Role.Button,
                        ) {
                            if (linkEnabled) openUrlWithCustomTab(context, url)
                        }
                        .couiButtonFeedback(
                            dark = ItosTheme.isDark,
                            interactionSource = interaction,
                            enabled = linkEnabled,
                        ),
                    style = ItosTheme.textStyles.headlineXS,
                    color = if (url != null) linkColor else primaryColor,
                )
            },
            summary = {
                ItosText(
                    text = license.licenseContent ?: stringResource(id = R.string.no_license_text),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    style = ItosTheme.textStyles.bodyS,
                    color = ItosTheme.colorScheme.labelSecondary,
                )
            },
        )
    }
}
