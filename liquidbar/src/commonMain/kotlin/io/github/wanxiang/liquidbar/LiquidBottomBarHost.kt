package io.github.wanxiang.liquidbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.Backdrop

/**
 * 把 [LiquidBottomBar] 摆到屏幕底部，并顺手处理各机型的差异：
 *
 * - **手势条 / 三键导航**：自动加 [WindowInsets.navigationBars]，不会被系统条压住
 * - **平板 / 折叠屏 / 横屏**：限制最大宽度并居中，不会拉成一条超长细条
 * - **横屏时**：上下留白收窄，把高度还给内容
 *
 * 想自己控制位置就直接用 [LiquidBottomBar]，它本身不带任何内外边距。
 */
@Composable
fun LiquidBottomBarHost(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    maxBarWidth: Dp = 460.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val windowInfo = LocalWindowInfo.current
    val isLandscape = windowInfo.containerSize.width > windowInfo.containerSize.height
    val systemPadding = WindowInsets.navigationBars.asPaddingValues()
    val bottomGap = if (isLandscape) 10.dp else 24.dp
    val sideGap = if (isLandscape) 32.dp else 16.dp

    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        LiquidBottomBar(
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            backdrop = backdrop,
            tabsCount = tabsCount,
            isBlurEnabled = isBlurEnabled,
            modifier = Modifier
                .widthIn(max = maxBarWidth)
                .padding(
                    start = sideGap,
                    end = sideGap,
                    top = 0.dp,
                    bottom = bottomGap + systemPadding.calculateBottomPadding(),
                ),
            content = content,
        )
    }
}
