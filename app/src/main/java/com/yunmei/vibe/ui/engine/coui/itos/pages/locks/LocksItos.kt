/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的门锁列表页。
 *
 * 参考 ItosEO 的列表页写法（`screen/home/HomeCoui.kt` 的 InfoCard / `SuperUserCoui.kt` 的
 * SegmentedListItem）：每段是一个**无标题**的 Kit Group，`padding(start=16,end=16,bottom=13)`；
 * 行一律是 Kit `Item`（标题 ItemTitle / 摘要 ItemSummary / 24dp 图标 / 内置 56dp 行高与点击反馈），
 * 行间分割线从图标右侧文字列起（56dp）。云莓特有区块（门锁卡、账号入口、添加门锁）按此风格组合：
 *   - 门锁卡：Kit Item（标题 = 名称，摘要 = 单位 / 电量 / 默认标签）+ 动作行（查看详情 / 成员 / 删除，
 *     行内裸图标按钮：无实心圆底，只有 40dp 圆形点击反馈，对齐 suqi8 `LocksCoui.kt` 的 CouiIconButton）；
 *   - 账号入口：Kit Item（头像 / 账号图标放 leading，标题 + 学号，trailing 用与 AppSettingRow
 *     一致的 ItosIcons.ChevronForward + labelSecondary 箭头）；
 *   - 添加门锁：两行 AppSettingRow（Scan / Paste），分割线 56dp。
 * 默认标签按参考 `StatusTagCoui.kt:15-39` 的规格：CouiShape(6.dp)、内距 v2 h4、12sp Medium、
 * 语义色 tertiaryContainer / onTertiaryContainer。
 * 骨架交给 ItosLazyScreenTemplate（LargeTopAppBar + backdrop + 底部安全区），列表用 LazyColumn。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.locks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.icon.Icon as KitIcon
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider as KitDivider
import com.itos.coui.layout.Group as KitGroup
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.Lock
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.profile.ProfileAvatar
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcon
import com.yunmei.vibe.ui.engine.coui.itos.ItosIconButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.locks.LocksActions
import com.yunmei.vibe.ui.screen.locks.LocksUiState

private val GroupHorizontalPadding = 16.dp
private val GroupBottomSpacing = 13.dp
// 参考 SettingsCoui.kt:46-47：分割线从图标右侧的文字列起。
private val DividerStartIndent = 56.dp

@Composable
fun LocksPagerItos(
    state: LocksUiState,
    actions: LocksActions,
    bottomInnerPadding: Dp,
    overlayContent: @Composable () -> Unit = {},
) {
    ItosLazyScreenTemplate(
        title = stringResource(R.string.locks),
        extraBottomPadding = bottomInnerPadding,
        overlayContent = overlayContent,
        actions = {
            // 对齐 ItosEO 顶栏入口 `SuperUserCoui.kt:127-133`：日志/记录入口用 Article；
            // 顶栏按钮不要实心圆底，传 filled = false（suqi8 `CouiIconButton` 默认透明）。
            ItosIconButton(onClick = actions.onOpenRecords, filled = false) {
                ItosIcon(
                    imageVector = ItosIcons.Article,
                    contentDescription = stringResource(R.string.unlock_records),
                )
            }
        },
    ) {
        if (state.locks.isEmpty()) {
            item(key = "locks_empty") { ItosEmptyCard() }
        } else {
            items(state.locks) { lock ->
                ItosLockCard(
                    lock = lock,
                    isDefault = lock.label == state.defaultLabel,
                    actions = actions,
                )
            }
        }

        item(key = "locks_account") { ItosAccountCard(state, actions) }
        item(key = "locks_add") { ItosAddLockCard(actions) }
    }
}

/**
 * 空态：对齐 suqi8 `LocksCoui.kt` 的 CouiEmptyCard——一张卡片内 24dp 留白，
 * 主文案 bodyL（labelPrimary）+ 提示 bodyM（labelSecondary，上距 6dp）。
 */
