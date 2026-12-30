// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.itos.coui.icons.CouiIcons
import com.yunmei.vibe.R

/**
 * Itos 引擎的语义图标目录（三轮返工）。
 *
 * 来源优先级：
 * 1. KernelSU-ItosEO 实际使用的 Material 图标（官方 androidx material-icons，唯一蓝本）；
 * 2. ItosEO 无对应、但云莓特有页面需要的语义 → COUI-Kit 官方 `CouiIcons`；
 * 3. 仍找不到对应 → 保留原 Material 图标并标记「待裁决」，不硬换。
 *
 * 注意：`CouiIcons.Filled.*` / `CouiIcons.Outlined.*` 的 getter 是 `@Composable`，
 * 以它们实现的 getter（以及 `ImageVector.vectorResource` 实现的资源图标）只能在
 * `@Composable` 上下文读取；纯 Material 图标的 getter 是普通 `val`，任何上下文都可读。
 * 逐项来源与裁决状态见 `handoff/itos-round3/icon-map.md`。
 */
object ItosIcons {
    object Basic {
        val ArrowRight: ImageVector get() = Icons.AutoMirrored.Rounded.ArrowForward
        val ArrowBack: ImageVector
            @Composable get() = CouiIcons.Outlined.Back

        val Add: ImageVector get() = Icons.Rounded.Add
        val Close: ImageVector get() = Icons.Rounded.Close

        /** ItosEO 的更多菜单用 `Icons.Filled.MoreVert`。 */
        val More: ImageVector get() = Icons.Filled.MoreVert
    }

    /** 相册（Kit 官方，ItosEO 无相册语义；拍相机请用 [Camera]）。 */
    val Album: ImageVector
        @Composable get() = CouiIcons.Filled.Album

