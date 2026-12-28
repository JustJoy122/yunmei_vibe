package com.yunmei.vibe.ui.component.dialog

import android.os.Parcelable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.parcelize.Parcelize
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.common.AppConfirmDialog
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import com.yunmei.vibe.ui.engine.coui.itos.ItosLoadingDialog
import kotlin.coroutines.resume

private const val TAG = "DialogComponent"

interface ConfirmDialogVisuals : Parcelable {
    val title: String
    val content: String?
    val isMarkdown: Boolean
    val isHtml: Boolean
    val confirm: String?
    val dismiss: String?
    /** 危险操作（删除、注销等）：确认按钮用错误色，两侧主题各自解释。 */
    val destructive: Boolean
}

@Parcelize
private data class ConfirmDialogVisualsImpl(
    override val title: String,
    override val content: String?,
    override val isMarkdown: Boolean,
    override val isHtml: Boolean,
    override val confirm: String?,
    override val dismiss: String?,
    override val destructive: Boolean = false,
) : ConfirmDialogVisuals {
    companion object {
        val Empty: ConfirmDialogVisuals = ConfirmDialogVisualsImpl(
            title = "",
            content = "",
            isMarkdown = false,
            isHtml = false,
            confirm = null,
            dismiss = null,
            destructive = false,
        )
    }
}

/**
 * 构造一份 [ConfirmDialogVisuals]。
 *
 * 直接调 [AppConfirmDialog] 的调用方（不经过 `ConfirmDialogHandle`）用它拼参数，
 * 避免把 `ConfirmDialogVisualsImpl` 变成公开类型。
 */
fun confirmDialogVisuals(
    title: String,
    content: String? = null,
    isMarkdown: Boolean = false,
    isHtml: Boolean = false,
    confirm: String? = null,
    dismiss: String? = null,
    destructive: Boolean = false,
): ConfirmDialogVisuals = ConfirmDialogVisualsImpl(
    title = title,
    content = content,
    isMarkdown = isMarkdown,
    isHtml = isHtml,
    confirm = confirm,
    dismiss = dismiss,
    destructive = destructive,
)

interface DialogHandle {
    val isShown: Boolean
    val dialogType: String
    fun show()
    fun hide()
}

interface LoadingDialogHandle : DialogHandle {
    suspend fun <R> withLoading(block: suspend () -> R): R
    fun showLoading()
}

sealed interface ConfirmResult {
    object Confirmed : ConfirmResult
    object Canceled : ConfirmResult
}

interface ConfirmDialogHandle : DialogHandle {
    val visuals: ConfirmDialogVisuals

    fun showConfirm(
        title: String,
        content: String? = null,
        markdown: Boolean = false,
        html: Boolean = false,
        confirm: String? = null,
        dismiss: String? = null,
        destructive: Boolean = false
    )

    suspend fun awaitConfirm(
        title: String,
        content: String? = null,
        markdown: Boolean = false,
        html: Boolean = false,
        confirm: String? = null,
        dismiss: String? = null,
        destructive: Boolean = false
    ): ConfirmResult

    /**
     * 等待确认框的退场动画结束（COUI 的 OverlayDialog 异步退场；Miuix / Material 立即返回）。
     *
     * 必须在 [awaitConfirm] 返回之后调用。结果到达时会在收起 `visible` 的同一处创建等待信号，
     * 所以即使 `onDismissFinished` 早于本调用到达也不会丢事件；已有新弹窗在显示时的过期回调会被忽略。
     */
    suspend fun awaitDismissFinished()

    /** 由 [AppConfirmDialog] 的 COUI 分支在退场动画结束后调用；调用方不需要直接调用。 */
    fun onDismissFinished()
}

private abstract class DialogHandleBase(
    val visible: MutableState<Boolean>,
    val coroutineScope: CoroutineScope
) : DialogHandle {
    override val isShown: Boolean
        get() = visible.value

    override fun show() {
        coroutineScope.launch {
            visible.value = true
        }
    }

    final override fun hide() {
        coroutineScope.launch {
            visible.value = false
        }
    }

    override fun toString(): String {
        return dialogType
    }
}

private class LoadingDialogHandleImpl(
    visible: MutableState<Boolean>,
    coroutineScope: CoroutineScope
) : LoadingDialogHandle, DialogHandleBase(visible, coroutineScope) {
    override suspend fun <R> withLoading(block: suspend () -> R): R {
        return coroutineScope.async {
            try {
                visible.value = true
                block()
            } finally {
                visible.value = false
            }
        }.await()
    }

    override fun showLoading() {
        show()
    }

    override val dialogType: String get() = "LoadingDialog"
}

typealias NullableCallback = (() -> Unit)?

interface ConfirmCallback {

    val onConfirm: NullableCallback

    val onDismiss: NullableCallback

    val isEmpty: Boolean get() = onConfirm == null && onDismiss == null

