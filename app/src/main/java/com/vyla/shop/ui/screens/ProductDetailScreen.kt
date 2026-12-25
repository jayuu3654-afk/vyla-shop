package com.vyla.shop.ui.screens

import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.vyla.shop.data.CatalogData
import com.vyla.shop.data.ProtectionPlan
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vyla.shop.data.Product
import com.vyla.shop.data.formatPrice
import com.vyla.shop.ui.component.GlassComponent
import com.vyla.shop.ui.component.LocalGlassEffectConfig
import com.vyla.shop.ui.component.liquidGlass

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    similarProducts: List<Product>,
    currency: String,
    isWishlisted: Boolean,
    hasPriceAlert: Boolean,
    notifyMeKeys: Set<String>,
    checkedPincode: String,
    pincodeEta: String?,
    onBack: () -> Unit,
    onToggleWishlist: () -> Unit,
    onTogglePriceAlert: () -> Unit,
    onToggleNotifyMe: (size: String) -> Unit,
    onCheckPincode: (String) -> Unit,
    onSubmitReview: (author: String, rating: Int, title: String, body: String) -> Unit,
    onOpenSimilar: (String) -> Unit,
    onShare: () -> Unit,
    onAddToCart: (color: String, size: String) -> Unit,
    onBuyNow: (color: String, size: String) -> Unit,
) {
    var selectedColor by remember(product.id) { mutableStateOf(product.colors.first()) }
    var selectedSize by remember(product.id) {
        mutableStateOf(product.sizes.firstOrNull { it !in product.outOfStockSizes } ?: product.sizes.first())
    }
    var pinDraft by remember(checkedPincode) { mutableStateOf(checkedPincode) }
    var showSizeGuide by remember { mutableStateOf(false) }
    var showWriteReview by remember { mutableStateOf(false) }
    var heroZoom by remember(product.id) { mutableStateOf(1f) }
    var engravingEnabled by remember(product.id) { mutableStateOf(false) }
    var engravingText by remember(product.id) { mutableStateOf("") }
    var selectedPlan by remember(product.id) { mutableStateOf(ProtectionPlan.NONE) }
    val clipboard = LocalClipboardManager.current
    val glassConfig = LocalGlassEffectConfig.current

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 128.dp),
        ) {
            // Hero Art Area with Pinch-to-Zoom (Baymard: 80% of apps fail this!)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(
                            Brush.linearGradient(listOf(selectedColor.color.copy(alpha = 0.85f), product.gradientEnd)),
                        )
                        .pointerInput(product.id) {
                            detectTransformGestures { _, _, zoom, _ ->
                                heroZoom = (heroZoom * zoom).coerceIn(1f, 2.8f)
                            }
                        }
                        .clickable { if (heroZoom > 1.05f) heroZoom = 1f },
                ) {
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .align(Alignment.Center)
                            .graphicsLayer { scaleX = heroZoom; scaleY = heroZoom }
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                    )
                    Icon(
                        product.icon,
                        contentDescription = product.name,
                        tint = Color.White,
                        modifier = Modifier
                            .size(96.dp)
                            .align(Alignment.Center)
                            .graphicsLayer { scaleX = heroZoom; scaleY = heroZoom },
                    )
                    if (product.badge != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(product.badge, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(20.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            if (heroZoom > 1.05f) "%.1f× · Tap to reset".format(heroZoom) else "Pinch to zoom",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Product Info
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = product.brand,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${product.rating} (${product.reviewCount})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Text(product.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)

                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = formatPrice(product.priceInr, currency),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (product.mrpInr > product.priceInr) {
                            Text(
                                text = formatPrice(product.mrpInr, currency),
                                style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.LineThrough, fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981).copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text("Save ${product.discountPercent}%", color = Color(0xFF10B981), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Price Drop Alert Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                            .clickable(onClick = onTogglePriceAlert)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (hasPriceAlert) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsNone,
                                null,
                                tint = if (hasPriceAlert) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (hasPriceAlert) "Price-drop alert active for this item" else "Notify me if price drops",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Text(
                            if (hasPriceAlert) "ON" else "ENABLE",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // Apple-style EMI & Cashback line
                    Text(
                        text = "or ${formatPrice((product.priceInr / 6).coerceAtLeast(1), currency)}/mo. for 6 mo. (0% EMI) · 5% cashback",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SKU: ${product.sku} · Inclusive of all taxes", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .clickable { clipboard.setText(AnnotatedString(product.sku)) }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text("Copy SKU", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Color Picker
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Color: ${selectedColor.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        product.colors.forEach { variant ->
                            val isSelected = variant == selectedColor
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape,
                                    )
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(variant.color)
                                    .clickable { selectedColor = variant },
                            )
                        }
                    }

                    // Size Picker + Size Guide button
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Size: $selectedSize", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showSizeGuide = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Straighten, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Size Guide", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(product.sizes) { size ->
                            val oos = size in product.outOfStockSizes
                            val active = selectedSize == size
                            Box(
                                modifier = Modifier
                                    .alpha(if (oos && !active) 0.5f else 1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    )
                                    .clickable { selectedSize = size }
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = if (oos) "$size (Out)" else size,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    if (selectedSize in product.outOfStockSizes) {
                        val notifyKey = "${product.id}:$selectedSize"
                        val subscribed = notifyKey in notifyMeKeys
                        OutlinedButton(
                            onClick = { onToggleNotifyMe(selectedSize) },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(if (subscribed) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsNone, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (subscribed) "Restock Alert Enabled for $selectedSize" else "Notify Me When $selectedSize Is Back")
                        }
                    }

                    // Pincode Delivery Checker
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check Delivery & COD", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pinDraft,
                                onValueChange = { pinDraft = it.filter { c -> c.isDigit() }.take(6) },
                                placeholder = { Text("Enter 6-digit pincode") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            )
                            Button(onClick = { onCheckPincode(pinDraft) }, shape = CircleShape) { Text("Check") }
                        }
                        if (!pincodeEta.isNullOrBlank()) {
                            Text(pincodeEta, style = MaterialTheme.typography.labelMedium, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Trust Badges
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        TrustPill(Icons.Outlined.LocalShipping, "Free Express")
                        TrustPill(Icons.Outlined.Replay, "7-Day Return")
                        TrustPill(Icons.Outlined.VerifiedUser, "Authentic")
                    }

                    // Description & Highlights
                    Text("About this item", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(product.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    product.highlights.forEach { bullet ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(bullet, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    // Ratings Breakdown Histogram + Write Review
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Ratings & Reviews", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showWriteReview = true }) {
                            Icon(Icons.Outlined.RateReview, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Write Review", fontWeight = FontWeight.Bold)
                        }
                    }
                    RatingHistogram(product.rating, product.reviewCount)

                    product.reviews.forEach { rev ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${rev.author} · ★ ${rev.rating}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                Text(rev.date, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(rev.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            Text(rev.body, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    // Personalize / Free Engraving (Apple pattern)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("Personalize for Free", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Add custom monogram / note · Ships just as fast", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            FilterChip(
                                selected = engravingEnabled,
                                onClick = { engravingEnabled = !engravingEnabled },
                                label = { Text(if (engravingEnabled) "Added" else "Add") },
                                shape = CircleShape,
                            )
                        }
                        if (engravingEnabled) {
                            OutlinedTextField(
                                value = engravingText,
                                onValueChange = { engravingText = it.take(16) },
                                placeholder = { Text("e.g., JAYU · 2026") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // Protection / Warranty Plan Selector (AppleCare+ pattern)
                    Text("Protection Plan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProtectionPlan.entries.forEach { plan ->
                            val selected = selectedPlan == plan
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (selected) 0.35f else 0.18f))
                                    .clickable { selectedPlan = plan }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(plan.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text(plan.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    if (plan.priceInr == 0) "Free" else "+${formatPrice(plan.priceInr, currency)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    // What's in the Box (Apple transparency pattern)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("What's in the Box", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("• ${product.name} (${selectedColor.name})", style = MaterialTheme.typography.bodySmall)
                        Text("• Authenticity seal & serialized warranty card", style = MaterialTheme.typography.bodySmall)
                        Text("• Care & quick-start guide", style = MaterialTheme.typography.bodySmall)
                    }

                    // Inline Comparison Table (Apple pattern)
                    if (similarProducts.size >= 2) {
                        Text("Compare Similar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        val compItems = listOf(product) + similarProducts.take(2)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            compItems.forEachIndexed { idx, cp ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { if (idx != 0) onOpenSimilar(cp.id) },
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        if (idx == 0) "VIEWING" else cp.brand,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(cp.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(formatPrice(cp.priceInr, currency), style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.SemiBold)
                                    Text("★ ${cp.rating}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    // Inline FAQ Accordion
                    Text("FAQs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    CatalogData.helpFaqs.take(3).forEach { (q, a) ->
                        var expanded by remember(q) { mutableStateOf(false) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                .clickable { expanded = !expanded }
                                .padding(12.dp),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(q, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text(if (expanded) "−" else "+", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            if (expanded) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(a, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Similar / Frequently Bought Together
                    if (similarProducts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("You Might Also Like", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(similarProducts, key = { "sim_${it.id}" }) { sim ->
                                Column(
                                    modifier = Modifier
                                        .width(142.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                                        .clickable { onOpenSimilar(sim.id) }
                                        .padding(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Brush.linearGradient(listOf(sim.gradientStart, sim.gradientEnd))),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(sim.icon, null, tint = Color.White, modifier = Modifier.size(36.dp))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(sim.name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    Text(formatPrice(sim.priceInr, currency), style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Top Actions
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CircleGlassIcon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onBack)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircleGlassIcon(Icons.Outlined.Share, "Share", onShare)
                CircleGlassIcon(
                    icon = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    description = "Wishlist",
                    tint = if (isWishlisted) Color(0xFFFF4D67) else Color.White,
                    onClick = onToggleWishlist,
                )
            }
        }

        // Sticky Bottom Liquid Glass Action Bar
        val isOos = selectedSize in product.outOfStockSizes
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .liquidGlass(glassConfig, GlassComponent.DETAIL_BAR, RoundedCornerShape(28.dp), applyEdgeEffects = true)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = { onAddToCart(selectedColor.name, selectedSize) },
                enabled = !isOos,
                shape = CircleShape,
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Text(if (isOos) "Out of Stock" else "Add to Bag", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onBuyNow(selectedColor.name, selectedSize) },
                enabled = !isOos,
                shape = CircleShape,
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Text("Buy Now", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showSizeGuide) {
        var useCm by remember { mutableStateOf(true) }
        ModalBottomSheet(onDismissRequest = { showSizeGuide = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Size Guide", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = useCm, onClick = { useCm = true }, label = { Text("CM") }, shape = CircleShape)
                        FilterChip(selected = !useCm, onClick = { useCm = false }, label = { Text("IN") }, shape = CircleShape)
                    }
                }
                Text("Fits true to size based on 82% of verified buyers.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF10B981))
                HorizontalDivider()
                val rows = if (useCm) {
                    listOf("S / UK 7" to "25.5 cm", "M / UK 8" to "26.5 cm", "L / UK 9" to "27.5 cm", "XL / UK 10" to "28.5 cm")
                } else {
                    listOf("S / UK 7" to "10.0 in", "M / UK 8" to "10.4 in", "L / UK 9" to "10.8 in", "XL / UK 10" to "11.2 in")
                }
                rows.forEach { (sz, meas) ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(sz, fontWeight = FontWeight.SemiBold)
                        Text(meas, style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showWriteReview) {
        var author by remember { mutableStateOf("") }
        var rating by remember { mutableIntStateOf(5) }
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showWriteReview = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Write a Review", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { star ->
                        Icon(
                            Icons.Filled.Star,
                            null,
                            tint = if (star <= rating) Color(0xFFFBBF24) else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(32.dp).clickable { rating = star },
                        )
                    }
                }
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Your Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Share your experience") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onSubmitReview(author, rating, title, body)
                        showWriteReview = false
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) { Text("Submit Review", fontWeight = FontWeight.Bold) }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun RatingHistogram(avg: Float, total: Int) {
    val weights = listOf(5 to 0.72f, 4 to 0.18f, 3 to 0.06f, 2 to 0.02f, 1 to 0.02f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("%.1f".format(avg), style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.ExtraBold)
            Text("$total reviews", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            weights.forEach { (star, frac) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("$star★", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(20.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier.weight(1f).height(6.dp).clip(CircleShape),
                        color = Color(0xFFFBBF24),
                    )
                }
            }
        }
    }
}

@Composable
private fun CircleGlassIcon(icon: ImageVector, description: String, onClick: () -> Unit, tint: Color = Color.White) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun TrustPill(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
    }
}
