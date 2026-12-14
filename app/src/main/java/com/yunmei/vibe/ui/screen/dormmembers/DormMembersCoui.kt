/*
 * 云莓氛围 (YunmeiVibe)
 *
 * 本文件属于 COUI 主题分支（实验）。
 * 与 Material / Miuix 版共享数据与回调，只替换渲染层。
 */

package com.yunmei.vibe.ui.screen.dormmembers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.overlay.OverlayDialog as CouiOverlayDialog
import com.yunmei.vibe.ui.component.coui.couiDialogBlur
import com.yunmei.vibe.ui.component.coui.isCouiBackdropActive
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.DormMember
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.component.common.rememberAppTopBarState
import com.yunmei.vibe.ui.component.coui.CouiScreenTemplate
import com.yunmei.vibe.ui.component.coui.LocalCouiPageContentPadding
import io.github.suqi8.coui.kmp.basic.HorizontalDivider as CouiHorizontalDivider
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.theme.COUITheme
import com.yunmei.vibe.ui.component.coui.HideCouiBottomBarWhileComposed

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

    CouiScreenTemplate(
        title = stringResource(R.string.dorm_members),
        topBar = topBar,
        onBack = onBack,
    ) {
        when (state) {
            DormMembersUiState.Loading -> CenterHint(Modifier.fillMaxWidth().padding(48.dp)) {
                androidx.compose.material3.CircularProgressIndicator(color = colorScheme.primary)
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

    menuMember?.let { target ->
        ActionDialogCoui(
            title = target.displayName,
            onDismiss = { menuMember = null },
            onDial = {
                menuMember = null
                context.dialPhoneForCoui(target.userTel)
            },
            onSaveContact = {
                menuMember = null
                context.saveContactForCoui(target.displayName, target.userTel)
            },
        )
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

/**
 * 成员操作菜单。
 *
 * COUI 没有 material 的 `ActionMenuBottomSheet`，这里用 [CouiWindowDialog] 自排两行——
 * 比复用 Miuix 的 `ActionMenuDialog` 更贴近当前主题。
 */
@Composable
private fun ActionDialogCoui(
    title: String,
    onDismiss: () -> Unit,
    onDial: () -> Unit,
    onSaveContact: () -> Unit,
) {
    // 弹窗期间让底栏让位（COUI 弹窗挂在页面 Scaffold 上，底座在更外层）。
    HideCouiBottomBarWhileComposed()
    val colorScheme = COUITheme.colorScheme
    CouiOverlayDialog(
        show = true,
        // 弹窗挂在根 Scaffold 上，才能采到页面录制的背景模糊。
        backgroundModifier = Modifier.couiDialogBlur(),
        backgroundColor = if (isCouiBackdropActive()) {
            Color.Transparent
        } else {
            COUITheme.colorScheme.backgroundWithCard
        },
        materialStroke = true,
        title = title,
        onDismissRequest = onDismiss,
        content = {
            Column(modifier = Modifier.fillMaxWidth()) {
                CouiHorizontalDivider()
                MenuRowCoui(
                    text = stringResource(R.string.dorm_members_dial),
                    onClick = onDial,
                )
                CouiHorizontalDivider()
                MenuRowCoui(
                    text = stringResource(R.string.dorm_members_save_contact),
                    onClick = onSaveContact,
                )
                CouiHorizontalDivider()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDismiss() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CouiText(
                        text = stringResource(R.string.close),
                        style = COUITheme.textStyles.bodyL,
                        color = colorScheme.primary,
                    )
                }
            }
        },
    )
}

@Composable
private fun MenuRowCoui(text: String, onClick: () -> Unit) {
    val colorScheme = COUITheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CouiText(
            text = text,
            style = COUITheme.textStyles.bodyL,
            color = colorScheme.labelPrimary,
        )
    }
}

private fun android.content.Context.dialPhoneForCoui(phone: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, "tel:$phone".toUri())
    runCatching { startActivity(intent) }.onFailure {
        android.widget.Toast.makeText(
            this,
            getString(R.string.dorm_members_action_failed),
            android.widget.Toast.LENGTH_SHORT,
        ).show()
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
        android.widget.Toast.makeText(
            this,
            getString(R.string.dorm_members_action_failed),
            android.widget.Toast.LENGTH_SHORT,
        ).show()
    }
}