@Composable
private fun ItosEmptyCard() {
    ItosGroup {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            ItosText(
                text = stringResource(R.string.locks_empty),
                style = ItosTheme.textStyles.bodyL,
                color = ItosTheme.colorScheme.labelPrimary,
            )
            ItosText(
                text = stringResource(R.string.locks_empty_hint),
                style = ItosTheme.textStyles.bodyM,
                color = ItosTheme.colorScheme.labelSecondary,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

/**
 * 门锁卡（云莓特有，参考无对应项）：
 *   - 信息区 = Kit Item：标题 = 门锁名称（空名回退「未命名门锁」），摘要 = 单位 → 电量 → 默认标签；
 *   - 动作行 = 查看详情 / 宿舍成员（左，8dp 间隔）/ 删除（右），行内裸图标按钮
 *     （40dp 圆形点击反馈、无实心圆底，对齐 suqi8 的 CouiIconButton）。
 */
@Composable
private fun ItosLockCard(
    lock: Lock,
    isDefault: Boolean,
    actions: LocksActions,
) {
    val colorScheme = ItosTheme.colorScheme
    val label = lock.label.ifBlank { stringResource(R.string.home_status_empty_title) }
    val batteryText = stringResource(R.string.unlock_battery) + "：" +
        (lock.lockElectricity?.let { "$it%" } ?: stringResource(R.string.lock_label_unknown))

    ItosGroup {
        KitItem(
            modifier = Modifier.fillMaxWidth(),
            title = {
                KitText(
                    text = label,
                    kind = CouiTextKind.ItemTitle,
                    color = colorScheme.labelPrimary,
                )
            },
            summary = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (lock.schoolName.isNotBlank()) {
                        KitText(
                            text = lock.schoolName,
                            kind = CouiTextKind.ItemSummary,
                            color = colorScheme.labelSecondary,
                        )
                    }
                    KitText(
                        text = batteryText,
                        kind = CouiTextKind.ItemSummary,
                        color = colorScheme.labelSecondary,
                    )
                    if (isDefault) {
                        ItosDefaultTag(modifier = Modifier.padding(top = 6.dp))
                    }
                }
            },
        )
        KitDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ItosPlainIconButton(onClick = { actions.onOpenDetail(lock) }) {
                    ItosIcon(
                        imageVector = ItosIcons.Info,
                        contentDescription = stringResource(R.string.locks),
                        tint = colorScheme.labelPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                ItosPlainIconButton(onClick = { actions.onOpenMembers(lock) }) {
                    ItosIcon(
                        imageVector = ItosIcons.Users,
                        contentDescription = stringResource(R.string.dorm_members),
                        tint = colorScheme.labelPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            ItosPlainIconButton(onClick = { actions.onDelete(lock) }) {
                ItosIcon(
                    imageVector = ItosIcons.Delete,
                    contentDescription = stringResource(R.string.locks_delete),
                    tint = colorScheme.error,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * 「默认」标签：参考 `component/statustag/StatusTagCoui.kt:15-39` 的规格
 * （CouiShape(6.dp)、end 4dp、内距 v2 h4、12sp Medium）；颜色用语义容器
 * tertiaryContainer / onTertiaryContainer（ItosTemplateTheme 已重映射为 primary 12% over card）。
 */
@Composable
private fun ItosDefaultTag(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(end = 4.dp)
            .background(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = CouiShape(6.dp),
            ),
    ) {
        KitText(
            text = stringResource(R.string.locks_default_tag),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            kind = CouiTextKind.GroupTitle,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            maxLines = 1,
        )
    }
}

/** 账号入口：有账号显示头像 + 姓名 + 学号（点击进个人中心），没有账号则引导登录。 */
@Composable
private fun ItosAccountCard(state: LocksUiState, actions: LocksActions) {
    val colorScheme = ItosTheme.colorScheme
    val profile = state.profile
    val accountName = profile?.realName?.takeIf { it.isNotBlank() }
        ?: state.accounts.firstOrNull()?.username.orEmpty()
    val accountSubtitle = when {
        state.accounts.isEmpty() -> stringResource(R.string.locks_add_login)
        !profile?.stuNo.isNullOrBlank() -> profile.stuNo
        else -> state.accounts.firstOrNull()?.username.orEmpty()
    }

    ItosGroup {
        KitItem(
            modifier = Modifier.fillMaxWidth(),
            iconSize = if (state.accounts.isEmpty()) 28.dp else 40.dp,
            icon = {
                if (state.accounts.isEmpty()) {
                    ItosIcon(
                        imageVector = ItosIcons.ContactsCircle,
                        contentDescription = null,
                        tint = colorScheme.labelPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                } else {
                    ProfileAvatar(
                        url = profile?.avatarUrl.orEmpty(),
                        fallback = accountName,
                        size = 40.dp,
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary,
                        fontSize = 18,
                    )
                }
            },
            title = {
                KitText(
                    text = accountName.ifBlank { stringResource(R.string.profile_account_entry) },
                    kind = CouiTextKind.ItemTitle,
                    color = colorScheme.labelPrimary,
                )
            },
            summary = {
                KitText(
                    text = accountSubtitle,
                    kind = CouiTextKind.ItemSummary,
                    color = colorScheme.labelSecondary,
                )
            },
            trailing = {
                KitIcon(
                    imageVector = ItosIcons.ChevronForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = colorScheme.labelSecondary,
                )
            },
            onClick = {
                if (state.accounts.isEmpty()) actions.onLogin else actions.onOpenProfile()
            },
        )
    }
}

/**
 * 行内裸图标按钮：40dp 圆形触控区（对齐 suqi8 `CouiIconButton` 的 IconButtonDefaults
 * MinWidth/MinHeight = 40dp，COUI 17 的 coui_action_menu_item_min_width/height；48dp 只用于
 * 小屏返回键），无指示点的 clickable + COUI 按压反馈，但不铺 `container` 实心底色——
 * 对齐 suqi8 `LocksCoui.kt` 里 `CouiIconButton` 的行内用法（查看详情 / 宿舍成员 / 删除）。
 */
@Composable
private fun ItosPlainIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .couiButtonFeedback(
                    dark = ItosTheme.isDark,
                    interactionSource = interaction,
                    enabled = enabled,
                ),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

/** 添加门锁：扫码与粘贴链接两个同级入口，扫码会唤起 `ScanAddLockMenu`。 */
@Composable
private fun ItosAddLockCard(actions: LocksActions) {
    ItosGroup {
        AppSettingRow(
            title = stringResource(R.string.locks_add_scan),
            summary = stringResource(R.string.locks_add_scan_hint),
            icon = ItosIcons.Scan,
            onClick = actions.onAddScan,
        )
        KitDivider(startIndent = DividerStartIndent)
        AppSettingRow(
            title = stringResource(R.string.scan_paste_link),
            summary = stringResource(R.string.scan_paste_link_hint),
            icon = ItosIcons.Paste,
            onClick = actions.onPasteLink,
        )
    }
}

/**
 * 参考 ItosEO `component/coui/CouiList.kt:63-84` 的 `CouiListGroup`：
 * Kit `Group` 自带 16dp 横向外边距与 16dp 组顶距；参考页在组外统一给
 * `padding(start=16,end=16,bottom=13)` 的节奏，因此用 layout 把内置边距裁掉
 * （与参考实现同款做法，逐行等价）。
 */
@Composable
private fun ItosGroup(
    modifier: Modifier = Modifier,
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
                val top = CouiPageDefaults.groupSpacing.roundToPx()
                val group = measurable.measure(
                    constraints.offset(horizontal = margin * 2, vertical = top),
                )
                layout(group.width - margin * 2, group.height - top) {
                    group.placeRelative(-margin, -top)
                }
            },
        content = content,
    )
}
