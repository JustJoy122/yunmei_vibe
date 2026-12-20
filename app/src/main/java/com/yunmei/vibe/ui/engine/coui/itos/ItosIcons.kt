// Copyright 2026, YunmeiVibe contributors
// SPDX-License-Identifier: Apache-2.0
package com.yunmei.vibe.ui.engine.coui.itos

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HorizontalSplit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Host semantic icon catalog for the Itos engine.
 *
 * Kit's Icon accepts any ImageVector, so the existing Material Icons Extended
 * dependency supplies glyphs without adding an unverified coui-icons artifact.
 */
object ItosIcons {
    object Basic {
        val ArrowRight: ImageVector get() = Icons.Rounded.ArrowForward
        val ArrowBack: ImageVector get() = Icons.Rounded.ArrowBack
        val Add: ImageVector get() = Icons.Rounded.Add
        val Close: ImageVector get() = Icons.Rounded.Close
        val More: ImageVector get() = Icons.Rounded.MoreVert
    }

    val Album: ImageVector get() = Icons.Rounded.PhotoLibrary
    val Background: ImageVector get() = Icons.Rounded.Wallpaper
    val ChevronForward: ImageVector get() = Icons.Rounded.ChevronRight
    val Community: ImageVector get() = Icons.Rounded.Group
    val Contacts: ImageVector get() = Icons.Rounded.Phone
    val ContactsCircle: ImageVector get() = Icons.Rounded.AccountCircle
    val ConvertFile: ImageVector get() = Icons.Rounded.SwapHoriz
    val Copy: ImageVector get() = Icons.Rounded.ContentCopy
    val Delete: ImageVector get() = Icons.Rounded.Delete
    val Download: ImageVector get() = Icons.Rounded.Download
    val Favorites: ImageVector get() = Icons.Rounded.Star
    val File: ImageVector get() = Icons.Rounded.Description
    val GridView: ImageVector get() = Icons.Rounded.GridView
    val Home: ImageVector get() = Icons.Rounded.Home
    val HorizontalSplit: ImageVector get() = Icons.Rounded.HorizontalSplit
    val Info: ImageVector get() = Icons.Rounded.Info
    val Layers: ImageVector get() = Icons.Rounded.Layers
    val Link: ImageVector get() = Icons.Rounded.Link
    val ListView: ImageVector get() = Icons.Rounded.List
    val Location: ImageVector get() = Icons.Rounded.LocationOn
    val Lock: ImageVector get() = Icons.Rounded.Lock
    val Messages: ImageVector get() = Icons.Rounded.Message
    val Notes: ImageVector get() = Icons.Rounded.Notes
    val Ok: ImageVector get() = Icons.Rounded.CheckCircle
    val Paste: ImageVector get() = Icons.Rounded.ContentPaste
    val Phone: ImageVector get() = Icons.Rounded.Phone
    val Photos: ImageVector get() = Icons.Rounded.PhotoLibrary
    val Refresh: ImageVector get() = Icons.Rounded.Refresh
    val Report: ImageVector get() = Icons.Rounded.Error
    val Scan: ImageVector get() = Icons.Rounded.QrCodeScanner
    val ScreenCapture: ImageVector get() = Icons.Rounded.Screenshot
    val Settings: ImageVector get() = Icons.Rounded.Settings
    val SettingsFill: ImageVector get() = Icons.Rounded.Settings
    val Share: ImageVector get() = Icons.Rounded.Share
    val Sort: ImageVector get() = Icons.Rounded.Sort
    val Theme: ImageVector get() = Icons.Rounded.Palette
    val Timer: ImageVector get() = Icons.Rounded.Timer
    val Tune: ImageVector get() = Icons.Rounded.Tune
    val Unlock: ImageVector get() = Icons.Rounded.LockOpen
    val UploadCloud: ImageVector get() = Icons.Rounded.CloudUpload
    val VerticalSplit: ImageVector get() = Icons.Rounded.VerticalSplit
    val VolumeOff: ImageVector get() = Icons.Rounded.VolumeOff
    val VolumeUp: ImageVector get() = Icons.Rounded.VolumeUp
    val ZoomOut: ImageVector get() = Icons.Rounded.ZoomOut
    val Haptics: ImageVector get() = Icons.Rounded.TouchApp
}
