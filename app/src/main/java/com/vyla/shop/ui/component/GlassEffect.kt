package com.vyla.shop.ui.component

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.vyla.shop.ui.component.backdrop.Backdrop
import com.vyla.shop.ui.component.backdrop.drawBackdrop
import com.vyla.shop.ui.component.backdrop.effects.blur
import com.vyla.shop.ui.component.backdrop.effects.colorControls
import com.vyla.shop.ui.component.backdrop.effects.lens
import com.vyla.shop.ui.component.backdrop.highlight.Highlight

@Stable
data class GlassEffectConfig(
    val globalEnabled: Boolean = true,
    val vibrancy: Float = 1f,
    val blurRadius: Float = 10f,
    val lensHeight: Float = 0.5f,
    val lensAmount: Float = 0.5f,
    val depthEffect: Boolean = true,
    val surfaceTintColor: Color = Color.Unspecified,
    val surfaceOpacity: Float = 0.42f,
    val navBarEnabled: Boolean = true,
    val topBarEnabled: Boolean = true,
    val detailBarEnabled: Boolean = true,
    val cardsEnabled: Boolean = false,
) {
    fun isEnabledFor(component: GlassComponent): Boolean =
        globalEnabled && when (component) {
            GlassComponent.NAV_BAR -> navBarEnabled
            GlassComponent.TOP_BAR -> topBarEnabled
            GlassComponent.DETAIL_BAR -> detailBarEnabled
            GlassComponent.CARDS -> cardsEnabled
        }
}

enum class GlassComponent {
    NAV_BAR,
    TOP_BAR,
    DETAIL_BAR,
    CARDS,
}

internal const val LENS_MAX_DP = 48f
internal const val MIN_GLASS_RESOLUTION_SCALE = 0.25f
internal const val MAX_GLASS_RESOLUTION_SCALE = 0.5f
internal const val FULL_QUALITY_BLUR_DP = 8f

fun glassResolutionScale(blurRadiusDp: Float): Float {
    val t = (blurRadiusDp / FULL_QUALITY_BLUR_DP).coerceIn(0f, 1f)
    return (MAX_GLASS_RESOLUTION_SCALE - t * (MAX_GLASS_RESOLUTION_SCALE - MIN_GLASS_RESOLUTION_SCALE))
        .coerceIn(0.15f, 1f)
}

fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = sdkInt >= Build.VERSION_CODES.S

fun glassSaturation(vibrancy: Float): Float = 1f + 0.5f * vibrancy.coerceIn(0f, 2f)

val LocalGlassEffectConfig = staticCompositionLocalOf { GlassEffectConfig() }
val LocalAppBackdrop = staticCompositionLocalOf<Backdrop> { error("No AppBackdrop provided") }

/**
 * Echo-inspired Liquid Glass modifier with RenderEffect blur, vibrancy, and lens refraction on
 * Android 12+ (API 31+), and a clean frosted-translucent fallback on older versions or when disabled.
 */
@Composable
fun Modifier.liquidGlass(
    config: GlassEffectConfig = LocalGlassEffectConfig.current,
    component: GlassComponent? = null,
    shape: CornerBasedShape = RoundedCornerShape(24.dp),
    applyEdgeEffects: Boolean = true,
    blurRadiusDp: Float = config.blurRadius,
): Modifier {
    val isDark = MaterialTheme.colorScheme.surface.luminance() <= 0.5f
    val surfaceTintColor = if (config.surfaceTintColor.isSpecified) {
        config.surfaceTintColor
    } else if (isDark) {
        Color(0xFF141418)
    } else {
        Color(0xFFFAFAFC)
    }
    val enabled = if (component != null) config.isEnabledFor(component) else config.globalEnabled

    if (!enabled || !isGlassSupported()) {
        val fallbackAlpha = if (isDark) 0.86f else 0.90f
        val borderColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.07f)
        return this
            .clip(shape)
            .background(surfaceTintColor.copy(alpha = fallbackAlpha), shape)
            .border(1.dp, borderColor, shape)
    }

    val backdrop = LocalAppBackdrop.current
    val density = LocalDensity.current
    val resolutionScale = glassResolutionScale(blurRadiusDp)
    val blurPx = with(density) { blurRadiusDp.dp.toPx() } * resolutionScale
    val saturation = glassSaturation(config.vibrancy)
    val lensHeightPx = with(density) { (config.lensHeight * LENS_MAX_DP).dp.toPx() } * resolutionScale
    val lensAmountPx = with(density) { (config.lensAmount * LENS_MAX_DP).dp.toPx() } * resolutionScale

    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            if (saturation != 1f) {
                colorControls(saturation = saturation)
            }
            if (blurPx > 0f) {
                blur(blurPx)
            }
            if (
                applyEdgeEffects &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                (lensHeightPx > 0f || lensAmountPx > 0f)
            ) {
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = false,
                    chromaticAberration = false,
                )
            }
        },
        highlight = if (applyEdgeEffects && config.depthEffect) ({ Highlight.Default }) else null,
        shadow = null,
        onDrawSurface = {
            if (config.surfaceOpacity > 0f) {
                drawRect(
                    color = surfaceTintColor.copy(alpha = config.surfaceOpacity),
                    size = size,
                )
            }
        },
        backdropScale = resolutionScale,
    )
}
