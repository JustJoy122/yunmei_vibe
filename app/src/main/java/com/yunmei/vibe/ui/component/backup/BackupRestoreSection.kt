package com.yunmei.vibe.ui.component.backup

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction as CouiDialogButtonBarAction
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.UploadCloud
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Save as SaveRounded
import androidx.compose.material.icons.twotone.History
import androidx.compose.material.icons.twotone.Save
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.UiMessage
import com.yunmei.vibe.ui.component.UiMessageBus
import com.yunmei.vibe.ui.component.UiMessageTone
import com.yunmei.vibe.data.backup.BackupManager
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosDialogDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.engine.coui.itos.KitDismissFinishedEffect
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.textfield.CouiTextFieldDefaults
import com.itos.coui.textfield.TextField as KitTextField
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppActionSheet
import com.yunmei.vibe.ui.component.common.AppConfirmDialog
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.dialog.confirmDialogVisuals
import com.yunmei.vibe.ui.component.material.SegmentedListItem
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.nav.gesture.WindowNavigationEventBridge
import com.yunmei.vibe.ui.component.coui.CouiInputDialog

/** 备份/还原的两个动作。 */
private enum class BackupAction { BACKUP, RESTORE }

/**
 * 安全存储不可用的内联提示（方案 A：设置页顶部，不弹阻断式对话框）。
 *
 * [show] 由调用方按 `AppContainer.secureStoreAvailable` 计算，安全存储恢复后自然隐藏。
 * 两套主题共用同一个入口，内部按 [LocalUiMode] 分派到各自的 WarningCard：
 * 该函数同时被 `SettingsMaterial.kt` 与 `SettingsMiuix.kt` 调用，不能在函数体里写死某一套主题的组件。
 */
@Composable
fun BackupSecureStoreWarning(show: Boolean) {
    if (!show) return
    // COUI：外层 SettingsCoui 已给 16dp 水平内边距，这里只留上下 8dp，避免双层缩进；
    // Miuix / Material 的宿主没有这层水平内边距，保留原来的 20dp，不改动它们的版式。
    val horizontalPadding = if (LocalUiMode.current == UiMode.Coui) 0.dp else 20.dp
    val modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = horizontalPadding, vertical = 8.dp)
    AppWarningCard(
        message = stringResource(R.string.secure_store_unavailable),
        modifier = modifier,
        level = WarningLevel.Error,
    )
}

/**
 * 口令输入弹窗（双主题）：
 *  - Miuix：项目自有的 `OverlayDialog` + `TextField` + 两个 `TextButton`，
 *    与 `ui/component/miuix/ScaleDialog.kt`（同样是"输入框 + 取消/确定"）保持同一套观感；
 *  - COUI：官方 `OverlayInputDialog`（COUI 17 输入弹窗，带密码可见性切换与推荐按钮）；
 *  - Material：`AlertDialog` + `OutlinedTextField`（项目内没有 Material 版的输入弹窗组件，
 *    见汇报中的核实结论）。
 */
