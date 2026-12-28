/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI-Itos 引擎（实验）。
 * 与 Material / Miuix 版共享 UiState、ViewModel 与动作回调，只替换渲染层。
 *
 * COUI-ItosEO 引擎下的门锁详情页。
 *
 * 参考 ItosEO 没有对应页面（云莓特有），按参考页面的通用规则组合：
 *   - ItosScreenTemplate 提供 LargeTopAppBar + backdrop + 底部安全区，正文用 COUI `couiVerticalScroll`；
 *   - 三组（操作 / 分享 / 信息）都是**带分组标题**的 Kit Group（`title` 传给 KitGroup，标题文案取
 *     `lock_detail_actions_group` / `lock_detail_share_group` / `lock_detail_info_group`，
 *     与 suqi8 `LockDetailCoui.kt` 的分组标题一一对应），左右 16dp、底距 13dp，
 *     组与组之间同为 13dp 节奏；
 *   - 开关行、跳转行、信息行、危险行一律 Kit `Item`：标题 ItemTitle / 摘要 ItemSummary / 图标 24dp；
 *   - 有图标行的分割线从图标右侧文字列起（56dp = rowPadding 16 + iconSize 24 + iconSpacing 16，
 *     对齐参考 `SettingsCoui.kt:46-47`）；无图标的纯文本信息行用默认 16dp；
 *   - 删除行是 Kit Item 红字 + 红图标，**没有**参考不存在的右箭头；
 *   - 信息行按参考 `HomeCoui.kt:364-398` InfoCardItem 的“标题上、值下”两行式；
 *   - 二维码弹窗容器走 Kit 对话框（ItosAlertDialog）；动作顺序与主次对齐 suqi8
 *     `LockDetailCoui.kt` 的 QrDialog：左（dismiss）= 分享 Secondary，右（confirm）= 复制链接 Primary。
 * 业务字段、文案、回调与其它引擎保持一致。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.lockdetail

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider as KitDivider
import com.itos.coui.layout.Group as KitGroup
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.scroll.couiVerticalScroll
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.Lock
import com.yunmei.vibe.data.model.UnitCodes
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosDialogDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.screen.lockdetail.LockDetailActions
import com.yunmei.vibe.ui.screen.lockdetail.locationTextOf
import com.yunmei.vibe.ui.screen.lockdetail.protocolTextOf
import com.yunmei.vibe.ui.screen.lockdetail.rememberShareQrImage

private val ContentGap = 13.dp
private val GroupHorizontalPadding = 16.dp
private val GroupBottomSpacing = 13.dp
// 参考 SettingsCoui.kt:46-47：分割线从图标右侧的文字列起。
private val IconRowDividerStartIndent = 56.dp

/**
 * 门锁详情（Itos 分支）。
 */
