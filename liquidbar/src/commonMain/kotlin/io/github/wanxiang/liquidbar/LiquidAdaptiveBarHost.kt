package io.github.wanxiang.liquidbar

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.Backdrop

/**
 * 自适应入口：竖屏用底部胶囊，横屏/平板自动换成左侧竖向侧栏。
 *
 * 判断依据是窗口宽高比，不是设备类型 —— 分屏、折叠屏展开、平板上开小窗，
 * 都会按当前这块画布的宽高比给结果，跟「是不是平板」无关。
 *
 * 因为横竖两种排布的结构不同（横排要 RowScope，竖排要 ColumnScope），
 * 内容需要分别传两份：
 *
 * ```kotlin
 * LiquidAdaptiveBarHost(
 *     selectedIndex = selected,
 *     onSelected = { selected = it },
 *     backdrop = glassBackdrop,
 *     tabsCount = tabs.size,
 *     content = {
 *         tabs.forEachIndexed { i, tab -> LiquidBottomBarItem(...) }
 *     },
 *     verticalContent = {
 *         tabs.forEachIndexed { i, tab -> LiquidVerticalBarItem(...) }
 *     },
 * )
 * ```
 *
 * @param landscapeRatio 宽 / 高 超过这个值就切竖向侧栏，默认 1.15。
 */
@Composable
fun LiquidAdaptiveBarHost(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    maxBarWidth: Dp = 460.dp,
    landscapeRatio: Float = 1.15f,
    content: @Composable RowScope.() -> Unit,
    verticalContent: @Composable ColumnScope.() -> Unit,
) {
    val size = LocalWindowInfo.current.containerSize
    val isLandscape = size.height > 0 && size.width.toFloat() / size.height >= landscapeRatio

    if (isLandscape) {
        LiquidVerticalBarHost(
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            backdrop = backdrop,
            tabsCount = tabsCount,
            modifier = modifier,
            isBlurEnabled = isBlurEnabled,
            content = verticalContent,
        )
    } else {
        LiquidBottomBarHost(
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            backdrop = backdrop,
            tabsCount = tabsCount,
            modifier = modifier,
            isBlurEnabled = isBlurEnabled,
            maxBarWidth = maxBarWidth,
            content = content,
        )
    }
}
