/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * COUI 材质模糊（毛玻璃）基建。
 *
 * 这套模糊由 `coui-blur` 提供：先把页面内容录进一个 `LayerBackdrop`，
 * 再由顶栏 / 弹窗 / 按钮等「浮在录制层之上」的组件去采样它。
 * 因此调用顺序很关键：
 *
 * ```
 * CouiBackdropHost { backdrop ->
 *     CouiScaffold(topBar = { AppTopBar(...) }) { padding ->
 *         Box(Modifier.fillMaxSize().couiRecordBackdrop(backdrop)) { 页面内容() }
 *     }
 * }
 * ```
 *
 * 录制层里不能再包含采样者，否则组件会采样到自己（COUI 官方注释同样强调这点）。
 */

package com.yunmei.vibe.ui.component.coui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.MaterialBlendMode
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.blur.MaterialBlurStyle
import io.github.suqi8.coui.kmp.blur.ViewBlurStyle
import io.github.suqi8.coui.kmp.blur.couiMaterialBlur
import io.github.suqi8.coui.kmp.blur.couiViewBlur
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.effect.MaterialBackdropProvider
import io.github.suqi8.coui.kmp.effect.MaterialBackdropSpec
import io.github.suqi8.coui.kmp.effect.MaterialBlurBlendMode
import io.github.suqi8.coui.kmp.effect.MaterialBlurProvider
import io.github.suqi8.coui.kmp.effect.MaterialBlurSpec
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 当前页面录制出来的背景层。
 *
 * 由 [CouiBackdropHost] 下发；`null` 表示当前设备/系统拿不到模糊
 * （API < 33、或运行时不支持 RuntimeShader），此时所有模糊 Modifier 都会原样返回，
 * 组件退化成不透明底色——这正是 COUI 自己的降级方式。
 */
val LocalCouiBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/**
 * 开始录制页面内容，并把录制结果下发给子树。
 *
 * API 33 以下（以及运行时拿不到 RuntimeShader 的设备）**不会**碰 `coui-blur` 的任何类，
 * 而是直接把 `null` 交给 [content]，页面照常渲染，只是没有模糊。
 *
 * 注意：`backdrop` 之所以是可空的，就是因为低版本必须能走「无模糊」分支；
 * 调用方统一用 [couiRecordBackdrop] 挂录制，它在 `null` 时原样返回。
 */
