package demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.foundation.clickable
import io.github.wanxiang.liquidbar.LiquidBottomBarHost
import io.github.wanxiang.liquidbar.LiquidBottomBarItem
import io.github.wanxiang.liquidbar.LiquidBottomBarSearchHost
import io.github.wanxiang.liquidbar.LiquidCollapsibleBar
import io.github.wanxiang.liquidbar.LiquidAdaptiveBarHost
import io.github.wanxiang.liquidbar.LiquidSheetBar
import io.github.wanxiang.liquidbar.LiquidVerticalBarHost
import io.github.wanxiang.liquidbar.rememberLiquidScrollHide
import io.github.wanxiang.liquidbar.LiquidVerticalBarItem
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop

private val tabs = listOf("首页", "收藏", "搜索", "我的")

private val palette = listOf(
    Color(0xFFFFB86B), Color(0xFF6BB6FF), Color(0xFF7BE0A8),
    Color(0xFFFF8FA3), Color(0xFFB99CFF), Color(0xFF5FD6E8),
    Color(0xFFFFD166), Color(0xFF8CD790),
)

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "LiquidBottomBar",
        state = rememberWindowState(width = 420.dp, height = 860.dp),
    ) {
        MaterialTheme { DemoScreen() }
    }
}

@Composable
private fun DemoScreen() {
    var selected by remember { mutableIntStateOf(0) }
    var style by remember { mutableIntStateOf(0) }
    val gridState = rememberLazyGridState()
    val winSize = LocalWindowInfo.current.containerSize
    val isLandscape = winSize.height > 0 && winSize.width > winSize.height
    val hide = rememberLiquidScrollHide(
        scrollOffset = { gridState.firstVisibleItemIndex * 10_000 + gridState.firstVisibleItemScrollOffset },
    )
    var collapsed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val glassBackdrop = rememberLayerBackdrop {
        drawRect(Color(0xFFF6F6F9))
        drawContent()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F9)),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .then(Modifier.layerBackdrop(glassBackdrop)),
            contentPadding = PaddingValues(
                start = if (style == 3 || (style == 6 && isLandscape)) 100.dp else 20.dp,
                end = 20.dp,
                top = 28.dp,
                bottom = 44.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(3) }) {
                Column(Modifier.padding(bottom = 6.dp)) {
                    Text("万象集", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "液态玻璃底部导航栏 · 独立开源组件",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF8A8A8E),
                    )
                    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StyleChip("单胶囊", style == 0) { style = 0 }
                        StyleChip("搜索键", style == 1) { style = 1 }
                        StyleChip(
                            if (style == 2 && collapsed) "点这展开" else "可收起",
                            style == 2,
                        ) {
                            if (style == 2) collapsed = !collapsed else { style = 2; collapsed = false }
                        }
                        StyleChip("竖向侧栏", style == 3) { style = 3 }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StyleChip("贴底长条", style == 4) { style = 4 }
                        StyleChip("滚动隐藏${if (hide.hidden) "·已隐藏" else ""}", style == 5) { style = 5 }
                        StyleChip("自适应", style == 6) { style = 6 }
                    }
                    }
                }
            }
            items(27) { index -> AppTile(index) }
        }

        if (style == 0) {
            LiquidBottomBarHost(
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = glassBackdrop,
                tabsCount = tabs.size,
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                tabs.forEachIndexed { index, label -> TabItem(index, label, selected) { selected = it } }
            }
        } else if (style == 1) {
            LiquidBottomBarSearchHost(
                selectedIndex = selected.coerceAtMost(2),
                onSelected = { selected = it },
                onSearchClick = { selected = 2 },
                backdrop = glassBackdrop,
                tabsCount = 3,
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                listOf("首页", "收藏", "我的").forEachIndexed { index, label ->
                    TabItem(index, label, selected) { selected = it }
                }
            }
        } else if (style == 3) {
            LiquidVerticalBarHost(
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = glassBackdrop,
                tabsCount = tabs.size,
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                tabs.forEachIndexed { index, label ->
                    LiquidVerticalBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                    ) {
                        Icon(
                            imageVector = when (label) {
                                "首页" -> Icons.Filled.Home
                                "收藏" -> Icons.Filled.Star
                                "搜索" -> Icons.Filled.Search
                                else -> Icons.Filled.Person
                            },
                            contentDescription = label,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        } else if (style == 4) {
            LiquidSheetBar(
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = glassBackdrop,
                tabsCount = tabs.size,
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                tabs.forEachIndexed { index, label ->
                    LiquidBottomBarItem(
                        modifier = Modifier.weight(1f),
                        selected = selected == index,
                        onClick = { selected = index },
                    ) {
                        Icon(
                            imageVector = when (label) {
                                "首页" -> Icons.Filled.Home
                                "收藏" -> Icons.Filled.Star
                                "搜索" -> Icons.Filled.Search
                                else -> Icons.Filled.Person
                            },
                            contentDescription = label,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(label)
                    }
                }
            }
        } else if (style == 5) {
            LiquidBottomBarHost(
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = glassBackdrop,
                tabsCount = tabs.size,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = hide.offset),
            ) {
                tabs.forEachIndexed { index, label -> TabItem(index, label, selected) { selected = it } }
            }
        } else if (style == 6) {
            LiquidAdaptiveBarHost(
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = glassBackdrop,
                tabsCount = tabs.size,
                modifier = Modifier.fillMaxSize(),
                content = {
                    tabs.forEachIndexed { index, label -> TabItem(index, label, selected) { selected = it } }
                },
                verticalContent = {
                    tabs.forEachIndexed { index, label ->
                        LiquidVerticalBarItem(selected = selected == index, onClick = { selected = index }) {
                            Icon(
                                imageVector = when (label) {
                                    "首页" -> Icons.Filled.Home
                                    "收藏" -> Icons.Filled.Star
                                    "搜索" -> Icons.Filled.Search
                                    else -> Icons.Filled.Person
                                },
                                contentDescription = label,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                },
            )
        } else {
            LiquidCollapsibleBar(
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = glassBackdrop,
                tabsCount = tabs.size,
                expanded = !collapsed,
                onExpand = { scope.launch { gridState.animateScrollToItem(0) } },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 26.dp),
                collapsedIcon = { index ->
                    Icon(
                        imageVector = when (index) {
                            0 -> Icons.Filled.Home
                            1 -> Icons.Filled.Star
                            2 -> Icons.Filled.Search
                            else -> Icons.Filled.Person
                        },
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                },
            ) {
                tabs.forEachIndexed { index, label -> TabItem(index, label, selected) { selected = it } }
            }
        }
    }
}

@Composable
private fun AppTile(index: Int) {
    val color = palette[index % palette.size]
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.6f)))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
        }
    }
}


@Composable
private fun RowScope.TabItem(index: Int, label: String, selected: Int, onClick: (Int) -> Unit) {
    LiquidBottomBarItem(
        modifier = Modifier.width(78.dp),
        selected = selected == index,
        onClick = { onClick(index) },
    ) {
        Icon(
            imageVector = when (label) {
                "首页" -> Icons.Filled.Home
                "收藏" -> Icons.Filled.Star
                "搜索" -> Icons.Filled.Search
                else -> Icons.Filled.Person
            },
            contentDescription = label,
            modifier = Modifier.size(22.dp),
        )
        Text(label)
    }
}

@Composable
private fun StyleChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (active) Color(0xFF0A84FF) else Color(0xFFE9E9EE))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) Color.White else Color(0xFF5A5A5F),
        )
    }
}