@Composable
private fun PasswordDialog(
    isBackup: Boolean,
    password: String,
    onPasswordChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    /** 仅 COUI 分支使用：常驻挂载时由它驱动显隐与退场动画。 */
    show: Boolean = true,
    /** 仅 COUI：OverlayInputDialog 退场动画结束回调。 */
    onDismissFinished: (() -> Unit)? = null,
) {
    val title = stringResource(
        if (isBackup) R.string.backup_password_title else R.string.restore_password_title
    )
    val hint = stringResource(R.string.backup_password_hint)
    if (LocalUiMode.current == UiMode.Coui && LocalCouiEngine.current == CouiEngine.CouiItos) {
        // Itos 引擎：ItosAlertDialog（内部为 COUI-Kit Dialog，纯 Itos 适配层，绝不调用 suqi8 CouiInputDialog）。
        ItosPasswordDialog(
            show = show,
            title = title,
            label = hint,
            value = password,
            onValueChange = onPasswordChange,
            confirmEnabled = password.isNotBlank(),
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            onDismissFinished = onDismissFinished,
        )
        return
    }
    if (LocalUiMode.current == UiMode.Coui) {
        CouiInputDialog(
            show = show,
            value = password,
            onValueChange = onPasswordChange,
            title = title,
            label = hint,
            showPasswordToggle = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            negative = CouiDialogButtonBarAction(
                text = stringResource(android.R.string.cancel),
                onClick = onDismiss,
            ),
            positive = CouiDialogButtonBarAction(
                text = stringResource(android.R.string.ok),
                enabled = password.isNotBlank(),
                recommended = true,
                onClick = onConfirm,
            ),
            onDismissRequest = onDismiss,
            onDismissFinished = onDismissFinished,
        )
        return
    }
    if (LocalUiMode.current == UiMode.Miuix) {
        OverlayDialog(
            show = true,
            title = title,
            summary = hint,
            onDismissRequest = onDismiss,
            content = {
                TextField(
                    modifier = Modifier.padding(bottom = 16.dp),
                    value = password,
                    maxLines = 1,
                    onValueChange = onPasswordChange,
                )
                Row(horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(
                        text = stringResource(android.R.string.cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(20.dp))
                    TextButton(
                        text = stringResource(android.R.string.ok),
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                    )
                }
            },
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = {
                WindowNavigationEventBridge()
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    singleLine = true,
                    label = { Text(hint) },
                )
            },
            confirmButton = {
                TextButton(enabled = password.isNotBlank(), onClick = onConfirm) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }
}

/** 覆盖确认弹窗（双主题，与相邻弹窗同一套组件）。 */
@Composable
private fun OverwriteConfirmDialog(
    show: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onDismissFinished: (() -> Unit)? = null,
) {
    val title = stringResource(R.string.restore_confirm_title)
    val message = stringResource(R.string.restore_confirm_message)
    val ok = stringResource(android.R.string.ok)
    val cancel = stringResource(android.R.string.cancel)
    val visuals = remember(title, message, ok, cancel) {
        confirmDialogVisuals(
            title = title,
            content = message,
            confirm = ok,
            dismiss = cancel,
        )
    }
    // 显隐由外层 askOverwrite 驱动：COUI 常驻组合时确认 / 取消后 show=false 但节点仍在，退场可播。
    val showDialog = remember(show) { mutableStateOf(show) }
    AppConfirmDialog(
        visuals = visuals,
        confirm = onConfirm,
        dismiss = onDismiss,
        showDialog = showDialog,
        onDismissFinished = onDismissFinished,
    )
}

/**
 * 设置页的「备份与还原」入口 + 全部弹窗（极简版：全量导出、全量还原，无勾选项）。
 *
 * 入口复用两套主题的现有组件（Material SegmentedListItem / Miuix ArrowPreference）；
 * 文件选择走 SAF：备份 CreateDocument、还原 OpenDocument（与项目里"发送日志"的用法一致）；
 * 口令输入与覆盖确认按 LocalUiMode 分派到各主题自有的对话框组件。
 */
@Composable
fun BackupRestoreEntry() {
    val uiMode = LocalUiMode.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showChooser by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<BackupAction?>(null) }
    var askPassword by remember { mutableStateOf(false) }
    var askOverwrite by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    // COUI：口令确认「去覆盖」后等口令弹窗退场完成再弹覆盖确认；取消/返回不置位。
    var pendingAfterPasswordExit by remember { mutableStateOf(false) }

    // 备份：选保存位置（SAF CreateDocument，文件名 yunmei-backup-YYYYMMDD.bak）
    val createLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        pendingUri = uri
        pendingAction = BackupAction.BACKUP
        askPassword = true
    }
    // 还原：选备份文件（SAF OpenDocument；识别只看文件头 magic，与后缀无关）
    val openLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        pendingUri = uri
        pendingAction = BackupAction.RESTORE
        askPassword = true
    }

    if (uiMode == UiMode.Miuix) {
        ArrowPreference(
            title = stringResource(R.string.backup_restore_title),
            startAction = {
                Icon(
                    Icons.Rounded.SaveRounded,
                    contentDescription = stringResource(R.string.backup_restore_title),
                    modifier = Modifier.padding(end = 6.dp),
                    // 跟随 Miuix 主题语义色，深色模式下不再发黑
                    tint = colorScheme.onBackground,
                )
            },
            onClick = { showChooser = true },
        )
    } else if (uiMode == UiMode.Coui) {
        // COUI 走统一的「可点击设置行」中间件 AppSettingRow（内部是官方 ArrowPreference +
        // 24dp 的 COUI 图标），与其他设置页入口同一套尺寸；分割线由 CardListGroup 负责。
        AppSettingRow(
            icon = if (LocalCouiEngine.current == CouiEngine.CouiItos) {
                ItosIcons.UploadCloud
            } else {
                COUIIcons.UploadCloud
            },
            title = stringResource(R.string.backup_restore_title),
            onClick = { showChooser = true },
        )
    } else {
        SegmentedListItem(
            onClick = { showChooser = true },
            headlineContent = { Text(stringResource(R.string.backup_restore_title)) },
            leadingContent = { Icon(Icons.TwoTone.Save, null) },
            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
        )
    }

    // 1. 选择动作：与「扫码添加门锁」弹窗复用同一套容器与图标分派方式
    //    （Material = ActionMenuBottomSheet，Miuix = ActionMenuDialog；图标 TwoTone / Rounded）。
    //    COUI 需要常驻组合、只切 show 才能播退场动画，因此不再用 if(showChooser) 条件挂载。
    val iconBackup = when (uiMode) {
        UiMode.Material -> Icons.TwoTone.Save
        UiMode.Miuix -> Icons.Rounded.SaveRounded
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            ItosIcons.UploadCloud
        } else {
            COUIIcons.UploadCloud
        }
    }
    val iconRestore = when (uiMode) {
        UiMode.Material -> Icons.TwoTone.History
        UiMode.Miuix -> Icons.Rounded.History
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            ItosIcons.Download
        } else {
            COUIIcons.Download
        }
    }
    val items = listOf(
        ActionMenuItem(
            iconBackup,
            stringResource(R.string.backup_action),
        ) {
            // 退场动画期间面板若仍收到点击，已置 false 的 showChooser 会拦住重复拉起 SAF。
            if (showChooser) {
                showChooser = false
                password = ""
                pendingAction = BackupAction.BACKUP
                createLauncher.launch(BackupManager.fileName())
            }
        },
        ActionMenuItem(
            iconRestore,
            stringResource(R.string.restore_action),
        ) {
            if (showChooser) {
                showChooser = false
                password = ""
                openLauncher.launch(arrayOf("*/*"))
            }
        },
    )
    AppActionSheet(
        show = showChooser,
        title = stringResource(R.string.backup_restore_title),
        summary = stringResource(R.string.backup_restore_hint),
        items = items,
        onDismissRequest = { showChooser = false },
    )

    // 2. 口令输入（按主题分派）：COUI 常驻组合、只切 show；其它主题保持条件挂载。
    if (askPassword || uiMode == UiMode.Coui) {
        PasswordDialog(
            isBackup = pendingAction == BackupAction.BACKUP,
            password = password,
            onPasswordChange = { password = it },
            show = askPassword,
            onConfirm = {
                askPassword = false
                val isRestore = pendingAction == BackupAction.RESTORE
                if (uiMode == UiMode.Coui && isRestore) {
                    // COUI：先收起口令弹窗，等退场完成（onDismissFinished）再弹覆盖确认；
                    // 退场期间 pendingUri / password 保持不动，避免内容闪变。
                    pendingAfterPasswordExit = true
                } else {
                    pendingAfterPasswordExit = false
                    if (isRestore) {
                        askOverwrite = true
                    } else {
                        runBackup(context, scope, pendingUri, password) { pendingUri = null }
                    }
                }
            },
            onDismiss = {
                // 取消 / 点遮罩 / 返回：丢弃待执行意图，退场完成后绝不弹出覆盖确认。
                pendingAfterPasswordExit = false
                askPassword = false
                pendingUri = null
            },
            onDismissFinished = {
                if (pendingAfterPasswordExit) {
                    pendingAfterPasswordExit = false
                    askOverwrite = true
                }
            },
        )
    }

    // 3. 覆盖确认（按主题分派）：COUI 常驻组合、由 askOverwrite 驱动 show。
    if (askOverwrite || uiMode == UiMode.Coui) {
        OverwriteConfirmDialog(
            show = askOverwrite,
            onConfirm = {
                askOverwrite = false
                runRestore(context, scope, pendingUri, password) { pendingUri = null }
            },
            onDismiss = {
                askOverwrite = false
                pendingUri = null
            },
        )
    }
}

