package io.github.wanxiang.liquidbar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 第六种交互：往下滚就把底栏推出屏幕，往回滚再拉回来。
 *
 * 它不是一个组件，而是「状态 + 位移」的组合，拆开是刻意的：底栏和滚动容器是兄弟节点，
 * 必须由调用方把两条信息分别接上。
 *
 * ```kotlin
 * val hide = rememberLiquidScrollHide(
 *     scrollOffset = { listState.firstVisibleItemIndex * 10_000 + listState.firstVisibleItemScrollOffset },
 * )
 *
 * LazyColumn(state = listState) { ... }
 *
 * LiquidBottomBarHost(
 *     modifier = Modifier.offset(y = hide.offset),
 *     ...
 * )
 * ```
 *
 * 为什么不收 `NestedScrollConnection`：实测在 Compose Desktop 的滚轮下，
 * 滚动容器不会把位移派发给祖先的 `onPostScroll`，桌面端会完全失效。
 * 直接读滚动位置在所有平台都稳。
 *
 * 和样式三「可收起」的区别：可收起是缩成一枚圆钮（体积变小），
 * 这个是整体向下位移（体积不变），别在同一界面同时用。
 *
 * @param scrollOffset 当前滚动位置的单调近似值，变大表示往下翻。
 * @param hideDistance 完全隐藏时下移的距离，默认 120dp。
 */
@Composable
fun rememberLiquidScrollHide(
    scrollOffset: () -> Int,
    hideDistance: Dp = 120.dp,
): LiquidScrollHideState {
    var hidden by remember { mutableStateOf(false) }
    var lastOffset by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        snapshotFlow { scrollOffset() }.collect { current ->
            val delta = current - lastOffset
            if (delta > 8 && current > 8) hidden = true
            if (delta < -8) hidden = false
            if (current <= 0) hidden = false
            lastOffset = current
        }
    }

    val offset by animateDpAsState(
        targetValue = if (hidden) hideDistance else 0.dp,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "liquidScrollHide",
    )

    return LiquidScrollHideState(hidden = hidden, offset = offset)
}

/** [rememberLiquidScrollHide] 的返回值：`offset` 直接给底栏。 */
data class LiquidScrollHideState(
    val hidden: Boolean,
    val offset: Dp,
)
