/*
 * Copyright 2026 WebDAVPass.
 *
 * 本文件属于 WebDAVPass for Android（GPLv3）。
 * 弹窗与抽屉动效：玻璃渲染开启时取玻璃动效，否则取系统默认动效。
 */

package xzynine.WebDAVPass.Android.ui.glass

import androidx.compose.runtime.Composable
import top.yukonga.miuix.kmp.layout.DialogMotion
import top.yukonga.miuix.kmp.layout.SheetMotion

/**
 * 当前生效的弹窗动效。
 *
 * 玻璃渲染开启时用 [DialogMotion.Glass]（桌面玻璃弹窗形态），否则用 [DialogMotion.Default]。
 */
@Composable
fun appDialogMotion(): DialogMotion = if (AppGlass.LocalEnabled.current) DialogMotion.Glass else DialogMotion.Default

/**
 * 当前生效的底部抽屉动效。
 *
 * 玻璃渲染开启时用 [SheetMotion.Glass]，否则用 [SheetMotion.Default]。
 */
@Composable
fun appSheetMotion(): SheetMotion = if (AppGlass.LocalEnabled.current) SheetMotion.Glass else SheetMotion.Default
