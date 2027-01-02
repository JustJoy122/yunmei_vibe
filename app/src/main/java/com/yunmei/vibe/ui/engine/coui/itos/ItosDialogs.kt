/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 Itos（COUI-Kit）引擎的弹窗实现。
 * 参考 KernelSU-ItosEO 的 `DialogCoui.kt` / `DownloadDialogCoui.kt` / `SingleChoiceDialog`：
 * 材质一律走 `rememberCouiWindowBackdrop()` + `CouiDialogDefaults.isMaterialSupported()`，
 * 不再按 `Build.VERSION.SDK_INT >= 33` 自行判断（Kit 自己会在低版本回退纯色面板）。
 */
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionColors
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.dialog.LoadingDialog as CouiLoadingDialog
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.Divider as KitDivider
import com.itos.coui.layout.Item as KitItem
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.radiobutton.CouiRadioButtonDefaults
import com.itos.coui.radiobutton.RadioButton as CouiRadioButton
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme
import com.yunmei.vibe.R
import kotlinx.coroutines.delay

/**
 * 弹窗内容边距：既可直接当 [PaddingValues] 用（`.padding(margin)`），
 * 也把四边拆成 [width] / [height] 供调用方只补横向或纵向。
 */
@Immutable
data class ItosDialogMargin(
    val width: Dp,
    val height: Dp,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp = width
    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp = width
    override fun calculateTopPadding(): Dp = height
    override fun calculateBottomPadding(): Dp = height
}

/** Itos 弹窗的视觉参数，与 COUI-Kit 的 DialogDefaults 对齐。 */
object ItosDialogDefaults {
    val insideMargin: ItosDialogMargin = ItosDialogMargin(width = 24.dp, height = 24.dp)
    val shape: Shape = CouiDialogDefaults.shape
    val maxWidth: Dp = CouiDialogDefaults.maxWidth
    val maxHeight: Dp = CouiDialogDefaults.maxHeight
    val horizontalMargin: Dp = CouiDialogDefaults.horizontalMargin
    val bottomMargin: Dp = CouiDialogDefaults.bottomMargin
    val buttonHeight: Dp = CouiDialogDefaults.buttonHeight
}

/**
 * 破坏性确认按钮配色：保留 ItosEO `DialogCoui.kt:54-64` 的「中性灰底 + 破坏红字」外观，
 * 但全部改由公开语义 API 取值，不再写裸 ARGB：
 * - 表面 / 禁用表面取 `CouiButtonDefaults.secondaryColors(dark)`（中性交互层：深色 onSurface 10%、
 *   浅色 onSurface 8%；Itos 下与 EO 的 neutral 同为 0x1AFFFFFF / 0x14000000，随动态主题走）；
 * - 文字取 `ItosTheme.colorScheme.error`（与 Kit destructive 同源，
 *   跟随配色种子，不再写死 0xFFFF6C61 / 0xFFDB382C）；
 * - 禁用文字取 `CouiDialogDefaults.themeColors(dark).disabledAction`（Kit 对话框语义令牌）。
 *
 * 与 EO 的已知差异（记录，不静默）：EO 在「窗口材质模糊且未被主题染色」时，给表面再叠一层
 * 更亮的白（0x33FFFFFF / 0xA6FFFFFF）；那层来自 Kit internal 的
 * `CouiButtonDefaults.dialogSecondaryColors`，公开 API 取不到，这里统一用 secondaryColors 的
 * 中性层（10% / 8%），材质下会比同框其它次按钮略淡一点；文字与禁用态与 EO 相同。
 */
@Composable
private fun destructiveConfirmColors(dark: Boolean): CouiDialogActionColors {
    val secondary = CouiButtonDefaults.secondaryColors(dark)
    return CouiDialogActionColors(
        surface = secondary.surface,
        content = ItosTheme.colorScheme.error,
        disabledSurface = secondary.disabledSurface,
        disabledContent = CouiDialogDefaults.themeColors(dark).disabledAction,
    )
}

/**
 * Itos 普通弹窗：直接用 COUI-Kit 的 [CouiDialog]，由它绘制轮廓、材质与按钮条。
 *
 * - 显隐走 `visible = show`：关闭后 Kit 保留自己的退场窗口，调用方不要立即移除节点。
 * - 不传 `placement`：Kit `Dialog` 默认落在屏幕下方（Bottom），与参考 `DialogCoui` 一致。
 * - 两枚动作时第一枚是取消（`dismissAction`）、第二枚是确认（`confirmAction`），
 *   与参考 `DialogCoui.kt` 的调用姿势逐字对应；更多动作逐行排布。
 * - [customContent] 是 Kit 的 `content` 槽，没有横向内边距，调用方需自行补
 *   `ItosDialogDefaults.insideMargin.width`，与标题/正文左缘对齐。
 *   该槽已被 Kit 放在它自己的垂直滚动容器里（`Dialog.kt` 里的
 *   `Column(Modifier.weight(1f, fill = false).verticalScroll(...))`），所以自定义内容
 *   只能是普通 Column 内容，不能再套 `verticalScroll` / `LazyColumn` 等垂直滚动容器，
 *   否则内层拿到的是无限最大高度约束，布局时直接抛 IllegalArgumentException。
 * - [destructive] 为 true 时，确认按钮改用参考的破坏性配色（语义 `error` 文字 + 中性表面，
 *   见 [destructiveConfirmColors]），用于删除、清空等确认。
 * - 材质：仅当窗口里有 `LocalCouiMenuBackdrop` 且 Kit 判定支持时启用并传入 backdrop。
 */
