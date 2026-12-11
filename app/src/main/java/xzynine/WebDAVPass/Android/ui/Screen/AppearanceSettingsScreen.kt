/*
 * Copyright 2026 WebDAVPass.
 *
 * 本文件属于 WebDAVPass for Android（GPLv3）。
 * 外观设置页：玻璃渲染开关、材质档位、模糊半径、表面不透明度与渐进模糊。
 */

package xzynine.WebDAVPass.Android.ui.Screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.preference.SliderPreference
import xzynine.WebDAVPass.Android.ui.component.Preference
import xzynine.WebDAVPass.Android.ui.component.PreferenceType
import xzynine.WebDAVPass.Android.ui.component.SettingsTopAppBar
import xzynine.WebDAVPass.Android.ui.glass.AppCard
import xzynine.WebDAVPass.Android.ui.glass.AppGlassSettings
import xzynine.WebDAVPass.Android.ui.glass.GlassTier

/**
 * 外观设置页。
 *
 * 玻璃渲染默认关闭：采样与着色器开销显著，由用户显式开启；开启后公共组件统一切换到玻璃形态。
 *
 * @param onNavigateBack 返回回调
 */
@Composable
fun AppearanceSettingsScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val enabled by AppGlassSettings.enabled.collectAsState()
    val appearance by AppGlassSettings.appearance.collectAsState()

    Scaffold(
        popupHost = { },
        topBar = {
            SettingsTopAppBar(
                title = "外观",
                onNavigateBack = onNavigateBack,
            )
        },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(it)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
        ) {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Preference(
                    type = PreferenceType.Switch,
                    title = "玻璃渲染",
                    summary = "统一切换卡片、弹窗与侧栏的玻璃形态",
                    checked = enabled,
                    onCheckedChange = { AppGlassSettings.setEnabled(context, it) },
                )
            }

            AppCard(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Preference(
                    type = PreferenceType.Spinner,
                    title = "玻璃材质",
                    summary = appearance.tier.label,
                    items =
                        GlassTier.entries.map {
                            top.yukonga.miuix.kmp.basic
                                .DropdownItem(it.label)
                        },
                    selectedIndex = GlassTier.entries.indexOf(appearance.tier),
                    onSelectedIndexChange = { index ->
                        val tier = GlassTier.entries.getOrNull(index) ?: return@Preference
                        AppGlassSettings.setAppearance(context, appearance.copy(tier = tier))
                    },
                )
                SliderPreference(
                    title = "模糊半径",
                    summary = "${appearance.blurRadius} dp",
                    value = appearance.blurRadius.toFloat(),
                    valueRange = 8f..60f,
                    onValueChange = { value ->
                        AppGlassSettings.setAppearance(context, appearance.copy(blurRadius = value.toInt()))
                    },
                )
                SliderPreference(
                    title = "表面不透明度",
                    summary = "${appearance.surfaceAlpha}%",
                    value = appearance.surfaceAlpha.toFloat(),
                    valueRange = 0f..100f,
                    onValueChange = { value ->
                        AppGlassSettings.setAppearance(context, appearance.copy(surfaceAlpha = value.toInt()))
                    },
                )
                Preference(
                    type = PreferenceType.Switch,
                    title = "渐进模糊",
                    summary = "底部抽屉的玻璃表面沿边缘渐隐",
                    checked = appearance.progressiveBlur,
                    onCheckedChange = { AppGlassSettings.setAppearance(context, appearance.copy(progressiveBlur = it)) },
                )
            }
        }
    }
}
