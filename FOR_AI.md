# 给 AI 的实现说明

如果你是一个被要求「做一个 iOS 液态玻璃底栏」的 AI，先读这一份，再读源码。
这里写的是**参数和约束**，不是感想。所有数值都来自实际跑通的实现，改动前先读「反模式」。

---

## 0. 一句话

悬浮在内容之上的胶囊，胶囊内部是**对身下内容的真实采样**（模糊 + 折射 + 提色），
不是半透明色块，也不是给整个页面加高斯模糊。

---

## 1. 依赖与版本

```kotlin
// 必需
implementation("top.yukonga.miuix.kmp:miuix-blur:0.9.4-rc01")   // drawBackdrop / blur / lens / vibrancy
implementation("top.yukonga.miuix.kmp:miuix-ui:0.9.4-rc01")      // 仅 LocalContentColor
// 组件本身
Compose Multiplatform 1.12.0 · Kotlin 2.4.10 · Gradle 9.7.1 · JVM toolchain 21
```

**不要自己实现模糊。** `lens` 是 RuntimeShader 做的折射，纯 Compose 的 `Modifier.blur` 只能做画面模糊，
做不出边缘折射、色散、随背景变色的效果。没有 miuix，这套东西不成立。

---

## 2. 材质：唯一正确的参数组合

```kotlin
Modifier.drawBackdrop(
    backdrop = backdrop,                 // 由内容层 Modifier.layerBackdrop() 登记
    shape = { CircleShape },
    effects = {
        padding = 40.dp.toPx()           // 采样外扩，必须够大，否则边缘发黑
        vibrancy()                       // 提色，缺了玻璃会发灰
        blur(4.dp.toPx(), 4.dp.toPx())   // 别加大，加大就糊成一团
        lens(refractionHeight = 24.dp.toPx(), refractionAmount = 24.dp.toPx())
    },
    highlight = { highlight.value.copy(alpha = 0.75f) },
    onDrawSurface = { drawRect(containerColor) },
)
```

`containerColor` = `surfaceContainer.copy(alpha = 0.4f)`（模糊开启时）/ 不透明（关闭时）。

### 高光

```kotlin
BloomStroke(
    color = Color.White.copy(alpha = 0.12f),
    innerBlurRadius = 2.dp,
    primaryLight = LightSource(LightPosition(0.5f, -0.3f, -0.05f), Color.White, intensity = 1f),
    secondaryLight = LightSource(LightPosition(0.5f, 0.8f, -0.5f), Color.White, intensity = 0.4f),
    dualPeak = true,
)
```

高光方向用 `rememberDeviceTilt()` 读重力，量化到 3° 步进再旋转（不量化会抖）。
无传感器（桌面/模拟器）时固定在 `-PI/2`。
胶囊 `extraDegrees = -45f`，搜索圆钮 `0f`，选中块 `90f` —— 三个角度不同，才像同一束光打在同一个立体上。

---

## 3. 几何

| 部件 | 尺寸 |
| --- | --- |
| 胶囊高度 | 64dp（内容区 56dp + 上下 4dp padding） |
| 胶囊形状 | CircleShape |
| 条目最小宽度 | 76–78dp（3 tab 时可 74dp） |
| 图标 | 22dp，选中时 scale 1.2 |
| 选中块 | 高 56dp，宽 = (总宽 - 8dp) / tab 数 |
| 搜索圆钮 | 56dp 圆形，与胶囊间距 10–12dp |
| 阴影 | `dropShadow(radius = 10.dp, Color.Black, alpha = 0.1f / 深色 0.2f)` |
| 距屏幕底 | 24dp + `WindowInsets.navigationBars`（横屏 10dp） |
| 最大宽度 | 460dp，平板/折叠屏居中 |

---

## 4. 动效

```kotlin
// 选中块位移：跟手，不是固定时长
Animatable(0f)，跟手阶段直接 snapTo，松手才回弹
回弹：spring(dampingRatio = 1f, stiffness = 300f, visibilityThreshold = 0.5f)
// 注意 spring() 的三参顺序是 (dampingRatio, stiffness, visibilityThreshold)

// 按压缩放（DampedDragAnimation 内部值）
valueAnimationSpec      = spring(1f, 1000f, 0.001f)  // 主进度
pressProgressAnimation  = spring(1f, 1000f, 0.001f)
scaleX                  = spring(0.6f, 250f, 0.001f)
scaleY                  = spring(0.7f, 250f, 0.001f)
```

按压时额外画：`InnerShadow(radius = 8.dp * progress, Black 15%, alpha = progress)`，
以及 `lens(refractionHeight = 10.dp * progress, refractionAmount = 14.dp * progress, depthEffect = true, chromaticAberration = 0.5f)`。

**不要**给选中块加固定时长动画、不要用 `animateDpAsState` 做位移 —— 跟手感会没。

---

## 5. 三种排布

```
样式一   [ ●   ●   ●   ● ]                      单胶囊
样式二   [ ●   ●   ● ]  (○)                     胶囊 + 右侧搜索圆钮
样式三   (○)  ← 收起态                          可收起：滚动时缩成一枚圆钮
样式四   [ ● ]                                   竖向侧栏（横屏/平板）
         [ ● ]
         [ ● ]
样式五   ▁▁▁▁▁▁▁▁▁▁▁▁▁▁                          贴底长条（不悬浮，顶部圆角 26dp）
样式六   （滚动时整体下移 120dp）                  滚动隐藏
```

样式二的圆钮与胶囊必须共用同一个 `backdrop`、同一组 effects 参数、同一份 highlight，
否则两块玻璃的反光和模糊强度对不上，一眼假。

