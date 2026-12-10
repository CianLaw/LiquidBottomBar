# LiquidBottomBar

[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-7F52FF.svg)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.12.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)

iOS 26 那种**悬浮液态玻璃底部导航栏**，抽成独立的 Compose Multiplatform 组件。

> **给 AI / 给接手的人**：先读 [FOR_AI.md](FOR_AI.md)。那里面是参数表、几何尺寸、动效数值、7 条反模式和 7 条自查项，比 README 更适合直接照做。

只有一个底栏。没有登录、没有商店、没有任何业务代码。

![首屏](screenshots/01-首屏.png)
![玻璃压在内容上](screenshots/02-玻璃压在内容上.png)

## 它是什么

- 悬浮胶囊，不贴屏幕底边，四周留白
- 胶囊本体是**真·背景模糊**：采样身下内容，做 blur + lens 折射 + vibrancy 提色
- 选中块会跟着切页**滑动**，按压有回弹和缩放
- 高光会随**设备倾斜**（重力方向）转，用 `rememberDeviceTilt`
- 选中项图标放大 1.2 倍
- 浅色/深色自动切换一套中性配色

## 目录

```
liquidbar/          组件本体（commonMain，不含平台代码）
  LiquidBottomBar.kt       胶囊 + 条目
  LiquidBottomBarHost.kt   贴底摆放 + 机型适配
  LiquidBarDefaults.kt     配色
  liquid/                  模糊合成、内阴影、透镜、vibrancy
  animation/               阻尼拖拽、按压高光
demo/               桌面演示（跑起来就能看）
FOR_AI.md           给 AI 的实现规范（参数、约束、反模式、自查清单）
screenshots/        截图
LICENSE / NOTICE    许可与来源
```

## 怎么用

### 1. 依赖

组件依赖 MIUIX 的公开构件（Maven Central，无需自己编译）：

```kotlin
implementation("top.yukonga.miuix.kmp:miuix-blur:0.9.4-rc01")
```

`liquidbar` 模块本身用 Compose Multiplatform 1.12.0 / Kotlin 2.4.10 编译。把整个 `liquidbar` 目录复制进你的工程，在 `settings.gradle.kts` 里 `include(":liquidbar")` 即可。

### 2. 准备 backdrop

玻璃要有东西可采样。所以内容层必须登记成一个 backdrop：

```kotlin
val glassBackdrop = rememberLayerBackdrop {
    drawRect(Color(0xFFF6F6F9))   // 兜底色，别让采样区是空的
    drawContent()
}

LazyColumn(
    modifier = Modifier
        .fillMaxSize()
        .then(Modifier.layerBackdrop(glassBackdrop)),   // ← 关键
) { /* 你的列表 */ }
```

### 3. 放底栏

```kotlin
LiquidBottomBarHost(
    selectedIndex = selected,
    onSelected = { selected = it },
    backdrop = glassBackdrop,
    tabsCount = tabs.size,
    modifier = Modifier.align(Alignment.BottomCenter),
) {
    tabs.forEachIndexed { index, tab ->
        LiquidBottomBarItem(
            modifier = Modifier.width(78.dp),
            selected = selected == index,
            onClick = { selected = index },
        ) {
            Icon(tab.icon, contentDescription = tab.label, modifier = Modifier.size(22.dp))
            Text(tab.label)
        }
    }
}
```

`LiquidBottomBarHost` 负责贴底、加手势条 insets、限制最大宽度。想自己控制位置就直接用 `LiquidBottomBar`，它不带任何内外边距。

### 4. API

```kotlin
@Composable
fun LiquidBottomBar(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
)

@Composable
fun LiquidBottomBarHost(          // 推荐入口
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    maxBarWidth: Dp = 460.dp,
    content: @Composable RowScope.() -> Unit,
)

@Composable
fun RowScope.LiquidBottomBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
)
```

条目内部建议 76–78dp 宽、图标 22dp、文字在下。

### 5. 换配色

```kotlin
CompositionLocalProvider(
    LocalLiquidBarColors provides LiquidBarColors(
        accent = Color(0xFFFF6B00),         // 选中项图标/文字、高光
        content = Color(0xFF1C1C1E),        // 未选中项
        surfaceContainer = Color(0xFFF2F2F7) // 玻璃底
    )
) {
    LiquidBottomBarHost(...)
}
```

不传就用内置的浅色/深色两套（跟系统深色模式走）。

### 6. 用到 Android / iOS

仓库里的 `liquidbar` 只配了 `jvm("desktop")`，为的是让 demo 在没有 Android SDK 的机器上也能跑。组件本身全部在 `commonMain`，没有一行平台代码，加平台只要改构建脚本：

