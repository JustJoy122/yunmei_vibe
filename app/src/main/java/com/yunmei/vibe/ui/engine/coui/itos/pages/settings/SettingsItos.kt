/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-ItosEO 引擎下的一级「设置」页。
 *
 * 结构对齐 ItosEO `screen/settings/SettingsCoui.kt`：ManagerPageScaffold + 多个
 * 带分组标题的 Kit Group，各自 `padding(start=16,end=16,bottom=13)`；
 * 行内图标 24dp，行间分割线缩进 = rowPadding + iconSize + iconSpacing = 56dp。
 * 四个分组标题（个性化 / 门锁行为 / 通用 / 其他）与参考一致，文案沿用云莓现有 strings：
 *   - 个性化（两个二级页入口）
 *   - 门锁行为（解锁设置 / 口令与签到设置）
 *   - 通用（软件更新 / 关于）
 *   - 其他（发送日志 / 备份与还原）
 * 安全存储告警是云莓特有项（参考无对应项），沿用 common 的 BackupSecureStoreWarning
 * （内部 AppWarningCard → Itos 分支已改为 CouiShape(18dp) 容器 + ItosText token）。
 * 骨架交给 ItosLazyScreenTemplate（顶部栏 + backdrop + 底部安全区），
 * 跳转行仍走 AppSettingRow（common 门面按 LocalCouiEngine 分派到 Itos）。
 * 发送日志面板用 ItosSendLogSheet，仍由 showBottomSheet 常驻驱动显隐与退场。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider as KitDivider
import com.itos.coui.layout.Group as KitGroup
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.backup.BackupRestoreEntry
import com.yunmei.vibe.ui.component.backup.BackupSecureStoreWarning
import com.yunmei.vibe.ui.component.common.AppSettingRow
import com.yunmei.vibe.ui.component.common.LocalItosListIconScale
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosSendLogSheet
import com.yunmei.vibe.ui.screen.settings.SettingsScreenActions
import com.yunmei.vibe.ui.screen.settings.SettingsScreenState

// 参考 SettingsCoui.kt:46-47：分割线从图标右侧的文字列起（rowPadding 16 + iconSize 24 + iconSpacing 16）。
private val SettingsDividerStartIndent = 56.dp
private val GroupHorizontalPadding = 16.dp
private val GroupBottomSpacing = 13.dp

