/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 开放源代码许可页（COUI）。
 *
 * 列表结构与官方 Demo `LicensePage.kt` 一致：`Card` + `CardListGroup` + `ArrowPreference`，
 * 这里复用本项目的统一中间件 [AppCard] / [AppSettingRow]（COUI 分支就是同一套组件）；
 * 许可证详情走 COUI 弹窗 [ItosAlertDialog]（统一材质与按钮条），不使用 Material 组件。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.license

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.entity.License
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.navigation.LocalNavigator
import com.yunmei.vibe.ui.util.openUrlWithCustomTab
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosCard
import com.yunmei.vibe.ui.engine.coui.itos.ItosCardDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosDialogDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction

/**
 * 开放源代码许可页（COUI）。
 *
 * 列表：每个库一张卡片，标题为库名，说明为「版本号, 许可证名」，点击打开详情弹窗。
 * 详情：标题为库名、摘要为许可证名列表，正文是每个许可证一张卡片（可滚动），
 * 按钮条为主页（有网站时）+ 关闭。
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
        items(
            items = libraries?.libraries.orEmpty(),
            key = { it.uniqueId },
        ) { library ->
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

/** 列表行的说明文字：「版本号, 许可证名」（与官方 Demo 的口径一致）。 */
private fun librarySummary(library: Library): String {
    val names = library.licenses.joinToString(", ") { it.name }
    return listOfNotNull(library.artifactVersion, names.takeIf { it.isNotBlank() })
        .filter { it.isNotBlank() }
        .joinToString(", ")
}

/**
 * 许可证详情弹窗（COUI）。
 *
 * 按官方 OverlayDialog 规范：标题/摘要走 title/summary 槽，许可证正文走 `customContent`
 * （该槽没有任何内边距，需自补 `insideMargin` 且自行滚动），按钮条走 `content` 槽。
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
                    .padding(top = ItosDialogDefaults.insideMargin.height)
                    .padding(horizontal = ItosDialogDefaults.insideMargin.width)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                library.licenses.forEach { license ->
                    LicenseCardItos(license = license, enabled = show)
                }
            }
        },
    )
}

/** 单个许可证卡片：名称（有链接时可点，主题色）+ 许可证文本。 */
@Composable
private fun LicenseCardItos(
    license: License,
    enabled: Boolean = true,
) {
    val context = LocalContext.current
    val url = license.url

    ItosCard(
        modifier = Modifier.fillMaxWidth(),
        colors = ItosCardDefaults.defaultColors(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ItosText(
                text = license.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled && url != null) {
                        if (enabled) {
                            url?.let { openUrlWithCustomTab(context, it) }
                        }
                    },
                style = ItosTheme.textStyles.headlineXS,
                color = if (url != null) {
                    ItosTheme.colorScheme.link
                } else {
                    ItosTheme.colorScheme.labelPrimary
                },
            )
            ItosText(
                text = license.licenseContent ?: stringResource(id = R.string.no_license_text),
                modifier = Modifier.fillMaxWidth(),
                style = ItosTheme.textStyles.bodyS,
                color = ItosTheme.colorScheme.labelSecondary,
            )
        }
    }
}
