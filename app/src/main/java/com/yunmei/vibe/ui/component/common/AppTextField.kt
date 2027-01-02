package com.yunmei.vibe.ui.component.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import com.itos.coui.textfield.TextField as KitTextField
import com.yunmei.vibe.ui.LocalUiMode
import com.yunmei.vibe.ui.UiMode
import com.yunmei.vibe.ui.component.material.SegmentedTextField
import com.yunmei.vibe.ui.component.miuix.EditText
import com.yunmei.vibe.ui.engine.CouiEngine
import com.yunmei.vibe.ui.engine.LocalCouiEngine
import io.github.suqi8.coui.kmp.basic.TextField as CouiTextField

/**
 * 单行文本输入的统一中间件。
 *
 * 两套主题的表单输入在云莓里早就是「无描边、标签在左、值在右、下划线提示」的同一套观感：
 * - Material 侧是自研 [SegmentedTextField]（分段卡片里的一行，占位符是个 `@Composable`）；
 * - Miuix 侧是 miuix 的 [EditText]（preference 行，占位符是纯字符串 `textHint`）。
 *
 * 因为两边对「占位符」与「只读」的表达方式不同，这里统一成：
 * - [placeholder] 用字符串，Material 分支包成 `{ Text(placeholder) }`；
 * - [readOnly] 在 Material 分支传给 `readOnly`，在 Miuix 分支退化成 `enabled = false`
 *   （miuix 的 `EditText` 没有 readOnly 参数，这是两边观感最接近的等价物，
 *   现有页面本来就是这么用的：Material 传 `readOnly = true`、Miuix 传 `enabled = false`）。
 *
 * 不提供 `trailingContent`：miuix `EditText` 没有尾部插槽，暴露一个只在 Material 生效的参数
 * 会让两边布局悄悄分叉；需要尾部按钮时请在外面自己套一层 `Row`。
 */
@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> SegmentedTextField(
            modifier = modifier,
            label = label,
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            isError = isError,
            placeholder = if (placeholder.isEmpty()) {
                { Text("") }
            } else {
                { Text(placeholder) }
            },
        )

        UiMode.Miuix -> EditText(
            title = label,
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            textHint = placeholder,
            enabled = enabled && !readOnly,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            isError = isError,
        )

        else -> if (LocalCouiEngine.current == CouiEngine.CouiItos) {
            // Itos 引擎：Kit 官方 TextField（标题在左/上、下划线提示，材质与配色来自 CouiTheme）。
            // Kit TextField 没有 isError 参数（只有错误计数用色），保留参数兼容调用方，错误态由
            // 调用方在文案/外部提示里表达（登记为 Kit 缺口）。
            KitTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                readOnly = readOnly,
                minLines = 1,
                maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
                title = label.ifEmpty { null },
                placeholder = placeholder.ifEmpty { null },
            )
        } else {
            CouiTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                label = label,
                // COUI 没有独立的 placeholder 参数，靠「标签在空态时下沉成占位符」实现，
                // 所以这里的 placeholder 只在标签为空时才用得上。
                useLabelAsPlaceholder = true,
                enabled = enabled,
                readOnly = readOnly,
                isError = isError,
                singleLine = singleLine,
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
            )
        }
    }
}
