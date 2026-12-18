/*
 * 云莓氛围 (YunmeiVibe)
 *
 * 本文件属于 COUI 主题分支（实验）。
 * 与 Material / Miuix 版共享数据与回调，只替换渲染层。
 */

package com.yunmei.vibe.ui.screen.dormmembers

import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.yunmei.vibe.R
import com.yunmei.vibe.ui.component.UiMessage
import com.yunmei.vibe.ui.component.UiMessageBus
import com.yunmei.vibe.ui.component.UiMessageTone
import com.yunmei.vibe.data.model.DormMember
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.yunmei.vibe.ui.component.coui.CouiActionSheet
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Contacts
import io.github.suqi8.coui.kmp.icon.extended.Phone
import io.github.suqi8.coui.kmp.theme.COUITheme
/**
 * 群组成员页（COUI 分支）。
 *
 * 骨架走 [CouiScreenTemplate]，成员卡与外层的间距全部交给 [AppCard]：
 * 单条记录 = 一张卡（只有一个 item，`CardListGroup` 会自动判成 Full，四周圆角）。
 */
@Composable
fun DormMembersCoui(
    state: DormMembersUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    val topBar = rememberAppTopBarState()
    val context = LocalContext.current
    val colorScheme = COUITheme.colorScheme
    var menuMember by remember { mutableStateOf<DormMember?>(null) }
    // 最近一次非空的目标成员：菜单清空后仍用原标题/条目渲染退场动画，避免闪空或缩短。
    val lastMenuMember = remember { mutableStateOf<DormMember?>(null) }
    LaunchedEffect(menuMember) {
        if (menuMember != null) lastMenuMember.value = menuMember
    }

    CouiScreenTemplate(
        title = stringResource(R.string.dorm_members),
        topBar = topBar,
        onBack = onBack,
        // 弹窗必须组合在模板内部的 overlay 槽里：COUI 的 Overlay/Sheet 往最近的
        // Scaffold 的弹层列表注册，写在模板外面就找不到宿主，点了不会显示。
        overlayContent = {
            // 常驻组合：由 show 驱动显示与退场动画，target 用最近一次非空值兜底。
            val target = menuMember ?: lastMenuMember.value
            if (target != null) {
                CouiActionSheet(
                    show = menuMember != null,
                    title = target.displayName,
                    items = listOf(
                        ActionMenuItem(
                            icon = COUIIcons.Phone,
                            label = stringResource(R.string.dorm_members_dial),
                        ) {
                            menuMember = null
                            context.dialPhoneForCoui(target.userTel)
                        },
                        ActionMenuItem(
                            icon = COUIIcons.Contacts,
                            label = stringResource(R.string.dorm_members_save_contact),
                        ) {
                            menuMember = null
                            context.saveContactForCoui(target.displayName, target.userTel)
                        },
                    ),
                    onDismiss = { menuMember = null },
                )
            }
        },
    ) {
        when (state) {
            DormMembersUiState.Loading -> CenterHint(Modifier.fillMaxWidth().padding(48.dp)) {
                CircularProgressIndicator()
            }

            is DormMembersUiState.Error -> CenterHint(Modifier.fillMaxWidth().padding(48.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CouiText(
                        text = state.message,
                        style = COUITheme.textStyles.bodyM,
                        color = colorScheme.labelSecondary,
                    )
                    CouiText(
                        text = stringResource(R.string.dorm_members_retry),
                        style = COUITheme.textStyles.bodyM,
                        color = colorScheme.primary,
                        modifier = Modifier
                            .clickable { onRetry() }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                }
            }

            is DormMembersUiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                top = 8.dp + LocalCouiPageContentPadding.current.calculateTopPadding(),
                bottom = 8.dp + LocalCouiPageContentPadding.current.calculateBottomPadding(),
            ),
            ) {
                if (state.stale) {
                    item {
                        CouiText(
                            text = stringResource(R.string.dorm_members_stale),
                            style = COUITheme.textStyles.bodyXS,
                            color = colorScheme.labelSecondary,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                        )
                    }
                }
                if (state.members.isEmpty()) {
                    item { CenterHint(Modifier.fillMaxWidth().padding(32.dp)) { EmptyHint() } }
                } else {
                    items(state.members, key = { it.userId + "#" + it.roleType }) { member ->
                        MemberCardCoui(member) { menuMember = member }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberCardCoui(member: DormMember, onClick: () -> Unit) {
    val colorScheme = COUITheme.colorScheme
    val phone = member.userTel

    AppCard {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                MemberAvatar(
                    member = member,
                    size = 44.dp,
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                )
                Spacer(Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (phone.isBlank()) {
                                    Modifier
                                } else {
                                    Modifier.clickable(onClick = onClick)
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CouiText(
                            text = member.displayName,
                            style = COUITheme.textStyles.bodyL,
                            color = colorScheme.labelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (phone.isNotBlank()) {
                            // 分隔符与号码分开渲染：下划线只属于号码本身。
                            CouiText(
                                text = " · ",
                                style = COUITheme.textStyles.bodyM,
                                color = colorScheme.labelSecondary,
                                maxLines = 1,
                            )
                            CouiText(
                                text = phone,
                                style = COUITheme.textStyles.bodyM,
                                color = colorScheme.labelSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textDecoration = TextDecoration.Underline,
                            )
                        }
                        if (member.isAdmin) {
                            Spacer(Modifier.width(6.dp))
                            MemberTag(
                                text = stringResource(R.string.dorm_members_admin),
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary,
                            )
                        }
                        if (!member.isEnabled) {
                            Spacer(Modifier.width(6.dp))
                            MemberTag(
                                text = stringResource(R.string.dorm_members_disabled),
                                containerColor = colorScheme.error,
                                contentColor = colorScheme.onError,
                            )
                        }
                    }
                    CouiText(
                        text = stringResource(R.string.dorm_members_location) + "：" +
                            member.location.ifBlank { stringResource(R.string.lock_label_unknown) },
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                    CouiText(
                        text = stringResource(R.string.dorm_members_valid) + "：" + validityText(member),
                        style = COUITheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                    val education = educationText(member)
                    if (education.isNotBlank()) {
                        CouiText(
                            text = education,
                            style = COUITheme.textStyles.bodyS,
                            color = colorScheme.labelSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHint() {
    CouiText(
        text = stringResource(R.string.dorm_members_empty),
        style = COUITheme.textStyles.bodyM,
        color = COUITheme.colorScheme.labelSecondary,
    )
}

private fun android.content.Context.dialPhoneForCoui(phone: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, "tel:$phone".toUri())
    runCatching { startActivity(intent) }.onFailure {
        UiMessageBus.send(
            UiMessage(text = getString(R.string.dorm_members_action_failed), tone = UiMessageTone.Error)
        )
    }
}

private fun android.content.Context.saveContactForCoui(name: String, phone: String) {
    val intent = android.content.Intent(
        android.content.Intent.ACTION_INSERT,
        android.provider.ContactsContract.Contacts.CONTENT_URI,
    ).apply {
        putExtra(android.provider.ContactsContract.Intents.Insert.NAME, name)
        putExtra(android.provider.ContactsContract.Intents.Insert.PHONE, phone)
    }
    runCatching { startActivity(intent) }.onFailure {
        UiMessageBus.send(
            UiMessage(text = getString(R.string.dorm_members_action_failed), tone = UiMessageTone.Error)
        )
    }
}
