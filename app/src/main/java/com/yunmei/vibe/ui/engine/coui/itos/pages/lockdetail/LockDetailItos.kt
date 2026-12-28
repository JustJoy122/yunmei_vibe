/*
 * 云莓氛围 (YunmeiVibe)
 *
 * 本文件属于 COUI-Itos 引擎（实验）。
 * 与 Material / Miuix 版共享 UiState、ViewModel 与动作回调，只替换渲染层。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.lockdetail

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
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.Lock
import com.yunmei.vibe.data.model.UnitCodes
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosAlertDialog
import com.yunmei.vibe.ui.engine.coui.itos.ItosDialogDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosStatusPreference
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.itos.coui.dialog.CouiDialogAction
import com.yunmei.vibe.ui.screen.lockdetail.LockDetailActions
import com.yunmei.vibe.ui.screen.lockdetail.locationTextOf
import com.yunmei.vibe.ui.screen.lockdetail.protocolTextOf
import com.yunmei.vibe.ui.screen.lockdetail.rememberShareQrImage

/**
 * 门锁详情（Itos 分支）。
 *
 * 三组卡的字段与另外两套完全一致，只是：
 * - 「设为默认」用 [AppSettingItem]（开关）；
 * - 「删除」自绘一行，标题与图标用 `error` 色（[AppSettingRow] 不支持着色）；
 * - 「生成二维码」走 [ItosAlertDialog]（统一中间件，材质与按钮条不再单独拼装）。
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
    val topBar = rememberAppTopBarState()
    val colorScheme = ItosTheme.colorScheme
    val unknownText = stringResource(R.string.lock_label_unknown)
    val unitName = lock.schoolName.ifBlank { UnitCodes.format(lock.schoolNo) }
    val lockNoText = lock.mac.ifBlank { lock.lockNo }
    val locationText = locationTextOf(lock)
    val protocolText = protocolTextOf(lock)

    ItosScreenTemplate(
        title = lock.label.ifBlank { stringResource(R.string.home_status_empty_title) },
        topBar = topBar,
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
                .verticalScroll(rememberScrollState())
                .padding(LocalItosPageContentPadding.current),
        ) {
            // 第一组「操作」：设为默认 / AES 密钥 / 删除。
            AppCard(title = stringResource(R.string.lock_detail_actions_group)) {
                item {
                    AppSettingItem(
                        icon = ItosIcons.Favorites,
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
                            icon = ItosIcons.Lock,
                            onClick = actions.onShowAesKey,
                        )
                    }
                }
                item {
                    // 分隔线由卡片组统一绘制，这里再画一条会变成双线。
                    DestructiveRow(
                        text = stringResource(R.string.locks_delete),
                        icon = ItosIcons.Delete,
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
                        icon = ItosIcons.Share,
                        onClick = actions.onShare,
                    )
                }
                item {
                    AppSettingRow(
                        title = stringResource(R.string.lock_detail_copy_link),
                        icon = ItosIcons.Copy,
                        onClick = actions.onCopyLink,
                    )
                }
                item {
                    AppSettingRow(
                        title = stringResource(R.string.lock_detail_generate_qr),
                        icon = ItosIcons.Scan,
                        onClick = onToggleQr,
                    )
                }
            }

            // 第三组「信息」：字段为空时整行不出现。
            //
            // 卡片组会在每个 Head / Middle 行下方画一条分隔线（起点对齐标题、终点距卡片边
            // 固定内缩），并且「不是列表行语义的行不画线」，官方也明确写着「不要自己加 HorizontalDivider」。
            //
            // 所以这一组之前没有横线的唯一原因：所有 InfoRow 被塞进了**同一个** `item {}`，
            // 对卡片组来说这只是「一行」，自然没有行间分割线。
            // 拆成一行一个 item（且行内是 ItosStatusPreference，属于列表行语义）即可。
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
    // 「标签 + 取值」对应引擎的状态偏好行。
    ItosStatusPreference(
        title = title,
        status = value,
    )
}

/**
 * 两行版信息行：标题在上、取值在下并允许换行。
 *
 * [InfoRow] 用的是 [ItosStatusPreference]，取值固定在右侧单行，36 字符的 UUID 会被截断，
 * 因此 UUID 这类长值改用本函数（用 [ItosStatusPreference] 的 `bottomAction` 槽承载取值，
 * 保持行内边距与分隔线一致）。
 */
@Composable
private fun InfoRowStacked(title: String, value: String) {
    ItosStatusPreference(
        title = title,
        status = "",
        bottomAction = {
            ItosText(
                text = value,
                style = ItosTheme.textStyles.bodyS,
                color = ItosTheme.colorScheme.labelSecondary,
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
        ItosIcon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        ItosText(text = text, style = ItosTheme.textStyles.bodyL, color = color)
        Spacer(Modifier.weight(1f))
        ItosIcon(
            imageVector = ItosIcons.ChevronForward,
            contentDescription = null,
            tint = color.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * 二维码弹窗（Itos）。
 *
 * 走 [ItosAlertDialog]（内部是 COUI-Kit Dialog，材质/描边/圆角/边距都来自官方组件），
 * 二维码与提示放进 `customContent` 插槽。
 */
@Composable
private fun QrDialogItos(
    show: Boolean,
    lock: Lock,
    onToggle: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: () -> Unit,
) {
    // 不提前 return：show 透传给统一的 ItosAlertDialog，
    // 由弹层自己处理显隐与退场动画。
    val qrImage = rememberShareQrImage(lock)
    val qrAlpha by animateFloatAsState(
        targetValue = if (qrImage != null) 1f else 0f,
        label = "qrFadeItos",
    )
    val colorScheme = ItosTheme.colorScheme
    ItosAlertDialog(
        show = show,
        title = stringResource(R.string.lock_detail_share_qr),
        // 退场期间 show 已为 false：遮罩/返回不再转发，避免把已关闭的二维码又 toggle 回来。
        onDismissRequest = { if (show) onToggle() },
        actions = listOf(
            CouiDialogAction(
                text = stringResource(R.string.lock_detail_share),
                onClick = { if (show) { onShare(); onToggle() } },
                enabled = show,
            ),
            CouiDialogAction(
                text = stringResource(R.string.lock_detail_copy_link),
                onClick = { if (show) { onCopyLink(); onToggle() } },
                enabled = show,
            ),
        ),
        customContent = {
            // customContent 槽不带横向内边距，由内容自补 insideMargin，
            // 与标题 / 摘要的文字边距对齐；顶部间距已由标题的 TitleMarginBottom 提供。
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ItosDialogDefaults.insideMargin.width),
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
                ItosText(
                    text = stringResource(R.string.lock_detail_share_qr_hint),
                    style = ItosTheme.textStyles.bodyS,
                    color = colorScheme.labelSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    )
}
