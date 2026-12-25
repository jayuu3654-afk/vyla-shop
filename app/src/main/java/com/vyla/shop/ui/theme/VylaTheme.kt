package com.vyla.shop.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme

val DefaultVylaSeedColor = Color(0xFFED5564)

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class VylaFontOption(val label: String) {
    SYSTEM("System"),
    OUTFIT("Outfit"),
    PLUS_JAKARTA("Plus Jakarta"),
    GOOGLE_SANS("Google Sans"),
}

val AccentPresets: List<Pair<String, Color>> = listOf(
    "Coral" to Color(0xFFED5564),
    "Cobalt" to Color(0xFF3B82F6),
    "Emerald" to Color(0xFF10B981),
    "Violet" to Color(0xFF8B5CF6),
    "Amber" to Color(0xFFF59E0B),
    "Rose" to Color(0xFFF43F5E),
)

@Composable
fun VylaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    pureBlack: Boolean = false,
    isMonochrome: Boolean = false,
    isNothingTheme: Boolean = false,
    isCyberpunkTheme: Boolean = false,
    useDynamicColor: Boolean = false,
    seedColor: Color = DefaultVylaSeedColor,
    fontOption: VylaFontOption = VylaFontOption.OUTFIT,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val brandFont = remember(fontOption) {
        when (fontOption) {
            VylaFontOption.SYSTEM -> FontFamily.Default
            VylaFontOption.OUTFIT -> OutfitFontFamily
            VylaFontOption.PLUS_JAKARTA -> PlusJakartaSansFontFamily
            VylaFontOption.GOOGLE_SANS -> GoogleSansFontFamily
        }
    }

    val baseScheme = when {
        isCyberpunkTheme -> remember(darkTheme) { cyberpunkColorScheme(darkTheme) }
        isNothingTheme -> remember(darkTheme) { nothingColorScheme(darkTheme) }
        isMonochrome -> {
            val mono = rememberDynamicColorScheme(
                seedColor = Color(0xFF808080),
                isDark = darkTheme,
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
                style = PaletteStyle.Monochrome,
            )
            remember(mono) { mono.toGrayscaleColorScheme() }
        }
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> rememberDynamicColorScheme(
            seedColor = seedColor,
            isDark = darkTheme,
            specVersion = ColorSpec.SpecVersion.SPEC_2025,
            style = PaletteStyle.TonalSpot,
        )
    }

    val colorScheme = remember(baseScheme, pureBlack, darkTheme, isNothingTheme, isCyberpunkTheme) {
        if (!isNothingTheme && !isCyberpunkTheme && darkTheme && pureBlack) {
            baseScheme.pureBlack(true)
        } else {
            baseScheme
        }
    }

    val nothingTokens = remember(darkTheme) {
        if (darkTheme) NothingDarkTokens else NothingLightTokens
    }
    val cyberpunkTokens = remember(darkTheme) {
        if (darkTheme) CyberpunkDarkTokens else CyberpunkLightTokens
    }

    val activeTypography = remember(isNothingTheme, isCyberpunkTheme, brandFont) {
        when {
            isCyberpunkTheme -> cyberpunkTypography()
            isNothingTheme -> nothingTypography()
            else -> getTypography(brandFont)
        }
    }

    val activeShapes = when {
        isCyberpunkTheme -> remember { cyberpunkShapes() }
        isNothingTheme -> remember { nothingShapes() }
        else -> MaterialTheme.shapes.copy(
            extraSmall = RoundedCornerShape(16.dp),
            small = RoundedCornerShape(18.dp),
            medium = RoundedCornerShape(24.dp),
            large = RoundedCornerShape(28.dp),
        )
    }

    CompositionLocalProvider(
        LocalIsNothingTheme provides isNothingTheme,
        LocalNothingTokens provides nothingTokens,
        LocalIsCyberpunkTheme provides isCyberpunkTheme,
        LocalCyberpunkTokens provides cyberpunkTokens,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = activeTypography,
            shapes = activeShapes,
            content = content,
        )
    }
}

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) {
        copy(
            surface = Color.Black,
            background = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0C0C0C),
            surfaceContainer = Color(0xFF141414),
            surfaceContainerHigh = Color(0xFF1B1B1B),
            surfaceContainerHighest = Color(0xFF222222),
        )
    } else {
        this
    }

fun ColorScheme.toGrayscaleColorScheme(): ColorScheme {
    fun convert(color: Color): Color {
        val hsl = FloatArray(3)
        androidx.core.graphics.ColorUtils.colorToHSL(color.toArgb(), hsl)
        hsl[1] = 0f
        return Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl)).copy(alpha = color.alpha)
    }

    return copy(
        primary = convert(primary),
        onPrimary = convert(onPrimary),
        primaryContainer = convert(primaryContainer),
        onPrimaryContainer = convert(onPrimaryContainer),
        inversePrimary = convert(inversePrimary),
        secondary = convert(secondary),
        onSecondary = convert(onSecondary),
        secondaryContainer = convert(secondaryContainer),
        onSecondaryContainer = convert(onSecondaryContainer),
        tertiary = convert(tertiary),
        onTertiary = convert(onTertiary),
        tertiaryContainer = convert(tertiaryContainer),
        onTertiaryContainer = convert(onTertiaryContainer),
        background = convert(background),
        onBackground = convert(onBackground),
        surface = convert(surface),
        onSurface = convert(onSurface),
        surfaceVariant = convert(surfaceVariant),
        onSurfaceVariant = convert(onSurfaceVariant),
        surfaceTint = convert(surfaceTint),
        inverseSurface = convert(inverseSurface),
        inverseOnSurface = convert(inverseOnSurface),
        error = convert(error),
        onError = convert(onError),
        errorContainer = convert(errorContainer),
        onErrorContainer = convert(onErrorContainer),
        outline = convert(outline),
        outlineVariant = convert(outlineVariant),
        scrim = convert(scrim),
        surfaceBright = convert(surfaceBright),
        surfaceDim = convert(surfaceDim),
        surfaceContainer = convert(surfaceContainer),
        surfaceContainerHigh = convert(surfaceContainerHigh),
        surfaceContainerHighest = convert(surfaceContainerHighest),
        surfaceContainerLow = convert(surfaceContainerLow),
        surfaceContainerLowest = convert(surfaceContainerLowest),
    )
}
