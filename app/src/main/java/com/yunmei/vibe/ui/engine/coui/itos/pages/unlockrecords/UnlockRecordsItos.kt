/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-Itos 引擎下的开门记录页。
 *
 * 数据来自学校服务的 `lockrecord/getrecordbyschool`，按账号聚合、不接受门锁参数，
 * 所以这里也不提供「按锁筛选」。
 *
 * 结构：数据来源提示条 → 上传开关卡 → 记录列表。记录用标准 LazyColumn，每条一个
 * Full 型 AppCard。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.unlockrecords

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.UnlockRecordItem
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.engine.coui.itos.ItosCircularProgressIndicator
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.unlockrecords.UnlockRecordsActions
import com.yunmei.vibe.ui.screen.unlockrecords.UnlockRecordsUiState

@Composable
internal fun UnlockRecordsItos(
    state: UnlockRecordsUiState,
    actions: UnlockRecordsActions,
) {
    val topBar = rememberAppTopBarState()

    ItosScreenTemplate(
        title = stringResource(R.string.unlock_records),
        topBar = topBar,
        onBack = actions.onBack,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 8.dp + LocalItosPageContentPadding.current.calculateTopPadding(),
                bottom = 8.dp + LocalItosPageContentPadding.current.calculateBottomPadding(),
            ),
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
                AppCard {
                    item {
                        AppSettingItem(
                            icon = ItosIcons.UploadCloud,
                            title = stringResource(R.string.unlock_records_upload),
                            summary = stringResource(R.string.unlock_records_upload_summary),
                            checked = state.recordUpload,
                            onCheckedChange = actions.onSetRecordUpload,
                        )
                    }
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
                        ItosCircularProgressIndicator()
                    }
                }

                state.records.isEmpty() -> item {
                    ItosText(
                        text = stringResource(R.string.unlock_records_empty),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        style = ItosTheme.textStyles.bodyM,
                        color = ItosTheme.colorScheme.labelSecondary,
                        textAlign = TextAlign.Center,
                    )
                }

                else -> items(state.records) { record ->
                    ItosRecordCard(record = record)
                }
            }
        }
    }
}

/**
 * 单条记录：楼栋房号是主标题，姓名与时间在副行。
 *
 * 一条一卡（而不是整段一张大卡）是为了让长列表滚动时有明确的分隔感，
 * 与卡片「一卡一组」的用法保持一致；卡片的左右 16 与下方 16 由 AppCard 自己给。
 */
@Composable
private fun ItosRecordCard(record: UnlockRecordItem) {
    AppCard {
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                ItosText(
                    text = record.headline(),
                    style = ItosTheme.textStyles.bodyL,
                )
                ItosText(
                    text = record.realName.ifBlank { stringResource(R.string.lock_label_unknown) },
                    modifier = Modifier.padding(top = 2.dp),
                    style = ItosTheme.textStyles.bodyS,
                    color = ItosTheme.colorScheme.labelSecondary,
                )
                ItosText(
                    text = record.lockTime,
                    style = ItosTheme.textStyles.bodyXS,
                    color = ItosTheme.colorScheme.labelTertiary,
                )
            }
        }
    }
}

/** 与 Material/Miuix 版同一条规则：楼栋 + 房间，空则退化为占位。 */
private fun UnlockRecordItem.headline(): String =
    location.ifBlank { buildName.ifBlank { dormName } }