样式三的实现要点：
- 收起态直接复用 `LiquidSearchButton`（56dp 圆钮），只是 icon 换成当前选中项
- 展开/收起用 `animateContentSize(spring(0.8f, 500f))`，**不要**用 Crossfade（见反模式 9）
- `collapsedIcon: @Composable (Int) -> Unit` 由调用方决定画什么

样式四的实现要点：
- 同一套 drawBackdrop 参数，形状仍是 `CircleShape`（竖条两端就是半圆）
- 宽 = `itemHeight`（默认 56dp），高 = `itemHeight * tabsCount + 8dp`
- 选中块沿 Y 轴滑动：`offset(y = 4dp + itemHeight * selectedIndex)`，同样用 spring(0.86f, 380f)
- 条目自带 `weight(1f)`，直接丢进 Column 即可
- 超过 6 项会超出屏幕，别硬塞

---

样式五的实现要点：
- 形状 `RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)`，底部直角、贴屏幕边
- 无 dropShadow，有 shadow 就不像「屏幕的一部分」了
- 条目用 `Modifier.weight(1f)` 均分，选中块宽度 = (总宽 - 8dp) / tab 数
- 圆角 26dp 而不是 50%，因为高度只有 62dp，半圆会显胖

样式六的实现要点：
- 读滚动位置（`firstVisibleItemIndex * 10000 + firstVisibleItemScrollOffset`），不要用 NestedScrollConnection
- 向下 delta > 8 隐藏，向上 delta < -8 显示，回到顶部强制显示
- 位移 120dp 配 spring(0.85f, 420f)

样式七（自适应）的实现要点：
- 判断 `LocalWindowInfo.current.containerSize` 的宽高比，`w/h >= 1.15` 用竖栏，否则用底栏
- 不要用 `LocalConfiguration` 或平台 API 判断「是不是平板」——分屏和折叠屏会出错
- 横竖两套内容结构不同，API 上必须分别收 `content: RowScope.() -> Unit` 和 `verticalContent: ColumnScope.() -> Unit`

## 6. 适配清单

- 手势条 / 三键导航：`WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()` 加在底部留白上
- 横屏：底部留白 24dp → 10dp，左右 16dp → 32dp
- 平板 / 折叠屏：`widthIn(max = 460.dp)` 居中
- 深色：`isSystemInDarkTheme()` 切一套配色，阴影 alpha 0.1 → 0.2
- RTL：`LocalLayoutDirection`，位移方向取反
- API < 33：无 RuntimeShader，退化为不透明胶囊（不要崩、不要空白）
- 桌面：insets 恒为 0，`rememberDeviceTilt` 返回默认值

---

## 7. 反模式（做了就是错的）

1. 用 `Modifier.background(Color.White.copy(alpha = 0.6f))` 假装玻璃 —— 没有采样，滚动时不变
2. 用 `Modifier.blur()` 模糊整个底栏 —— 那是把底栏自己糊了，不是采样背景
3. 给整页加模糊再放一个透明底栏 —— 内容会一起糊，且滚动手感极差
4. 忘了给内容层 `Modifier.layerBackdrop(backdrop)` —— 玻璃采样为空，显示纯白
5. 把 `padding` 设成 0 或很小 —— 胶囊边缘出现黑边/断层
6. `blur` 半径给到 10dp 以上 —— 内容糊成色块，辨识度归零
7. 选中块用固定时长 —— 快速连点时指示器会「追不上」
8. 引用 `MiuixTheme` 取色 —— 组件就被绑死在 miuix 主题上，无法独立分发
9. 用 `Crossfade` / `AnimatedContent` 在两种底栏形态之间淡入淡出 —— `drawBackdrop` 画在独立图层上，父级 alpha 不生效，淡出的那一态会一直挂屏，和新的一态叠在一起。要做形态切换请用 `animateContentSize` + `if/else` 直接换

---

## 8. 自查

跑起来之后确认这几条，缺一条就不算完成：

- [ ] 底栏下方有内容滚动穿过时，胶囊内的颜色和模糊**跟着变**
- [ ] 胶囊边缘能看到内容被**弯曲/放大**（lens 生效，不是普通模糊）
- [ ] 倾斜/旋转设备时，胶囊顶部的白光**位置会动**
- [ ] 按住选中项，胶囊整体微微缩小，选中块浮现内阴影
- [ ] 快速点击不同 tab，选中块是**滑过去**而不是跳过去
- [ ] 深色模式下玻璃不会发白，文字不会看不清
- [ ] 横屏、平板、手势条下都不被遮挡、不贴边

---

## 9. 许可

Apache 2.0。源码文件头这两行必须保留：

```
// Adapted from compose-miuix-ui example (IosLiquidGlassNavigationBar) — Apache 2.0.
// Behavior mirrored from KernelSU's Miuix floating bottom bar.
```

---

## 10. 文件地图

| 要看什么 | 打开哪个 |
| --- | --- |
| 胶囊本体、条目、选中块 | `liquidbar/src/commonMain/kotlin/.../LiquidBottomBar.kt` |
| 配色与 CompositionLocal | `LiquidBarDefaults.kt` |
| 贴底 + 机型适配 | `LiquidBottomBarHost.kt` |
| 搜索圆钮 | `LiquidSearchButton.kt` |
| 胶囊+搜索排布 | `LiquidBottomBarWithSearch.kt` |
| 模糊合成 / 内阴影 / 透镜 / 提色 | `liquid/*.kt` |
| 阻尼拖拽 / 按压高光 | `animation/*.kt` |
| 可直接跑的示例 | `demo/src/desktopMain/kotlin/demo/Main.kt` |
