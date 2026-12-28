/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI-Itos 引擎下的开门记录页。
 *
 * 数据来自学校服务的 `lockrecord/getrecordbyschool`，按账号聚合、不接受门锁参数，
 * 所以这里也不提供「按锁筛选」。
 *
 * 结构：数据来源提示条 → 上传开关卡 → 记录列表。骨架走 ItosLazyScreenTemplate，
 * 每条记录一个 Full 型 AppCard，卡内走 Kit `Item`（楼栋房号 ItemTitle，姓名 ItemSummary，
 * 时间 bodyXS + labelTertiary，对齐 suqi8 `UnlockRecordsCoui.kt` 的字阶层级）。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.unlockrecords

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as KitText
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.UnlockRecordItem
import com.yunmei.vibe.ui.component.WarningLevel
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.AppSettingItem
import com.yunmei.vibe.ui.component.common.AppWarningCard
import com.yunmei.vibe.ui.engine.coui.itos.ItosCircularProgressIndicator
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosLazyScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.screen.unlockrecords.UnlockRecordsActions
import com.yunmei.vibe.ui.screen.unlockrecords.UnlockRecordsUiState

@Composable
internal fun UnlockRecordsItos(
    state: UnlockRecordsUiState,
    actions: UnlockRecordsActions,
) {
    ItosLazyScreenTemplate(
        title = stringResource(R.string.unlock_records),
        onBack = actions.onBack,
    ) {
        item(key = "source") {
            // 只陈述数据来源，用 Notice 而不是 Error，避免和真正的加载失败混淆。
            AppWarningCard(
                message = stringResource(R.string.unlock_records_source),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                level = WarningLevel.Notice,
            )
        }

        item(key = "upload") {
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
            state.errorMessage != null -> item(key = "error") {
                AppWarningCard(
                    message = state.errorMessage,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    level = WarningLevel.Error,
                )
            }

            state.isLoading -> item(key = "loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ItosCircularProgressIndicator()
                }
            }

            state.records.isEmpty() -> item(key = "empty") {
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

            else -> itemsIndexed(
                items = state.records,
                // 记录模型没有服务端 id；把序号拼进 key，避免同秒同位置的重复记录触发 Lazy key 冲突。
                key = { index, record ->
                    record.lockTime + "#" + record.location + "#" + record.realName + "#" + index
                },
            ) { _, record ->
                ItosRecordCard(record = record)
            }
        }
    }
}

/**
 * 单条记录：楼栋房号是主标题（ItemTitle），姓名在副行（ItemSummary 13sp），
 * 时间再降一级（bodyXS 12sp + labelTertiary）——与 suqi8 `UnlockRecordsCoui.kt` 的
 * `bodyL / bodyS / bodyXS + labelTertiary` 层级一致。
 *
 * 一条一卡（而不是整段一张大卡）是为了让长列表滚动时有明确的分隔感，
 * 与卡片「一卡一组」的用法保持一致；行内边距走 Kit Item 默认（左右 16、上下 10）。
 */
@Composable
private fun ItosRecordCard(record: UnlockRecordItem) {
    val colorScheme = ItosTheme.colorScheme
    AppCard {
        item {
            KitItem(
                modifier = Modifier.fillMaxWidth(),
                title = {
                    KitText(
                        text = record.headline(),
                        kind = CouiTextKind.ItemTitle,
                        color = colorScheme.labelPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                summary = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        KitText(
                            text = record.realName.ifBlank {
                                stringResource(R.string.lock_label_unknown)
                            },
                            kind = CouiTextKind.ItemSummary,
                            color = colorScheme.labelSecondary,
                        )
                        ItosText(
                            text = record.lockTime,
                            style = ItosTheme.textStyles.bodyXS,
                            color = colorScheme.labelTertiary,
                        )
                    }
                },
            )
        }
    }
}

/** 与 Material/Miuix 版同一条规则：楼栋 + 房间，空则退化为占位。 */
private fun UnlockRecordItem.headline(): String =
    location.ifBlank { buildName.ifBlank { dormName } }