```kotlin
// liquidbar/build.gradle.kts
plugins {
    kotlin("multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("com.android.library")          // 或 AGP 9 的 android-kotlin-multiplatform-library
}

kotlin {
    androidTarget()
    iosX64(); iosArm64(); iosSimulatorArm64()
    jvm("desktop")
    // sourceSets 里别忘了 androidMain / iosMain 各加一份 compose.desktop 之外没别的依赖
}
```

Android 侧唯一要注意的是 `minSdk`：玻璃效果依赖 `RuntimeShader`，API 33 以下会自动退化成实色胶囊，不需要额外分支。

## 七种排布

**样式一 · 单胶囊**（`LiquidBottomBarHost`）：所有 tab 装在一个胶囊里，最常规。

**样式二 · 胶囊 + 搜索**（`LiquidBottomBarSearchHost`）：左边胶囊放 3 个普通 tab，最右边单独一个圆形按钮。

![样式二](screenshots/03-样式二-胶囊加搜索.png)

```kotlin
LiquidBottomBarSearchHost(
    selectedIndex = selected,
    onSelected = { selected = it },
    onSearchClick = { /* 打开搜索页 */ },
    backdrop = glassBackdrop,
    tabsCount = 3,
    modifier = Modifier.align(Alignment.BottomCenter),
) {
    listOf("首页", "收藏", "我的").forEachIndexed { index, label ->
        LiquidBottomBarItem(
            modifier = Modifier.width(74.dp),
            selected = selected == index,
            onClick = { selected = index },
        ) { Icon(iconOf(label), null, Modifier.size(22.dp)); Text(label) }
    }
}
```

圆钮和胶囊共用同一个 `backdrop`、同一组效果参数（vibrancy / blur 4dp / lens 24dp）、同一个边光定义，所以断开之后看起来仍是同一块玻璃。默认图标是不依赖图标库的 `DefaultSearchIcon()`，想换成自己的传 `searchIcon = { Icon(...) }`。

3 个 tab 时条目宽度建议 74–78dp；4 个 tab 加圆钮在 360dp 屏上会挤，别这么排。

**样式三 · 可收起**（`LiquidCollapsibleBar`）：展开是完整胶囊，收起是一枚圆钮，圆钮里放当前选中项的图标，点一下展开。

![样式三-展开](screenshots/04-样式三-展开.png)
![样式三-收起](screenshots/05-样式三-收起.png)

```kotlin
val expanded by remember { derivedStateOf { listState.firstVisibleItemIndex < 2 } }

LiquidCollapsibleBar(
    selectedIndex = selected,
    onSelected = { selected = it },
    backdrop = glassBackdrop,
    tabsCount = 4,
    expanded = expanded,
    onExpand = { scope.launch { listState.animateScrollToItem(0) } },
    collapsedIcon = { index -> Icon(iconOf(index), null, Modifier.size(22.dp)) },
) { /* 和样式一样写条目 */ }
```

典型用法是接到列表滚动上：往下滚收起，给内容让位；滚回顶部自动展开。

**样式四 · 竖向侧栏**（`LiquidVerticalBarHost`）：胶囊立起来贴左侧，选中块沿 Y 轴滑动。横屏、平板、折叠屏展开时用。

![样式四-竖向侧栏](screenshots/06-样式四-竖向侧栏.png)

```kotlin
LiquidVerticalBarHost(
    selectedIndex = selected,
    onSelected = { selected = it },
    backdrop = glassBackdrop,
    tabsCount = 4,
    modifier = Modifier.align(Alignment.CenterStart),
) {
    tabs.forEachIndexed { index, _ ->
        LiquidVerticalBarItem(selected = selected == index, onClick = { selected = index }) {
            Icon(iconOf(index), null, Modifier.size(22.dp))
        }
    }
}
```

竖排超过 6 项会顶出屏幕，那种情况别用它，用 Drawer。

**样式五 · 贴底长条**（`LiquidSheetBar`）：占满宽度、只圆上面两个角、直接坐在屏幕底边，不悬浮。

![样式五-贴底长条](screenshots/07-样式五-贴底长条.png)

```kotlin
LiquidSheetBar(
    selectedIndex = selected,
    onSelected = { selected = it },
    backdrop = glassBackdrop,
    tabsCount = 4,
) {
    tabs.forEachIndexed { index, label ->
        LiquidBottomBarItem(
            modifier = Modifier.weight(1f),   // 长条里用 weight 平均分
            selected = selected == index,
            onClick = { selected = index },
        ) { Icon(iconOf(label), null, Modifier.size(22.dp)); Text(label) }
    }
}
```

底部要自己叠手势条：`Modifier.padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())`。

**样式六 · 滚动隐藏**（`rememberLiquidScrollHide`）：往下滚把底栏推出屏幕，往回滚再拉回来。它不是组件，是「状态 + 位移」：

![样式六-滚动隐藏](screenshots/08-样式六-滚动隐藏.png)