    companion object {
        operator fun invoke(
            onConfirmProvider: () -> NullableCallback,
            onDismissProvider: () -> NullableCallback
        ): ConfirmCallback {
            return object : ConfirmCallback {
                override val onConfirm: NullableCallback
                    get() = onConfirmProvider()
                override val onDismiss: NullableCallback
                    get() = onDismissProvider()
            }
        }
    }
}

private class ConfirmDialogHandleImpl(
    visible: MutableState<Boolean>,
    coroutineScope: CoroutineScope,
    callback: ConfirmCallback,
    initialVisuals: ConfirmDialogVisuals = ConfirmDialogVisualsImpl.Empty,
    private val resultFlow: ReceiveChannel<ConfirmResult>,
    /** 当前主题是否会回传 `onDismissFinished`（仅 COUI）。 */
    private val dismissFinishedExpected: () -> Boolean = { false },
) : ConfirmDialogHandle, DialogHandleBase(visible, coroutineScope) {
    private val visualsState = mutableStateOf(initialVisuals)
    override val visuals: ConfirmDialogVisuals get() = visualsState.value

    private class ResultCollector(
        private val callback: ConfirmCallback
    ) : FlowCollector<ConfirmResult> {
        fun handleResult(result: ConfirmResult) {
                when (result) {
                ConfirmResult.Confirmed -> onConfirm()
                ConfirmResult.Canceled -> onDismiss()
            }
        }

        fun onConfirm() {
            callback.onConfirm?.invoke()
        }

        fun onDismiss() {
            callback.onDismiss?.invoke()
        }

        override suspend fun emit(value: ConfirmResult) {
            handleResult(value)
        }
    }

    private val resultCollector = ResultCollector(callback)

    private var awaitContinuation: CancellableContinuation<ConfirmResult>? = null

    /** 每次结果到达时重建；COUI 退场结束回调把它补全，其它主题初始即为已完成。 */
    private var dismissFinishedSignal = CompletableDeferred<Unit>().apply { complete(Unit) }

    /** 极端情况下退场回调早于结果被收集协程处理：记下来，建新信号时直接补全，避免挂死。 */
    private var exitFinishedPending = false

    /**
     * 每个弹窗周期只接受首个结果：COUI 退场动画期间按钮/蒙层仍可能再次发来结果，
     * 若继续处理会重建 dismissFinishedSignal，让 [awaitDismissFinished] 等不到本次退场完成。
     */
    private var resultAccepted = false

    private val isCallbackEmpty = callback.isEmpty

    init {
        coroutineScope.launch {
            resultFlow
                .consumeAsFlow()
                .onEach { result ->
                    // 重复结果（退场期间再次点按钮/蒙层/返回）直接忽略：不重建信号、不重复回调、不重复 resume。
                    if (resultAccepted) return@onEach
                    resultAccepted = true
                    // 先同步收起，再唤醒等待者：等待者被唤醒后会立刻发起下一次 showConfirm，
                    // 若收起动作是异步 launch（hide() 的实现），可能晚于下一次 show 执行，
                    // 把刚弹出的下一级对话框又盖掉。连续多级确认（如门锁的危险开关）依赖这个顺序。
                    visible.value = false
                    // 在唤醒等待者之前就建好新的退场信号：等待者在 awaitConfirm 返回后调用
                    // awaitDismissFinished() 时一定能拿到本次弹窗对应的信号，不会丢事件或挂死。
                    val alreadyFinished = exitFinishedPending
                    exitFinishedPending = false
                    dismissFinishedSignal = if (dismissFinishedExpected() && !alreadyFinished) {
                        CompletableDeferred()
                    } else {
                        CompletableDeferred<Unit>().apply { complete(Unit) }
                    }
                    awaitContinuation?.let {
                        awaitContinuation = null
                        if (it.isActive) {
                            it.resume(result)
                        }
                    }
                }
                .collect(resultCollector)
        }
    }

    private suspend fun awaitResult(): ConfirmResult {
        return suspendCancellableCoroutine {
            awaitContinuation = it.apply {
                if (isCallbackEmpty) {
                    invokeOnCancellation {
                        visible.value = false
                    }
                }
            }
        }
    }

    fun updateVisuals(visuals: ConfirmDialogVisuals) {
        visualsState.value = visuals
    }

    /**
     * 由 [AppConfirmDialog] 的 COUI 分支在 OverlayDialog 退场动画结束后回调。
     * 若已有新弹窗重新显示（`visible == true`），这是上一轮的过期回调，忽略。
     */
    override fun onDismissFinished() {
        if (!visible.value) {
            exitFinishedPending = true
            dismissFinishedSignal.complete(Unit)
        }
    }

    override suspend fun awaitDismissFinished() {
        dismissFinishedSignal.await()
    }

    override fun show() {
        if (visuals !== ConfirmDialogVisualsImpl.Empty) {
            // 新一次确认开始：允许接受本轮首个结果，并清掉上一轮可能遗留的「退场完成」标记。
            resultAccepted = false
            exitFinishedPending = false
            super.show()
        } else {
            throw UnsupportedOperationException("can't show confirm dialog with the Empty visuals")
        }
    }

    override fun showConfirm(
        title: String,
        content: String?,
        markdown: Boolean,
        html: Boolean,
        confirm: String?,
        dismiss: String?,
        destructive: Boolean
    ) {
        coroutineScope.launch {
            updateVisuals(ConfirmDialogVisualsImpl(title, content, markdown, html, confirm, dismiss, destructive))
            show()
        }
    }

    override suspend fun awaitConfirm(
        title: String,
        content: String?,
        markdown: Boolean,
        html: Boolean,
        confirm: String?,
        dismiss: String?,
        destructive: Boolean
    ): ConfirmResult {
        coroutineScope.launch {
            updateVisuals(ConfirmDialogVisualsImpl(title, content, markdown, html, confirm, dismiss, destructive))
            show()
        }
        return awaitResult()
    }

    override val dialogType: String get() = "ConfirmDialog"

    override fun toString(): String {
        return "${super.toString()}(visuals: $visuals)"
    }

    companion object {
        fun Saver(
            visible: MutableState<Boolean>,
            coroutineScope: CoroutineScope,
            callback: ConfirmCallback,
            resultChannel: ReceiveChannel<ConfirmResult>,
            dismissFinishedExpected: () -> Boolean,
        ) = Saver<ConfirmDialogHandle, ConfirmDialogVisuals>(
            save = {
                it.visuals
            },
            restore = {
                            ConfirmDialogHandleImpl(visible, coroutineScope, callback, it, resultChannel, dismissFinishedExpected)
            }
        )
    }
}

