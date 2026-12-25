package com.vyla.shop.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vyla.shop.ui.component.GlassEffectConfig
import com.vyla.shop.ui.theme.DefaultVylaSeedColor
import com.vyla.shop.ui.theme.ThemeMode
import com.vyla.shop.ui.theme.VylaFontOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vylaPrefs: DataStore<Preferences> by preferencesDataStore(name = "vyla_settings")

data class VylaSettingsState(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val pureBlack: Boolean = false,
    val isMonochrome: Boolean = false,
    val isNothingTheme: Boolean = false,
    val isCyberpunkTheme: Boolean = false,
    val useDynamicColor: Boolean = false,
    val seedColor: Color = DefaultVylaSeedColor,
    val fontOption: VylaFontOption = VylaFontOption.OUTFIT,
    val glass: GlassEffectConfig = GlassEffectConfig(),
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val currency: String = "INR",
    val orderAlerts: Boolean = true,
    val dropAlerts: Boolean = true,
    val promoAlerts: Boolean = false,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PURE_BLACK = booleanPreferencesKey("pure_black")
        val MONOCHROME = booleanPreferencesKey("monochrome")
        val NOTHING_THEME = booleanPreferencesKey("nothing_theme")
        val CYBERPUNK_THEME = booleanPreferencesKey("cyberpunk_theme")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val SEED_COLOR = intPreferencesKey("seed_color")
        val FONT_OPTION = stringPreferencesKey("font_option")

        val GLASS_GLOBAL = booleanPreferencesKey("glass_global")
        val GLASS_VIBRANCY = floatPreferencesKey("glass_vibrancy")
        val GLASS_BLUR = floatPreferencesKey("glass_blur")
        val GLASS_LENS_HEIGHT = floatPreferencesKey("glass_lens_height")
        val GLASS_LENS_AMOUNT = floatPreferencesKey("glass_lens_amount")
        val GLASS_DEPTH = booleanPreferencesKey("glass_depth")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val GLASS_NAV_BAR = booleanPreferencesKey("glass_nav_bar")
        val GLASS_TOP_BAR = booleanPreferencesKey("glass_top_bar")
        val GLASS_DETAIL_BAR = booleanPreferencesKey("glass_detail_bar")
        val GLASS_CARDS = booleanPreferencesKey("glass_cards")

        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val CURRENCY = stringPreferencesKey("currency")
        val ORDER_ALERTS = booleanPreferencesKey("order_alerts")
        val DROP_ALERTS = booleanPreferencesKey("drop_alerts")
        val PROMO_ALERTS = booleanPreferencesKey("promo_alerts")
    }

    val settingsFlow: Flow<VylaSettingsState> = context.vylaPrefs.data.map { p ->
        VylaSettingsState(
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: ThemeMode.DARK.name) }
                .getOrDefault(ThemeMode.DARK),
            pureBlack = p[Keys.PURE_BLACK] ?: false,
            isMonochrome = p[Keys.MONOCHROME] ?: false,
            isNothingTheme = p[Keys.NOTHING_THEME] ?: false,
            isCyberpunkTheme = p[Keys.CYBERPUNK_THEME] ?: false,
            useDynamicColor = p[Keys.DYNAMIC_COLOR] ?: false,
            seedColor = p[Keys.SEED_COLOR]?.let { Color(it) } ?: DefaultVylaSeedColor,
            fontOption = runCatching { VylaFontOption.valueOf(p[Keys.FONT_OPTION] ?: VylaFontOption.OUTFIT.name) }
                .getOrDefault(VylaFontOption.OUTFIT),
            glass = GlassEffectConfig(
                globalEnabled = p[Keys.GLASS_GLOBAL] ?: true,
                vibrancy = p[Keys.GLASS_VIBRANCY] ?: 1f,
                blurRadius = p[Keys.GLASS_BLUR] ?: 10f,
                lensHeight = p[Keys.GLASS_LENS_HEIGHT] ?: 0.5f,
                lensAmount = p[Keys.GLASS_LENS_AMOUNT] ?: 0.5f,
                depthEffect = p[Keys.GLASS_DEPTH] ?: true,
                surfaceOpacity = p[Keys.GLASS_OPACITY] ?: 0.42f,
                navBarEnabled = p[Keys.GLASS_NAV_BAR] ?: true,
                topBarEnabled = p[Keys.GLASS_TOP_BAR] ?: true,
                detailBarEnabled = p[Keys.GLASS_DETAIL_BAR] ?: true,
                cardsEnabled = p[Keys.GLASS_CARDS] ?: false,
            ),
            hapticsEnabled = p[Keys.HAPTICS] ?: true,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            currency = p[Keys.CURRENCY] ?: "INR",
            orderAlerts = p[Keys.ORDER_ALERTS] ?: true,
            dropAlerts = p[Keys.DROP_ALERTS] ?: true,
            promoAlerts = p[Keys.PROMO_ALERTS] ?: false,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) = context.vylaPrefs.edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setPureBlack(v: Boolean) = context.vylaPrefs.edit { it[Keys.PURE_BLACK] = v }
    suspend fun setMonochrome(v: Boolean) = context.vylaPrefs.edit { it[Keys.MONOCHROME] = v }
    suspend fun setNothingTheme(v: Boolean) = context.vylaPrefs.edit {
        it[Keys.NOTHING_THEME] = v
        if (v) it[Keys.CYBERPUNK_THEME] = false
    }
    suspend fun setCyberpunkTheme(v: Boolean) = context.vylaPrefs.edit {
        it[Keys.CYBERPUNK_THEME] = v
        if (v) it[Keys.NOTHING_THEME] = false
    }
    suspend fun setDynamicColor(v: Boolean) = context.vylaPrefs.edit { it[Keys.DYNAMIC_COLOR] = v }
    suspend fun setSeedColor(color: Color) = context.vylaPrefs.edit {
        it[Keys.SEED_COLOR] = color.toArgb()
        it[Keys.DYNAMIC_COLOR] = false
    }
    suspend fun setFontOption(font: VylaFontOption) = context.vylaPrefs.edit { it[Keys.FONT_OPTION] = font.name }

    suspend fun setGlassGlobal(v: Boolean) = context.vylaPrefs.edit { it[Keys.GLASS_GLOBAL] = v }
    suspend fun setGlassVibrancy(v: Float) = context.vylaPrefs.edit { it[Keys.GLASS_VIBRANCY] = v }
    suspend fun setGlassBlur(v: Float) = context.vylaPrefs.edit { it[Keys.GLASS_BLUR] = v }
    suspend fun setGlassLensHeight(v: Float) = context.vylaPrefs.edit { it[Keys.GLASS_LENS_HEIGHT] = v }
    suspend fun setGlassLensAmount(v: Float) = context.vylaPrefs.edit { it[Keys.GLASS_LENS_AMOUNT] = v }
    suspend fun setGlassDepth(v: Boolean) = context.vylaPrefs.edit { it[Keys.GLASS_DEPTH] = v }
    suspend fun setGlassOpacity(v: Float) = context.vylaPrefs.edit { it[Keys.GLASS_OPACITY] = v }
    suspend fun setGlassNavBar(v: Boolean) = context.vylaPrefs.edit { it[Keys.GLASS_NAV_BAR] = v }
    suspend fun setGlassTopBar(v: Boolean) = context.vylaPrefs.edit { it[Keys.GLASS_TOP_BAR] = v }
    suspend fun setGlassDetailBar(v: Boolean) = context.vylaPrefs.edit { it[Keys.GLASS_DETAIL_BAR] = v }
    suspend fun setGlassCards(v: Boolean) = context.vylaPrefs.edit { it[Keys.GLASS_CARDS] = v }

    suspend fun resetGlassDefaults() = context.vylaPrefs.edit {
        it[Keys.GLASS_GLOBAL] = true
        it[Keys.GLASS_VIBRANCY] = 1f
        it[Keys.GLASS_BLUR] = 10f
        it[Keys.GLASS_LENS_HEIGHT] = 0.5f
        it[Keys.GLASS_LENS_AMOUNT] = 0.5f
        it[Keys.GLASS_DEPTH] = true
        it[Keys.GLASS_OPACITY] = 0.42f
        it[Keys.GLASS_NAV_BAR] = true
        it[Keys.GLASS_TOP_BAR] = true
        it[Keys.GLASS_DETAIL_BAR] = true
        it[Keys.GLASS_CARDS] = false
    }

    suspend fun setHaptics(v: Boolean) = context.vylaPrefs.edit { it[Keys.HAPTICS] = v }
    suspend fun setReducedMotion(v: Boolean) = context.vylaPrefs.edit { it[Keys.REDUCED_MOTION] = v }
    suspend fun setCurrency(v: String) = context.vylaPrefs.edit { it[Keys.CURRENCY] = v }
    suspend fun setOrderAlerts(v: Boolean) = context.vylaPrefs.edit { it[Keys.ORDER_ALERTS] = v }
    suspend fun setDropAlerts(v: Boolean) = context.vylaPrefs.edit { it[Keys.DROP_ALERTS] = v }
    suspend fun setPromoAlerts(v: Boolean) = context.vylaPrefs.edit { it[Keys.PROMO_ALERTS] = v }

    suspend fun resetAll() = context.vylaPrefs.edit { it.clear() }
}
