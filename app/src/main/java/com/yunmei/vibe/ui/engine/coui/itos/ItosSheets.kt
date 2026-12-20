// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.itos.coui.dialog.LoadingDialog as KitLoadingDialog
import com.itos.coui.sheet.BottomSheet as KitBottomSheet
import com.yunmei.vibe.BuildConfig
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.yunmei.vibe.ui.util.bugreportFileName
import com.yunmei.vibe.ui.util.getBugreportFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private tailrec fun Context.findActivityOrNull(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivityOrNull()
    else -> null
}

/**
 * Itos 底部动作面板：图标 + 文案 + 点击的条目列表，挂在页面 `overlayContent` 槽里常驻组合。
 *
 * 走 COUI-Kit 的 [KitBottomSheet]：`show` 变 false 时由 Kit 播退场动画，所以调用方不能
 * 提前 `if (show)` 卸载。退场期间 `show` 已为 false，条目点击与 `onDismiss` 都被门控，
 * 避免旧闭包重复触发（重复拨号、重复分享等）。
 *
 * @param title 面板标题；为 null 时只画拖拽手柄
 * @param items 与 Material/Miuix 共用的动作模型
 */
@Composable
fun ItosActionSheet(
    show: Boolean,
    items: List<ActionMenuItem>,
    onDismiss: () -> Unit,
    title: String? = null,
) {
    val scheme = ItosTheme.colorScheme
    // Kit 的 BottomSheet 用 MutableState<Boolean> 驱动显隐；把外部 show 同步进去。
    val visible = remember { mutableStateOf(show) }
    LaunchedEffect(show) { visible.value = show }
    val interactive = rememberUpdatedState(show)

    KitBottomSheet(
        visible = visible,
        onDismissRequest = { if (interactive.value) onDismiss() },
        showDragHandle = true,
        scrollableContent = false,
        titleContent = title?.let { text ->
            {
                ItosText(
                    text = text,
                    style = ItosTheme.textStyles.bodyM,
                    color = scheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp, bottom = 12.dp),
        ) {
            ItosCard(
                modifier = Modifier.fillMaxWidth(),
                colors = ItosCardDefaults.defaultColors(containerColor = scheme.container),
                insideMargin = PaddingValues(0.dp),
            ) {
                items.forEachIndexed { index, item ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                            color = scheme.divider,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { if (interactive.value) item.onClick() }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ItosIcon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = scheme.labelPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(16.dp))
                        ItosText(
                            text = item.label,
                            style = ItosTheme.textStyles.bodyL,
                            color = scheme.labelPrimary,
                        )
                    }
                }
            }
            Spacer(
                modifier = Modifier.windowInsetsBottomHeight(
                    WindowInsets.navigationBars.union(WindowInsets.captionBar),
                ),
            )
        }
    }
}

/**
 * 「发送日志」面板（Itos）。动作与 Material / COUI 版一致：
 * - 保存本地：`CreateDocument("application/gzip")` 写入 bugreport 压缩包；
 * - 直接分享：`FileProvider` + `ACTION_SEND` 交给系统分享面板。
 *
 * 常驻组合在页面模板的 `overlayContent` 里，由 `show` 驱动显隐。
 */
@Composable
fun ItosSendLogSheet(
    show: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context.findActivityOrNull()
    val scope = rememberCoroutineScope()
    val visible = rememberUpdatedState(show)

    // Kit 的 LoadingDialog 必须带非空文案，而旧 COUI 加载框只有转圈；这里给一句通用提示。
    var loading by remember { mutableStateOf(false) }

    val sendLog = stringResource(R.string.send_log)
    val saveLog = stringResource(R.string.save_log)
    val sendLogDirect = stringResource(R.string.send_log_direct)
    val savingMessage = "正在保存日志…"

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/gzip"),
    ) { uri: Uri? ->
        if (uri == null) {
            if (visible.value) onDismiss()
            return@rememberLauncherForActivityResult
        }
        val lifecycleScope = activity?.lifecycleScope ?: scope
        lifecycleScope.launch {
            loading = true
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        getBugreportFile(context).inputStream().use { it.copyTo(output) }
                    }
                }
            } finally {
                loading = false
            }
            if (visible.value) onDismiss()
        }
    }

    val items = listOf(
        ActionMenuItem(ItosIcons.Download, saveLog) {
            if (visible.value) exportLauncher.launch(bugreportFileName())
        },
        ActionMenuItem(ItosIcons.Share, sendLogDirect) {
            if (!visible.value) return@ActionMenuItem
            scope.launch {
                loading = true
                val bugreport = try {
                    withContext(Dispatchers.IO) { getBugreportFile(context) }
                } finally {
                    loading = false
                }
                val uri: Uri = FileProvider.getUriForFile(
                    context,
                    "${BuildConfig.APPLICATION_ID}.fileprovider",
                    bugreport,
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    putExtra(Intent.EXTRA_STREAM, uri)
                    setDataAndType(uri, "application/gzip")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, sendLog))
                if (visible.value) onDismiss()
            }
        },
    )

    ItosActionSheet(
        show = show,
        title = sendLog,
        items = items,
        onDismiss = onDismiss,
    )

    // 加载弹窗：阻塞、不可取消、不可点外关闭（与 Material/Miuix 语义一致）。
    Box {
        KitLoadingDialog(
            visible = loading,
            message = savingMessage,
            onDismissRequest = null,
            dismissOnClickOutside = false,
        )
    }
}
