package io.github.wanxiang.liquidbar

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.dp
import io.github.wanxiang.liquidbar.liquid.InnerShadow
import io.github.wanxiang.liquidbar.liquid.innerShadow
import io.github.wanxiang.liquidbar.liquid.lens
import io.github.wanxiang.liquidbar.liquid.vibrancy
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop

/**
 * 底栏最右侧那个独立的圆形按钮（通常是搜索）。
 *
 * 材质和 [LiquidBottomBar] 是同一块玻璃：同一个 backdrop、同一组效果参数
 * （vibrancy / blur 4dp / lens 24dp）、同一个 [indicatorSpecular] 边光，
 * 连高光方向都跟着重力转，两块看起来才像一块玻璃切出来的。
 */
@Composable
fun LiquidSearchButton(
    backdrop: Backdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBlurEnabled: Boolean = true,
    icon: @Composable () -> Unit = { DefaultSearchIcon() },
) {
    val barColors = LocalLiquidBarColors.current ?: LiquidBarDefaults.colors()
    val isDark = isSystemInDarkTheme()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "liquidSearchPress",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 900f),
        label = "liquidSearchScale",
    )
    val shape = CircleShape
    val containerColor = if (isBlurEnabled) {
        barColors.surfaceContainer.copy(alpha = 0.4f)
    } else {
        barColors.surfaceContainer
    }
    val highlight = rememberGravityRotatedHighlight(indicatorSpecular, extraDegrees = 0f)

    Box(
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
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
                            lens(
                                refractionHeight = 24.dp.toPx(),
                                refractionAmount = 24.dp.toPx(),
                            )
                        },
                        highlight = { highlight.value.copy(alpha = 0.75f) },
                        onDrawSurface = { drawRect(containerColor) },
                    )
                } else {
                    Modifier.background(containerColor, shape)
                },
            )
            .innerShadow(shape = shape) {
                InnerShadow(
                    radius = 8.dp * pressProgress,
                    color = Color.Black.copy(alpha = 0.15f),
                    alpha = pressProgress,
                )
            }
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            top.yukonga.miuix.kmp.theme.LocalContentColor provides barColors.content,
        ) {
            icon()
        }
    }
}

/** 不依赖任何图标库的放大镜，20dp 见方。 */
@Composable
fun DefaultSearchIcon(color: Color = Color.Unspecified) {
    val barColors = LocalLiquidBarColors.current ?: LiquidBarDefaults.colors()
    val tint = if (color == Color.Unspecified) barColors.content else color
    Canvas(Modifier.size(20.dp)) {
        val stroke = 2.dp.toPx()
        val radius = size.minDimension * 0.30f
        val center = Offset(size.width * 0.42f, size.height * 0.42f)
        drawCircle(color = tint, radius = radius, center = center, style = Stroke(width = stroke))
        val start = Offset(
            x = center.x + radius * 0.72f,
            y = center.y + radius * 0.72f,
        )
        drawLine(
            color = tint,
            start = start,
            end = Offset(size.width * 0.88f, size.height * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}