@Composable
fun rememberLoadingDialog(): LoadingDialogHandle {
    val visible = remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    when (LocalUiMode.current) {
        UiMode.Miuix -> LoadingDialogMiuix(visible)
        UiMode.Coui -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            LoadingDialogItos(visible)
        } else {
            LoadingDialogCoui(visible)
        }
        else -> LoadingDialogMaterial(visible)
    }

    return remember {
        LoadingDialogHandleImpl(visible, coroutineScope)
    }
}

/**
 * Itos 加载弹窗：不可取消（onDismissRequest = null）+ ItosCircularProgressIndicator，
 * 不使用 suqi8 CouiOverlayLoadingDialog。普通可交互弹窗走 COUI-Kit，只有无按钮的加载态
 * 使用 ItosLoadingDialog 的轻量窗口。
 */
@Composable
private fun LoadingDialogItos(showDialog: MutableState<Boolean>) {
    ItosLoadingDialog(
        show = showDialog.value,
        onDismissRequest = null,
    )
}

@Composable
private fun rememberConfirmDialog(visuals: ConfirmDialogVisuals, callback: ConfirmCallback): ConfirmDialogHandle {
    val visible = rememberSaveable {
        mutableStateOf(false)
    }
    val coroutineScope = rememberCoroutineScope()
    val resultChannel = remember {
        Channel<ConfirmResult>()
    }

    val dismissFinishedExpected = rememberUpdatedState(LocalUiMode.current == UiMode.Coui)

    val handle = rememberSaveable(
        saver = ConfirmDialogHandleImpl.Saver(visible, coroutineScope, callback, resultChannel) { dismissFinishedExpected.value },
        init = {
            ConfirmDialogHandleImpl(visible, coroutineScope, callback, visuals, resultChannel) { dismissFinishedExpected.value }
        }
    )

    AppConfirmDialog(
        visuals = handle.visuals,
        confirm = { coroutineScope.launch { resultChannel.send(ConfirmResult.Confirmed) } },
        dismiss = { coroutineScope.launch { resultChannel.send(ConfirmResult.Canceled) } },
        showDialog = visible,
        onDismissFinished = { handle.onDismissFinished() },
    )

    return handle
}

@Composable
fun rememberConfirmCallback(onConfirm: NullableCallback, onDismiss: NullableCallback): ConfirmCallback {
    val currentOnConfirm by rememberUpdatedState(newValue = onConfirm)
    val currentOnDismiss by rememberUpdatedState(newValue = onDismiss)
    return remember {
        ConfirmCallback({ currentOnConfirm }, { currentOnDismiss })
    }
}

@Composable
fun rememberConfirmDialog(onConfirm: NullableCallback = null, onDismiss: NullableCallback = null): ConfirmDialogHandle {
    return rememberConfirmDialog(rememberConfirmCallback(onConfirm, onDismiss))
}

@Composable
fun rememberConfirmDialog(callback: ConfirmCallback): ConfirmDialogHandle {
    return rememberConfirmDialog(ConfirmDialogVisualsImpl.Empty, callback)
}