@Composable
fun CouiBackdropHost(
    modifier: Modifier = Modifier,
    content: @Composable (backdrop: LayerBackdrop?) -> Unit,
) {
    // 显式写 SDK 判断（而不是包进工具函数）：这样 lint 能识别 API 33 门控，
    // 低版本连 coui-blur 的 rememberLayerBackdrop 都不会被调用。
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isRuntimeShaderSupported()) {
        CouiBackdropHostApi33(modifier = modifier, content = content)
    } else {
        content(null)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun CouiBackdropHostApi33(
    modifier: Modifier,
    content: @Composable (backdrop: LayerBackdrop?) -> Unit,
) {
    // 官方 2.3.0 的 `rememberBlurBackdrop` 改为 `rememberLayerBackdrop(backgroundColor = ...)`：
    // 底色只在捕获时铺在内容后面，屏幕上仍透出页面本身，不会把内容录两遍。
    // 缺了这层底色，录出来的 layer 在卡片间隙处是全透明的，
    // 顶栏的辉光以 NoBlend 采样这张「有洞的图」，会与下方实时内容叠加成重影，
    // 模糊半径也会把透明区糊成色带。
    val surfaceColor = COUITheme.colorScheme.backgroundWithCard
    val backdrop = rememberLayerBackdrop(backgroundColor = surfaceColor)
    CompositionLocalProvider(LocalCouiBackdrop provides backdrop) {
        content(backdrop)
    }
}

/**
 * 把内容录进 [backdrop]。
 *
 * `backdrop` 为 `null`（低版本 / 无模糊）时原样返回，不做任何额外绘制。
 */
fun Modifier.couiRecordBackdrop(backdrop: LayerBackdrop?): Modifier {
    if (backdrop == null) return this
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    if (!isRuntimeShaderSupported()) return this
    return this.layerBackdrop(backdrop)
}

/**
 * 材质模糊（窗口级）：用于顶栏、弹窗、面板这类「大面积半透明 + 背景虚化」的表面。
 *
 * - [style] 取自 `MaterialBlurDefaults.dialog(isDark)` / `.popup(isDark)` / `.bottomSheet(isDark)`；
 * - 拿不到 [backdrop]、或运行时没有 RuntimeShader 时原样返回，调用方应同时把底色退回不透明，
 *   用 [isCouiBackdropActive] 判断即可。
 */
@Composable
fun Modifier.couiBlurBackdrop(
    style: MaterialBlurStyle,
    shape: Shape = RectangleShape,
    enabled: Boolean = true,
): Modifier {
    val backdrop = LocalCouiBackdrop.current
    if (!enabled || backdrop == null) return this
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    if (!isRuntimeShaderSupported()) return this
    return materialBlurApi33(backdrop, style, shape)
}

/**
 * 视图模糊（组件级）：用于按钮、胶囊、分段控件这类小面积控件。
 */
@Composable
fun Modifier.couiViewBlurBackdrop(
    style: ViewBlurStyle,
    shape: Shape,
    enabled: Boolean = true,
): Modifier {
    val backdrop = LocalCouiBackdrop.current
    if (!enabled || backdrop == null) return this
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return this
    if (!isRuntimeShaderSupported()) return this
    return viewBlurApi33(backdrop, style, shape)
}

/**
 * 当前页面是否真的能用模糊。
 *
 * 调用方用它决定「底色用透明还是退回不透明」：
 * 只有返回 `true` 时，把底色设成 `Color.Transparent` 才是安全的。
 */
@Composable
fun isCouiBackdropActive(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        LocalCouiBackdrop.current != null &&
        isRuntimeShaderSupported()

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.materialBlurApi33(
    backdrop: LayerBackdrop,
    style: MaterialBlurStyle,
    shape: Shape,
): Modifier = couiMaterialBlur(backdrop = backdrop, style = style, shape = shape)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun Modifier.viewBlurApi33(
    backdrop: LayerBackdrop,
    style: ViewBlurStyle,
    shape: Shape,
): Modifier = couiViewBlur(backdrop = backdrop, style = style, shape = shape)

/**
 * 顶栏模糊（COUI `TOP_BAR` 档 → popup 预设）。
 *
 * 拿不到 backdrop 或低版本时返回 [Modifier]，顶栏保持不透明底色。
 */
@Composable
fun Modifier.couiPopupBlur(): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return Modifier
    if (LocalCouiBackdrop.current == null) return Modifier
    if (!isRuntimeShaderSupported()) return Modifier
    return couiBlurBackdrop(
        style = MaterialBlurDefaults.popup(COUITheme.colorScheme.isDark),
    )
}

/**
 * 弹窗 / 面板模糊（`DIALOG` 档 → dialog 预设）。
 */
@Composable
fun Modifier.couiDialogBlur(): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return Modifier
    if (LocalCouiBackdrop.current == null) return Modifier
    if (!isRuntimeShaderSupported()) return Modifier
    return couiBlurBackdrop(
        style = MaterialBlurDefaults.dialog(COUITheme.colorScheme.isDark),
    )
}

/**
 * 底部面板模糊（`BOTTOM_SHEET` 档 → bottomSheet 预设），与官方 `PanelBlur.kt` 的
 * `MaterialBlurDefaults::bottomSheet` 对齐。
 */
@Composable
fun Modifier.couiBottomSheetBlur(): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return Modifier
    if (LocalCouiBackdrop.current == null) return Modifier
    if (!isRuntimeShaderSupported()) return Modifier
    return couiBlurBackdrop(
        style = MaterialBlurDefaults.bottomSheet(COUITheme.colorScheme.isDark),
    )
}

/**
 * 把 COUI 的「视图模糊」接到 [MaterialBackdropProvider] 上，供 `FloatingNavigationBar` 的
 * `materialEffect` 采样。
 *
 * 与官方 Demo `utils/PanelBlur.kt` 的 `rememberMaterialBackdropProvider` 同构：coui-ui 自己
 * **不采集**背景，只在拿到 provider 时把胶囊底色换成模糊；采集由调用方用 coui-blur 完成。
 *
 * @param backdrop 记录「底栏之外的内容」的层；null 时返回 null，底栏退回 COUI 的不透明胶囊色
 */
