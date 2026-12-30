/*
 * 云莓氛围 (YunmeiVibe)
 *
 * 本文件属于 COUI-Itos 引擎（实验）。
 * 与 Material / Miuix 版共享数据与回调，只替换渲染层。
 */

package com.yunmei.vibe.ui.engine.coui.itos.pages.dormmembers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.scroll.rememberCouiOverscrollEffect
import com.itos.coui.shape.CouiShape
import com.yunmei.vibe.R
import com.yunmei.vibe.data.model.DormMember
import com.yunmei.vibe.ui.component.ActionMenuItem
import com.yunmei.vibe.ui.component.UiMessage
import com.yunmei.vibe.ui.component.UiMessageBus
import com.yunmei.vibe.ui.component.UiMessageTone
import com.yunmei.vibe.ui.component.common.AppCard
import com.yunmei.vibe.ui.engine.coui.itos.ItosActionSheet
import com.yunmei.vibe.ui.engine.coui.itos.ItosButtonDefaults
import com.yunmei.vibe.ui.engine.coui.itos.ItosCircularProgressIndicator
import com.yunmei.vibe.ui.engine.coui.itos.ItosIcons
import com.yunmei.vibe.ui.engine.coui.itos.ItosScreenTemplate
import com.yunmei.vibe.ui.engine.coui.itos.ItosText
import com.yunmei.vibe.ui.engine.coui.itos.ItosTextButton
import com.yunmei.vibe.ui.engine.coui.itos.ItosTheme
import com.yunmei.vibe.ui.engine.coui.itos.LocalItosPageContentPadding
import com.yunmei.vibe.ui.screen.dormmembers.CenterHint
import com.yunmei.vibe.ui.screen.dormmembers.DormMembersUiState
import com.yunmei.vibe.ui.screen.dormmembers.MemberAvatar
import com.yunmei.vibe.ui.screen.dormmembers.educationText
import com.yunmei.vibe.ui.screen.dormmembers.validityText

/**
 * 群组成员页（Itos 分支）。
 *
 * 骨架走 [ItosScreenTemplate]（顶栏折叠由模板负责）：Loading / Error 直接摆在正文里，
 * 只有 Success 才建 LazyColumn（内边距用模板的 [LocalItosPageContentPadding]），
 * 与 suqi8 `DormMembersCoui` 的状态分支结构一致；
 * 单条记录 = 一张卡（只有一个 item，卡片组会自动判成 Full，四周圆角），
 * 卡内对齐 suqi8 `DormMembersCoui.MemberCardCoui`：
 * Row(padding 16dp, Top)：头像 44dp + 间距 14dp + Column(spacedBy 4dp)：
 * 标题 Row（姓名 bodyL + " · " bodyM + 手机号 bodyM 次要色带下划线 + 管理员/已停用标签）可点击，
 * 位置 / 有效期 / 学历为 bodyS 次要色。
 */