/** 全量导出：读取账号/门锁/设置 → 口令加密 → 写入用户选定的 Uri。 */
private fun runBackup(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    uri: Uri?,
    password: String,
    done: () -> Unit,
) {
    if (uri == null) { done(); return }
    scope.launch {
        val result = runCatching {
            val out = context.contentResolver.openOutputStream(uri)
                ?: error("无法写入所选位置")
            BackupManager.export(context, password.toCharArray(), out).getOrThrow()
        }
        done()
        val (text, tone) = result.fold(
            onSuccess = { context.getString(R.string.backup_success) to UiMessageTone.Success },
            onFailure = { context.getString(R.string.backup_failed, it.message ?: "") to UiMessageTone.Error },
        )
        UiMessageBus.send(UiMessage(text = text, tone = tone))
    }
}

/**
 * Itos 口令输入弹窗：外壳用 ItosAlertDialog（Kit Dialog 按钮条），输入框与可见性切换全部用
 * COUI-Kit 控件（Kit `TextField` + `couiButtonFeedback` + Kit `Icon`），不再内嵌 Material
 * OutlinedTextField；不使用 suqi8 CouiInputDialog。
 *
 * 常驻组合、show 驱动显隐；退场完成回调统一走 KitDismissFinishedEffect（等 COUI-Kit Dialog
 * 退场窗口过去再补发），与 suqi8 分支语义对齐：备份确认后直接执行；还原确认后等口令弹窗退场完成再弹覆盖确认。
 */
