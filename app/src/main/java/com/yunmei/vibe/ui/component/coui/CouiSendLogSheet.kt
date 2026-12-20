/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 分支的「发送日志」面板：与 Material 版 `SendLogBottomSheet` 共用同一组动作
 * （保存到文件 / 直接分享），但渲染走 COUI 的 `OverlayBottomSheet`（经 `CouiActionSheet`），
 * 从而吃到页面录制的背景模糊、COUI 圆角与拖拽手柄，不再弹 Material 的 ModalBottomSheet。
 */

package com.yunmei.vibe.ui.component.coui

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.yunmei.vibe.BuildConfig
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.yunmei.vibe.ui.component.dialog.rememberLoadingDialog
import com.yunmei.vibe.ui.util.bugreportFileName
import com.yunmei.vibe.ui.util.getBugreportFile
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.Share
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private tailrec fun Context.findActivityOrNull(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivityOrNull()
    else -> null
}

/**
 * 「发送日志」面板（COUI）。
 *
 * 动作与 Material 版一致：
 * - 保存到文件：`CreateDocument("application/gzip")`，写入 bugreport；
 * - 直接分享：`FileProvider` + `ACTION_SEND` 交给系统分享面板。
 *
 * 必须组合在页面模板的 `overlayContent` 槽里（Scaffold 的 overlay host 内），
 * 否则 `OverlayBottomSheet` 无处挂载。
 *
 * @param show 是否展开；`false` 时由 COUI 面板自己播退场动画，因此可以常驻挂载。
 */
@Composable
fun CouiSendLogSheet(
    onDismiss: () -> Unit,
    show: Boolean = true,
) {
    // 面板打开期间让底栏让位，否则面板会插在浮动底栏下面。
    // 只有显示时才让位：常驻挂载后 show=false 不能一直把底栏藏住。
    if (show) HideCouiBottomBarWhileComposed()
    val context = LocalContext.current
    val activity = context.findActivityOrNull()
    val scope = rememberCoroutineScope()
    val loadingDialog = rememberLoadingDialog()
    // 面板退场期间仍会组合；异步回调里读最新 show，show=false 后不再重复 onDismiss，
    // 条目点击也再守一道门（CouiActionSheet 内已按 show 门控）。
    val visible = rememberUpdatedState(show)

    val sendLog = stringResource(R.string.send_log)
    val saveLog = stringResource(R.string.save_log)
    val sendLogDirect = stringResource(R.string.send_log_direct)

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/gzip")
    ) { uri: Uri? ->
        if (uri == null) {
            if (visible.value) onDismiss()
            return@rememberLauncherForActivityResult
        }
        val lifecycleScope = activity?.lifecycleScope ?: scope
        lifecycleScope.launch {
            loadingDialog.show()
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        getBugreportFile(context).inputStream().use { it.copyTo(output) }
                    }
                }
            } finally {
                loadingDialog.hide()
            }
            if (visible.value) onDismiss()
        }
    }

    val items = listOf(
        ActionMenuItem(COUIIcons.Download, saveLog) {
            if (visible.value) exportLauncher.launch(bugreportFileName())
        },
        ActionMenuItem(COUIIcons.Share, sendLogDirect) {
            if (!visible.value) return@ActionMenuItem
            scope.launch {
                val bugreport = loadingDialog.withLoading {
                    withContext(Dispatchers.IO) { getBugreportFile(context) }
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

    CouiActionSheet(
        show = show,
        title = sendLog,
        items = items,
        onDismiss = onDismiss,
    )
}
