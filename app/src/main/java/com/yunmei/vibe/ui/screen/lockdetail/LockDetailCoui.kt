/*
 * 云莓氛围 (YunmeiVibe)
 *
 * 本文件属于 COUI 主题分支（实验）。
 * 与 Material / Miuix 版共享 UiState、ViewModel 与动作回调，只替换渲染层。
 */

package com.yunmei.vibe.ui.screen.lockdetail

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import io.github.suqi8.coui.kmp.icon.COUIIcons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.icon.extended.Copy
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Scan
import io.github.suqi8.coui.kmp.icon.extended.Share
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.Lock
import com.yunmei.vibe.data.model.UnitCodes
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import com.yunmei.vibe.ui.component.coui.couiDialogBlur
import com.yunmei.vibe.ui.component.coui.isCouiBackdropActive
import io.github.suqi8.coui.kmp.basic.Button as CouiButton
import io.github.suqi8.coui.kmp.basic.HorizontalDivider as CouiHorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.overlay.OverlayDialog as CouiOverlayDialog
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.preference.StatusSwitchingPreference as CouiStatusPreference
import com.yunmei.vibe.ui.component.coui.HideCouiBottomBarWhileComposed

/**
 * 门锁详情（COUI 分支）。
 *
 * 三组卡的字段与另外两套完全一致，只是：
 * - 「设为默认」用 [AppSettingItem]（开关）；
 * - 「删除」自绘一行，标题与图标用 `error` 色（[AppSettingRow] 不支持着色）；
 * - 「生成二维码」走 [CouiOverlayDialog]，并套上与 [com.yunmei.vibe.ui.component.common.AppDialog]
 *   相同的对话框材质（`backgroundModifier` 挂模糊、底色条件透明、`materialStroke`）。
 */
