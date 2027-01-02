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
import com.yunmei.vibe.ui.component.coui.CouiAlertDialog
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import io.github.suqi8.coui.kmp.basic.Icon as CouiIcon
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.preference.StatusSwitchingPreference as CouiStatusPreference

/**
 * 门锁详情（COUI 分支）。
 *
 * 三组卡的字段与另外两套完全一致，只是：
 * - 「设为默认」用 [AppSettingItem]（开关）；
 * - 「删除」自绘一行，标题与图标用 `error` 色（[AppSettingRow] 不支持着色）；
 * - 「生成二维码」走 [CouiAlertDialog]（统一中间件，材质与按钮条不再单独拼装）。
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
            // 行尾箭头走官方箭头行的角色色 labelTertiary（ArrowPreferenceDefaults.endActionColors，
            // 官方 ArrowPreference.kt:140-156），不再对 error 自加 0.6f 透明度；
            // 红色只留给图标与文案来表达破坏性语义。
            tint = COUITheme.colorScheme.labelTertiary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * 二维码弹窗（COUI）。
 *
 * 统一走 [CouiAlertDialog]（官方 `OverlayDialog` 的材质/模糊/描边/圆角/边距都来自中间件），
 * 二维码与提示放进官方 `customContent` 插槽，按钮条用官方 `DialogButtonBar`，
 * 不再手写按钮 `Row`。
 */
@Composable
private fun QrDialogCoui(
    show: Boolean,
    lock: Lock,
    onToggle: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: () -> Unit,
) {
    // 不再提前 return：show 透传给统一的 CouiAlertDialog（内部再交给 COUI 的 OverlayDialog），
    // 由官方弹层自己处理显隐与退场动画。
    val qrImage = rememberShareQrImage(lock)
    val qrAlpha by animateFloatAsState(
        targetValue = if (qrImage != null) 1f else 0f,
        label = "qrFadeCoui",
    )
    val colorScheme = COUITheme.colorScheme
    CouiAlertDialog(
        show = show,
        title = stringResource(R.string.lock_detail_share_qr),
        // 退场期间 show 已为 false：遮罩/返回不再转发，避免把已关闭的二维码又 toggle 回来。
        onDismissRequest = { if (show) onToggle() },
        customContent = {
            // 官方 OverlayDialog 的 customContent 槽不带横向内边距，由内容自补 insideMargin，
            // 与标题 / 摘要的文字边距对齐；顶部间距已由标题的 TitleMarginBottom 提供。
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DialogDefaults.insideMargin.width),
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
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(
                text = stringResource(R.string.lock_detail_share),
                enabled = show,
                onClick = { if (show) { onShare(); onToggle() } },
            ),
            positive = DialogButtonBarAction(
                text = stringResource(R.string.lock_detail_copy_link),
                enabled = show,
                onClick = { if (show) { onCopyLink(); onToggle() } },
            ),
        )
    }
}
