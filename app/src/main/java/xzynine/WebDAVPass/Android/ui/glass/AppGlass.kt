/*
 * Copyright 2026 WebDAVPass.
 *
 * 本文件属于 WebDAVPass for Android（GPLv3）。
 * 玻璃界面统一门面：开关与外观配置经 CompositionLocal 向下分发。
 */

package xzynine.WebDAVPass.Android.ui.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdge
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassReflect
import top.yukonga.miuix.kmp.material.GlassRefract
import top.yukonga.miuix.kmp.material.GlassStyle
import top.yukonga.miuix.kmp.material.GlassStyles
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 玻璃界面统一入口。
 *
 * 公共门面读 [LocalEnabled] 决定切换普通形态还是玻璃形态。玻璃表面不取景页面内容：
 * 采样源固定为 null，miuix 的玻璃组件因此走不透明材质回退，只保留半透明填充、描边与动效。
 */
object AppGlass {
    /** 玻璃开关是否开启；由根组合提供，随设置变化触发重组。 */
    val LocalEnabled = compositionLocalOf { false }

    /**
     * 采样源。当前恒为 null：页面内容与弹窗同处一棵组合树，取景会在同一次绘制里既写图层又读图层，
     * 触发 RenderThread 栈溢出；玻璃表面因此一律使用不透明材质回退。
     */
    val LocalBackdrop = compositionLocalOf<LayerBackdrop?> { null }

    /** 当前玻璃外观配置；由根组合提供。 */
    val LocalAppearance = compositionLocalOf { GlassAppearance.DEFAULT }
}

/**
 * 玻璃宿主：把开关与外观配置分发给子树。
 *
 * 不创建采样源，理由见 [AppGlass.LocalBackdrop]。
 */
@Composable
fun AppGlassHost(content: @Composable () -> Unit) {
    val enabled by AppGlassSettings.enabled.collectAsState()
    val appearance by AppGlassSettings.appearance.collectAsState()
    CompositionLocalProvider(
        AppGlass.LocalEnabled provides enabled,
        AppGlass.LocalAppearance provides appearance,
    ) {
        content()
    }
}

/**
 * 按配置生成材质。
 *
 * 档位决定基础预设，模糊半径由配置覆盖；alpha 由各组件自己的 alpha/surfaceAlpha 参数承担。
 *
 * @param dialog 对话框与抽屉用 dialogGlass，其余浮动表面用 puredThinGlass
 */
@Composable
fun GlassAppearance.material(dialog: Boolean = false): GlassMaterial {
    val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    val radius = blurRadius.dp
    return when {
        dialog -> GlassMaterials.dialogGlass(isDark).copy(blurRadius = radius)
        else -> GlassMaterials.puredThinGlass(isDark).copy(blurRadius = radius)
    }
}

/**
 * 按配置生成光学样式。
 *
 * 液态玻璃档位以 miuix 的 bionic 样式为基底，强化折射率、反射与边缘厚度，
 * 使表面呈现透镜般的折射与受光边缘；其余档位沿用主题默认样式。
 *
 * @param isDark 是否深色主题
 */
@Composable
fun GlassAppearance.style(isDark: Boolean): GlassStyle {
    if (tier != GlassTier.LiquidGlass) return GlassDefaults.style(isDark)
    val base = GlassStyles.BionicMediumDemiboldMotion
    return base.copy(
        refract = GlassRefract(ior = 1.5f),
        reflect = GlassReflect(lighten = base.reflect.lighten, strength = base.reflect.strength * 1.15f),
        edge =
            GlassEdge(
                width = base.edge.width,
                pow = base.edge.pow,
                thickness = base.edge.thickness * 1.2f,
                reflectOffset = base.edge.reflectOffset,
            ),
    )
}