    /**
     * 深色模式档位（ItosEO 深色三档的 DARK 档）：复用 ItosEO 自有矢量
     * `manager_coui_theme_moon`（云莓资源名 `ic_itos_theme_moon`）。
     */
    val Background: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_theme_moon)

    /** 深色三档的 SYSTEM 档（ItosEO 用 `Icons.Filled.Brightness4`）。 */
    val ThemeSystem: ImageVector get() = Icons.Filled.Brightness4

    /** 深色三档的 LIGHT 档（ItosEO 用 `Icons.Filled.Brightness7`）。 */
    val ThemeLight: ImageVector get() = Icons.Filled.Brightness7

    /** 行尾进入箭头（旧名兼容别名，同 [Next]：Kit 官方 `Filled.Next`）。 */
    val ChevronForward: ImageVector
        @Composable get() = CouiIcons.Filled.Next

    /** ItosEO 用 `Icons.Outlined.Group` 表示群组/账号；此处沿用 Material `Rounded.Group`（同语义）。 */
    val Community: ImageVector get() = Icons.Rounded.Group

    /**
     * 通讯录 / 用户（保存账号、保存联系人、群组成员）。
     * ItosEO 无此语义：此前误映射 Phone；按 Material 标准语义补 `Contacts`。
     */
    val Contacts: ImageVector get() = Icons.Rounded.Contacts

    /** ItosEO 用 `Icons.Filled.AccountCircle` 表示账号占位。 */
    val ContactsCircle: ImageVector get() = Icons.Filled.AccountCircle

    /** 预测性返回方向（ItosEO 无对应；Kit `Transfer` 表示方向/切换，属按语义近似，待裁决）。 */
    val ConvertFile: ImageVector
        @Composable get() = CouiIcons.Filled.Transfer

    /** ItosEO 用 `Icons.Filled.ContentCopy`。 */
    val Copy: ImageVector get() = Icons.Filled.ContentCopy

    /** ItosEO 用 Kit 官方 `CouiIcons.Filled.Delete`；getter 为 `@Composable`。 */
    val Delete: ImageVector
        @Composable get() = CouiIcons.Filled.Delete

    /** ItosEO 用 `Icons.Outlined.Download`（更新下载、保存日志）。 */
    val Download: ImageVector get() = Icons.Outlined.Download

    /** ItosEO 用 `Icons.Rounded.Star`。 */
    val Favorites: ImageVector get() = Icons.Rounded.Star

    /** 日志/文件。ItosEO 用 `Icons.Filled.Description`；此处沿用 Material `Rounded.Description`（同语义）。 */
    val File: ImageVector get() = Icons.Rounded.Description

    /** 界面风格 / 页面切换手势（Kit 官方 Grid）。 */
    val GridView: ImageVector
        @Composable get() = CouiIcons.Filled.Grid

    /** 首页（填充/选中态），直接复用 ItosEO `manager_coui_home.xml` 的矢量资源。 */
    val Home: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_home)

    /** 首页（线性/未选态），复用 ItosEO `manager_coui_home_outline.xml`。 */
    val HomeOutline: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_home_outline)

    /** 顶栏模糊样式（ItosEO 无对应；Kit `Outlined.LayoutSpliced` 近似）。 */
    val HorizontalSplit: ImageVector
        @Composable get() = CouiIcons.Outlined.LayoutSpliced

    /** ItosEO 用 Kit 官方 `CouiIcons.Filled.Info`；getter 为 `@Composable`。 */
    val Info: ImageVector
        @Composable get() = CouiIcons.Filled.Info

    /**
     * 图层/模糊。ItosEO 只有 `LayersClear`（其 SettingsCoui 里是 kernel umount 卸载语义，
     * 不等同于模糊），无法映射，保留原 Material 待裁决；开源库可用 [BookOpen]。
     */
    val Layers: ImageVector get() = Icons.Rounded.Layers

    /** COUI 开源库（Kit 官方，ItosEO 无该语义）。 */
    val BookOpen: ImageVector
        @Composable get() = CouiIcons.Filled.BookOpen

    /** ItosEO 的 `Icons.Filled.LayersClear`（核实于 SettingsCoui 内核卸载行；仅作通用入口，语义按调用点）。 */
    val LayersClear: ImageVector get() = Icons.Filled.LayersClear

    /** ItosEO 用 `Icons.Outlined.Link`（快速连接）。 */
    val Link: ImageVector get() = Icons.Outlined.Link

    /** 预测性返回手势。ItosEO 无对应，保留原 Material 待裁决。 */
    val ListView: ImageVector get() = Icons.AutoMirrored.Rounded.List

    /** 打卡 / 定位（Kit 官方 Location）。 */
    val Location: ImageVector
        @Composable get() = CouiIcons.Filled.Location

    /** 门锁 / 取码（Kit 官方 Lock）。 */
    val Lock: ImageVector
        @Composable get() = CouiIcons.Filled.Lock

    /** 门锁底栏选中态（Kit 官方 SquareLock；未选仍用 [Lock]）。 */
    val LockSelected: ImageVector
        @Composable get() = CouiIcons.Filled.SquareLock

    /** 设置行尾箭头（Kit 官方 Next；Kit demo DemoPreferenceRows.kt:150 用 Filled.Next）。 */
    val Next: ImageVector
        @Composable get() = CouiIcons.Filled.Next

    /** 下拉/弹出提示箭头（Kit 官方 Popup，同一资源 `coui_pop_up_next`）。 */
    val Popup: ImageVector
        @Composable get() = CouiIcons.Filled.Popup

    /** 通知保留时长（Kit 官方 Bell）。 */
    val Messages: ImageVector
        @Composable get() = CouiIcons.Filled.Bell

    /** 开门记录。ItosEO 无对应，保留原 Material 待裁决。 */
    val Notes: ImageVector get() = Icons.AutoMirrored.Rounded.Notes

    /** 通用勾选/成功。ItosEO 用 `Icons.Rounded.Check`。 */
    val Ok: ImageVector get() = Icons.Rounded.Check

    /** 粘贴链接。ItosEO 无对应，保留原 Material 待裁决。 */
    val Paste: ImageVector get() = Icons.Rounded.ContentPaste

    /** 拨打电话。ItosEO 无实证，保留原 Material 待裁决。 */
    val Phone: ImageVector get() = Icons.Rounded.Phone

    /** 照片/头像/莫奈取色（Kit 官方 Photo；拍照请用 [Camera]）。 */
    val Photos: ImageVector
        @Composable get() = CouiIcons.Filled.Photo

    /** 刷新语义（ItosEO 用 `Icons.Filled.Refresh`）；软件更新行现改用 [CheckUpdate]。 */
    val Refresh: ImageVector get() = Icons.Filled.Refresh

    /** 错误/警告态。ItosEO 用 `Icons.Rounded.Warning`。 */
    val Report: ImageVector get() = Icons.Rounded.Warning

    /** 扫码（Kit 官方 Scan）。 */
    val Scan: ImageVector
        @Composable get() = CouiIcons.Filled.Scan

    /** 液态玻璃效果。ItosEO 无对应，保留原 Material 待裁决。 */
    val ScreenCapture: ImageVector get() = Icons.Rounded.Screenshot

    /** 设置（线性/未选态），复用 ItosEO `manager_coui_settings_outline.xml`。 */
    val Settings: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_settings_outline)

    /** 设置（填充/选中态），复用 ItosEO `manager_coui_settings.xml`。 */
    val SettingsFill: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_settings)

    /** ItosEO 用 `Icons.Filled.Share`。 */
    val Share: ImageVector get() = Icons.Filled.Share

    /** 更新通道。ItosEO 无对应，保留原 Material 待裁决。 */
    val Sort: ImageVector get() = Icons.AutoMirrored.Rounded.Sort

    /** 色彩风格。ItosEO 用 `Icons.Filled.Palette`（主题页）。 */
    val Theme: ImageVector get() = Icons.Filled.Palette

    /** 计时。ItosEO 无实证，保留原 Material 待裁决。 */
    val Timer: ImageVector get() = Icons.Rounded.Timer

    /** 交互/手势/色彩标准调节（Kit 官方 GridSliders）。 */
    val Tune: ImageVector
        @Composable get() = CouiIcons.Filled.GridSliders

    /**
     * 开锁 / 自动开门。ItosEO 未核实该图标；此处保留 Material `LockOpen` 标准语义。
     * 「显示密码」不再用此图标，改用 [Visibility] / [VisibilityOff]。
     */
    val Unlock: ImageVector get() = Icons.Rounded.LockOpen

    /** 上传记录/备份。ItosEO 无对应，保留原 Material 待裁决。 */
    val UploadCloud: ImageVector get() = Icons.Rounded.CloudUpload

    /** 悬浮底栏（ItosEO 无对应；Kit `Outlined.LayoutSpliced` 近似，与 [HorizontalSplit] 同形）。 */
    val VerticalSplit: ImageVector
        @Composable get() = CouiIcons.Outlined.LayoutSpliced

    /** 静音/自动清除。ItosEO 无对应，保留原 Material 待裁决。 */
    val VolumeOff: ImageVector get() = Icons.AutoMirrored.Rounded.VolumeOff

    val VolumeUp: ImageVector get() = Icons.AutoMirrored.Rounded.VolumeUp

    /** 页面缩放。ItosEO 用 `Icons.Rounded.AspectRatio`；保留旧名作兼容别名。 */
    val ZoomOut: ImageVector get() = Icons.Rounded.AspectRatio

    /** 页面缩放（ItosEO 实证名称）。 */
    val AspectRatio: ImageVector get() = Icons.Rounded.AspectRatio

    /** 滑动/滑动消除（ItosEO 用 `Icons.Rounded.Swipe`）；触感借用此图标为待设计裁决项。 */
    val Swipe: ImageVector get() = Icons.Rounded.Swipe

    /** 兼容别名，与 [Swipe] 同值；新代码不再用此名表示触感反馈。 */
    val Haptics: ImageVector get() = Icons.Rounded.Swipe

    // ---- 二轮新增：ItosEO 实证的 Material 图标（生物识别/安全/校验/界面模式）----

    /** ItosEO 用 `Icons.Filled.Fingerprint`。 */
    val Fingerprint: ImageVector get() = Icons.Filled.Fingerprint

    /** ItosEO 用 `Icons.Filled.Security`。 */
    val Security: ImageVector get() = Icons.Filled.Security

    /** ItosEO 用 `Icons.Outlined.Verified`。 */
    val Verified: ImageVector get() = Icons.Outlined.Verified

    /** ItosEO 用 `Icons.Filled.DisplaySettings`（界面模式）。 */
    val DisplaySettings: ImageVector get() = Icons.Filled.DisplaySettings

    // ---- 二轮新增：ItosEO 无此语义，按 Material 标准语义补 ----

    /** 拍照（此前误用相册图标；ItosEO 拍照用标准相机语义，按 Material 标准语义补）。 */
    val Camera: ImageVector get() = Icons.Rounded.PhotoCamera

    /** 显示密码（此前误用 [Unlock]）。ItosEO 无此语义，按 Material 标准语义补。 */
    val Visibility: ImageVector get() = Icons.Rounded.Visibility

    /** 隐藏密码（此前误用 [Unlock]）。ItosEO 无此语义，按 Material 标准语义补。 */
    val VisibilityOff: ImageVector get() = Icons.Rounded.VisibilityOff

    // ---- 三轮新增：ItosEO 实证的图标（自有资源 / 官方 Material / Kit）----

    /** 首页状态卡就绪态（ItosEO `HomeCoui.kt:181` 用自有 `manager_coui_working`）。 */
    val Working: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_working)

    /** 首页状态卡「有门锁但未设默认」（ItosEO `HomeCoui.kt:183` 用 `Icons.Rounded.Block`）。 */
    val Block: ImageVector get() = Icons.Rounded.Block

    /**
     * 解锁记录（ItosEO `SuperUserCoui.kt:127-133` 用 `Icons.AutoMirrored.Outlined.Article`）。
     * 纯 Material getter，普通上下文也可读；旧名 [Notes] 仍保留作兼容。
     */
    val Article: ImageVector get() = Icons.AutoMirrored.Outlined.Article

    /** 自动检查更新（ItosEO `SettingsCoui.kt:82` 用自有 `manager_coui_check_update`）。 */
    val CheckUpdate: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_check_update)

    /** 关于（ItosEO `SettingsCoui.kt:353` 用自有 `manager_coui_settings_about`）。 */
    val About: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_settings_about)

    /** 发送日志（ItosEO `SendLogListItem.kt:126` 用自有 `manager_coui_settings_send_log`）。 */
    val SendLog: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_settings_send_log)

    /** 界面风格（ItosEO `ColorPaletteScreenCoui.kt:218` 用 `Icons.Rounded.Style`）。 */
    val Style: ImageVector get() = Icons.Rounded.Style

    /** 设计服务（ItosEO `ColorPaletteScreenCoui.kt:230` 用 `Icons.Rounded.DesignServices`）。 */
    val DesignServices: ImageVector get() = Icons.Rounded.DesignServices

    /** 展开菜单（ItosEO `ColorPaletteScreenCoui.kt:267` 用 `Icons.AutoMirrored.Rounded.MenuOpen`）。 */
    val MenuOpen: ImageVector get() = Icons.AutoMirrored.Rounded.MenuOpen

    /** 配色预览（ItosEO `ColorPaletteScreenCoui.kt:307` 用 `Icons.Rounded.ViewCarousel`）。 */
    val ViewCarousel: ImageVector get() = Icons.Rounded.ViewCarousel

    /** 保存（ItosEO `SendLogListItem.kt:135` 用 `Icons.Filled.Save`）。 */
    val Save: ImageVector get() = Icons.Filled.Save

    /**
     * 成员（Kit 官方 `CouiIcons.Filled.Users`；ItosEO 无对应，云莓门锁成员行语义）。
     * getter 为 `@Composable`。
     */
    val Users: ImageVector
        @Composable get() = CouiIcons.Filled.Users
}