@Composable
internal fun LockDetailScreenItos(
    lock: Lock,
    isDefault: Boolean,
    accountSaved: Boolean,
    showQr: Boolean,
    onToggleQr: () -> Unit,
    onBack: () -> Unit,
    actions: LockDetailActions,
) {
    val unknownText = stringResource(R.string.lock_label_unknown)
    val unitName = lock.schoolName.ifBlank { UnitCodes.format(lock.schoolNo) }
    val lockNoText = lock.mac.ifBlank { lock.lockNo }
    val locationText = locationTextOf(lock)
    val protocolText = protocolTextOf(lock)

    ItosScreenTemplate(
        title = lock.label.ifBlank { stringResource(R.string.home_status_empty_title) },
        onBack = onBack,
        // 二维码弹窗组合在模板内部的 overlay 槽里：弹层宿主在模板内部，
        // 写在模板外就找不到宿主，点了不会显示。
        overlayContent = {
            QrDialogItos(
                show = showQr,
                lock = lock,
                onToggle = onToggleQr,
                onShare = actions.onShare,
                onCopyLink = actions.onCopyLink,
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .couiVerticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current),
            verticalArrangement = Arrangement.spacedBy(ContentGap),
        ) {
            // 第一组「操作」：设为默认 / AES 密钥 / 删除。
            ItosGroup(title = stringResource(R.string.lock_detail_actions_group)) {
                AppSettingItem(
                    icon = ItosIcons.Favorites,
                    title = stringResource(R.string.locks_set_default),
                    checked = isDefault,
                    onCheckedChange = actions.onSetDefault,
                )
                if (lock.aesSupport == true) {
                    KitDivider(startIndent = IconRowDividerStartIndent)
                    AppSettingRow(
                        icon = ItosIcons.Lock,
                        title = stringResource(R.string.lock_detail_aes_key),
                        summary = stringResource(
                            if (lock.customAesKey.isNullOrBlank()) {
                                R.string.lock_detail_aes_key_unset
                            } else {
                                R.string.lock_detail_aes_key_configured
                            },
                        ),
                        onClick = actions.onShowAesKey,
                    )
                }
                KitDivider(startIndent = IconRowDividerStartIndent)
                ItosDestructiveRow(
                    text = stringResource(R.string.locks_delete),
                    icon = ItosIcons.Delete,
                    onClick = actions.onDelete,
                )
            }

            // 第二组「分享」：分享 / 复制链接 / 生成二维码。
            ItosGroup(title = stringResource(R.string.lock_detail_share_group)) {
                AppSettingRow(
                    icon = ItosIcons.Share,
                    title = stringResource(R.string.lock_detail_share),
                    onClick = actions.onShare,
                )
                KitDivider(startIndent = IconRowDividerStartIndent)
                AppSettingRow(
                    icon = ItosIcons.Copy,
                    title = stringResource(R.string.lock_detail_copy_link),
                    onClick = actions.onCopyLink,
                )
                KitDivider(startIndent = IconRowDividerStartIndent)
                AppSettingRow(
                    icon = ItosIcons.Scan,
                    title = stringResource(R.string.lock_detail_generate_qr),
                    onClick = onToggleQr,
                )
            }

            // 第三组「信息」：字段与另外两套完全一致，值放在标题下方（参考 InfoCardItem）。
            val infoRows = buildList {
                val battery = lock.lockElectricity
                val updated = lock.updateTime
                if (battery != null || !updated.isNullOrEmpty()) {
                    val batteryValue = battery?.let { "$it%" } ?: unknownText
                    val value = if (!updated.isNullOrEmpty()) {
                        batteryValue + " · " + stringResource(R.string.unlock_battery_updated, updated)
                    } else {
                        batteryValue
                    }
                    add(InfoItem(key = "battery", title = stringResource(R.string.lock_detail_battery), value = value))
                }
                if (unitName.isNotBlank()) {
                    add(InfoItem(key = "school", title = stringResource(R.string.lock_detail_school), value = unitName))
                }
                if (locationText.isNotBlank()) {
                    add(InfoItem(key = "location", title = stringResource(R.string.lock_detail_location), value = locationText))
                }
                add(InfoItem(key = "protocol", title = stringResource(R.string.lock_detail_protocol), value = protocolText))
                if (lock.lockTypeName.isNotBlank()) {
                    add(InfoItem(key = "type", title = stringResource(R.string.lock_detail_type_name), value = lock.lockTypeName))
                }
                if (lockNoText.isNotBlank()) {
                    add(InfoItem(key = "lockNo", title = stringResource(R.string.lock_detail_lock_no), value = lockNoText))
                }
                if (lock.serviceUuid.isNotBlank()) {
                    add(InfoItem(key = "serviceUuid", title = stringResource(R.string.lock_detail_service_uuid), value = lock.serviceUuid))
                }
                if (lock.writeUuid.isNotBlank()) {
                    add(InfoItem(key = "writeUuid", title = stringResource(R.string.lock_detail_write_uuid), value = lock.writeUuid))
                }
                if (lock.usernameMd5.isNotBlank()) {
                    val accountState = stringResource(
                        if (accountSaved) R.string.lock_detail_account_saved else R.string.lock_detail_account_unsaved,
                    )
                    add(
                        InfoItem(
                            key = "userHash",
                            title = stringResource(R.string.lock_detail_user_hash),
                            value = lock.usernameMd5 + " · " + accountState,
                        ),
                    )
                }
            }
            if (infoRows.isNotEmpty()) {
                ItosGroup(title = stringResource(R.string.lock_detail_info_group)) {
                    infoRows.forEachIndexed { index, row ->
                        if (index > 0) {
                            KitDivider()
                        }
                        ItosInfoRow(item = row)
                    }
                }
            }
        }
    }
}

private data class InfoItem(
    val key: String,
    val title: String,
    val value: String,
)

/**
 * 信息行：参考 `HomeCoui.kt:364-398` InfoCardItem —— Kit `Item`，label 在上（ItemTitle），
 * value 在下（ItemSummary），无图标、无点击。长值（UUID、哈希）自然换行。
 */
@Composable
private fun ItosInfoRow(item: InfoItem) {
    val colorScheme = ItosTheme.colorScheme
    KitItem(
        modifier = Modifier.fillMaxWidth(),
        title = {
            KitText(
                text = item.title,
                kind = CouiTextKind.ItemTitle,
                color = colorScheme.labelPrimary,
            )
        },
        summary = {
            KitText(
                text = item.value,
                kind = CouiTextKind.ItemSummary,
                color = colorScheme.labelSecondary,
            )
        },
    )
}

