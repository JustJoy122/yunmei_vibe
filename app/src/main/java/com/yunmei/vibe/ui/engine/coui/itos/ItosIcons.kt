// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.itos.coui.icons.CouiIcons
import com.yunmei.vibe.R

/**
 * Itos 引擎的语义图标目录（第 4 轮按用户裁决收敛）。
 *
 * 来源优先级：
 * 1. 云莓对应语义在 suqi8 COUI 页面/组件有图标时以 suqi8 为准：suqi8 扩展矢量
 *    （`coui-icons` extended）本地化为 [ItosCouiVectors] / [ItosExtendedIcons]；
 *    suqi8 自身用 Material，或对应页面没有该图标时，才保留 ItosEO 的同语义图标。
 * 2. ItosEO 有实际使用、且 suqi8 也使用 Material 或没有对应图标的通用语义（如
 *    [ThemeSystem]、[ThemeLight]、[Block]、[Swipe]），保留 ItosEO 的 Material 来源。
 * 3. 两者都没有的云莓产品语义，优先 COUI-Kit 官方 `CouiIcons`。
 *
 * 注意：`CouiIcons.Filled.*` / `CouiIcons.Outlined.*` 的 getter 是 `@Composable`，
 * 以它们实现的 getter（以及 `ImageVector.vectorResource` 实现的资源图标）只能在
 * `@Composable` 上下文读取；纯 Material 图标的 getter 是普通 `val`，任何上下文都可读。
 * 第 4 轮逐项对照与证据见 `handoff/itos-round4/audit-common.md` 与 `closure.md`。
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

    /** 相册（Kit 官方，ItosEO 无相册语义；相机菜单项与 suqi8 一样使用 [Photos]）。 */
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

    /**
     * 社区/群组：suqi8 扩展矢量 `extended/Community.kt` 的本地化副本（字形来源 ColorOS
     * `rcs_ic_chatbot_sms`）。suqi8 页面 `CodeAndSignSettingsCoui.kt:70` 在
     * 「未保存账号时使用首个账号」行用 `COUIIcons.Community`，对齐之。
     */
    val Community: ImageVector get() = ItosExtendedIcons.Community

    /**
     * 通讯录 / 成员（门锁成员动作、通讯录页、登录页）。
     * ItosEO 无对应页面，以 suqi8 为准：suqi8 锁页 `LocksCoui.kt:190` 用 `COUIIcons.Contacts`。
     * 本地化自 suqi8 扩展矢量 `extended/Contacts.kt`（ColorOS `ic_edit_go_contact`），
     * 不再用 Material `Rounded.Contacts`。来源见文件末尾 `ItosExtendedIcons`。
     */
    val Contacts: ImageVector get() = ItosExtendedIcons.Contacts

    /**
     * 账号 / 成员占位头像：suqi8 扩展矢量 `extended/ContactsCircle.kt` 的本地化副本
     * （ColorOS `settings_search_usercenter_default_profile_ic`）；suqi8 锁页与登录页均用它。
     */
    val ContactsCircle: ImageVector get() = ItosExtendedIcons.ContactsCircle

    /** 预测性返回方向（ItosEO 无对应；Kit `Transfer` 表示方向/切换，属按语义近似，待裁决）。 */
    val ConvertFile: ImageVector
        @Composable get() = CouiIcons.Filled.Transfer

    /** 复制：suqi8 锁详情用 `COUIIcons.Copy`，本地化自 extended/Copy.kt。 */
    val Copy: ImageVector get() = ItosCouiVectors.Copy

    /** ItosEO 用 Kit 官方 `CouiIcons.Filled.Delete`；getter 为 `@Composable`。 */
    val Delete: ImageVector
        @Composable get() = CouiIcons.Filled.Delete

    /** 下载/保存：suqi8 保存日志与更新源入口用 `COUIIcons.Download`，本地化自 extended/Download.kt。 */
    val Download: ImageVector get() = ItosCouiVectors.Download

    /** 设为默认：suqi8 锁详情用 `COUIIcons.Favorites`，本地化自 extended/Favorites.kt。 */
    val Favorites: ImageVector get() = ItosCouiVectors.Favorites

    /** 文件/日志：suqi8 关于、设置、交互页用 `COUIIcons.File`，本地化自 extended/File.kt。 */
    val File: ImageVector get() = ItosCouiVectors.File

    /** 界面风格 / 页面切换手势（Kit 官方 Grid）。 */
    val GridView: ImageVector
        @Composable get() = CouiIcons.Filled.Grid

    /** 首页（填充/选中态），直接复用 ItosEO `manager_coui_home.xml` 的矢量资源。 */
    val Home: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_home)

    /** 首页（线性/未选态），复用 ItosEO `manager_coui_home_outline.xml`。 */
    val HomeOutline: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_home_outline)

    /** 顶栏模糊样式（ItosEO 无对应页面；以 suqi8 `COUIIcons.HorizontalSplit` 为准）。 */
    val HorizontalSplit: ImageVector get() = ItosCouiVectors.HorizontalSplit

    /** ItosEO 用 Kit 官方 `CouiIcons.Filled.Info`；getter 为 `@Composable`。 */
    val Info: ImageVector
        @Composable get() = CouiIcons.Filled.Info

    /**
     * 图层/模糊。ItosEO 只有 `LayersClear`（其 SettingsCoui 里是 kernel umount 卸载语义，
     * 不等同于模糊）；以 suqi8 `COUIIcons.Layers` 为准。
     */
    val Layers: ImageVector get() = ItosCouiVectors.Layers

    /** COUI 开源库（Kit 官方，ItosEO 无该语义）。 */
    val BookOpen: ImageVector
        @Composable get() = CouiIcons.Filled.BookOpen

    /** ItosEO 的 `Icons.Filled.LayersClear`（核实于 SettingsCoui 内核卸载行；仅作通用入口，语义按调用点）。 */
    val LayersClear: ImageVector get() = Icons.Filled.LayersClear

    /** 快速连接：suqi8 解锁设置用 `COUIIcons.Link`，本地化自 extended/Link.kt。 */
    val Link: ImageVector get() = ItosCouiVectors.Link

    /** 预测性返回手势：suqi8 交互页用 `COUIIcons.ListView`，本地化自 extended/ListView.kt。 */
    val ListView: ImageVector get() = ItosCouiVectors.ListView

    /** 打卡 / 定位（Kit 官方 Location）。 */
    val Location: ImageVector
        @Composable get() = CouiIcons.Filled.Location

    /** 门锁 / 取码（Kit 官方 Lock）。 */
    val Lock: ImageVector
        @Composable get() = CouiIcons.Filled.Lock

    /** 设置行尾箭头（Kit 官方 Next；Kit demo DemoPreferenceRows.kt:150 用 Filled.Next）。 */
    val Next: ImageVector
        @Composable get() = CouiIcons.Filled.Next

    /** 下拉/弹出提示箭头（Kit 官方 Popup，同一资源 `coui_pop_up_next`）。 */
    val Popup: ImageVector
        @Composable get() = CouiIcons.Filled.Popup

    /** 通知保留时长（Kit 官方 Bell）。 */
    val Messages: ImageVector
        @Composable get() = CouiIcons.Filled.Bell

    /**
     * 开门记录：suqi8 扩展矢量 `extended/Notes.kt` 的本地化副本
     * （ColorOS `color_menu_ic_note_normal`）。suqi8 门锁页入口用 `COUIIcons.Notes`；
     * ItosEO 的 Material Article 只是近似文档图标，不作为云莓 Itos 的最终字形。
     */
    val Notes: ImageVector get() = ItosExtendedIcons.Notes

    /**
     * 通用勾选/成功：suqi8 扩展矢量 `extended/Ok.kt` 的本地化副本
     * （ColorOS `coui_menu_ic_save_normal`，suqi8 demo 的状态/确认图标用 `COUIIcons.Ok`）。
     */
    val Ok: ImageVector get() = ItosExtendedIcons.Ok

    /**
     * 粘贴链接：suqi8 扩展矢量 `extended/Paste.kt` 的本地化副本（ColorOS `note_ic_paste`）。
     * Kit 无对应图标，保留本地矢量。
     */
    val Paste: ImageVector get() = ItosExtendedIcons.Paste

    /** 拨打电话（COUI-Kit 官方 `CouiIcons.Filled.Phone`，`coui_phone_filled`）。 */
    val Phone: ImageVector
        @Composable get() = CouiIcons.Filled.Phone

    /** 照片/头像/莫奈取色/相机菜单项（Kit 官方 Photo，与 suqi8 相机项的 COUIIcons.Photos 对应）。 */
    val Photos: ImageVector
        @Composable get() = CouiIcons.Filled.Photo

    /** 刷新/软件更新：suqi8 对应入口用 `COUIIcons.Refresh`，本地化自 extended/Refresh.kt。 */
    val Refresh: ImageVector get() = ItosCouiVectors.Refresh

    /**
     * 错误/警告态：suqi8 扩展矢量 `extended/Report.kt` 的本地化副本
     * （ColorOS `main_intercept`，suqi8 demo 的错误/警示图标用 `COUIIcons.Report`）。
     */
    val Report: ImageVector get() = ItosExtendedIcons.Report

    /** 扫码（Kit 官方 Scan）。 */
    val Scan: ImageVector
        @Composable get() = CouiIcons.Filled.Scan

    /** 液态玻璃效果。ItosEO 无对应；以 suqi8 `COUIIcons.ScreenCapture` 为准。 */
    val ScreenCapture: ImageVector get() = ItosCouiVectors.ScreenCapture

    /** 设置（线性/未选态），复用 ItosEO `manager_coui_settings_outline.xml`。 */
    val Settings: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_settings_outline)

    /** 设置（填充/选中态），复用 ItosEO `manager_coui_settings.xml`。 */
    val SettingsFill: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_settings)

    /** 分享：suqi8 扩展矢量 `extended/Share.kt` 的本地化副本（ColorOS `menu_ic_about_share_normal`）。 */
    val Share: ImageVector get() = ItosExtendedIcons.Share

    /** 更新通道：suqi8 软件更新用 `COUIIcons.Sort`，本地化自 extended/Sort.kt。 */
    val Sort: ImageVector get() = ItosCouiVectors.Sort

    /** 色彩风格。ItosEO 用 `Palette`；云莓设置入口与 suqi8 `COUIIcons.Theme` 对齐。 */
    val Theme: ImageVector get() = ItosCouiVectors.Theme

    /**
     * 计时：suqi8 扩展矢量 `extended/Timer.kt` 的本地化副本（ColorOS `tab_timer`）。
     * Kit 无对应图标，保留本地矢量。
     */
    val Timer: ImageVector get() = ItosExtendedIcons.Timer

    /** 交互/手势/色彩标准调节（Kit 官方 GridSliders）。 */
    val Tune: ImageVector
        @Composable get() = CouiIcons.Filled.GridSliders

    /** 开锁/自动连接/解锁设置：suqi8 对应入口用 `COUIIcons.Unlock`，本地化自 extended/Unlock.kt。 */
    val Unlock: ImageVector get() = ItosCouiVectors.Unlock

    /**
     * 上传记录/备份：suqi8 扩展矢量 `extended/UploadCloud.kt` 的本地化副本
     * （ColorOS `drawable/color_tool_menu_ic_upload_cloud`）。Kit 无对应图标，保留本地矢量。
     */
    val UploadCloud: ImageVector get() = ItosExtendedIcons.UploadCloud

    /** 悬浮底栏（ItosEO 无对应页面；以 suqi8 `COUIIcons.VerticalSplit` 为准）。 */
    val VerticalSplit: ImageVector get() = ItosCouiVectors.VerticalSplit

    /** 静音/自动清除：suqi8 交互页用 `COUIIcons.VolumeOff`，本地化自 extended/VolumeOff.kt。 */
    val VolumeOff: ImageVector get() = ItosCouiVectors.VolumeOff

    /** 触感反馈：suqi8 交互页用 `COUIIcons.VolumeUp`，本地化自 extended/VolumeUp.kt。 */
    val VolumeUp: ImageVector get() = ItosCouiVectors.VolumeUp

    /** 页面缩放：suqi8 视觉与主题页用 `COUIIcons.ZoomOut`，本地化自 extended/ZoomOut.kt。 */
    val ZoomOut: ImageVector get() = ItosCouiVectors.ZoomOut

    /** 页面缩放旧名兼容别名（同 [ZoomOut]）。 */
    val AspectRatio: ImageVector get() = ItosCouiVectors.ZoomOut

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

    // ---- 第 4 轮：suqi8 已用自有矢量、ItosEO 用 Material 的语义，以 suqi8 为准 ----

    /**
     * 显示密码：suqi8 登录/重置密码页用自有 `Show` 字形；这里本地化 suqi8
     * `extended/Show.kt`，不再用 Material Visibility 近似。
     */
    val Show: ImageVector get() = ItosCouiVectors.Show

    /** 隐藏密码：与 suqi8 extended/Hide.kt 同源，用于备份/还原口令输入框的显隐切换。 */
    val Hide: ImageVector get() = ItosCouiVectors.Hide

    // ---- 三轮新增：ItosEO 实证的图标（自有资源 / 官方 Material / Kit）----

    /** 首页状态卡就绪态（ItosEO `HomeCoui.kt:181` 用自有 `manager_coui_working`）。 */
    val Working: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.ic_itos_working)

    /** 首页状态卡「有门锁但未设默认」（ItosEO `HomeCoui.kt:183` 用 `Icons.Rounded.Block`）。 */
    val Block: ImageVector get() = Icons.Rounded.Block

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

    /**
     * 成员（Kit 官方 `CouiIcons.Filled.Users`；ItosEO 无对应，云莓门锁成员行语义）。
     * getter 为 `@Composable`。
     */
    val Users: ImageVector
        @Composable get() = CouiIcons.Filled.Users
}

