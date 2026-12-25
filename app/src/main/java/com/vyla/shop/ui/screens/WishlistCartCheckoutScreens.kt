package com.vyla.shop.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vyla.shop.data.CartItem
import com.vyla.shop.data.CatalogData
import com.vyla.shop.data.OrderRecord
import com.vyla.shop.data.Product
import com.vyla.shop.data.formatPrice
import com.vyla.shop.state.ShopUiState
import com.vyla.shop.ui.components.EchoSettingsDivider
import com.vyla.shop.ui.components.EchoSettingsGroup
import com.vyla.shop.ui.components.EchoSettingsIconBadge
import com.vyla.shop.ui.components.VylaProductCard

@Composable
fun WishlistScreen(
    ui: ShopUiState,
    currency: String,
    hapticsEnabled: Boolean,
    onMoveAllToCart: () -> Unit,
    onExplore: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
) {
    val saved = remember(ui.products, ui.wishlistIds) { ui.products.filter { it.id in ui.wishlistIds } }
    val rows = remember(saved) { saved.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Wishlist", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text("${saved.size} saved items", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (saved.isNotEmpty()) {
                    TextButton(onClick = onMoveAllToCart) {
                        Text("Move all to Bag", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (saved.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 96.dp, horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Outlined.FavoriteBorder, null, modifier = Modifier.size(60.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Your wishlist is empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Tap the heart on any drop to save it here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(onClick = onExplore, shape = CircleShape) { Text("Explore Drops") }
                }
            }
        } else {
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { product ->
                        VylaProductCard(
                            product = product,
                            currency = currency,
                            isWishlisted = true,
                            hapticsEnabled = hapticsEnabled,
                            onClick = { onOpenProduct(product.id) },
                            onToggleWishlist = { onToggleWishlist(product.id) },
                            onQuickAdd = { onQuickAdd(product) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun CartScreen(
    ui: ShopUiState,
    currency: String,
    onUpdateQty: (CartItem, Int) -> Unit,
    onClearCart: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onProceedToCheckout: () -> Unit,
    onExplore: () -> Unit,
) {
    var couponDraft by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 128.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Your Bag", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text("${ui.cartCount} items", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (ui.cart.isNotEmpty()) {
                    TextButton(onClick = onClearCart) { Text("Clear") }
                }
            }
        }

        if (ui.cart.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 96.dp, horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Outlined.ShoppingBag, null, modifier = Modifier.size(60.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Your bag is empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(onClick = onExplore, shape = CircleShape) { Text("Shop Trending Drops") }
                }
            }
        } else {
            // Free shipping progress
            item {
                val progress = (ui.subtotalInr.toFloat() / ui.freeShippingThresholdInr).coerceIn(0f, 1f)
                val remaining = (ui.freeShippingThresholdInr - ui.subtotalInr).coerceAtLeast(0)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (remaining == 0) "Unlocked: Free Express Delivery!"
                        else "Add ${formatPrice(remaining, currency)} more for FREE Express Delivery",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (remaining == 0) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface,
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = if (remaining == 0) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Line items
            items(ui.cart, key = { "${it.product.id}_${it.selectedColor}_${it.selectedSize}" }) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(item.product.gradientStart, item.product.gradientEnd))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(item.product.icon, null, tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.product.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${item.selectedColor} · ${item.selectedSize}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                formatPrice(item.lineTotalInr, currency),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)),
                            ) {
                                IconButton(onClick = { onUpdateQty(item, -1) }, modifier = Modifier.size(34.dp)) {
                                    Icon(if (item.quantity == 1) Icons.Outlined.DeleteOutline else Icons.Outlined.Remove, null, modifier = Modifier.size(16.dp))
                                }
                                Text(item.quantity.toString(), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                IconButton(onClick = { onUpdateQty(item, 1) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Coupon card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Apply Coupon", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = couponDraft,
                            onValueChange = { couponDraft = it.uppercase() },
                            placeholder = { Text("VYLA10 / FIRST200") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f),
                        )
                        Button(onClick = { onApplyCoupon(couponDraft) }, shape = CircleShape) { Text("Apply") }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CatalogData.validCoupons.keys.toList()) { code ->
                            val applied = ui.appliedCoupon == code
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (applied) Color(0xFF10B981).copy(alpha = 0.18f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    )
                                    .clickable { if (applied) onRemoveCoupon() else onApplyCoupon(code) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(code, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (applied) Color(0xFF10B981) else MaterialTheme.colorScheme.primary)
                                if (applied) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Outlined.Close, null, tint = Color(0xFF10B981), modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                    if (ui.couponMessage != null) {
                        Text(
                            ui.couponMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ui.couponIsError) MaterialTheme.colorScheme.error else Color(0xFF10B981),
                        )
                    }
                }
            }

            // Summary card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Order Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SummaryRow("Subtotal", formatPrice(ui.subtotalInr, currency))
                    if (ui.discountInr > 0) SummaryRow("Coupon (${ui.appliedCoupon})", "-${formatPrice(ui.discountInr, currency)}", Color(0xFF10B981))
                    SummaryRow("Delivery", if (ui.deliveryFeeInr == 0) "FREE" else formatPrice(ui.deliveryFeeInr, currency), if (ui.deliveryFeeInr == 0) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface)
                    SummaryRow("Est. GST (included)", formatPrice(ui.taxInr, currency), MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(
                            formatPrice(ui.totalInr, currency),
                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onProceedToCheckout,
                        shape = CircleShape,
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                    ) {
                        Text("Proceed to Checkout", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
fun CheckoutScreen(
    ui: ShopUiState,
    currency: String,
    onBack: () -> Unit,
    onSelectAddress: (String) -> Unit,
    onPlaceOrder: (paymentMethod: String) -> Unit,
    onContinueShopping: () -> Unit,
) {
    var selectedPayment by remember { mutableStateOf("UPI · jay@okaxis") }
    val paymentOptions = listOf("UPI · jay@okaxis", "Card •••• 4242", "Cash on Delivery")

    val confirmed = ui.lastPlacedOrder
    if (confirmed != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Outlined.CheckCircle, null, tint = Color(0xFF10B981), modifier = Modifier.size(84.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Order Confirmed!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Order ID: ${confirmed.id}", style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "Phase 1 local checkout saved in Profile → Orders. Live Razorpay/Stripe gateway plugs in during Week 3.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onContinueShopping, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Continue Shopping", fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }
            Text("Checkout", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                EchoSettingsGroup("Delivery Address") {
                    ui.addresses.forEachIndexed { i, addr ->
                        if (i > 0) EchoSettingsDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onSelectAddress(addr.id) }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = addr.id == ui.selectedAddressId, onClick = { onSelectAddress(addr.id) })
                            Column {
                                Text("${addr.label} · ${addr.name}", fontWeight = FontWeight.Bold)
                                Text("${addr.line1}, ${addr.cityPincode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item {
                EchoSettingsGroup("Payment Method (Phase 1 Local)") {
                    paymentOptions.forEachIndexed { i, opt ->
                        if (i > 0) EchoSettingsDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { selectedPayment = opt }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = selectedPayment == opt, onClick = { selectedPayment = opt })
                            Text(opt, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            item {
                EchoSettingsGroup("Summary") {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryRow("Items (${ui.cartCount})", formatPrice(ui.subtotalInr, currency))
                        if (ui.discountInr > 0) SummaryRow("Discount", "-${formatPrice(ui.discountInr, currency)}", Color(0xFF10B981))
                        SummaryRow("Delivery", if (ui.deliveryFeeInr == 0) "FREE" else formatPrice(ui.deliveryFeeInr, currency))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SummaryRow("Payable", formatPrice(ui.totalInr, currency), MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
            Button(
                onClick = { onPlaceOrder(selectedPayment) },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().height(54.dp),
            ) {
                Text("Place Order · ${formatPrice(ui.totalInr, currency)}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun ProfileScreen(
    ui: ShopUiState,
    currency: String,
    onOpenSettings: () -> Unit,
    onOpenGlassSettings: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Outlined.Settings, "Settings")
                }
            }
        }

        // Account Hero Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f))
                    .clickable(onClick = onOpenSettings)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("J", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Jayu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("jayu@vyla.shop · VYLA Black", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null)
            }
        }

        // Stats Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(ui.orders.size.toString(), "Orders", Modifier.weight(1f))
                StatTile(ui.wishlistIds.size.toString(), "Wishlist", Modifier.weight(1f))
                StatTile(ui.cartCount.toString(), "In Bag", Modifier.weight(1f))
            }
        }

        // Recent Orders
        item {
            EchoSettingsGroup("Recent Orders") {
                ui.orders.forEachIndexed { i, order ->
                    if (i > 0) EchoSettingsDivider()
                    OrderRow(order, currency)
                }
            }
        }

        // Quick Actions (Echo Settings Style)
        item {
            EchoSettingsGroup("Account & Preferences") {
                ProfileRow(Icons.Outlined.Settings, "All Settings", "Theme, Liquid Glass, alerts & privacy", onOpenSettings)
                EchoSettingsDivider()
                ProfileRow(Icons.Outlined.CreditCard, "Liquid Glass Studio", "Live preview blur, lens & opacity", onOpenGlassSettings)
                EchoSettingsDivider()
                ProfileRow(Icons.Outlined.LocationOn, "Saved Addresses", "${ui.addresses.size} addresses ready", { onShowMessage("Address CRUD arrives in Week 2") })
                EchoSettingsDivider()
                ProfileRow(Icons.Outlined.SupportAgent, "Appearance & Themes", "Dynamic, Nothing OS, Cyberpunk", onOpenAppearanceSettings)
            }
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun OrderRow(order: OrderRecord, currency: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EchoSettingsIconBadge(Icons.Outlined.Inventory2)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("${order.id} · ${order.status.label}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text("${order.items.sumOf { it.quantity }} item(s) · ${order.dateLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(formatPrice(order.totalInr, currency), style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProfileRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EchoSettingsIconBadge(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
