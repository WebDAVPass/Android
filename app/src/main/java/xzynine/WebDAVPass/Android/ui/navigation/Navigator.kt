package xzynine.WebDAVPass.Android.ui.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import top.yukonga.miuix.kmp.nav.core.NavBackStack
import top.yukonga.miuix.kmp.nav.core.NavKey

/** 用整个栈替换当前导航栈（等价原 Navigator.replaceAll 语义）。 */
fun NavBackStack.replaceAll(keys: List<NavKey>) {
    if (keys.isEmpty()) {
        return
    }
    clear()
    addAll(keys)
}

/** 入栈（等价原 Navigator.push 语义）。 */
fun NavBackStack.push(key: NavKey) {
    add(key)
}

/** 出栈（等价原 Navigator.pop 语义：不保留根，栈底也允许弹出）。 */
fun NavBackStack.pop() {
    removeLastOrNull()
}

/**
 * 出栈；栈底时执行 [onAtRoot]。
 *
 * 根页的页面内返回统一交给 [onAtRoot]（回到主页 tab），避免弹出后留下空栈渲染空白内容。
 */
fun NavBackStack.popOrAtRoot(onAtRoot: () -> Unit) {
    if (size > 1) {
        removeLastOrNull()
    } else {
        onAtRoot()
    }
}

val LocalNavigator =
    staticCompositionLocalOf<NavBackStack> {
        error("LocalNavigator not provided")
    }