@Composable
internal fun LockDetailScreenCoui(
    lock: Lock,
    isDefault: Boolean,
    accountSaved: Boolean,
    showQr: Boolean,
    onToggleQr: () -> Unit,
    onBack: () -> Unit,
    actions: LockDetailActions,
) {
    val topBar = rememberAppTopBarState()
    val colorScheme = COUITheme.colorScheme
    val unknownText = stringResource(R.string.lock_label_unknown)
    val unitName = lock.schoolName.ifBlank { UnitCodes.format(lock.schoolNo) }
    val lockNoText = lock.mac.ifBlank { lock.lockNo }
    val locationText = locationTextOf(lock)
    val protocolText = protocolTextOf(lock)

    CouiScreenTemplate(
        title = lock.label.ifBlank { stringResource(R.string.home_status_empty_title) },
        topBar = topBar,
        onBack = onBack,
        // 二维码弹窗组合在模板内部的 overlay 槽里：COUI 的 OverlayDialog 往最近的
        // Scaffold 的弹层列表注册，写在模板外就找不到宿主，点了不会显示。
        overlayContent = {
            QrDialogCoui(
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
                .verticalScroll(rememberScrollState())
                .padding(LocalCouiPageContentPadding.current),
        ) {
            // 第一组「操作」：设为默认 / AES 密钥 / 删除。
            AppCard(title = stringResource(R.string.lock_detail_actions_group)) {
                item {
                    AppSettingItem(
                        icon = COUIIcons.Favorites,
                        title = stringResource(R.string.locks_set_default),
                        checked = isDefault,
                        onCheckedChange = actions.onSetDefault,
                    )
                }
                if (lock.aesSupport == true) {
                    item {
                        AppSettingRow(
                            title = stringResource(R.string.lock_detail_aes_key),
                            summary = stringResource(
                                if (lock.customAesKey.isNullOrBlank()) {
                                    R.string.lock_detail_aes_key_unset
                                } else {
                                    R.string.lock_detail_aes_key_configured
                                }
                            ),
                            icon = COUIIcons.Lock,
                            onClick = actions.onShowAesKey,
                        )
                    }
                }
                item {
                    // 分隔线由 CardListGroup 统一绘制，这里再画一条会变成双线。
                    DestructiveRow(
                        text = stringResource(R.string.locks_delete),
                        icon = COUIIcons.Delete,
                        color = colorScheme.error,
                        onClick = actions.onDelete,
                    )
                }
            }

            // 第二组「分享」：系统分享 / 复制链接 / 生成二维码。
            AppCard(title = stringResource(R.string.lock_detail_share_group)) {
                item {
                    AppSettingRow(
                        title = stringResource(R.string.lock_detail_share),
                        icon = COUIIcons.Share,
                        onClick = actions.onShare,
                    )
                }
                item {
                    AppSettingRow(
                        title = stringResource(R.string.lock_detail_copy_link),
                        icon = COUIIcons.Copy,
                        onClick = actions.onCopyLink,
                    )
                }
                item {
                    AppSettingRow(
                        title = stringResource(R.string.lock_detail_generate_qr),
                        icon = COUIIcons.Scan,
                        onClick = onToggleQr,
                    )
                }
            }

            // 第三组「信息」：字段为空时整行不出现。
            //
            // 分割线规范（coui `CardListGroup.kt` 文档原文）：`CardListGroup` 会在每个
            // `CardListPosition.Head / Middle` 的 BasicComponent 行下方画一条
            // `COUIPreferenceItemDecoration` 分隔线（起点对齐标题、终点距卡片边
            // `DividerDefaults.CardInset`），并且「不是 BasicComponent 的行不画线」，
            // 官方还明确写着「不要自己加 HorizontalDivider」。
            //
            // 所以这一组之前没有横线的唯一原因：所有 InfoRow 被塞进了**同一个** `item {}`，
            // 对 CardListGroup 来说这只是「一行」，自然没有行间分割线。
            // 拆成一行一个 item（且行内是 CouiStatusPreference，属于 BasicComponent 系）即可。
            val infoRows: List<InfoItem> = buildList {
                val battery = lock.lockElectricity
                val updated = lock.updateTime
                if (battery != null || !updated.isNullOrBlank()) {
                    add(
                        InfoItem(
                            key = "battery",
                            title = stringResource(R.string.lock_detail_battery),
                            value = (battery?.let { "$it%" } ?: unknownText) +
                                if (updated.isNullOrBlank()) {
                                    ""
                                } else {
                                    " · " + stringResource(R.string.unlock_battery_updated, updated)
                                },
                        )
                    )
                }
                if (unitName.isNotBlank()) {
                    add(InfoItem("school", stringResource(R.string.lock_detail_school), unitName))
                }
                if (locationText.isNotBlank()) {
                    add(InfoItem("location", stringResource(R.string.lock_detail_location), locationText))
                }
                add(InfoItem("protocol", stringResource(R.string.lock_detail_protocol), protocolText))
                if (lock.lockTypeName.isNotBlank()) {
                    add(InfoItem("type", stringResource(R.string.lock_detail_type_name), lock.lockTypeName))
                }
                if (lockNoText.isNotBlank()) {
                    add(InfoItem("lockNo", stringResource(R.string.lock_detail_lock_no), lockNoText))
                }
                if (lock.serviceUuid.isNotBlank()) {
                    add(
                        InfoItem(
                            key = "serviceUuid",
                            title = stringResource(R.string.lock_detail_service_uuid),
                            value = lock.serviceUuid,
                            stacked = true,
                        )
                    )
                }
                if (lock.writeUuid.isNotBlank()) {
                    add(
                        InfoItem(
                            key = "writeUuid",
                            title = stringResource(R.string.lock_detail_write_uuid),
                            value = lock.writeUuid,
                            stacked = true,
                        )
                    )
                }
                if (lock.usernameMd5.isNotBlank()) {
                    add(
                        InfoItem(
                            key = "userHash",
                            title = stringResource(R.string.lock_detail_user_hash),
                            value = lock.usernameMd5 + " · " + stringResource(
                                if (accountSaved) {
                                    R.string.lock_detail_account_saved
                                } else {
                                    R.string.lock_detail_account_unsaved
                                }
                            ),
                        )
                    )
                }
            }
            AppCard(title = stringResource(R.string.lock_detail_info_group)) {
                infoRows.forEach { row ->
                    item(key = row.key) {
                        if (row.stacked) {
                            InfoRowStacked(title = row.title, value = row.value)
                        } else {
                            InfoRow(title = row.title, value = row.value)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

/** 一行「标签 + 取值」；[stacked] 为 true 时取值换行展示（UUID 这类长串）。 */
private data class InfoItem(
    val key: String,
    val title: String,
    val value: String,
    val stacked: Boolean = false,
)

@Composable
private fun InfoRow(title: String, value: String) {
    // COUI 没有名为 StatusPreference 的组件，“标签 + 取值”这一形态对应的是 StatusSwitchingPreference。
    CouiStatusPreference(
        title = title,
        status = value,
    )
}

/**
 * 两行版信息行：标题在上、取值在下并允许换行。
 *
 * [InfoRow] 用的是 [CouiStatusPreference]，取值固定在右侧单行，36 字符的 UUID 会被截断，
 * 因此 UUID 这类长值改用本函数（官方 Preference 里没有「副标题换行」的等价物，
 * 这里用 [CouiStatusPreference] 的 `bottomAction` 槽承载取值，保持行内边距与分隔线一致）。
 */
@Composable
private fun InfoRowStacked(title: String, value: String) {
    CouiStatusPreference(
        title = title,
        status = "",
        bottomAction = {
            CouiText(
                text = value,
                style = COUITheme.textStyles.bodyS,
                color = COUITheme.colorScheme.labelSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
        },
    )
}

@Composable
private fun DestructiveRow(
    text: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CouiIcon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        CouiText(text = text, style = COUITheme.textStyles.bodyL, color = color)
        Spacer(Modifier.weight(1f))
        CouiIcon(
            imageVector = COUIIcons.ChevronForward,
            contentDescription = null,
            tint = color.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * 二维码弹窗（COUI）。
 *
 * COUI 的 `AppConfirmDialog` 只接受「标题 + 文本 + 双按钮」，没有自定义正文插槽，
 * 二维码是位图，塞不进去；这里用 [CouiOverlayDialog] 并把材质做成与 `AppDialog`
 * 完全一致的三件套（`backgroundModifier` 挂 dialog 模糊、底色条件透明、`materialStroke`）。
 */
@Composable
private fun QrDialogCoui(
    show: Boolean,
    lock: Lock,
    onToggle: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: () -> Unit,
) {
    if (!show) return
    // 弹窗期间让底栏让位，避免浮动底栏压住二维码弹窗的按钮。
    HideCouiBottomBarWhileComposed()
    val qrImage = rememberShareQrImage(lock)
    val qrAlpha by animateFloatAsState(
        targetValue = if (qrImage != null) 1f else 0f,
        label = "qrFadeCoui",
    )
    val colorScheme = COUITheme.colorScheme
    val backdropActive = isCouiBackdropActive()
    CouiOverlayDialog(
        show = show,
        title = stringResource(R.string.lock_detail_share_qr),
        onDismissRequest = onToggle,
        backgroundModifier = Modifier.couiDialogBlur(),
        backgroundColor = if (backdropActive) Color.Transparent else colorScheme.backgroundWithCard,
        materialStroke = true,
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                    qrImage?.let { image ->
                        Image(
                            bitmap = image,
                            contentDescription = stringResource(R.string.lock_detail_share_qr),
                            modifier = Modifier.size(220.dp).alpha(qrAlpha),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                CouiText(
                    text = stringResource(R.string.lock_detail_share_qr_hint),
                    style = COUITheme.textStyles.bodyS,
                    color = colorScheme.labelSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CouiButton(
                        onClick = { onShare(); onToggle() },
                        modifier = Modifier.weight(1f).height(44.dp),
                    ) {
                        CouiText(text = stringResource(R.string.lock_detail_share), style = COUITheme.textStyles.buttonM)
                    }
                    CouiButton(
                        onClick = { onCopyLink(); onToggle() },
                        modifier = Modifier.weight(1f).height(44.dp),
                    ) {
                        CouiText(text = stringResource(R.string.lock_detail_copy_link), style = COUITheme.textStyles.buttonM)
                    }
                }
            }
        },
    )
}