@Composable
fun DormMembersItos(
    state: DormMembersUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = ItosTheme.colorScheme
    var menuMember by remember { mutableStateOf<DormMember?>(null) }
    // 最近一次非空的目标成员：菜单清空后仍用原标题/条目渲染退场动画，避免闪空或缩短。
    val lastMenuMember = remember { mutableStateOf<DormMember?>(null) }
    LaunchedEffect(menuMember) {
        if (menuMember != null) lastMenuMember.value = menuMember
    }

    ItosScreenTemplate(
        title = stringResource(R.string.dorm_members),
        onBack = onBack,
        // 弹窗必须组合在模板内部的 overlay 槽里：底部面板往最近的宿主注册，
        // 写在模板外面就找不到宿主，点了不会显示。
        overlayContent = {
            // 常驻组合：由 show 驱动显示与退场动画，target 用最近一次非空值兜底。
            val target = menuMember ?: lastMenuMember.value
            if (target != null) {
                ItosActionSheet(
                    show = menuMember != null,
                    title = target.displayName,
                    items = listOf(
                        ActionMenuItem(
                            icon = ItosIcons.Phone,
                            label = stringResource(R.string.dorm_members_dial),
                        ) {
                            menuMember = null
                            context.dialPhoneForItos(target.userTel)
                        },
                        ActionMenuItem(
                            // 云莓产品项，EO无对应（图标待裁决）：ItosEO 无「保存联系人」入口，
                            // 也没有 Contacts 语义图标（ItosIcons.Contacts 是 Material Rounded.Contacts）；
                            // 暂留不改，等设计裁决。
                            icon = ItosIcons.Contacts,
                            label = stringResource(R.string.dorm_members_save_contact),
                        ) {
                            menuMember = null
                            context.saveContactForItos(target.displayName, target.userTel)
                        },
                    ),
                    onDismiss = { menuMember = null },
                )
            }
        },
    ) {
        when (state) {
            DormMembersUiState.Loading -> CenterHint(Modifier.fillMaxWidth().padding(48.dp)) {
                ItosCircularProgressIndicator()
            }

            is DormMembersUiState.Error -> CenterHint(Modifier.fillMaxWidth().padding(48.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ItosText(
                        text = state.message,
                        style = ItosTheme.textStyles.bodyM,
                        color = colorScheme.labelSecondary,
                    )
                    // 对齐 suqi8 DormMembersCoui 的重试：bodyM、主题 primary、40dp 触控，
                    // 官方的透明点击文字；这里用 ItosTextButton（透明样式）+ 8dp 内边距 +
                    // Kit 按压反馈，不手写 clickable，文字对齐/最小宽度由 Kit 按钮负责。
                    ItosTextButton(
                        text = stringResource(R.string.dorm_members_retry),
                        onClick = onRetry,
                        minHeight = 40.dp,
                        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        colors = ItosButtonDefaults.textButtonColorsTransparent(
                            textColor = colorScheme.primary,
                        ),
                        textStyle = ItosTheme.textStyles.bodyM,
                    )
                }
            }

            is DormMembersUiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // 对齐 suqi8 DormMembersCoui.kt:132-137：列表内容上下各多留 8dp。
                // 仍以模板的 LocalItosPageContentPadding 为底（保留顶部折叠留白与横向 insets）；
                // 这里只改列表 contentPadding，不动 AppCard 内边距，避免与 overlays 的 AppCard 改动双计。
                contentPadding = LocalItosPageContentPadding.current.let { padding ->
                    PaddingValues(
                        top = padding.calculateTopPadding() + 8.dp,
                        bottom = padding.calculateBottomPadding() + 8.dp,
                    )
                },
                overscrollEffect = rememberCouiOverscrollEffect(),
            ) {
                if (state.stale) {
                    item(key = "stale") {
                        ItosText(
                            text = stringResource(R.string.dorm_members_stale),
                            style = ItosTheme.textStyles.bodyXS,
                            color = colorScheme.labelSecondary,
                            // 下方紧跟成员 AppCard：它不再自带顶部间距，原有 bottom 8dp 之外再补 13dp
                            // （overlays 约定：非卡项之后的首卡由页面留出 13dp，对齐 EO 顶层项间距）。
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp + 13.dp),
                        )
                    }
                }
                if (state.members.isEmpty()) {
                    item(key = "empty") {
                        CenterHint(Modifier.fillMaxWidth().padding(32.dp)) { EmptyHint() }
                    }
                } else {
                    items(state.members, key = { it.userId + "#" + it.roleType }) { member ->
                        MemberCardItos(member) { menuMember = member }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberCardItos(member: DormMember, onClick: () -> Unit) {
    val colorScheme = ItosTheme.colorScheme
    val phone = member.userTel
    val interaction = remember { MutableInteractionSource() }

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
                                    Modifier
                                        .clickable(
                                            interactionSource = interaction,
                                            indication = null,
                                            onClick = onClick,
                                            role = Role.Button,
                                        )
                                        .couiButtonFeedback(
                                            dark = ItosTheme.isDark,
                                            interactionSource = interaction,
                                            enabled = true,
                                        )
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ItosText(
                            text = member.displayName,
                            style = ItosTheme.textStyles.bodyL,
                            color = colorScheme.labelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (phone.isNotBlank()) {
                            // 分隔符与号码分开渲染：下划线只属于号码本身；颜色与 suqi8 一致为次要色。
                            ItosText(
                                text = " · ",
                                style = ItosTheme.textStyles.bodyM,
                                color = colorScheme.labelSecondary,
                                maxLines = 1,
                            )
                            ItosText(
                                text = phone,
                                style = ItosTheme.textStyles.bodyM,
                                color = colorScheme.labelSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textDecoration = TextDecoration.Underline,
                            )
                        }
                        if (member.isAdmin) {
                            Spacer(Modifier.width(6.dp))
                            MemberTagItos(
                                text = stringResource(R.string.dorm_members_admin),
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary,
                            )
                        }
                        if (!member.isEnabled) {
                            Spacer(Modifier.width(6.dp))
                            MemberTagItos(
                                text = stringResource(R.string.dorm_members_disabled),
                                containerColor = colorScheme.error,
                                contentColor = colorScheme.onError,
                            )
                        }
                    }
                    ItosText(
                        text = stringResource(R.string.dorm_members_location) + "：" +
                            member.location.ifBlank { stringResource(R.string.lock_label_unknown) },
                        style = ItosTheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                    ItosText(
                        text = stringResource(R.string.dorm_members_valid) + "：" + validityText(member),
                        style = ItosTheme.textStyles.bodyS,
                        color = colorScheme.labelSecondary,
                    )
                    val education = educationText(member)
                    if (education.isNotBlank()) {
                        ItosText(
                            text = education,
                            style = ItosTheme.textStyles.bodyS,
                            color = colorScheme.labelSecondary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 成员状态标签：参考 ItosEO `StatusTagCoui` 的原样组合——Kit 没有独立 StatusTag，
 * 用 CouiShape(6dp) 底 + Material3 `labelSmallEmphasized` 文字，内边距 4/2dp。
 * （核心 AppStatusTag 属公共层，不在本次页面范围内改动。）
 */
@Composable
private fun MemberTagItos(text: String, containerColor: Color, contentColor: Color) {
    Box(
        modifier = Modifier
            .padding(end = 4.dp)
            .clip(CouiShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        MaterialText(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelSmallEmphasized,
            maxLines = 1,
        )
    }
}

@Composable
private fun EmptyHint() {
    ItosText(
        text = stringResource(R.string.dorm_members_empty),
        style = ItosTheme.textStyles.bodyM,
        color = ItosTheme.colorScheme.labelSecondary,
    )
}

private fun android.content.Context.dialPhoneForItos(phone: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, "tel:$phone".toUri())
    runCatching { startActivity(intent) }.onFailure {
        UiMessageBus.send(
            UiMessage(text = getString(R.string.dorm_members_action_failed), tone = UiMessageTone.Error)
        )
    }
}

private fun android.content.Context.saveContactForItos(name: String, phone: String) {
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
