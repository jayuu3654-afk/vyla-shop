package com.vyla.shop.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vyla.shop.data.VylaSettingsState
import com.vyla.shop.state.ShopViewModel
import com.vyla.shop.ui.component.GlassEffectConfig
import com.vyla.shop.ui.component.backdrop.backdrops.layerBackdrop
import com.vyla.shop.ui.component.backdrop.backdrops.rememberLayerBackdrop
import com.vyla.shop.ui.component.isGlassSupported
import com.vyla.shop.ui.component.liquidGlass
import com.vyla.shop.ui.components.EchoSettingsDivider
import com.vyla.shop.ui.components.EchoSettingsGroup
import com.vyla.shop.ui.components.EchoSettingsIconBadge
import com.vyla.shop.ui.theme.AccentPresets
import com.vyla.shop.ui.theme.ThemeMode
import com.vyla.shop.ui.theme.VylaFontOption

@Composable
fun SettingsScreen(
    settings: VylaSettingsState,
    vm: ShopViewModel,
    onBack: () -> Unit,
    onOpenGlass: () -> Unit,
    onOpenAppearance: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    fun matches(text: String) = q.isEmpty() || text.lowercase().contains(q)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SettingsTopBar("Settings", onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Searchable settings input (Echo Music pattern)
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search settings…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, "Clear") }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Account-first hero row
            if (matches("account jayu profile member")) {
                item {
                    EchoSettingsGroup {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("J", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Jayu", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("jayu@vyla.shop · Phase 1 Local Account", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Design & Glass
            if (matches("appearance theme color dark light nothing cyberpunk") || matches("liquid glass blur lens opacity")) {
                item {
                    EchoSettingsGroup("Look & Feel") {
                        if (matches("appearance theme color dark light nothing cyberpunk")) {
                            SettingsNavRow(
                                Icons.Outlined.Palette,
                                "Appearance & Themes",
                                "${settings.themeMode.label} · ${if (settings.isNothingTheme) "Nothing OS" else if (settings.isCyberpunkTheme) "Cyberpunk" else if (settings.isMonochrome) "Monochrome" else if (settings.useDynamicColor) "Dynamic" else "Custom"}",
                                onOpenAppearance,
                            )
                        }
                        if (matches("appearance") && matches("liquid glass")) EchoSettingsDivider()
                        if (matches("liquid glass blur lens opacity")) {
                            SettingsNavRow(
                                Icons.Outlined.BlurOn,
                                "Liquid Glass",
                                if (settings.glass.globalEnabled) "Enabled · Blur ${settings.glass.blurRadius.toInt()}dp" else "Disabled",
                                onOpenGlass,
                            )
                        }
                    }
                }
            }

            // Shopping & Currency
            if (matches("currency inr usd price haptics motion")) {
                item {
                    EchoSettingsGroup("Experience") {
                        if (matches("currency inr usd price")) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.setCurrency(if (settings.currency == "INR") "USD" else "INR") }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                EchoSettingsIconBadge(Icons.Outlined.CurrencyRupee)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Currency", fontWeight = FontWeight.SemiBold)
                                    Text("Tap to switch between ₹ INR and $ USD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(settings.currency, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        EchoSettingsDivider()
                        SettingsSwitchRow(Icons.Outlined.TouchApp, "Haptic Feedback", "Subtle ticks on tabs, hearts & adds", settings.hapticsEnabled, vm::setHaptics)
                        EchoSettingsDivider()
                        SettingsSwitchRow(Icons.Outlined.AutoAwesome, "Reduced Motion", "Tone down spring & scale animations", settings.reducedMotion, vm::setReducedMotion)
                    }
                }
            }

            // Notifications
            if (matches("notifications orders drops promos alerts")) {
                item {
                    EchoSettingsGroup("Notifications") {
                        SettingsSwitchRow(Icons.Outlined.Notifications, "Order Updates", "Shipping, delivery & return alerts", settings.orderAlerts, vm::setOrderAlerts)
                        EchoSettingsDivider()
                        SettingsSwitchRow(Icons.Outlined.AutoAwesome, "Flash Drops", "Alerts when new drops go live", settings.dropAlerts, vm::setDropAlerts)
                        EchoSettingsDivider()
                        SettingsSwitchRow(Icons.Outlined.Contrast, "Promotions", "Coupons & seasonal offers", settings.promoAlerts, vm::setPromoAlerts)
                    }
                }
            }

            // About & Reset
            if (matches("about version reset echo")) {
                item {
                    EchoSettingsGroup("About & Reset") {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            EchoSettingsIconBadge(Icons.Outlined.Info)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("VYLA Shopping App · v0.1.0-alpha1", fontWeight = FontWeight.SemiBold)
                                Text("Liquid Glass & theme engine adapted from Echo Music (read-only copy)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        EchoSettingsDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { vm.resetAllSettings() }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EchoSettingsIconBadge(Icons.Outlined.RestartAlt, MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Reset all preferences", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppearanceSettingsScreen(
    settings: VylaSettingsState,
    vm: ShopViewModel,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SettingsTopBar("Appearance & Themes", onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                EchoSettingsGroup("Theme Mode") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { vm.setThemeMode(mode) },
                                label = { Text(mode.label) },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                EchoSettingsGroup("Echo Music Theme Engines") {
                    SettingsSwitchRow(Icons.Outlined.DarkMode, "Pure Black (OLED)", "True #000000 canvas in dark mode", settings.pureBlack, vm::setPureBlack)
                    EchoSettingsDivider()
                    SettingsSwitchRow(Icons.Outlined.Palette, "Android Dynamic Color", "Material You wallpaper palette (API 31+)", settings.useDynamicColor, vm::setDynamicColor)
                    EchoSettingsDivider()
                    SettingsSwitchRow(Icons.Outlined.Contrast, "Monochrome Mode", "Full grayscale editorial look", settings.isMonochrome, vm::setMonochrome)
                    EchoSettingsDivider()
                    SettingsSwitchRow(Icons.Outlined.AutoAwesome, "Nothing OS Theme", "OLED black + hairline borders + Signal Red", settings.isNothingTheme, vm::setNothingTheme)
                    EchoSettingsDivider()
                    SettingsSwitchRow(Icons.Outlined.BlurOn, "Cyberpunk Theme", "High-contrast neon accent theme", settings.isCyberpunkTheme, vm::setCyberpunkTheme)
                }
            }

            item {
                EchoSettingsGroup("Accent Seed Color") {
                    LazyRow(
                        contentPadding = PaddingValues(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(AccentPresets) { (name, color) ->
                            val selected = !settings.useDynamicColor && settings.seedColor == color
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                                        .padding(3.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .clickable { vm.setSeedColor(color) },
                                )
                                Text(name, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                EchoSettingsGroup("Typography") {
                    LazyRow(
                        contentPadding = PaddingValues(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(VylaFontOption.entries) { font ->
                            FilterChip(
                                selected = settings.fontOption == font,
                                onClick = { vm.setFontOption(font) },
                                label = { Text(font.label) },
                                leadingIcon = { Icon(Icons.Outlined.FontDownload, null, modifier = Modifier.size(16.dp)) },
                                shape = CircleShape,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassEffectSettingsScreen(
    settings: VylaSettingsState,
    vm: ShopViewModel,
    onBack: () -> Unit,
) {
    val g = settings.glass
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        SettingsTopBar("Liquid Glass Studio", onBack)

        // Pinned live preview card (Echo Music signature feature!)
        GlassLivePreviewCard(
            config = g,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                EchoSettingsGroup("Master Control") {
                    SettingsSwitchRow(
                        Icons.Outlined.BlurOn,
                        "Enable Liquid Glass",
                        if (isGlassSupported()) "RenderEffect blur & lens refraction active" else "Android 12+ required (using frosted fallback)",
                        g.globalEnabled,
                        vm::setGlassGlobal,
                    )
                    EchoSettingsDivider()
                    SettingsSwitchRow(
                        Icons.Outlined.AutoAwesome,
                        "Depth & Specular Rim",
                        "Subtle light edge highlight on floating pills",
                        g.depthEffect,
                        vm::setGlassDepth,
                    )
                }
            }

            item {
                EchoSettingsGroup("Tune Parameters (Live)") {
                    GlassSliderRow("Blur Radius", "${g.blurRadius.toInt()} dp", g.blurRadius, 0f..24f, vm::setGlassBlur)
                    EchoSettingsDivider()
                    GlassSliderRow("Vibrancy", "%.2f×".format(g.vibrancy), g.vibrancy, 0f..2f, vm::setGlassVibrancy)
                    EchoSettingsDivider()
                    GlassSliderRow("Surface Opacity", "${(g.surfaceOpacity * 100).toInt()}%", g.surfaceOpacity, 0.1f..0.85f, vm::setGlassOpacity)
                    EchoSettingsDivider()
                    GlassSliderRow("Lens Height", "%.2f".format(g.lensHeight), g.lensHeight, 0f..1f, vm::setGlassLensHeight)
                    EchoSettingsDivider()
                    GlassSliderRow("Lens Amount", "%.2f".format(g.lensAmount), g.lensAmount, 0f..1f, vm::setGlassLensAmount)
                }
            }

            item {
                EchoSettingsGroup("Surfaces") {
                    SettingsSwitchRow(Icons.Outlined.BlurOn, "Floating Bottom Bar", "Home · Explore · Wishlist · Cart · Profile", g.navBarEnabled, vm::setGlassNavBar)
                    EchoSettingsDivider()
                    SettingsSwitchRow(Icons.Outlined.Search, "Top Search Pill", "Home & Explore glass search inputs", g.topBarEnabled, vm::setGlassTopBar)
                    EchoSettingsDivider()
                    SettingsSwitchRow(Icons.Outlined.AutoAwesome, "Product Action Bar", "Sticky Add to Bag / Buy Now bar", g.detailBarEnabled, vm::setGlassDetailBar)
                    EchoSettingsDivider()
                    SettingsSwitchRow(Icons.Outlined.Palette, "Product Cards", "Experimental glass surface on cards", g.cardsEnabled, vm::setGlassCards)
                }
            }

            item {
                TextButton(
                    onClick = vm::resetGlassDefaults,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.RestartAlt, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset to Echo / Apple Recipe", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GlassLivePreviewCard(
    config: GlassEffectConfig,
    modifier: Modifier = Modifier,
) {
    val previewBackdrop = rememberLayerBackdrop()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(26.dp)),
    ) {
        // Colorful backdrop layer to demonstrate blur & refraction
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(previewBackdrop)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFED5564), Color(0xFF6366F1), Color(0xFF06B6D4)),
                    ),
                ),
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.TopStart)
                    .clip(CircleShape)
                    .background(Color(0xFFFDE047).copy(alpha = 0.7f)),
            )
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981).copy(alpha = 0.75f)),
            )
        }

        // Foreground glass pill preview
        androidx.compose.runtime.CompositionLocalProvider(
            com.vyla.shop.ui.component.LocalAppBackdrop provides previewBackdrop,
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.84f)
                    .height(62.dp)
                    .liquidGlass(
                        config = config,
                        shape = CircleShape,
                        applyEdgeEffects = true,
                    )
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("VYLA Live Glass", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Blur ${config.blurRadius.toInt()}dp · Opacity ${(config.surfaceOpacity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text("LIVE", color = MaterialTheme.colorScheme.onPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingsTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun SettingsNavRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EchoSettingsIconBadge(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EchoSettingsIconBadge(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun GlassSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
