package io.github.wanxiang.liquidbar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wanxiang.liquidbar.liquid.lens
import io.github.wanxiang.liquidbar.liquid.vibrancy
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.theme.LocalContentColor

/**
 * 第四种排布：竖向侧栏。横屏、平板、折叠屏展开时用它，竖向空间比横向宽裕。
 *
 * 材质与 [LiquidBottomBar] 完全同源（同一个 backdrop、同一组 effects、同一份高光定义），
 * 只是把胶囊立起来，选中块沿 Y 轴滑动。
 *
 * 它不适合放满 5 个以上的 tab —— 竖排超过 6 项会顶到屏幕外，那种情况该用 Drawer。
 */
@Composable
fun LiquidVerticalBar(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    itemHeight: Dp = 56.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val barColors = LocalLiquidBarColors.current ?: LiquidBarDefaults.colors()
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isBlurEnabled) {
        barColors.surfaceContainer.copy(alpha = 0.4f)
    } else {
        barColors.surfaceContainer
    }
    val shape = CircleShape
    val highlight = rememberGravityRotatedHighlight(indicatorSpecular, extraDegrees = 0f)
    val barHeight = itemHeight * tabsCount + 8.dp
    val offsetY by animateDpAsState(
        targetValue = 4.dp + itemHeight * selectedIndex,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f),
        label = "liquidVerticalOffset",
    )

    Box(
        modifier = modifier
            .width(itemHeight)
            .height(barHeight)
            .dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = 10.dp,
                    color = Color.Black,
                    alpha = if (isDark) 0.2f else 0.1f,
                ),
            )
            .then(
                if (isBlurEnabled) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            padding = 40.dp.toPx()
                            vibrancy()
                            blur(4.dp.toPx(), 4.dp.toPx())
                            lens(refractionHeight = 24.dp.toPx(), refractionAmount = 24.dp.toPx())
                        },
                        highlight = { highlight.value.copy(alpha = 0.75f) },
                        onDrawSurface = { drawRect(containerColor) },
                    )
                } else {
                    Modifier.background(containerColor, shape)
                },
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        // 选中块：沿 Y 轴滑动，不是跳变
        Box(
            modifier = Modifier
                .offset(y = offsetY)
                .padding(horizontal = 4.dp)
                .width(itemHeight - 8.dp)
                .height(itemHeight)
                .clip(CircleShape)
                .background(
                    if (!isDark) Color.Black.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.1f),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CompositionLocalProvider(LocalContentColor provides barColors.content) { content() }
        }
    }
}

/** 竖向侧栏的一个条目，自带 `weight(1f)`，直接放进 [LiquidVerticalBar] 即可。 */
@Composable
fun ColumnScope.LiquidVerticalBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

/**
 * 贴左侧摆放的 [LiquidVerticalBar]，处理状态栏、横屏窄边距。
 * 想让它贴右边，传 `Modifier.align(Alignment.CenterEnd)` 对应的 Host 或直接用组件本身。
 */
@Composable
fun LiquidVerticalBarHost(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    itemHeight: Dp = 56.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.CenterStart,
    ) {
        LiquidVerticalBar(
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            backdrop = backdrop,
            tabsCount = tabsCount,
            isBlurEnabled = isBlurEnabled,
            itemHeight = itemHeight,
            modifier = Modifier.padding(start = 12.dp),
            content = content,
        )
    }
}
