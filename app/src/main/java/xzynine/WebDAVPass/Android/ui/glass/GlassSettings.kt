/*
 * Copyright 2026 WebDAVPass.
 *
 * 本文件属于 WebDAVPass for Android（GPLv3）。
 * 玻璃渲染设置的持久化与内存状态：键值存于 app_settings，冷启动异步预热。
 */

package xzynine.WebDAVPass.Android.ui.glass

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xzynine.WebDAVPass.Android.data.AppDatabaseHolder
import xzynine.WebDAVPass.Android.data.AppSetting

/**
 * 玻璃外观档位。
 *
 * 档位只改变材质浓度与光学样式，不改变采样拓扑：组件始终按开关在普通形态与玻璃形态间切换。
 */
enum class GlassTier(
    val storageValue: String,
    val label: String,
) {
    LiquidGlass("liquid_glass", "液态玻璃"),
    UltraThinPlus("ultra_thin_plus", "超薄透亮"),
    UltraThin("ultra_thin", "超薄"),
    Regular("regular", "常规"),
    Custom("custom", "自定义"),
    ;

    companion object {
        /** 自定义档位的缺省模糊半径（dp）。 */
        const val DEFAULT_BLUR_RADIUS_DP = 24

        /** 自定义档位的缺省表面不透明度（百分比）。 */
        const val DEFAULT_SURFACE_ALPHA = 73

        /** 按持久化值还原档位；未知值回落液态玻璃。 */
        fun fromStorage(value: String?): GlassTier = entries.firstOrNull { it.storageValue == value } ?: LiquidGlass
    }
}

/**
 * 玻璃外观配置。
 *
 * @property tier 材质档位
 * @property blurRadius 模糊半径（dp）
 * @property surfaceAlpha 表面不透明度（百分比）
 * @property progressiveBlur 抽屉头部是否渐进模糊
 */
data class GlassAppearance(
    val tier: GlassTier = GlassTier.LiquidGlass,
    val blurRadius: Int = GlassTier.DEFAULT_BLUR_RADIUS_DP,
    val surfaceAlpha: Int = GlassTier.DEFAULT_SURFACE_ALPHA,
    val progressiveBlur: Boolean = false,
) {
    companion object {
        const val KEY_ENABLED = "glass_render_enabled"
        const val KEY_TIER = "glass_tier"
        const val KEY_BLUR_RADIUS = "glass_blur_radius"
        const val KEY_SURFACE_ALPHA = "glass_surface_alpha"
        const val KEY_PROGRESSIVE_BLUR = "glass_progressive_blur"

        val DEFAULT = GlassAppearance()
    }
}

/**
 * 玻璃渲染设置：内存状态供组合期同步读取，写入经 [scope] 异步落库。
 *
 * 开关与外观分别暴露为 [StateFlow]：读取方订阅状态，写入方只调 setter，不直接触碰持久化。
 */
object AppGlassSettings {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _enabled = MutableStateFlow(false)

    /** 玻璃渲染开关；默认关闭，采样与着色器开销由用户显式开启承担。 */
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    private val _appearance = MutableStateFlow(GlassAppearance.DEFAULT)

    /** 当前玻璃外观配置。 */
    val appearance: StateFlow<GlassAppearance> = _appearance.asStateFlow()

    /** 从 app_settings 加载开关与外观（suspend，加载完成才返回）。 */
    suspend fun load(context: Context) {
        withContext(Dispatchers.IO) {
            runCatching {
                val dao = AppDatabaseHolder.getInstance(context).appSettingsDao()
                _enabled.value = dao.getValue(GlassAppearance.KEY_ENABLED)?.value?.toBooleanStrictOrNull() ?: false
                _appearance.value =
                    GlassAppearance(
                        tier = GlassTier.fromStorage(dao.getValue(GlassAppearance.KEY_TIER)?.value),
                        blurRadius =
                            dao
                                .getValue(GlassAppearance.KEY_BLUR_RADIUS)
                                ?.value
                                ?.toIntOrNull()
                                ?: GlassTier.DEFAULT_BLUR_RADIUS_DP,
                        surfaceAlpha =
                            dao
                                .getValue(GlassAppearance.KEY_SURFACE_ALPHA)
                                ?.value
                                ?.toIntOrNull()
                                ?: GlassTier.DEFAULT_SURFACE_ALPHA,
                        progressiveBlur =
                            dao
                                .getValue(GlassAppearance.KEY_PROGRESSIVE_BLUR)
                                ?.value
                                ?.toBooleanStrictOrNull()
                                ?: false,
                    )
            }
        }
    }

    /** 非阻塞加载（Application.onCreate 使用，不阻塞冷启动）。 */
    fun loadAsync(context: Context) {
        scope.launch { load(context) }
    }

    /** 设置玻璃渲染开关并落库。 */
    fun setEnabled(
        context: Context,
        enabled: Boolean,
    ) {
        if (_enabled.value == enabled) return
        _enabled.value = enabled
        persist(context, GlassAppearance.KEY_ENABLED, enabled.toString())
    }

    /** 设置外观配置并落库。 */
    fun setAppearance(
        context: Context,
        appearance: GlassAppearance,
    ) {
        if (_appearance.value == appearance) return
        _appearance.value = appearance
        persist(context, GlassAppearance.KEY_TIER, appearance.tier.storageValue)
        persist(context, GlassAppearance.KEY_BLUR_RADIUS, appearance.blurRadius.toString())
        persist(context, GlassAppearance.KEY_SURFACE_ALPHA, appearance.surfaceAlpha.toString())
        persist(context, GlassAppearance.KEY_PROGRESSIVE_BLUR, appearance.progressiveBlur.toString())
    }

    /** 入队一次设置写入；取 applicationContext 避免持有短生命周期 Context。 */
    private fun persist(
        context: Context,
        key: String,
        value: String,
    ) {
        val appContext = context.applicationContext
        scope.launch {
            runCatching {
                AppDatabaseHolder.getInstance(appContext).appSettingsDao().put(AppSetting(key, value))
            }
        }
    }
}
