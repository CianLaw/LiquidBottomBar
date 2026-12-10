package io.github.wanxiang.liquidbar

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 底部导航栏用到的三种颜色。
 *
 * 刻意只留三个：
 * - [accent] 选中项图标与文字、胶囊高光的颜色
 * - [content] 未选中项的颜色
 * - [surfaceContainer] 玻璃底、非模糊模式下的实色底
 *
 * 想完全贴合自己的设计系统，就自己造一份传进 [LocalLiquidBarColors]。
 */
@Immutable
data class LiquidBarColors(
    val accent: Color,
    val content: Color,
    val surfaceContainer: Color,
)

/** 当前生效的配色；没提供时用 [LiquidBarDefaults.colors]。 */
val LocalLiquidBarColors = staticCompositionLocalOf<LiquidBarColors?> { null }

object LiquidBarDefaults {

    /** 跟随浅色/深色自动给一套中性配色（接近 iOS 26 的观感）。 */
    @Composable
    fun colors(
        accent: Color? = null,
        content: Color? = null,
        surfaceContainer: Color? = null,
    ): LiquidBarColors {
        val isDark = isSystemInDarkTheme()
        val base = if (isDark) DarkColors else LightColors
        return LiquidBarColors(
            accent = accent ?: base.accent,
            content = content ?: base.content,
            surfaceContainer = surfaceContainer ?: base.surfaceContainer,
        )
    }

    /** 取出当前配色：外面用 [LocalLiquidBarColors] 覆盖过就用覆盖值。 */
    @Composable
    internal fun resolve(): LiquidBarColors = LocalLiquidBarColors.current ?: colors()

    private val LightColors = LiquidBarColors(
        accent = Color(0xFF0A84FF),
        content = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFFF2F2F7),
    )

    private val DarkColors = LiquidBarColors(
        accent = Color(0xFF64D2FF),
        content = Color(0xFFF2F2F7),
        surfaceContainer = Color(0xFF1C1C1E),
    )
}
