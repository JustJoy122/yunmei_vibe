/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 主题下的开门记录页。
 *
 * 数据来自学校服务的 `lockrecord/getrecordbyschool`，按账号聚合、不接受门锁参数，
 * 所以这里也不提供「按锁筛选」。
 *
 * 结构：数据来源提示条 → 上传开关卡 → 记录列表（一条一卡）。
 * COUI 没有自己的惰性列表容器，直接沿用 Compose 的 LazyColumn——这与它的其它页面一致。
 */

package com.yunmei.vibe.ui.screen.unlockrecords

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.UnlockRecordItem
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
internal fun UnlockRecordsCoui(
    state: UnlockRecordsUiState,
    actions: UnlockRecordsActions,
) {
    val topBar = rememberAppTopBarState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(COUITheme.colorScheme.background)
            .appTopBarNestedScroll(topBar)
    ) {
        AppTopBar(
            title = stringResource(R.string.unlock_records),
            state = topBar,
            onBack = actions.onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                // 只陈述数据来源，用 Notice 而不是 Error，避免和真正的加载失败混淆。
                AppWarningCard(
                    message = stringResource(R.string.unlock_records_source),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    level = WarningLevel.Notice,
                )
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    AppCard(
                        items = listOf(
                            {
                                AppSettingItem(
                                    icon = Icons.Rounded.CloudUpload,
                                    title = stringResource(R.string.unlock_records_upload),
                                    summary = stringResource(R.string.unlock_records_upload_summary),
                                    checked = state.recordUpload,
                                    onCheckedChange = actions.onSetRecordUpload,
                                )
                            },
                        )
                    )
                }
            }

            when {
                state.errorMessage != null -> item {
                    AppWarningCard(
                        message = state.errorMessage,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        level = WarningLevel.Error,
                    )
                }

                state.isLoading -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.records.isEmpty() -> item {
                    CouiText(
                        text = stringResource(R.string.unlock_records_empty),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        fontSize = 14.sp,
                        color = COUITheme.colorScheme.labelSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }

                else -> items(state.records) { record ->
                    CouiRecordCard(
                        record = record,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

/**
 * 单条记录：楼栋房号是主标题，姓名与时间在副行。
 *
 * 一条一卡（而不是整段一张大卡）是为了让长列表滚动时有明确的分隔感，
 * 与 COUI 卡片「一卡一组」的用法保持一致。
 */
@Composable
private fun CouiRecordCard(
    record: UnlockRecordItem,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        items = listOf(
            {
                Column(modifier = Modifier.padding(16.dp)) {
                    CouiText(
                        text = record.headline(),
                        fontSize = 16.sp,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    CouiText(
                        text = record.realName.ifBlank { stringResource(R.string.lock_label_unknown) },
                        fontSize = 13.sp,
                        color = COUITheme.colorScheme.labelSecondary,
                    )
                    CouiText(
                        text = record.lockTime,
                        fontSize = 12.sp,
                        color = COUITheme.colorScheme.labelTertiary,
                    )
                }
            },
        ),
    )
}

/** 与 Material/Miuix 版同一条规则：楼栋 + 房间，空则退化为占位。 */
private fun UnlockRecordItem.headline(): String =
    location.ifBlank { buildName.ifBlank { dormName } }