@Composable
fun ItosAlertDialog(
    show: Boolean,
    title: String? = null,
    summary: String? = null,
    onDismissRequest: (() -> Unit)? = null,
    actions: List<CouiDialogAction>,
    destructive: Boolean = false,
    customContent: (@Composable () -> Unit)? = null,
) {
    require(actions.isNotEmpty()) { "ItosAlertDialog needs at least one action" }
    val dark = CouiTheme.isDark
    val backdrop = rememberCouiWindowBackdrop()
    val material = if (backdrop != null && CouiDialogDefaults.isMaterialSupported()) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    val destructiveColors = if (destructive) destructiveConfirmColors(dark) else null
    val styled = if (destructiveColors == null) {
        actions
    } else {
        actions.mapIndexed { index, action ->
            val isConfirm = when {
                actions.size == 1 -> true
                actions.size == 2 -> index == 1
                else -> action.style == CouiButtonStyle.Primary
            }
            if (isConfirm) action.copy(colors = destructiveColors) else action
        }
    }
    val content: @Composable ColumnScope.() -> Unit = {
        customContent?.invoke()
    }
    val dismiss = { if (show) onDismissRequest?.invoke() }
    when (styled.size) {
        1 -> CouiDialog(
            onDismissRequest = dismiss,
            confirmAction = styled[0],
            dark = dark,
            title = title,
            message = summary,
            material = material,
            backdrop = backdrop,
            visible = show,
            content = content,
        )
        2 -> CouiDialog(
            onDismissRequest = dismiss,
            confirmAction = styled[1],
            dismissAction = styled[0],
            dark = dark,
            title = title,
            message = summary,
            material = material,
            backdrop = backdrop,
            visible = show,
            content = content,
        )
        else -> CouiDialog(
            onDismissRequest = dismiss,
            actionRows = styled.map { listOf(it) },
            dark = dark,
            title = title,
            message = summary,
            material = material,
            backdrop = backdrop,
            visible = show,
            content = content,
        )
    }
}

/** Itos 加载弹窗：使用 COUI-Kit 的 [CouiLoadingDialog]，保留其材质、转场与无障碍语义。 */
@Composable
fun ItosLoadingDialog(
    show: Boolean,
    message: String? = null,
    onDismissRequest: (() -> Unit)? = null,
) {
    val dark = CouiTheme.isDark
    val backdrop = rememberCouiWindowBackdrop()
    CouiLoadingDialog(
        visible = show,
        message = message ?: stringResource(R.string.processing),
        onDismissRequest = onDismissRequest,
        dark = dark,
        backdrop = backdrop,
        material = if (backdrop != null && CouiDialogDefaults.isMaterialSupported()) {
            CouiDialogDefaults.material(dark)
        } else {
            null
        },
    )
}

/**
 * 列表弹窗的一行。
 *
 * @param selected 是否选中：单选指示器始终渲染；选中项的强调色由调用方经 [textColor] 指定
 *   （云莓惯例传 `ItosTheme.colorScheme.primary`），`Color.Unspecified` 时选中项文本仍取默认主色。
 * @param textColor 选中态强调色（suqi8 `ListDialogItem.textColor` 同为调用方显式指定，默认 Unspecified）；
 *   `Color.Unspecified` 表示不强调（未选中，或选中但沿用默认主色）。
 */
@Immutable
data class ItosListDialogItem(
    val text: String,
    val summary: String? = null,
    val enabled: Boolean = true,
    val selected: Boolean = false,
    val textColor: Color = Color.Unspecified,
)

/**
 * Itos 列表弹窗：Kit `Dialog` 外壳 + 官方 `SingleChoiceDialog` 的行规范。
 *
 * 逐项对照 `SingleChoiceDialog.kt`：
 * - 行容器 `Column(fillMaxWidth().selectableGroup())` + `key(index)`；
 * - 行 `heightIn(min = 60.dp)` + `couiButtonFeedback(dark, interaction, enabled, list = true)`
 *   + `selectable(selected, interaction, indication = null, enabled, Role.RadioButton)`；
 * - 右侧单选指示器始终渲染（未选中是空心圆），间距 16dp，配色取 Kit 默认
 *   （`colorSchemeFor(dark).controlAccent`，`SingleChoiceDialog.kt:149-150`）；
 * - 行内容边距 `horizontal = CouiDialogDefaults.contentPadding (24dp), vertical = 8.dp`；
 * - 分隔线 `startIndent = endIndent = 24dp`，与行文字左缘对齐，颜色取 `colorScheme.outlineVariant`
 *   （`SingleChoiceDialog.kt:179-184`）；
 * - 禁用行文字取 Kit 官方 `CouiDialogDefaults.themeColors(dark).disabledAction`
 *   （dark 0x28FFFFFF / light 0x42000000，`SingleChoiceDialog.kt:156`、`CouiDialogDefaults.kt:105`）。
 *
 * 云莓的条目模型带 summary / 禁用 / 强调色，因此用官方组件组合等价实现，
 * 而不是直接套 `SingleChoiceDialog`（它不支持 summary，且会丢掉「刷新测速」这类非选择动作）。
 * 点击可用行只回调 [onItemClick]，是否收起由调用方决定；底部提供关闭按钮。
 */
