/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 首页状态 Banner 的 Miuix 实现（Material / Miuix / COUI 三套界面共用）。
 *
 * 从 HomeMiuix.kt 抽出：COUI 首页的 Banner 也走这一套，保证三种界面下
 * 的 Banner 颜色、圆角、字号与点击行为完全一致。
 */

package com.yunmei.vibe.ui.screen.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.UnitCodes
import com.yunmei.vibe.ui.component.common.AppBannerColors
import com.yunmei.vibe.ui.component.common.warningCardContainerColor
import com.yunmei.vibe.ui.component.common.warningCardContentColor
import com.yunmei.vibe.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme
import top.yukonga.miuix.kmp.theme.MiuixTheme.isDynamicColor
import top.yukonga.miuix.kmp.utils.PressFeedbackType

@Composable
internal fun LockStatusCardMiuix(
    state: HomeUiState,
    actions: HomeActions,
    /** COUI 模式下 MiuixTheme 走的是静态色板，isDynamicColor 为 false；此时显式按动态色渲染，保证 Banner 跟随 COUI 配色。 */
    dynamicColor: Boolean = isDynamicColor,
) {
    // 首页状态卡：直接复用 KernelSU（KernelSU-main）HomeMiuix.kt StatusCard 原始实现。
    // 状态映射：已设默认门锁 = ksuActive（绿卡）；未设默认 / 无门锁 = 普通卡 + ErrorOutline（两者仅文字不同）。
    Column {
        val ready = state.defaultLock != null
        val default = state.defaultLock

        when {
            ready -> {
                MiuixStatusCard(
                    title = stringResource(R.string.home_status_ready_title),
                    subtitle = default.schoolName.ifBlank {
                        UnitCodes.name(default.schoolNo) ?: default.schoolNo
                    },
                    footer = default.label.ifBlank { default.mac },
                    icon = Icons.Rounded.CheckCircleOutline,
                    iconTint = if (dynamicColor) {
                        colorScheme.primary.copy(alpha = 0.8f)
                    } else {
                        AppBannerColors.okIcon
                    },
                    containerColor = when {
                        dynamicColor -> colorScheme.secondaryContainer
                        isInDarkTheme() -> AppBannerColors.okContainerDark
                        else -> AppBannerColors.okContainerLight
                    },
                    contentColor = null,
                    onClick = { actions.onOpenDetail(default) },
                )
            }

            state.lockCount == 0 -> {
                MiuixStatusCard(
                    title = stringResource(R.string.home_status_empty_title),
                    subtitle = stringResource(R.string.home_status_add_action),
                    footer = null,
                    icon = Icons.Rounded.ErrorOutline,
                    iconTint = warningCardContentColor().copy(alpha = 0.8f),
                    containerColor = warningCardContainerColor(),
                    contentColor = warningCardContentColor(),
                    pressFeedback = PressFeedbackType.Sink,
                    showChevron = true,
                    onClick = actions.onOpenLocks,
                )
            }

            else -> {
                MiuixStatusCard(
                    title = stringResource(R.string.home_status_no_default_title),
                    subtitle = stringResource(R.string.home_status_set_default_action),
                    footer = null,
                    icon = Icons.Rounded.ErrorOutline,
                    iconTint = warningCardContentColor().copy(alpha = 0.8f),
                    containerColor = warningCardContainerColor(),
                    contentColor = warningCardContentColor(),
                    pressFeedback = PressFeedbackType.Sink,
                    showChevron = true,
                    onClick = actions.onOpenLocks,
                )
            }
        }
    }
}

/**
 * 首页状态卡（Miuix）：左侧标题 + 副标题 + 底部补充信息，右侧一个巨大圆图标被卡片右边缘裁切。
 *
 * 颜色沿用现有的语义色（成功用 AppBannerColors / colorScheme，未就绪用 warningCard*Color）。
 */
@Composable
private fun MiuixStatusCard(
    title: String,
    subtitle: String?,
    footer: String?,
    icon: ImageVector,
    iconTint: Color,
    containerColor: Color,
    contentColor: Color? = null,
    pressFeedback: PressFeedbackType = PressFeedbackType.Tilt,
    /** 未就绪的两种状态整卡可点去门锁页，给它一个右箭头让「可点」可见（与 Material 侧一致）。 */
    showChevron: Boolean = false,
    onClick: () -> Unit,
) {
    // 首页三种状态共用这一种版式：左侧标题/副标题/底部补充信息，右侧一个巨大圆图标被卡片右边缘裁切。
    // 只通过参数区分文案、图标、语义色与点击行为，不再存在"扁平小图标"的异常版式。
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = if (contentColor != null) {
                CardDefaults.defaultColors(color = containerColor, contentColor = contentColor)
            } else {
                CardDefaults.defaultColors(color = containerColor)
            },
            onClick = onClick,
            showIndication = true,
            pressFeedbackType = pressFeedback,
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(27.dp, 31.dp),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Icon(
                        modifier = Modifier.size(110.dp),
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp, 10.dp),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    if (footer != null) {
                        Text(
                            text = footer,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp, 14.dp),
                    contentAlignment = Alignment.TopStart,
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (subtitle != null) {
                                Spacer(Modifier.height(1.dp))
                                Text(
                                    text = subtitle,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        if (showChevron) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = contentColor ?: colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}