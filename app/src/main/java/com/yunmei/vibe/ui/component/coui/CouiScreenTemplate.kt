/*
 * 云莓氛围 (YunmeiVibe)
 * Copyright (C) 2026 JustJoy
 *
 * 本文件属于 COUI 分支的页面骨架：把「Scaffold + 顶栏 + 滚动行为 + 弹层宿主」
 * 收成一个模板，所有 COUI 页面都以它为入口，避免每页各写一套。
 */

package com.yunmei.vibe.ui.component.coui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yunmei.vibe.ui.component.common.AppTopBar
import com.yunmei.vibe.ui.component.common.AppTopBarState
import com.yunmei.vibe.ui.component.common.appTopBarNestedScroll
import io.github.suqi8.coui.kmp.basic.Scaffold as CouiScaffold
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * COUI 标准页面模板。
 *
 * 负责五件事，页面只需要提供标题与内容：
 * 1. [CouiScaffold] 的 `containerColor` 用 `backgroundWithCard`（有卡片的页面该用这个角色）；
 * 2. 顶栏放进 `topBar` 插槽，[AppTopBar] 已经是独立的 composable，可直接被插槽调用；
 * 3. 内容区消费 `paddingValues` 并挂上 [appTopBarNestedScroll]，保证大标题折叠与内容滚动同步；
 * 4. `popupHost` 用 `Scaffold` 的默认值（`COUIPopupHost()`），下拉菜单、日期选择器等浮层才会挂到根 Scaffold 上；
 * 5. 页面内容由 [CouiBackdropHost] 录制进 `LayerBackdrop`，顶栏与弹窗因此能采到「内容区」的模糊；
 *    API 33 以下自动退化为无模糊，页面照常渲染。
 *
 * 页面里的滚动容器（`LazyColumn` / `Column`）不需要再自己加 `padding`——外层已经消费过了。
 *
 * @param title 顶栏标题
 * @param topBar 由 `rememberAppTopBarState()` 得到的顶栏状态，必须与内容共用同一个
 * @param modifier 外层修饰符
 * @param onBack 返回回调，`null` 时不渲染返回键
 * @param actions 顶栏右侧动作（图标按钮等），默认没有
 * @param bottomBar 底部固定区域（主按钮等），可空
 * @param content 页面内容，已经处理过安全区与滚动行为
 */
@Composable
fun CouiScreenTemplate(
    title: String,
    topBar: AppTopBarState,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    CouiBackdropHost(modifier = modifier) { backdrop ->
        CouiScaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppTopBar(
                    title = title,
                    state = topBar,
                    onBack = onBack,
                    actions = actions,
                )
            },
            bottomBar = bottomBar,
            containerColor = COUITheme.colorScheme.backgroundWithCard,
        ) { paddingValues ->
            ContentWithInsetsAndScroll(
                paddingValues = paddingValues,
                topBar = topBar,
                backdrop = backdrop,
                content = content,
            )
        }
    }
}

@Composable
private fun ContentWithInsetsAndScroll(
    paddingValues: PaddingValues,
    topBar: AppTopBarState,
    backdrop: io.github.suqi8.coui.kmp.blur.LayerBackdrop?,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .appTopBarNestedScroll(topBar)
            // 录制内容区：顶栏与弹窗都从这里采样。
            // 顶栏是 Scaffold 的兄弟节点（后绘制），不会被录进这一层。
            .couiRecordBackdrop(backdrop)
    ) {
        content()
    }
}