/**
 * Itos 自有的矢量图标：从 suqi8 官方扩展图标（compose-coui-ui, Apache-2.0）本地化的 ImageVector。
 *
 * 来源目录：ui-reference/coui/coui-icons/src/commonMain/kotlin/io/github/suqi8/coui/kmp/icon/extended/
 * 借用了对应 .kt 的 ImageVector.Builder 参数（name / 视口 / pathData / fillType / stroke），
 * 去掉对外部包 COUIIcons 接收者的依赖，缓存方式与 suqi8 一致（首次读取构建并缓存）。
 * 字形版权归 ColorOS / compose-coui-ui contributors；若上游字形更新，需人工同步这里。
 */
private object ItosExtendedIcons {

    /** Contacts：suqi8 extended/Contacts.kt，ColorOS `ic_edit_go_contact`（com.coloros.calendar_17.6.20）。suqi8 LocksCoui/DormMembersCoui: COUIIcons.Contacts */
    val Contacts: ImageVector by lazy {
        ImageVector.Builder(
            name = "Contacts",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes("M20.938,19.998L19.868,16.786C19.32,15.139 17.508,13.998 15.441,13.998H8.551C6.484,13.998 4.672,15.139 4.124,16.786L3.055,19.998H20.938ZM11.996,10.65C14.012,10.65 15.646,9.015 15.646,7C15.646,4.984 14.012,3.35 11.996,3.35C9.98,3.35 8.346,4.984 8.346,7C8.346,9.015 9.98,10.65 11.996,10.65Z"),
                pathFillType = PathFillType.EvenOdd,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()
    }

    /** ContactsCircle：suqi8 extended/ContactsCircle.kt，ColorOS `settings_search_usercenter_default_profile_ic`（settings_17.0.0）。suqi8 LocksCoui: COUIIcons.ContactsCircle */
    val ContactsCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "ContactsCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 50f,
            viewportHeight = 50f,
        ).apply {
            addPath(
                pathData = addPathNodes("M25 47c12.15 0 22-9.85 22-22S37.15 3 25 3 3 12.85 3 25s9.85 22 22 22Zm9.31-13.79c0.24 0 0.46-0.11 0.6-0.3 0.13-0.2 0.17-0.44 0.1-0.66l-1.12-3.34c-0.67-2-2.85-3.4-5.3-3.4H21.4c-2.46 0-4.64 1.4-5.3 3.4l-1.12 3.34c-0.07 0.22-0.03 0.47 0.1 0.66 0.14 0.19 0.36 0.3 0.6 0.3H34.3Zm-4.78-14.27c0 2.5-2.03 4.53-4.53 4.53-2.5 0-4.53-2.03-4.53-4.53 0-2.5 2.03-4.53 4.53-4.53 2.5 0 4.53 2.03 4.53 4.53Z"),
                pathFillType = PathFillType.EvenOdd,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** Community：suqi8 extended/Community.kt，ColorOS `rcs_ic_chatbot_sms`（com.android.mms_16.60.10）。suqi8 CodeAndSignSettingsCoui: COUIIcons.Community */
    val Community: ImageVector by lazy {
        ImageVector.Builder(
            name = "Community",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes("M7.3,8.782C7.3,8.395 7.613,8.082 8,8.082H16C16.387,8.082 16.7,8.395 16.7,8.782C16.7,9.168 16.387,9.482 16,9.482H8C7.613,9.482 7.3,9.168 7.3,8.782Z"),
                fill = SolidColor(Color.Black),
            )
            addPath(
                pathData = addPathNodes("M7.3,12.782C7.3,12.395 7.613,12.082 8,12.082H13C13.387,12.082 13.7,12.395 13.7,12.782C13.7,13.168 13.387,13.482 13,13.482H8C7.613,13.482 7.3,13.168 7.3,12.782Z"),
                fill = SolidColor(Color.Black),
            )
            addPath(
                pathData = addPathNodes("M4.35,3C4.009,3 3.711,3 3.466,3.02C3.206,3.041 2.943,3.088 2.689,3.218C2.312,3.41 2.006,3.716 1.815,4.092C1.685,4.346 1.638,4.609 1.617,4.869C1.597,5.115 1.597,5.412 1.597,5.753V21.863C1.597,22.117 1.734,22.351 1.956,22.475C2.178,22.598 2.45,22.592 2.665,22.458L7.984,19.162C8.19,19.034 8.228,19.013 8.262,18.999C8.303,18.983 8.346,18.97 8.389,18.963C8.425,18.957 8.468,18.955 8.711,18.955H19.649C19.991,18.955 20.288,18.955 20.534,18.935C20.794,18.913 21.057,18.866 21.311,18.737C21.687,18.545 21.993,18.239 22.185,17.863C22.314,17.608 22.362,17.346 22.383,17.086C22.403,16.84 22.403,16.543 22.403,16.201V5.753C22.403,5.412 22.403,5.115 22.383,4.869C22.362,4.609 22.314,4.346 22.185,4.092C21.993,3.716 21.687,3.41 21.311,3.218C21.057,3.088 20.794,3.041 20.534,3.02C20.288,3 19.991,3 19.649,3H4.35ZM3.324,4.465C3.348,4.453 3.406,4.43 3.58,4.415C3.762,4.401 4.001,4.4 4.377,4.4H19.623C19.999,4.4 20.238,4.401 20.42,4.415C20.593,4.43 20.651,4.453 20.675,4.465C20.788,4.523 20.88,4.615 20.938,4.728C20.95,4.752 20.973,4.81 20.987,4.983C21.002,5.165 21.003,5.404 21.003,5.78V16.175C21.003,16.55 21.002,16.79 20.987,16.972C20.973,17.145 20.95,17.203 20.938,17.227C20.88,17.34 20.788,17.432 20.675,17.489C20.651,17.501 20.593,17.525 20.42,17.539C20.238,17.554 19.999,17.555 19.623,17.555L8.672,17.555C8.49,17.555 8.324,17.554 8.157,17.582C8.011,17.607 7.868,17.648 7.731,17.704C7.575,17.767 7.434,17.855 7.279,17.951L2.997,20.606V5.78C2.997,5.404 2.997,5.165 3.012,4.983C3.026,4.81 3.05,4.752 3.062,4.728C3.12,4.615 3.211,4.523 3.324,4.465Z"),
                pathFillType = PathFillType.EvenOdd,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** Ok：suqi8 extended/Ok.kt，ColorOS `coui_menu_ic_save_normal`（settings_17.0.0）。suqi8 demo status/confirm: COUIIcons.Ok */
    val Ok: ImageVector by lazy {
        ImageVector.Builder(
            name = "Ok",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes("M1.5,11.469L8.854,18.823L22.5,5.177"),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()
    }

    /** Report：suqi8 extended/Report.kt，ColorOS `main_intercept`（com.coloros.phonemanager_17.5.3）。suqi8 demo status: COUIIcons.Report */
    val Report: ImageVector by lazy {
        ImageVector.Builder(
            name = "Report",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes("M11.447,1.012C11.815,0.959 12.188,0.959 12.555,1.012C12.986,1.075 13.398,1.233 14.029,1.469L18.611,3.188C19.508,3.524 20.134,3.747 20.604,4.161C20.998,4.509 21.302,4.948 21.489,5.439C21.712,6.025 21.701,6.689 21.701,7.646V10.427C21.701,16.425 18.14,20.589 13.145,22.751C12.881,22.865 12.658,22.966 12.368,23.013C12.146,23.05 11.856,23.05 11.634,23.013C11.344,22.966 11.122,22.865 10.858,22.751C5.862,20.589 2.301,16.425 2.301,10.427V7.646C2.301,6.689 2.29,6.025 2.513,5.439C2.7,4.948 3.004,4.509 3.399,4.161C3.868,3.747 4.494,3.524 5.391,3.188L9.973,1.469C10.604,1.233 11.016,1.075 11.447,1.012ZM12.002,14.557C11.139,14.557 10.439,15.257 10.439,16.121C10.439,16.984 11.139,17.684 12.002,17.684C12.865,17.684 13.565,16.984 13.566,16.121C13.566,15.257 12.865,14.557 12.002,14.557ZM11.987,5.918C11.121,5.918 10.442,6.661 10.519,7.523L10.518,7.524L10.519,7.529L11.037,12.492C11.084,12.991 11.504,13.374 12.006,13.374C12.51,13.374 12.93,12.987 12.974,12.485L12.975,12.486L13.457,7.519L13.159,7.491L13.458,7.519V7.515C13.53,6.655 12.851,5.918 11.987,5.918ZM12.006,13.074C11.962,13.074 11.92,13.069 11.878,13.061C11.919,13.069 11.962,13.073 12.006,13.073C12.05,13.073 12.092,13.069 12.134,13.061L12.006,13.074ZM10.816,7.497L11.336,12.461C11.337,12.469 11.34,12.478 11.341,12.486C11.34,12.478 11.337,12.47 11.336,12.462L10.816,7.498V7.497ZM10.812,7.384C10.812,7.37 10.812,7.357 10.813,7.344C10.812,7.357 10.812,7.37 10.812,7.384ZM10.893,6.965C10.853,7.067 10.826,7.175 10.816,7.288C10.818,7.273 10.819,7.259 10.82,7.245C10.833,7.147 10.858,7.054 10.893,6.965Z"),
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** Share：suqi8 extended/Share.kt，ColorOS `menu_ic_about_share_normal`（settings_17.0.0）。suqi8 demo menus: COUIIcons.Share */
    val Share: ImageVector by lazy {
        ImageVector.Builder(
            name = "Share",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes("M16.93 4.93c-1.01 0-1.83 0.81-1.83 1.82 0 1 0.82 1.83 1.83 1.83 1 0 1.82-0.82 1.82-1.83 0-1-0.82-1.82-1.82-1.82ZM13.5 6.75c0-1.9 1.53-3.42 3.43-3.42 1.89 0 3.42 1.53 3.42 3.42 0 1.9-1.53 3.43-3.43 3.43-1.1 0-2.07-0.52-2.7-1.32l-4.43 2.5c0.04 0.2 0.06 0.42 0.06 0.64 0 0.22-0.02 0.44-0.06 0.65l4.44 2.5c0.62-0.81 1.6-1.32 2.7-1.32 1.89 0 3.42 1.53 3.42 3.42 0 1.9-1.53 3.43-3.43 3.43-1.89 0-3.42-1.54-3.42-3.43 0-0.22 0.02-0.44 0.06-0.65l-4.44-2.49c-0.62 0.8-1.6 1.32-2.7 1.32C4.54 15.43 3 13.89 3 12c0-1.9 1.53-3.42 3.42-3.42 1.1 0 2.08 0.51 2.7 1.31l4.44-2.5c-0.04-0.2-0.06-0.42-0.06-0.64Zm-7.08 3.43c-1 0-1.82 0.81-1.82 1.82 0 1 0.82 1.83 1.83 1.83 1 0 1.82-0.82 1.82-1.83 0-1-0.82-1.82-1.83-1.82Zm8.68 7.07c0-1 0.82-1.82 1.83-1.82 1 0 1.82 0.81 1.82 1.82 0 1-0.82 1.83-1.82 1.83-1.01 0-1.83-0.82-1.83-1.83Z"),
                pathFillType = PathFillType.EvenOdd,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    /** UploadCloud：suqi8 extended/UploadCloud.kt，ColorOS `drawable/color_tool_menu_ic_upload_cloud`（com.coloros.filemanager_16.12.2）。Kit lacks it; suqi8 extended: COUIIcons.UploadCloud */
    val UploadCloud: ImageVector by lazy {
        ImageVector.Builder(
            name = "UploadCloud",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes("M12,22L12,10"),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            addPath(
                pathData = addPathNodes("M6.211,9.632C6.4,6.599 8.92,4.198 12,4.198C15.08,4.198 17.6,6.599 17.788,9.632C17.809,9.953 18.045,10.219 18.362,10.277C20.602,10.683 22.3,12.644 22.3,15C22.3,17.651 20.151,19.8 17.5,19.8H14V21.2H17.5C20.924,21.2 23.7,18.424 23.7,15C23.7,12.141 21.765,9.735 19.134,9.017C18.655,5.505 15.644,2.798 12,2.798C8.356,2.798 5.345,5.505 4.866,9.017C2.235,9.735 0.3,12.141 0.3,15C0.3,18.424 3.076,21.2 6.5,21.2H10V19.8H6.5C3.849,19.8 1.7,17.651 1.7,15C1.7,12.644 3.398,10.683 5.637,10.277C5.954,10.219 6.191,9.953 6.211,9.632Z"),
                pathFillType = PathFillType.EvenOdd,
                fill = SolidColor(Color.Black),
            )
            addPath(
                pathData = addPathNodes("M15,12L12,9L9,12"),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()
    }

    /** Paste：suqi8 extended/Paste.kt，ColorOS `note_ic_paste`（com.coloros.note_16.7.2）。Kit lacks it; suqi8 extended: COUIIcons.Paste */
    val Paste: ImageVector by lazy {
        ImageVector.Builder(
            name = "Paste",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 28.125f,
            viewportHeight = 28.125f,
        ).apply {
            group(translationX = 2.7825f, translationY = 2.0625f) {
                group() {
                    group(clipPathData = addPathNodes("M0,0.5h24v24h-24z")) {
                        addPath(
                            pathData = addPathNodes("M7.459,4.2C7.356,4.582 7.301,4.985 7.301,5.4V5.5C7.301,5.886 7.614,6.2 8.001,6.2H16.001C16.387,6.2 16.701,5.886 16.701,5.5V5.4C16.701,4.985 16.646,4.582 16.543,4.2H19.301V18.565C19.301,21.128 17.645,21.8 17.045,21.8H3.966C4.362,21.074 4.702,20.023 4.702,18.565V4.2H7.459ZM8.106,2.8H4.002C3.615,2.8 3.302,3.113 3.302,3.5V18.565C3.302,19.915 2.96,20.772 2.654,21.274C2.499,21.528 2.348,21.699 2.245,21.801C2.193,21.852 2.152,21.886 2.129,21.904C2.118,21.913 2.111,21.918 2.109,21.92C1.856,22.091 1.743,22.407 1.83,22.7C1.919,22.997 2.191,23.2 2.501,23.2H17.045C18.416,23.2 20.701,21.904 20.701,18.565V3.5C20.701,3.113 20.388,2.8 20.001,2.8H15.896C15.067,1.592 13.677,0.8 12.101,0.8H11.901C10.325,0.8 8.935,1.592 8.106,2.8ZM15.245,4.8H8.757C9.038,3.319 10.339,2.2 11.901,2.2H12.101C13.663,2.2 14.964,3.319 15.245,4.8ZM12.701,9.5C12.701,9.113 12.387,8.8 12.001,8.8C11.614,8.8 11.301,9.113 11.301,9.5V12.8H8.001C7.614,12.8 7.301,13.113 7.301,13.5C7.301,13.886 7.614,14.2 8.001,14.2H11.301V17.5C11.301,17.886 11.614,18.2 12.001,18.2C12.387,18.2 12.701,17.886 12.701,17.5V14.2H16.001C16.387,14.2 16.701,13.886 16.701,13.5C16.701,13.113 16.387,12.8 16.001,12.8H12.701V9.5Z"),
                            pathFillType = PathFillType.EvenOdd,
                            fill = SolidColor(Color.Black),
                        )
                    }
                }
            }
        }.build()
    }

    /** Timer：suqi8 extended/Timer.kt，ColorOS `drawable/tab_timer`（com.coloros.alarmclock_16.19.4）。Kit lacks it; suqi8 extended: COUIIcons.Timer */
    val Timer: ImageVector by lazy {
        ImageVector.Builder(
            name = "Timer",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes("M5.2,2.3H18.8V3.551C18.8,4.613 18.378,5.632 17.626,6.382L6.374,17.618C5.622,18.368 5.2,19.387 5.2,20.449L5.2,21.7H18.8V20.449C18.8,19.387 18.378,18.368 17.626,17.618L6.374,6.382C5.622,5.632 5.2,4.613 5.2,3.551L5.2,2.3Z"),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()
    }

    /** Notes：suqi8 extended/Notes.kt，ColorOS `drawable/color_menu_ic_note_normal`（com.coloros.note_16.7.2）。 */
    val Notes: ImageVector by lazy {
        ImageVector.Builder(
            name = "Notes",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            addPath(
                pathData = addPathNodes("M3.927,3C3.927,2.613 4.241,2.3 4.627,2.3H20.627C21.014,2.3 21.327,2.613 21.327,3V17C21.327,20.386 19.014,21.7 17.627,21.7H3.373C3.076,21.7 2.811,21.512 2.713,21.231C2.616,20.954 2.702,20.647 2.927,20.461C2.929,20.459 2.933,20.455 2.94,20.448C2.958,20.431 2.99,20.398 3.032,20.348C3.117,20.247 3.243,20.073 3.375,19.811C3.636,19.29 3.927,18.399 3.927,17V3ZM4.693,20.3H17.627C18.241,20.3 19.927,19.613 19.927,17V3.7H5.327V17C5.327,18.502 5.032,19.571 4.693,20.3ZM11.927,8C11.927,7.613 12.241,7.3 12.627,7.3H16.627C17.014,7.3 17.327,7.613 17.327,8C17.327,8.386 17.014,8.7 16.627,8.7H12.627C12.241,8.7 11.927,8.386 11.927,8ZM8.627,11.3C8.241,11.3 7.927,11.613 7.927,12C7.927,12.386 8.241,12.7 8.627,12.7H16.627C17.014,12.7 17.327,12.386 17.327,12C17.327,11.613 17.014,11.3 16.627,11.3H8.627ZM7.927,16C7.927,15.613 8.241,15.3 8.627,15.3H12.627C13.014,15.3 13.327,15.613 13.327,16C13.327,16.386 13.014,16.7 12.627,16.7H8.627C8.241,16.7 7.927,16.386 7.927,16ZM8.294,6.75H9.961C10.191,6.75 10.377,6.936 10.377,7.166V8.833C10.377,9.063 10.191,9.25 9.961,9.25H8.294C8.064,9.25 7.877,9.063 7.877,8.833V7.166C7.877,6.936 8.064,6.75 8.294,6.75Z"),
                pathFillType = PathFillType.EvenOdd,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }
}
