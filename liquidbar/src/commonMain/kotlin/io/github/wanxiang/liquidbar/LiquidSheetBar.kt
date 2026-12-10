package io.github.wanxiang.liquidbar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.wanxiang.liquidbar.liquid.lens
import io.github.wanxiang.liquidbar.liquid.vibrancy
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.theme.LocalContentColor

/**
 * 第五种排布：贴底长条。占满宽度、只圆上面两个角、直接坐在屏幕底边。
 *
 * 和前面四种的区别是「不悬浮」——没有四周留白、没有投影，视觉上更像是屏幕的一部分。
 * 玻璃参数与 [LiquidBottomBar] 同源。
 *
 * 一般直接配合 `WindowInsets.navigationBars` 使用：
 * ```kotlin
 * LiquidSheetBar(
 *     modifier = Modifier.padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
 *     ...
 * )
 * ```
 */
@Composable
fun LiquidSheetBar(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    barHeight: Dp = 62.dp,
    cornerRadius: Dp = 26.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val barColors = LocalLiquidBarColors.current ?: LiquidBarDefaults.colors()
    val isDark = isSystemInDarkTheme()
    val density = LocalDensity.current
    val containerColor = if (isBlurEnabled) {
        barColors.surfaceContainer.copy(alpha = 0.4f)
    } else {
        barColors.surfaceContainer
    }
    val shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)
    val highlight = rememberGravityRotatedHighlight(indicatorSpecular, extraDegrees = -45f)

    var totalWidthPx by remember { mutableFloatStateOf(0f) }
    val tabWidth: Dp = with(density) {
        if (totalWidthPx <= 0f) 0.dp else ((totalWidthPx - 8.dp.toPx()) / tabsCount).toDp()
    }
    val indicatorOffset by animateDpAsState(
        targetValue = 4.dp + tabWidth * selectedIndex,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f),
        label = "liquidSheetOffset",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .then(
                if (isBlurEnabled) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            padding = 40.dp.toPx()
                            vibrancy()
                            blur(4.dp.toPx(), 4.dp.toPx())
                            lens(refractionHeight = 20.dp.toPx(), refractionAmount = 20.dp.toPx())
                        },
                        highlight = { highlight.value.copy(alpha = 0.6f) },
                        onDrawSurface = { drawRect(containerColor) },
                    )
                } else {
                    Modifier.background(containerColor, shape)
                },
            ),
        contentAlignment = Alignment.TopStart,
    ) {
        if (tabWidth > 0.dp) {
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset, y = 4.dp)
                    .width(tabWidth)
                    .height(barHeight - 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (!isDark) Color.Black.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.1f),
                    ),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .onSizeChanged { totalWidthPx = it.width.toFloat() }
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides barColors.content) { content() }
        }
    }
}
