package com.yunmei.vibe.ui.navigation

import android.os.Parcelable
import top.yukonga.miuix.kmp.nav.core.NavKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * Type-safe navigation keys for miuix-nav。
 * 每个目的地都是 NavKey（data object / data class），可随 back stack 保存恢复。
 *
 * 注意：接口本身必须标注 @Serializable（与上游 InstallerX 的 Route 一致）——
 * miuix-nav 的返回栈 saver 用 kotlinx 多态序列化持久化整个返回栈，基类缺少 @Serializable 时
 * 子类不会被自动注册进多态作用域，应用启动即抛
 * "Serializer for subclass 'X' is not found in the polymorphic scope of 'Route'"。
 */
@Serializable
sealed interface Route : NavKey, Parcelable {

    /** 主界面（含 首页/门锁/开门/设置 四个 tab 的 Pager）。 */
    @Parcelize
    @Serializable
    data object Main : Route

    /** 登录页（首次进入 / 切换账号）。 */
    @Parcelize
    @Serializable
    data object Login : Route

    /** 主题设置二级页（模板 ColorPalette 同款）。 */
    @Parcelize
    @Serializable
    data object VisualAndTheme : Route

    /** 交互与手势二级页（触感与通知 / 手势与返回 / 首页元素）。 */
    @Parcelize
    @Serializable
    data object InteractionAndGestures : Route

    /** 开锁设置二级页（快速连接 / 自动开门 / 开门后自动退出）。 */
    @Parcelize
    @Serializable
    data object UnlockSettings : Route

    /** 取码与打卡二级页（自动获取密码 / 未保存账号时使用首个账号 / 打卡定位方式）。 */
    @Parcelize
    @Serializable
    data object CodeAndSignSettings : Route

    /** 关于页（模板 About 同款）。 */
    @Parcelize
    @Serializable
    data object About : Route

    /** 开放源代码许可页（复用 InstallerX Revived 的 License 页）。 */
    @Parcelize
    @Serializable
    data object OpenSourceLicense : Route

    /** 门锁详情。 */
    @Parcelize
    @Serializable
    data class LockDetail(val label: String) : Route

    /** 群组成员页（门锁列表卡片的群组入口；页面已实现，由 MainActivity 的 entry<Route.DormMembers> 接线）。 */
    @Parcelize
    @Serializable
    data class DormMembers(val label: String) : Route

    /** 开门记录页（服务端按账号聚合并返回，不按门锁过滤）。 */
    @Parcelize
    @Serializable
    data object UnlockRecords : Route

    /** 个人中心：本人档案、今日概览与多账号管理。 */
    @Parcelize
    @Serializable
    data object Profile : Route

    /** 重设密码：短信验证码 + 新密码（官方 `loginuser/pub/findpwd`）。 */
    @Parcelize
    @Serializable
    data object ResetPassword : Route

    /** 换绑手机号（个人中心「账号安全」入口）。 */
    @Parcelize
    @Serializable
    data object ChangePhone : Route

    /** 软件更新：版本信息、更新说明、下载源测速与应用内下载安装。 */
    @Parcelize
    @Serializable
    data object SoftwareUpdate : Route
}