```kotlin
val hide = rememberLiquidScrollHide(
    scrollOffset = { listState.firstVisibleItemIndex * 10_000 + listState.firstVisibleItemScrollOffset },
)

LazyColumn(state = listState) { /* ... */ }

LiquidBottomBarHost(
    modifier = Modifier.offset(y = hide.offset),
    ...
)
```

需要调用方把「当前滚动位置」喂进来，因为底栏和滚动容器是兄弟节点。**不要**指望 `NestedScrollConnection`：实测在 Compose Desktop 的滚轮下，滚动容器不向祖先派发 `onPostScroll`，桌面端会完全失效。

| 样式 | 入口 | 适用 |
| --- | --- | --- |
| 一 · 单胶囊 | `LiquidBottomBarHost` | 通用，4 个以内的 tab |
| 二 · 胶囊 + 搜索 | `LiquidBottomBarSearchHost` | 搜索是高频入口、想单独突出 |
| 三 · 可收起 | `LiquidCollapsibleBar` | 内容为主、底栏次要，长列表 |
| 四 · 竖向侧栏 | `LiquidVerticalBarHost` | 横屏、平板、折叠屏展开 |
| 五 · 贴底长条 | `LiquidSheetBar` | 要更「原生安卓」、不要悬浮感 |
| 六 · 滚动隐藏 | `rememberLiquidScrollHide` | 沉浸式内容阅读 |
| 七 · 自适应 | `LiquidAdaptiveBarHost` | 一套代码同时吃竖屏和横屏 |

**样式七 · 自适应**（`LiquidAdaptiveBarHost`）：按窗口宽高比自动在「底部胶囊」和「左侧竖栏」之间切换，一套代码吃竖屏和横屏。

![自适应-竖屏](screenshots/09-自适应-竖屏.png)
![自适应-横屏](screenshots/10-自适应-横屏.png)

判断的是**当前这块画布的宽高比**，不是设备类型，所以分屏、折叠屏展开、桌面小窗都会给对结果。

```kotlin
LiquidAdaptiveBarHost(
    selectedIndex = selected,
    onSelected = { selected = it },
    backdrop = glassBackdrop,
    tabsCount = tabs.size,
    content = {
        tabs.forEachIndexed { i, tab -> LiquidBottomBarItem(...) }
    },
    verticalContent = {
        tabs.forEachIndexed { i, tab -> LiquidVerticalBarItem(...) }
    },
)
```

横竖两种排布结构不同（一个 RowScope 一个 ColumnScope），所以内容要传两份。

## 机型适配

`LiquidBottomBarHost` 已经处理的部分：

| 场景 | 处理方式 |
| --- | --- |
| 全面屏手势条 | 自动叠加 `WindowInsets.navigationBars`，胶囊不会被系统条压住 |
| 三键导航 | 同上，底部留白随系统栏高度变化 |
| 横屏 | 上下留白从 24dp 收到 10dp，左右从 16dp 加到 32dp，避免占太多竖向空间 |
| 平板 / 折叠屏展开 | 最大宽度 460dp 居中，不会拉成一条超长细条 |
| 小屏（320dp 宽） | 条目宽度建议用 `Modifier.weight` 或 68dp，四条目 + 8dp 内距刚好放得下 |
| 深色模式 | `isSystemInDarkTheme()` 自动切深色配色 |
| 刘海 / 挖孔 | 底栏不涉及顶部，无影响；横屏时若你的 Activity 允许 `layoutInDisplayCutoutMode=shortEdges`，左右留白已经够用 |
| 桌面 / Windows / macOS | 同一份 commonMain 代码，insets 恒为 0，`rememberDeviceTilt` 无传感器时高光固定在默认角度 |

窄屏自定义示例：

```kotlin
LiquidBottomBarItem(
    modifier = Modifier.width(68.dp),   // 320dp 屏上四条目 = 272 + 8 内距，够
    ...
)
```

## 已知限制

- **模糊/lens 需要 RuntimeShader**。Android 13（API 33）以下没有，会退化成半透明实色胶囊；桌面端取决于 Skia 后端，软件渲染下 blur 会明显变弱。
- 倾斜高光需要重力传感器，桌面/模拟器上没有，高光角度固定。
- 组件只画底栏，不接管你的导航、不做页面切换。`selectedIndex` 由你自己维护。
- 没有内置徽标（badge），需要的话在条目内容里自己包 `BadgedBox`。

## 跑演示

```bash
./gradlew :demo:run
```

## 许可

Apache License 2.0，见 [LICENSE](LICENSE)。

**这不是从零写的组件**。行为与视觉细节源自 compose-miuix-ui 的 `IosLiquidGlassNavigationBar` 示例与 KernelSU 的浮动底栏，均为 Apache 2.0。来源声明保留在 [NOTICE](NOTICE) 和 `LiquidBottomBar.kt` 文件头，请勿删除。

二次修改请同样以 Apache 2.0 发布，并保留上述声明。
