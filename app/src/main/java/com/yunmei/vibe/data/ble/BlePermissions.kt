package com.yunmei.vibe.data.ble

import android.Manifest

/**
 * BLE 开门所需权限（Android 12+ 蓝牙权限）。
 *
 * 定义在数据层，供 [com.yunmei.vibe.data.repository.UnlockFlow] 与服务层共用；
 * UI 层仍通过 `com.yunmei.vibe.ui.util.BLE_PERMISSIONS` 引用同一份数组。
 */
val BLE_PERMISSIONS: Array<String> = arrayOf(
    Manifest.permission.BLUETOOTH_SCAN,
    Manifest.permission.BLUETOOTH_CONNECT,
)
