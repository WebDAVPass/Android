/*
 * Copyright 2026 WebDAVPass.
 *
 * 本文件属于 WebDAVPass for Android（GPLv3）。
 * 玻璃开关下的卡片、弹窗与抽屉封装：开关关闭时回落到普通组件。
 */

package xzynine.WebDAVPass.Android.ui.glass

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * 页面卡片。
 *
 * 玻璃开关开启时用 [GlassCard] 的半透明填充，关闭时用普通 [Card]。
 * [GlassCard] 不对自身取景，只画半透明底色，因此可放在任意页面子树里。
 *
 * @param modifier 应用于卡片的修饰符
 * @param cornerRadius 卡片圆角
 * @param insideMargin 卡片内边距
 * @param colors 卡片配色；为 null 时取当前形态的默认配色
 * @param pressFeedbackType 按压反馈类型
 * @param showIndication 是否显示按下指示
 * @param holdDownState 是否处于长按状态
 * @param onLongPress 长按回调
 * @param onClick 点击回调；为 null 时卡片不响应点击
 * @param content 卡片内容
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassCardDefaults.CornerRadius,
    insideMargin: PaddingValues = GlassCardDefaults.InsideMargin,
    colors: CardColors? = null,
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (AppGlass.LocalEnabled.current) {
        GlassCard(
            modifier = modifier,
            cornerRadius = cornerRadius,
            insideMargin = insideMargin,
            colors = colors ?: GlassCardDefaults.colors(),
            pressFeedbackType = pressFeedbackType,
            showIndication = showIndication,
            holdDownState = holdDownState,
            onClick = onClick,
            onLongPress = onLongPress,
            content = content,
        )
    } else {
        Card(
            modifier = modifier,
            cornerRadius = cornerRadius,
            insideMargin = insideMargin,
            colors = colors ?: CardDefaults.defaultColors(),
            pressFeedbackType = pressFeedbackType,
            showIndication = showIndication,
            holdDownState = holdDownState,
            onClick = onClick,
            onLongPress = onLongPress,
            content = content,
        )
    }
}

/**
 * 窗口级弹窗。
 *
 * 玻璃开关开启时用 [GlassDialog]，关闭时用 [WindowDialog]；两者都属 overlay 系，
 * 依赖 Scaffold 提供的 popup host 承载，调用方须位于 Scaffold 内。
 * 玻璃形态不取景页面内容，材质走不透明回退，保留玻璃外形、描边与动效。
 *
 * @param show 是否显示
 * @param title 标题；null 表示不显示
 * @param summary 副标题；null 表示不显示
 * @param onDismissRequest 请求关闭时的回调
 * @param defaultWindowInsetsPadding 是否应用默认窗口 insets 内边距
 * @param content 弹窗内容
 */
@Composable
fun AppDialog(
    show: Boolean,
    title: String?,
    summary: String? = null,
    onDismissRequest: () -> Unit,
    defaultWindowInsetsPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (AppGlass.LocalEnabled.current) {
        val appearance = AppGlass.LocalAppearance.current
        GlassDialog(
            show = show,
            onDismissRequest = onDismissRequest,
            backdrop = AppGlass.LocalBackdrop.current,
            title = title,
            summary = summary,
            material = appearance.material(dialog = true),
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            content = { content() },
        )
    } else {
        WindowDialog(
            show = show,
            title = title,
            summary = summary,
            onDismissRequest = onDismissRequest,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            motion = appDialogMotion(),
            content = { content() },
        )
    }
}

/**
 * 窗口级底部抽屉。
 *
 * 玻璃开关开启时用 [GlassBottomSheet]，关闭时用 [WindowBottomSheet]。
 *
 * @param show 是否显示
 * @param title 标题；null 表示不显示
 * @param onDismissRequest 请求关闭时的回调
 * @param defaultWindowInsetsPadding 是否应用默认窗口 insets 内边距
 * @param content 抽屉内容
 */
@Composable
fun AppBottomSheet(
    show: Boolean,
    title: String?,
    onDismissRequest: () -> Unit,
    defaultWindowInsetsPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (AppGlass.LocalEnabled.current) {
        val appearance = AppGlass.LocalAppearance.current
        GlassBottomSheet(
            show = show,
            onDismissRequest = onDismissRequest,
            backdrop = AppGlass.LocalBackdrop.current,
            title = title,
            material = appearance.material(dialog = true),
            progressiveBlur = appearance.progressiveBlur,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            content = { content() },
        )
    } else {
        WindowBottomSheet(
            show = show,
            title = title,
            onDismissRequest = onDismissRequest,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            motion = appSheetMotion(),
            content = { content() },
        )
    }
}