@Composable
fun rememberCouiMaterialBackdropProvider(backdrop: LayerBackdrop?): MaterialBackdropProvider? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    if (backdrop == null || !isRuntimeShaderSupported()) return null
    return remember(backdrop) {
        MaterialBackdropProvider { spec, shape ->
            Modifier.couiViewBlur(backdrop = backdrop, style = spec.toViewBlurStyle(), shape = shape)
        }
    }
}

private fun MaterialBackdropSpec.toViewBlurStyle(): ViewBlurStyle = ViewBlurStyle(
    blurRadiusPx = blurRadiusPx,
    layer1 = layer1,
    mode1 = mode1,
    layer2 = layer2,
    mode2 = mode2,
)

/**
 * 把 COUI 的「材质模糊（窗口级）」接到 [MaterialBlurProvider] 上，供 `LocalPopupMaterialBlur` /
 * `LocalPanelMaterialBlur` 的消费者采样（列表弹窗、OverlayDialog、OverlayBottomSheet 等）。
 *
 * 与官方 2.3.0 的 `MaterialBlurProvider` 契约一致：coui-ui 自己**不采集**背景，只在拿到非空
 * provider 时把面板底色换成透明并加材质描边；采集由调用方用 coui-blur 的 `layerBackdrop` 完成。
 * 只有确实可绘制（API 33+、有 backdrop、运行时支持 RuntimeShader）才返回非空 provider——
 * 否则返回 `null`，消费者保留不透明底色。`materialBlur` 返回的 `null` 同样表示「画不了」。
 *
 * @param backdrop 记录「面板之外的内容」的层；必须是**不包含**弹窗/面板自身的页面录制层，
 *   否则面板会采样到自己（官方 `LayerBackdrop` 会打印 self-sampling 警告并跳过）。
 */
@Composable
fun rememberCouiMaterialBlurProvider(backdrop: LayerBackdrop?): MaterialBlurProvider? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    if (backdrop == null || !isRuntimeShaderSupported()) return null
    return remember(backdrop) {
        MaterialBlurProvider { spec, shape ->
            Modifier.couiMaterialBlur(
                backdrop = backdrop,
                style = spec.toMaterialBlurStyle(),
                shape = shape,
            )
        }
    }
}

private fun MaterialBlurSpec.toMaterialBlurStyle(): MaterialBlurStyle = MaterialBlurStyle(
    blurRadiusPx = blurRadiusPx,
    mixColor = mixColor,
    blendColor = blendColor,
    blendMode = when (blendMode) {
        MaterialBlurBlendMode.Overlay -> MaterialBlendMode.Overlay
        MaterialBlurBlendMode.ColorDodge -> MaterialBlendMode.ColorDodge
        MaterialBlurBlendMode.GlowOverlay -> MaterialBlendMode.GlowOverlay
        MaterialBlurBlendMode.GlowColorDodge -> MaterialBlendMode.GlowColorDodge
    },
)

/**
 * 页面级「底栏可见性」。
 *
 * COUI 的 `OverlayBottomSheet` / `OverlayDialog` 挂在**页面自己的** Scaffold 上，而底栏挂在
 * 外壳 Scaffold 上，两者是兄弟节点：外壳的 bottomBar 永远画在页面之上，面板就会「插在底栏
 * 下面」。COUI 没有跨 Scaffold 提升 z 序的手段（官方 Demo 的面板都由同一个 Scaffold 托管），
 * 所以这里用「面板打开期间隐藏底栏」来保证层级正确。
 */
@Stable
class CouiBottomBarState {
    private var openOverlays by mutableIntStateOf(0)

    /** 当前是否有面板/弹窗要求底栏让位。 */
    val hidden: Boolean get() = openOverlays > 0

    internal fun push() { openOverlays++ }

    internal fun pop() { openOverlays = (openOverlays - 1).coerceAtLeast(0) }
}

val LocalCouiBottomBarState = staticCompositionLocalOf<CouiBottomBarState?> { null }

/**
 * 在组合期间临时隐藏 COUI 底栏，离开组合自动恢复；调用方不需要自己计数。
 */
@Composable
fun HideCouiBottomBarWhileComposed() {
    val state = LocalCouiBottomBarState.current ?: return
    DisposableEffect(state) {
        state.push()
        onDispose { state.pop() }
    }
}