@Composable
fun SettingPagerItos(
    state: SettingsScreenState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    var showBottomSheet by remember { mutableStateOf(false) }

    // 参考 SettingsCoui.kt:61：设置页整体把行内图标缩到 0.95f（只缩放绘制，不占布局），
    // 其余页面不提供该 Local，AppSettingRow/AppSettingItem/AppDropdown 保持 1f。
    CompositionLocalProvider(LocalItosListIconScale provides 0.95f) {
    ItosLazyScreenTemplate(
        title = stringResource(R.string.settings),
        overlayContent = {
            // 常驻组合：show 由 showBottomSheet 驱动，退场动画由面板自己播完。
            ItosSendLogSheet(
                show = showBottomSheet,
                onDismiss = { showBottomSheet = false },
            )
        },
        extraBottomPadding = bottomInnerPadding,
    ) {
        // 组 1：个性化。
        item(key = "settings_personal") {
            ItosGroup(title = stringResource(R.string.settings_group_personal)) {
                AppSettingRow(
                    icon = ItosIcons.Theme,
                    title = stringResource(R.string.settings_open_visual_theme),
                    summary = stringResource(R.string.settings_open_visual_theme_summary),
                    onClick = actions.onOpenVisualAndTheme,
                )
                KitDivider(startIndent = SettingsDividerStartIndent)
                AppSettingRow(
                    icon = ItosIcons.Tune,
                    title = stringResource(R.string.settings_open_interaction_gestures),
                    summary = stringResource(R.string.settings_open_interaction_gestures_summary),
                    onClick = actions.onOpenInteractionAndGestures,
                )
            }
        }

        // 组 2：门锁行为。
        item(key = "settings_lock_behavior") {
            ItosGroup(title = stringResource(R.string.settings_group_lock_behavior)) {
                AppSettingRow(
                    icon = ItosIcons.Unlock,
                    title = stringResource(R.string.settings_group_unlock),
                    onClick = actions.onOpenUnlockSettings,
                )
                KitDivider(startIndent = SettingsDividerStartIndent)
                AppSettingRow(
                    icon = ItosIcons.Lock,
                    title = stringResource(R.string.settings_group_code_sign),
                    onClick = actions.onOpenCodeAndSignSettings,
                )
            }
        }

        // 组 3：通用（软件更新 / 关于）。
        item(key = "settings_general") {
            ItosGroup(title = stringResource(R.string.settings_group_general)) {
                AppSettingRow(
                    // suqi8 SettingsCoui.kt:118-119：软件更新行用 COUIIcons.Refresh（刷新语义），
                    // 不再沿用 EO 的 CheckUpdate（云莓 ic_itos_check_update）。
                    icon = ItosIcons.Refresh,
                    title = stringResource(R.string.settings_software_update),
                    onClick = actions.onOpenSoftwareUpdate,
                )
                KitDivider(startIndent = SettingsDividerStartIndent)
                AppSettingRow(
                    // suqi8 SettingsCoui.kt:125-129：关于行用 COUIIcons.Info，行尾保留默认 Next 箭头。
                    icon = ItosIcons.Info,
                    title = stringResource(R.string.settings_about),
                    onClick = actions.onOpenAbout,
                )
            }
        }

        // 云莓特有：安全存储不可用告警（位置保持原样：通用组与「其他」组之间）。
        if (!state.secureStoreAvailable) {
            item(key = "settings_secure_store_warning") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    BackupSecureStoreWarning(show = true)
                }
            }
        }

        // 组 4：其他（发送日志 / 备份与还原）。
        item(key = "settings_other") {
            ItosGroup(title = stringResource(R.string.settings_group_other)) {
                AppSettingRow(
                    // suqi8 SettingsCoui.kt:143-147：发送日志行首用 COUIIcons.File，行尾保留默认 Next 箭头。
                    // （EO SendLogListItem 的 Popup 尾图标是 EO 自己的形态，与 suqi8 不一致。）
                    icon = ItosIcons.File,
                    title = stringResource(R.string.send_log),
                    onClick = { showBottomSheet = true },
                )
                KitDivider(startIndent = SettingsDividerStartIndent)
                BackupRestoreEntry()
            }
        }

        // 参考 SettingsCoui.kt:362-363：Spacer(8.dp) + Spacer(bottomInnerPadding)；
        // 后者已由模板的 extraBottomPadding 承担。
        item(key = "settings_tail") {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
    }
}

/**
 * 参考 ItosEO `component/coui/CouiList.kt:63-84` 的 `CouiListGroup`：
 * Kit `Group` 自带 16dp 横向外边距与组顶距（有标题用 categoryTopSpacing 12dp，
 * 无标题用 groupSpacing 16dp）；参考页在组外统一给
 * `padding(start=16,end=16,bottom=13)` 的节奏，因此用 layout 把内置边距裁掉
 * （与参考实现同款做法，逐行等价）。
 */
@Composable
private fun ItosGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val topSpacing = if (title != null) {
        CouiPageDefaults.categoryTopSpacing
    } else {
        CouiPageDefaults.groupSpacing
    }
    KitGroup(
        title = title,
        modifier = modifier
            .padding(
                start = GroupHorizontalPadding,
                end = GroupHorizontalPadding,
                bottom = GroupBottomSpacing,
            )
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val margin = CouiPageDefaults.horizontalMargin.roundToPx()
                val top = topSpacing.roundToPx()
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

/** 路由层按页面名 `*Itos` 查找时的别名，等价于 [SettingPagerItos]。 */
@Composable
fun SettingsItos(
    state: SettingsScreenState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) = SettingPagerItos(state, actions, bottomInnerPadding)