@Composable
private fun ItosPasswordDialog(
    show: Boolean,
    title: String,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    confirmEnabled: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onDismissFinished: (() -> Unit)? = null,
) {
    val dark = ItosTheme.isDark
    val textFieldColors = CouiTextFieldDefaults.colors(dark)
    var passwordVisible by remember { mutableStateOf(false) }
    // 常驻挂载时 passwordVisible 不会自己重置：每次重新打开都回到掩码态，避免上次的明文状态带过来。
    LaunchedEffect(show) {
        if (show) passwordVisible = false
    }
    KitDismissFinishedEffect(show, onDismissFinished)
    ItosAlertDialog(
        show = show,
        title = title,
        onDismissRequest = { if (show) onDismiss() },
        actions = listOf(
            CouiDialogAction(
                text = stringResource(android.R.string.cancel),
                onClick = { if (show) onDismiss() },
                enabled = show,
            ),
            CouiDialogAction(
                text = stringResource(android.R.string.ok),
                onClick = { if (show && confirmEnabled) onConfirm() },
                enabled = show && confirmEnabled,
                style = CouiButtonStyle.Primary,
            ),
        ),
        customContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ItosDialogDefaults.insideMargin.width),
            ) {
                KitTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = value,
                    onValueChange = onValueChange,
                    enabled = show,
                    minLines = 1,
                    maxLines = 1,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    dark = dark,
                    colors = textFieldColors,
                    // M3 的浮动 label 在 Kit 里对应静态顶部小标题 title。
                    title = label,
                    trailing = {
                        // 可见性切换：照官方 Kit DemoTextField.PasswordVisibilityButton 写法
                        //（24×44 命中区 + 24dp 圆形按压反馈 + 20dp 图标）。
                        val interactionSource = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .size(width = 24.dp, height = 44.dp)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    enabled = show,
                                    role = Role.Button,
                                    onClick = { passwordVisible = !passwordVisible },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .couiButtonFeedback(
                                        dark = dark,
                                        interactionSource = interactionSource,
                                        enabled = show,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                KitIcon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = if (passwordVisible) {
                                        ItosIcons.VisibilityOff
                                    } else {
                                        ItosIcons.Visibility
                                    },
                                    contentDescription = null,
                                    tint = textFieldColors.placeholder,
                                )
                            }
                        }
                    },
                )
            }
        },
    )
}

/** 全量还原：解密 + 校验通过后覆盖写入（失败不触碰现有数据）。 */
private fun runRestore(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    uri: Uri?,
    password: String,
    done: () -> Unit,
) {
    if (uri == null) { done(); return }
    scope.launch {
        val result = runCatching {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("无法读取所选文件")
            // use {}：无论还原成功/抛异常都关闭输入流，避免 ContentResolver 的 fd 泄漏。
            input.use { stream ->
                BackupManager.restore(context, password.toCharArray(), stream).getOrThrow()
            }
        }
        done()
        val (text, tone) = result.fold(
            onSuccess = { context.getString(R.string.restore_success) to UiMessageTone.Success },
            onFailure = { context.getString(R.string.restore_failed, it.message ?: "") to UiMessageTone.Error },
        )
        UiMessageBus.send(UiMessage(text = text, tone = tone))
    }
}
