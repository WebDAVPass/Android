package xzynine.WebDAVPass.Android.ui.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.rememberNavigationRailState
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Delete
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.extended.Lock
import top.yukonga.miuix.kmp.icon.extended.Recent
import top.yukonga.miuix.kmp.icon.extended.Settings
import xzynine.WebDAVPass.Android.ui.navigation.Route
import xzynine.WebDAVPass.Android.ui.viewmodel.PasswordListMode

/**
 * 分类导航项定义
 */
enum class CategoryNavigationItem(
    val label: String,
    val icon: ImageVector,
) {
    ALL_PASSWORDS("全部密码", MiuixIcons.ListView),
    TOKENS("动态令牌", MiuixIcons.Recent),
    SECURITY("安全性", MiuixIcons.Lock),
    RECENT_DELETED("最近删除", MiuixIcons.Delete),
    SETTINGS("设置", MiuixIcons.Settings),
}

/**
 * 由当前路由推导侧边栏选中项，横屏导航栏高亮与页面内容同源。
 *
 * 设置及其全部二级子页归入 [CategoryNavigationItem.SETTINGS]；[Route.Home] 与「全部密码」同页，
 * 详情页与欢迎/锁定页返回 null（详情页沿用栈中下一条路由的选中项）。
 */
fun categoryNavigationItemOf(route: Route?): CategoryNavigationItem? =
    when (route) {
        Route.Home -> CategoryNavigationItem.ALL_PASSWORDS
        is Route.PasswordList ->
            if (route.listMode == PasswordListMode.RECENT_DELETED) {
                CategoryNavigationItem.RECENT_DELETED
            } else {
                CategoryNavigationItem.ALL_PASSWORDS
            }
        Route.TokenList -> CategoryNavigationItem.TOKENS
        Route.SecurityCheck -> CategoryNavigationItem.SECURITY
        Route.Settings,
        Route.DatabaseSettings,
        Route.GeneralSettings,
        Route.SecuritySettings,
        Route.BackupSettings,
        Route.About,
        -> CategoryNavigationItem.SETTINGS
        Route.Welcome,
        Route.Locked,
        is Route.PasswordEntryDetail,
        null,
        -> null
    }

/**
 * 横屏侧边导航栏
 *
 * @param header 顶部区域内容（如库名、设置入口），不占用内容区高度
 */
@Composable
fun AppNavigationRail(
    selectedIndex: Int,
    onItemSelected: (CategoryNavigationItem) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    header: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val railState =
        rememberNavigationRailState(
            initialValue =
                if (expanded) {
                    top.yukonga.miuix.kmp.basic.NavigationRailValue.Expanded
                } else {
                    top.yukonga.miuix.kmp.basic.NavigationRailValue.Collapsed
                },
        )
    // initialValue 仅在首次创建时读取，窗口宽度变化后需主动同步展开/收起
    LaunchedEffect(expanded) {
        if (expanded) {
            railState.expand()
        } else {
            railState.collapse()
        }
    }

    NavigationRail(
        state = railState,
        header = header,
        modifier = modifier,
    ) {
        CategoryNavigationItem.entries.forEachIndexed { index, item ->
            NavigationRailItem(
                selected = selectedIndex == index,
                onClick = { onItemSelected(item) },
                icon = item.icon,
                label = item.label,
            )
        }
    }
}
