package io.github.wanxiang.liquidbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.Backdrop

/**
 * 第二种排布：左边一条胶囊放普通 tab，最右边单独一个圆形按钮（搜索）。
 *
 * 两块玻璃共用同一个 [backdrop]，所以断开的胶囊和圆钮看起来仍是同一材质。
 * 建议 tab 数控制在 3 个以内，四个 tab 加圆钮在 360dp 宽屏上会挤。
 */
@Composable
fun LiquidBottomBarWithSearch(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    onSearchClick: () -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    searchIcon: @Composable () -> Unit = { DefaultSearchIcon() },
    content: @Composable RowScope.() -> Unit,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        LiquidBottomBar(
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            backdrop = backdrop,
            tabsCount = tabsCount,
            isBlurEnabled = isBlurEnabled,
            content = content,
        )
        Spacer(Modifier.width(12.dp))
        LiquidSearchButton(
            backdrop = backdrop,
            onClick = onSearchClick,
            isBlurEnabled = isBlurEnabled,
            icon = searchIcon,
        )
    }
}

/** [LiquidBottomBarWithSearch] 的贴底版本，同样处理手势条、横屏、平板最大宽度。 */
@Composable
fun LiquidBottomBarSearchHost(
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    onSearchClick: () -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    maxBarWidth: Dp = 460.dp,
    searchIcon: @Composable () -> Unit = { DefaultSearchIcon() },
    content: @Composable RowScope.() -> Unit,
) {
    val windowInfo = LocalWindowInfo.current
    val isLandscape = windowInfo.containerSize.width > windowInfo.containerSize.height
    val systemPadding = WindowInsets.navigationBars.asPaddingValues()
    val bottomGap = if (isLandscape) 10.dp else 24.dp
    val sideGap = if (isLandscape) 32.dp else 16.dp

    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        LiquidBottomBarWithSearch(
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            onSearchClick = onSearchClick,
            backdrop = backdrop,
            tabsCount = tabsCount,
            isBlurEnabled = isBlurEnabled,
            modifier = Modifier
                .widthIn(max = maxBarWidth)
                .padding(
                    start = sideGap,
                    end = sideGap,
                    bottom = bottomGap + systemPadding.calculateBottomPadding(),
                ),
            searchIcon = searchIcon,
            content = content,
        )
    }
}
