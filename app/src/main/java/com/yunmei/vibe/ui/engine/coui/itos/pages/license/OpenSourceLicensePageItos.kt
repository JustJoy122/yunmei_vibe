/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 开放源代码许可页（COUI-ItosEO）。
 *
 * 参考 KernelSU-ItosEO 没有对应页面，按 COUI-Kit 官方组件组合：
 * - 列表对齐 `AboutCoui.kt:98-108` 的链接列表：一个 `Group`（经 [AppCard] 门面）多行 `Item`
 *   （经 [AppSettingRow] 门面），不是每个库一张卡片；
 * - 详情弹窗走 [ItosAlertDialog]（Kit `Dialog`），正文放在 `customContent`；Kit `Dialog` 已把
 *   message 与 content 放进同一个限高滚动区（`Dialog.kt:157-165`），页面不再自套 `verticalScroll`；
 * - 许可证块用 Kit `Group` + `Item`：Group 自带 16dp 横向边距，外层补 8dp 与弹窗 24dp 内容边距对齐；
 *   链接态由 `Item` 的 `onClick` 承接，自带 `couiButtonFeedback` 按压反馈与按钮语义；
 * - 许可正文是长文、不是列表项文案，用 [ItosText] + `ItosTheme.textStyles.bodyS`（13sp/18），
 *   颜色取 `labelPrimary`（原 `labelSecondary` 灰字在长文下对比不足），字号与 Kit 弹窗 Message 一致。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.license

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.layout.Group as KitGroup
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosDialogDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.util.openUrlWithCustomTab

/**
 * 开放源代码许可页（COUI-ItosEO）。
 *
 * 列表：一个卡片分组，每行一个库（标题为库名，说明为「版本号, 许可证名」），点击打开详情弹窗。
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
        if (allLibraries.isNotEmpty()) {
            // 对齐参考 AboutCoui 的链接列表：一个分组多行（行间由 AppCard/KitGroup 画 Divider），
            // 而不是每个库各自一张卡片。
            item(key = "libraries") {
                AppCard {
                    allLibraries.forEach { library ->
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
 * Kit `Dialog` 的 `content` 槽没有任何内边距（`ItosDialogs.kt:91-92`），且 message 与 content
 * 已由 Kit 放进同一个可滚动区并受窗口最大高度约束（`Dialog.kt:157-165`、`CouiDialogWindow.kt:240-244`）。
 * 这里只补横向 8dp（与 Kit `Group` 自带的 16dp 相加等于 24dp 内容边距）与底部 12dp。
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
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 12.dp),
            ) {
                library.licenses.forEach { license ->
                    LicenseCardItos(license = license, enabled = show)
                }
            }
        },
    )
}

/**
 * 单个许可证块：Kit `Group` + `Item`。
 *
 * 名称是 Kit `ItemTitle`（16sp/500）；有链接时用主题 `link` 色，整行点击打开链接 —— 由 `Item`
 * 自带的 `couiButtonFeedback(list = true)` 与 `Role.Button` 承接（同参考 `SegmentedListItem(onClick=...)`），
 * 不再手写 `Modifier.clickable`。无链接时 `onClick = null`，`Item` 不提供任何点击或反馈。
 * 正文是长文：`Item` 的 summary 槽放 [ItosText]（bodyS 13sp/18，`labelPrimary`）。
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

    KitGroup {
        KitItem(
            title = {
                CouiText(
                    text = license.name,
                    kind = CouiTextKind.ItemTitle,
                    color = if (url != null) linkColor else primaryColor,
                )
            },
            summary = {
                ItosText(
                    text = license.licenseContent ?: stringResource(id = R.string.no_license_text),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    style = ItosTheme.textStyles.bodyS,
                    color = primaryColor,
                )
            },
            onClick = if (url != null) {
                { openUrlWithCustomTab(context, url) }
            } else {
                null
            },
            enabled = enabled,
        )
    }
}
