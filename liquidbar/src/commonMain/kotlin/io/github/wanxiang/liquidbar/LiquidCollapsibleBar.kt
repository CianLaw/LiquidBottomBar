package io.github.wanxiang.liquidbar

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.blur.Backdrop

/**
 * 第三种排布：可收起。
 *
 * 展开时是完整的胶囊（等同 [LiquidBottomBar]），收起时缩成一枚 56dp 圆钮，
 * 圆钮里放当前选中项的图标，点一下再展开。
 *
 * 典型用法是接到列表滚动状态上：往下滚就收起来，给内容让位，滚回顶部再自动展开。
 *
 * ```kotlin
 * val expanded by remember { derivedStateOf { listState.firstVisibleItemIndex < 2 } }
 * LiquidCollapsibleBar(
 *     expanded = expanded,
 *     onExpand = { scope.launch { listState.animateScrollToItem(0) } },
 *     ...
 * )
 * ```
 *
 * 注意：这里用 `animateContentSize` 而**不是** Crossfade / AnimatedContent。
 * 因为 `drawBackdrop` 绘制在独立图层上，父级给它的 alpha 不生效，
 * 淡出中的那一态会一直挂在屏幕上，跟新的一态叠在一起。
 */
@Composable
fun LiquidCollapsibleBar(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    expanded: Boolean,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    collapsedIcon: @Composable (Int) -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = modifier.animateContentSize(
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (expanded) {
            LiquidBottomBar(
                selectedIndex = selectedIndex,
                onSelected = onSelected,
                backdrop = backdrop,
                tabsCount = tabsCount,
                isBlurEnabled = isBlurEnabled,
                content = content,
            )
        } else {
            LiquidSearchButton(
                backdrop = backdrop,
                onClick = onExpand,
                isBlurEnabled = isBlurEnabled,
                icon = { collapsedIcon(selectedIndex) },
            )
        }
    }
}