/**
 * 删除行：Kit `Item` 的红字 + 红图标，无尾箭头（参考 `SettingsCoui.kt:327-336` 的卸载行
 * 不带右箭头）。红字是云莓对破坏性操作的产品语义，按参考 `DialogCoui.kt:54-64` 的
 * `colors.destructive` 对应 `ItosTheme.colorScheme.error`。
 */
@Composable
private fun ItosDestructiveRow(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val colorScheme = ItosTheme.colorScheme
    KitItem(
        modifier = Modifier.fillMaxWidth(),
        icon = {
            KitIcon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(CouiPageDefaults.iconSize),
                tint = colorScheme.error,
            )
        },
        title = {
            KitText(
                text = text,
                kind = CouiTextKind.ItemTitle,
                color = colorScheme.error,
            )
        },
        onClick = onClick,
    )
}

/**
 * 参考 ItosEO `component/coui/CouiList.kt:63-84` 的 `CouiListGroup`：
 * Kit `Group` 自带 16dp 横向外边距与 16dp 组顶距；参考页在组外统一给
 * `padding(start=16,end=16,bottom=13)` 的节奏，因此用 layout 把内置边距裁掉
 * （与参考实现同款做法，逐行等价）。[title] 原样传给 KitGroup：有标题时 Kit 的顶部留白
 * 由 `groupSpacing`(16dp) 换成 `categoryTopSpacing`(12dp)，裁剪量随之取对应值。
 */
@Composable
private fun ItosGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    KitGroup(
        modifier = modifier
            .padding(
                start = GroupHorizontalPadding,
                end = GroupHorizontalPadding,
                bottom = GroupBottomSpacing,
            )
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val margin = CouiPageDefaults.horizontalMargin.roundToPx()
                val top = (if (title.isNullOrEmpty()) {
                    CouiPageDefaults.groupSpacing
                } else {
                    CouiPageDefaults.categoryTopSpacing
                }).roundToPx()
                val group = measurable.measure(
                    constraints.offset(horizontal = margin * 2, vertical = top),
                )
                layout(group.width - margin * 2, group.height - top) {
                    group.placeRelative(-margin, -top)
                }
            },
        title = title,
        content = content,
    )
}

/**
 * 二维码弹窗：容器走 Kit 对话框（ItosAlertDialog），内容为云莓设计的 220dp 二维码 + 提示。
 * 动作顺序与主次对齐 suqi8 `LockDetailCoui.kt` 的 QrDialog：ItosAlertDialog 两枚动作时
 * `actions[0]` 为 dismiss（左）= 系统分享 Secondary，`actions[1]` 为 confirm（右）= 复制链接 Primary。
 */
@Composable
private fun QrDialogItos(
    show: Boolean,
    lock: Lock,
    onToggle: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: () -> Unit,
) {
    val qrImage = rememberShareQrImage(lock)
    val qrAlpha by animateFloatAsState(
        targetValue = if (qrImage != null) 1f else 0f,
        label = "qrFadeItos",
    )
    ItosAlertDialog(
        show = show,
        title = stringResource(R.string.lock_detail_share_qr),
        onDismissRequest = { if (show) onToggle() },
        actions = listOf(
            CouiDialogAction(
                text = stringResource(R.string.lock_detail_share),
                onClick = {
                    if (show) {
                        onShare()
                        onToggle()
                    }
                },
                enabled = show,
                style = CouiButtonStyle.Secondary,
            ),
            CouiDialogAction(
                text = stringResource(R.string.lock_detail_copy_link),
                onClick = {
                    if (show) {
                        onCopyLink()
                        onToggle()
                    }
                },
                enabled = show,
                style = CouiButtonStyle.Primary,
            ),
        ),
        customContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ItosDialogDefaults.insideMargin.width),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    qrImage?.let { image ->
                        Image(
                            bitmap = image,
                            contentDescription = stringResource(R.string.lock_detail_share_qr),
                            modifier = Modifier
                                .size(220.dp)
                                .alpha(qrAlpha),
                        )
                    }
                }
                Spacer(modifier = Modifier.size(12.dp))
                ItosText(
                    text = stringResource(R.string.lock_detail_share_qr_hint),
                    modifier = Modifier.fillMaxWidth(),
                    style = ItosTheme.textStyles.bodyS,
                    color = ItosTheme.colorScheme.labelSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        },
    )
}
