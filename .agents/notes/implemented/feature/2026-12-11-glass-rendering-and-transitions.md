# Agent Note: 接入 miuix 玻璃渲染与展开式转场

Status: implemented

## Problem

界面材质与转场与同组织另一应用 NotifyRelay 不一致：本应用只有普通 miuix 卡片与弹窗，导航页切换使用默认横向滑动；两个仓库的版本目录注释约定同名 key 取值一致，但 miuix（0.9.4-rc01 / 0.9.5-rc02）、Kotlin（2.4.20 / 2.4.21）、Compose（1.12.1 / 1.13.0）已经漂移。

## Decision

版本对齐到 NotifyRelay：Kotlin 2.4.21、miuix 0.9.5-rc02、androidx Compose 1.13.0、material3 1.5.0、compileSdk 37.2。minSdk 由 29 升到 33，因为 `miuix-glass` 传递依赖的 `miuix-blur` 在其 AAR 中声明 minSdk 33，低于该值时构建直接失败。

玻璃渲染开关与外观（档位、模糊半径、表面不透明度、渐进模糊）由 `ui/glass/GlassSettings.kt` 的 `AppGlassSettings` 持有：内存状态为 `StateFlow`，写入异步落 `app_settings`，冷启动经 `WebDavPassApplication` 异步预热，默认关闭。`ui/glass/AppGlass.kt` 的 `AppGlassHost` 经 CompositionLocal 向下分发开关、外观与采样源；`ui/glass/AppGlassComponents.kt` 提供 `AppCard`/`AppDialog`/`AppBottomSheet` 三个门面，开关关闭时原样回落到 miuix 的 `Card`/`WindowDialog`/`WindowBottomSheet`。设置页新增 `Route.AppearanceSettings` 与 `AppearanceSettingsScreen`。

采样源恒为 null：页面内容、侧栏与弹窗同处一棵组合树，挂 `layerBackdrop` 后玻璃表面会在同一次绘制里既写图层又读图层，RenderThread 递归到栈溢出（SIGSEGV in `RenderNode::prepareTreeImpl`）。`glassPanel` 与 `GlassDialog`/`GlassBottomSheet` 在无采样源时走不透明回退，因此玻璃形态保留半透明填充、受光边缘与玻璃动效，不做背景模糊。

转场统一为 `NavTransitions.Expansion`，`NavDisplayEffects` 补 `backdropColor` 与 `blockInputDuringTransition`；弹窗与抽屉动效经 `ui/glass/OverlayMotion.kt` 在 `DialogMotion.Glass`/`SheetMotion.Glass` 与默认动效间切换。

`TokenCard` 的倒计时环按 `size` 参数重算圆心，改为与容器同为 56dp 并去掉旧的 `offset` 补偿；0.9.5 起指示器以自身尺寸计算圆心，旧偏移会把环推出容器。

## Alternatives considered

**保持 minSdk 29，不接入玻璃。** 可保留 Android 10-12 支持，但用户要求接入相同的玻璃化功能，且 `miuix-glass` 是唯一来源；维持两套材质实现会长期分叉，故否决。

**用 `tools:overrideLibrary` 强行在 minSdk 29 打包 `miuix-blur`。** 构建可过，但 API 33 以下没有 `RuntimeShader`，玻璃表面的模糊与混合路径在运行期行为未定义，属于把构建期失败推成线上崩溃，故否决。

**只升 miuix、不动 Kotlin 与 Compose。** 0.9.5 的 AAR 元数据要求 compileSdk 37.2 与 Compose 1.13.0 传递依赖，单独升 miuix 会在依赖解析期冲突，故整体对齐。

**为每个页面单独写玻璃分支。** 13 个弹窗与 6 个设置页各写一份开关判断会让回落逻辑散落各处；改为三个门面后回落只在一处。

**让页面容器录制图层以换取背景模糊。** NotifyRelay 的弹窗宿主在录制层之外，本应用弹窗宿主嵌在页面内且多处 `Scaffold` 各自持有 popup host，要把宿主移出录制层需重排整棵组合树；代价是背景模糊，收益是零崩溃，故否决。

## Consequences

Android 10-12 设备不再被支持，这是本次唯一的用户可见能力损失。玻璃默认关闭；开启后卡片、弹窗、抽屉与侧栏统一切换为玻璃外形，但没有背景模糊——采样被移除以保证渲染管线不递归。关闭玻璃时行为与改动前一致。

验证：`:app:compileDebugKotlin` 与 `:app:assembleDebug` 通过；`npm run verify-all` 七项门禁通过；真机（fuxi，Android 17）开启玻璃后进入主界面、打开令牌列表、横竖屏切换与弹出玻璃弹窗均无崩溃，令牌倒计时环居中。