@Composable
fun ItosListDialog(
    show: Boolean,
    title: String,
    items: List<ItosListDialogItem>,
    onDismissRequest: () -> Unit,
    onItemClick: (index: Int) -> Unit,
) {
    val dark = CouiTheme.isDark
    val colors = CouiDialogDefaults.themeColors(dark)
    val backdrop = rememberCouiWindowBackdrop()
    val material = if (backdrop != null && CouiDialogDefaults.isMaterialSupported()) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    // 与 Kit SingleChoiceDialog.kt:149-150 同口径：单选配色取 colorSchemeFor(dark).controlAccent。
    val colorScheme = CouiTheme.colorSchemeFor(dark)
    val radioColors = CouiRadioButtonDefaults.colors(colorScheme.controlAccent, dark)
    // 与 Kit SingleChoiceDialog.kt:156 同口径：禁用行取官方 colors.disabledAction（不自造 onSurface alpha）。
    val disabledColor = colors.disabledAction
    val dismiss = { if (show) onDismissRequest() }
    CouiDialog(
        onDismissRequest = dismiss,
        confirmAction = CouiDialogAction(
            text = stringResource(R.string.close),
            onClick = dismiss,
            enabled = show,
            style = CouiButtonStyle.Secondary,
        ),
        dark = dark,
        title = title.takeIf { it.isNotEmpty() },
        material = material,
        backdrop = backdrop,
        visible = show,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            items.forEachIndexed { index, item ->
                key(index) {
                    val selected = item.selected || item.textColor != Color.Unspecified
                    val rowEnabled = item.enabled && show
                    val rowColor = when {
                        !item.enabled -> disabledColor
                        // 强调色只来自调用方显式 textColor（惯例传 ItosTheme.colorScheme.primary）；
                        // 未指定时与 Kit 官方一致取 colors.action（主文字色）。
                        selected -> item.textColor.takeIf { it.isSpecified } ?: colors.action
                        else -> colors.action
                    }
                    val interaction = remember { MutableInteractionSource() }
                    KitItem(
                        modifier = Modifier
                            .heightIn(min = 60.dp)
                            .couiButtonFeedback(
                                dark = dark,
                                interactionSource = interaction,
                                enabled = rowEnabled,
                                list = true,
                            )
                            .selectable(
                                selected = selected,
                                interactionSource = interaction,
                                indication = null,
                                enabled = rowEnabled,
                                role = Role.RadioButton,
                            ) { onItemClick(index) },
                        title = {
                            CouiText(
                                text = item.text,
                                kind = CouiTextKind.ItemTitle,
                                color = rowColor,
                            )
                        },
                        summary = item.summary?.let { summary ->
                            {
                                CouiText(
                                    text = summary,
                                    kind = CouiTextKind.ItemSummary,
                                    color = if (item.enabled) colors.message else disabledColor,
                                )
                            }
                        },
                        trailing = {
                            CouiRadioButton(
                                modifier = Modifier.padding(start = 16.dp),
                                selected = selected,
                                enabled = item.enabled,
                                colors = radioColors,
                            )
                        },
                        enabled = rowEnabled,
                        dark = dark,
                        contentPadding = PaddingValues(
                            horizontal = CouiDialogDefaults.contentPadding,
                            vertical = 8.dp,
                        ),
                    )
                    if (index != items.lastIndex) {
                        KitDivider(
                            startIndent = CouiDialogDefaults.contentPadding,
                            endIndent = CouiDialogDefaults.contentPadding,
                            color = colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kit 弹窗没有退场完成回调：关闭后等它自己的退场窗口过去，再补发一次 [onFinished]。
 *
 * 退场上界取 Kit 的 `centerExitDuration = 150ms`（COUI-Kit dialog/CouiDialogDefaults.kt:53），
 * 这里沿用项目里一直用的 250ms 保守值；首次组合（还没显示过）不会触发。
 * 统一入口，AppDialog / ItosUpdateDialog / SteppedWarningDialog / BackupRestoreSection 共用。
 */
@Composable
fun KitDismissFinishedEffect(show: Boolean, onFinished: (() -> Unit)?) {
    val currentOnFinished = rememberUpdatedState(onFinished)
    var wasShown by remember { mutableStateOf(false) }
    LaunchedEffect(show) {
        if (show) {
            wasShown = true
        } else if (wasShown) {
            wasShown = false
            delay(250)
            currentOnFinished.value?.invoke()
        }
    }
}
