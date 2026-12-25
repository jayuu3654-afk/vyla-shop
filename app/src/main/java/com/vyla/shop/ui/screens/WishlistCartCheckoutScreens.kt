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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.vyla.shop.data.FulfillmentOption
import com.vyla.shop.data.SavedPaymentMethod
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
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
import com.vyla.shop.data.OrderStatus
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
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Wishlist", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text("${saved.size} saved items", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (saved.isNotEmpty()) {
                    TextButton(onClick = onMoveAllToCart) { Text("Move all to Bag", fontWeight = FontWeight.Bold) }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    ui: ShopUiState,
    currency: String,
    onUpdateQty: (CartItem, Int) -> Unit,
    onSaveForLater: (CartItem) -> Unit,
    onMoveSavedToCart: (CartItem) -> Unit,
    onRemoveSaved: (CartItem) -> Unit,
    onChangeSize: (CartItem, String) -> Unit,
    onQuickAddProduct: (Product) -> Unit,
    onClearCart: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onToggleGiftWrap: (Boolean) -> Unit,
    onGiftNoteChange: (String) -> Unit,
    onProceedToCheckout: () -> Unit,
    onExplore: () -> Unit,
) {
    var couponDraft by remember { mutableStateOf("") }
    var editingSizeItem by remember { mutableStateOf<CartItem?>(null) }
    var cutoffSec by remember { mutableIntStateOf(3 * 3600 + 42 * 60 + 19) }
    LaunchedEffect(Unit) {
        while (cutoffSec > 0) {
            delay(1000)
            cutoffSec--
        }
    }
    val cutoffText = "%02d:%02d:%02d".format(cutoffSec / 3600, (cutoffSec % 3600) / 60, cutoffSec % 60)
    val arrivalDate = remember {
        LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("EEE, d MMM"))
    }
    val cartIds = remember(ui.cart) { ui.cart.map { it.product.id }.toSet() }
    val crossSell = remember(ui.products, cartIds) { ui.products.filter { it.id !in cartIds }.take(4) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 128.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp),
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
                    modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp, horizontal = 32.dp),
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
                    Text(
                        text = "Arrives $arrivalDate · Order within $cutoffText for same-day dispatch",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Line items with inline Size chip + Save for Later
            items(ui.cart, key = { "${it.product.id}_${it.selectedColor}_${it.selectedSize}" }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(item.selectedColor, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                        .clickable { editingSizeItem = item }
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text("${item.selectedSize} ▾", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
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
                                    modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)),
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSaveForLater(item) }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.BookmarkBorder, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save for Later", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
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
                                    .background(if (applied) Color(0xFF10B981).copy(alpha = 0.18f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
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
                        Text(ui.couponMessage, style = MaterialTheme.typography.labelSmall, color = if (ui.couponIsError) MaterialTheme.colorScheme.error else Color(0xFF10B981))
                    }
                }
            }

            // Gift Wrap & Note (Baymard: 68% of apps miss this!)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Make it a Gift (+${formatPrice(99, currency)})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("Matte gift box, ribbon & price hidden on receipt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = ui.giftWrapEnabled, onCheckedChange = onToggleGiftWrap)
                    }
                    if (ui.giftWrapEnabled) {
                        OutlinedTextField(
                            value = ui.giftNote,
                            onValueChange = onGiftNoteChange,
                            placeholder = { Text("Optional gift message…") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth(),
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
                    if (ui.giftWrapFeeInr > 0) SummaryRow("Gift Wrap", formatPrice(ui.giftWrapFeeInr, currency))
                    SummaryRow("Delivery", if (ui.deliveryFeeInr == 0) "FREE" else formatPrice(ui.deliveryFeeInr, currency), if (ui.deliveryFeeInr == 0) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface)
                    SummaryRow("Est. GST (included)", formatPrice(ui.taxInr, currency), MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(formatPrice(ui.totalInr, currency), style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.ExtraBold)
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

        // Saved for Later section
        if (ui.savedForLater.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    "Saved for Later (${ui.savedForLater.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
            items(ui.savedForLater, key = { "saved_${it.product.id}_${it.selectedSize}" }) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(item.product.gradientStart, item.product.gradientEnd))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(item.product.icon, null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.product.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${item.selectedSize} · ${formatPrice(item.product.priceInr, currency)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { onMoveSavedToCart(item) }) { Text("Move", fontWeight = FontWeight.Bold) }
                    IconButton(onClick = { onRemoveSaved(item) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.Close, "Remove", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Cross-Sell Rail
        if (crossSell.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    "Frequently Bought Together",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(crossSell, key = { "cs_${it.id}" }) { p ->
                        Row(
                            modifier = Modifier
                                .width(206.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(p.gradientStart, p.gradientEnd))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(p.icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Text(formatPrice(p.priceInr, currency), style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { onQuickAddProduct(p) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Outlined.Add, "Add", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    editingSizeItem?.let { item ->
        ModalBottomSheet(onDismissRequest = { editingSizeItem = null }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Change Size · ${item.product.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(item.product.sizes) { sz ->
                        val oos = sz in item.product.outOfStockSizes
                        FilterChip(
                            selected = sz == item.selectedSize,
                            enabled = !oos,
                            onClick = {
                                onChangeSize(item, sz)
                                editingSizeItem = null
                            },
                            label = { Text(if (oos) "$sz (Out)" else sz) },
                            shape = CircleShape,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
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
    onSelectFulfillment: (FulfillmentOption) -> Unit,
    onToggleGst: (Boolean) -> Unit,
    onGstNumberChange: (String) -> Unit,
    onPlaceOrder: (paymentMethod: String) -> Unit,
    onContinueShopping: () -> Unit,
) {
    var selectedPayment by remember { mutableStateOf(ui.savedPayments.firstOrNull()?.let { "${it.label} · ${it.detail}" } ?: "UPI · jay@okaxis") }
    var activeStep by remember { mutableIntStateOf(0) } // 0 = Address, 1 = Fulfillment, 2 = Payment
    val paymentOptions = ui.savedPayments.map { "${it.label} · ${it.detail}" } + "Cash on Delivery"

    val confirmed = ui.lastPlacedOrder
    if (confirmed != null) {
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Outlined.CheckCircle, null, tint = Color(0xFF10B981), modifier = Modifier.size(84.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Order Confirmed!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Order ID: ${confirmed.id}", style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Guest-first flow complete. Saved under Profile → Orders with timeline tracking, Cancel, Return & 1-tap Reorder.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onContinueShopping, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Continue Shopping", fontWeight = FontWeight.Bold) }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }
            Text("Checkout", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }

        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Step 1 — Collapsible Address Accordion (Baymard: 72% fail!)
            item {
                EchoSettingsGroup("1. Delivery Address (Required)") {
                    if (activeStep != 0) {
                        Row(modifier = Modifier.fillMaxWidth().clickable { activeStep = 0 }.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ui.selectedAddress.label} · ${ui.selectedAddress.name}", fontWeight = FontWeight.Bold)
                                Text("${ui.selectedAddress.line1}, ${ui.selectedAddress.cityPincode}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Phone: ${ui.selectedAddress.phone} (for delivery updates)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("Edit", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        ui.addresses.forEachIndexed { i, addr ->
                            if (i > 0) EchoSettingsDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onSelectAddress(addr.id); activeStep = 1 }.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = addr.id == ui.selectedAddressId, onClick = { onSelectAddress(addr.id); activeStep = 1 })
                                Column {
                                    Text("${addr.label} · ${addr.name}", fontWeight = FontWeight.Bold)
                                    Text("${addr.line1}, ${addr.cityPincode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Phone: ${addr.phone} · Used for delivery & OTP updates", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            // Step 2 — Unified Fulfillment Selector (Baymard: 53% fail!)
            item {
                EchoSettingsGroup("2. Fulfillment (Required)") {
                    if (activeStep != 1) {
                        Row(modifier = Modifier.fillMaxWidth().clickable { activeStep = 1 }.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(ui.selectedFulfillment.label, fontWeight = FontWeight.Bold)
                                Text(ui.selectedFulfillment.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("Edit", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        FulfillmentOption.entries.forEachIndexed { i, opt ->
                            if (i > 0) EchoSettingsDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onSelectFulfillment(opt); activeStep = 2 }.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(selected = ui.selectedFulfillment == opt, onClick = { onSelectFulfillment(opt); activeStep = 2 })
                                Column {
                                    Text(opt.label, fontWeight = FontWeight.Bold)
                                    Text(opt.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            // Step 3 — Payment + Optional GST Invoice
            item {
                EchoSettingsGroup("3. Payment Method (Required)") {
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
                EchoSettingsGroup("GST Invoice (Optional)") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Add business GSTIN", fontWeight = FontWeight.SemiBold)
                        Switch(checked = ui.gstInvoiceEnabled, onCheckedChange = onToggleGst)
                    }
                    if (ui.gstInvoiceEnabled) {
                        OutlinedTextField(
                            value = ui.gstNumber,
                            onValueChange = onGstNumberChange,
                            placeholder = { Text("22AAAAA0000A1Z5") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        )
                    }
                }
            }
            item {
                EchoSettingsGroup("Final Summary") {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryRow("Items (${ui.cartCount})", formatPrice(ui.subtotalInr, currency))
                        if (ui.discountInr > 0) SummaryRow("Discount", "-${formatPrice(ui.discountInr, currency)}", Color(0xFF10B981))
                        if (ui.giftWrapFeeInr > 0) SummaryRow("Gift Wrap", formatPrice(ui.giftWrapFeeInr, currency))
                        SummaryRow("Delivery", if (ui.deliveryFeeInr == 0) "FREE" else formatPrice(ui.deliveryFeeInr, currency))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SummaryRow("Payable", formatPrice(ui.totalInr, currency), MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
            Button(onClick = { onPlaceOrder(selectedPayment) }, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Text("Place Order · ${formatPrice(ui.totalInr, currency)}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    ui: ShopUiState,
    currency: String,
    onOpenSettings: () -> Unit,
    onOpenGlassSettings: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    onAddAddress: (label: String, name: String, line1: String, cityPincode: String, phone: String) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onEditPayment: (id: String, newLabel: String, newExpiry: String) -> Unit,
    onDeletePayment: (String) -> Unit,
    onReorder: (OrderRecord) -> Unit,
    onCancelOrder: (String) -> Unit,
    onRequestReturn: (orderId: String, reason: String) -> Unit,
) {
    var selectedOrder by remember { mutableStateOf<OrderRecord?>(null) }
    var showAddressBook by remember { mutableStateOf(false) }
    var showPayments by remember { mutableStateOf(false) }
    var showHelpFaq by remember { mutableStateOf(false) }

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
                IconButton(onClick = onOpenSettings) { Icon(Icons.Outlined.Settings, "Settings") }
            }
        }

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

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(ui.orders.size.toString(), "Orders", Modifier.weight(1f))
                StatTile(ui.wishlistIds.size.toString(), "Wishlist", Modifier.weight(1f))
                StatTile(ui.cartCount.toString(), "In Bag", Modifier.weight(1f))
            }
        }

        item {
            EchoSettingsGroup("Recent Orders (Tap to Track / Return)") {
                ui.orders.forEachIndexed { i, order ->
                    if (i > 0) EchoSettingsDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedOrder = order }.padding(14.dp),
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
            }
        }

        item {
            EchoSettingsGroup("Account & Preferences") {
                ProfileRow(Icons.Outlined.LocationOn, "Saved Addresses", "${ui.addresses.size} addresses (Add / Remove)", { showAddressBook = true })
                EchoSettingsDivider()
                ProfileRow(Icons.Outlined.CreditCard, "Saved Payment Methods", "${ui.savedPayments.size} saved (Inline edit)", { showPayments = true })
                EchoSettingsDivider()
                ProfileRow(Icons.Outlined.SupportAgent, "Help Center & FAQs", "Delivery, returns, warranty & support", { showHelpFaq = true })
                EchoSettingsDivider()
                ProfileRow(Icons.Outlined.Settings, "All Settings", "Theme, Liquid Glass, alerts & privacy", onOpenSettings)
                EchoSettingsDivider()
                ProfileRow(Icons.Outlined.CreditCard, "Liquid Glass Studio", "Live preview blur, lens & opacity", onOpenGlassSettings)
                EchoSettingsDivider()
                ProfileRow(Icons.Outlined.SupportAgent, "Appearance & Themes", "Dynamic, Nothing OS, Cyberpunk", onOpenAppearanceSettings)
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f), MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f))))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("VYLA Black Rewards", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    Text("${ui.loyaltyPoints} pts available · 260 pts to next voucher", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("TIER II", color = MaterialTheme.colorScheme.onPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Order Timeline, Reorder & Self-Serve Return Sheet
    selectedOrder?.let { order ->
        var showReturnReasons by remember { mutableStateOf(false) }
        val steps = listOf(OrderStatus.PLACED, OrderStatus.CONFIRMED, OrderStatus.PACKED, OrderStatus.SHIPPED, OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED)
        val currentIdx = if (order.status == OrderStatus.RETURN_REQUESTED) steps.lastIndex else steps.indexOf(order.status).coerceAtLeast(0)

        ModalBottomSheet(onDismissRequest = { selectedOrder = null }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Order ${order.id}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text("Status: ${order.status.label} · ${order.paymentMethod}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                HorizontalDivider()
                steps.forEachIndexed { idx, step ->
                    val done = idx <= currentIdx
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            null,
                            tint = if (done) Color(0xFF10B981) else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(step.label, fontWeight = if (done) FontWeight.Bold else FontWeight.Normal, color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (order.returnReason != null) {
                    Text("Return reason: ${order.returnReason}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                }
                if (showReturnReasons) {
                    Text("Select return reason:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    listOf("Wrong size / fit", "Changed my mind", "Damaged item").forEach { reason ->
                        OutlinedButton(
                            onClick = {
                                onRequestReturn(order.id, reason)
                                selectedOrder = null
                            },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(reason) }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (order.status != OrderStatus.DELIVERED && order.status != OrderStatus.CANCELLED && order.status != OrderStatus.RETURN_REQUESTED) {
                            OutlinedButton(
                                onClick = {
                                    onCancelOrder(order.id)
                                    selectedOrder = null
                                },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f),
                            ) { Text("Cancel") }
                        } else if (order.status == OrderStatus.DELIVERED) {
                            OutlinedButton(
                                onClick = { showReturnReasons = true },
                                shape = CircleShape,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.Replay, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Return")
                            }
                        }
                        Button(
                            onClick = {
                                onReorder(order)
                                selectedOrder = null
                            },
                            shape = CircleShape,
                            modifier = Modifier.weight(1f),
                        ) { Text("Reorder", fontWeight = FontWeight.Bold) }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Editable Saved Payment Methods Sheet (Baymard: 75% prevent editing!)
    if (showPayments) {
        ModalBottomSheet(onDismissRequest = { showPayments = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Saved Payment Methods", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                ui.savedPayments.forEach { pm ->
                    var labelDraft by remember(pm.id) { mutableStateOf(pm.label) }
                    var expiryDraft by remember(pm.id) { mutableStateOf(pm.expiry) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${pm.detail} ${if (pm.isDefault) "· Default" else ""}", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onDeletePayment(pm.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Outlined.DeleteOutline, "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = labelDraft, onValueChange = { labelDraft = it }, label = { Text("Label") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = expiryDraft, onValueChange = { expiryDraft = it }, label = { Text("Expiry") }, singleLine = true, modifier = Modifier.width(96.dp))
                        }
                        TextButton(onClick = { onEditPayment(pm.id, labelDraft, expiryDraft) }) { Text("Save Changes", fontWeight = FontWeight.Bold) }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Help Center & FAQ Sheet
    if (showHelpFaq) {
        ModalBottomSheet(onDismissRequest = { showHelpFaq = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Help Center & FAQs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                CatalogData.helpFaqs.forEach { (q, a) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(q, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(a, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Address Book CRUD Sheet
    if (showAddressBook) {
        var label by remember { mutableStateOf("") }
        var line1 by remember { mutableStateOf("") }
        var cityPin by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showAddressBook = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Saved Addresses", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                ui.addresses.forEach { addr ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${addr.label} · ${addr.name}", fontWeight = FontWeight.Bold)
                            Text("${addr.line1}, ${addr.cityPincode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteAddress(addr.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                HorizontalDivider()
                Text("Add New Address", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Home / Office)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = line1, onValueChange = { line1 = it }, label = { Text("Street / Area") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cityPin, onValueChange = { cityPin = it }, label = { Text("City · Pincode") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (line1.isNotBlank()) {
                            onAddAddress(label, "Jayu", line1, cityPin, "+91 98200 11223")
                            label = ""; line1 = ""; cityPin = ""
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text("Save Address", fontWeight = FontWeight.Bold) }
                Spacer(modifier = Modifier.height(20.dp))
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
