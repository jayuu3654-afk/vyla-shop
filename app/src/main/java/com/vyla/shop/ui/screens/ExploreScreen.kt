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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vyla.shop.data.Product
import com.vyla.shop.data.ProductCategory
import com.vyla.shop.data.SortOption
import com.vyla.shop.data.formatPrice
import com.vyla.shop.state.ShopUiState
import com.vyla.shop.ui.component.GlassComponent
import com.vyla.shop.ui.component.LocalGlassEffectConfig
import com.vyla.shop.ui.component.liquidGlass
import com.vyla.shop.ui.components.VylaProductCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    ui: ShopUiState,
    currency: String,
    hapticsEnabled: Boolean,
    onQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onTogglePickupOnly: () -> Unit,
    onSelectCategory: (ProductCategory) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onApplyFilters: (minRating: Float, maxPrice: Int, category: ProductCategory) -> Unit,
    onResetFilters: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
) {
    var showFilters by remember { mutableStateOf(false) }
    val glassConfig = LocalGlassEffectConfig.current
    val results = ui.filteredProducts
    val rows = remember(results) { results.chunked(2) }
    val activeFilterCount = (if (ui.minRating > 0f) 1 else 0) +
        (if (ui.maxPriceInr < 20000) 1 else 0) +
        (if (ui.exploreCategory != ProductCategory.ALL) 1 else 0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text("Explore", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .liquidGlass(glassConfig, GlassComponent.TOP_BAR, CircleShape, applyEdgeEffects = true)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (ui.searchQuery.isEmpty()) {
                                Text("Search brands, products…", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            }
                            BasicTextField(
                                value = ui.searchQuery,
                                onValueChange = onQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (ui.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Outlined.Close, "Clear", modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .clickable { onCommitSearch(ui.searchQuery) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text("Go", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (activeFilterCount > 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            )
                            .clickable { showFilters = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Tune,
                            "Filter",
                            tint = if (activeFilterCount > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Recent Searches (when search input is empty)
        if (ui.searchQuery.isEmpty() && ui.recentSearches.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Recent Searches", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Text("Clear", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable(onClick = onClearRecentSearches))
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(ui.recentSearches) { term ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .clickable { onCommitSearch(term) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(term, style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.Outlined.Close,
                                "Remove",
                                modifier = Modifier.size(14.dp).clickable { onRemoveRecentSearch(term) },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Category pills + Nike "Pick Up Today" quick fulfillment toggle
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = ui.pickupOnlyFilter,
                        onClick = onTogglePickupOnly,
                        label = { Text("Pick Up Today") },
                        shape = CircleShape,
                    )
                }
                items(ProductCategory.entries) { cat ->
                    FilterChip(
                        selected = ui.exploreCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.label) },
                        shape = CircleShape,
                    )
                }
            }
        }

        // Sort pills
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SortOption.entries) { sort ->
                    val selected = ui.sortOption == sort
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                            )
                            .clickable { onSelectSort(sort) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = sort.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${results.size} items found",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (activeFilterCount > 0 || ui.searchQuery.isNotEmpty()) {
                    Text(
                        "Reset",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onResetFilters),
                    )
                }
            }
        }

        if (results.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 72.dp, horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Outlined.SearchOff, null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No matching items", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Try clearing search or loosening your price & rating filters.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onResetFilters, shape = CircleShape) {
                        Text("Reset Filters")
                    }
                }
            }
        } else {
            items(rows) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { product ->
                        VylaProductCard(
                            product = product,
                            currency = currency,
                            isWishlisted = product.id in ui.wishlistIds,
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

    if (showFilters) {
        var draftRating by remember { mutableFloatStateOf(ui.minRating) }
        var draftPrice by remember { mutableFloatStateOf(ui.maxPriceInr.toFloat()) }
        var draftCat by remember { mutableStateOf(ui.exploreCategory) }

        ModalBottomSheet(onDismissRequest = { showFilters = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("Filter Results", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                Text("Category", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProductCategory.entries) { cat ->
                        FilterChip(selected = draftCat == cat, onClick = { draftCat = cat }, label = { Text(cat.label) }, shape = CircleShape)
                    }
                }

                Text(
                    "Max Price: ${formatPrice(draftPrice.toInt(), currency)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                )
                Slider(
                    value = draftPrice,
                    onValueChange = { draftPrice = it },
                    valueRange = 2000f..20000f,
                )

                Text("Minimum Rating", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0f to "Any", 4.5f to "4.5★+", 4.7f to "4.7★+").forEach { (valRating, label) ->
                        FilterChip(
                            selected = draftRating == valRating,
                            onClick = { draftRating = valRating },
                            label = { Text(label) },
                            shape = CircleShape,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TextButton(
                        onClick = {
                            onResetFilters()
                            showFilters = false
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Reset")
                    }
                    Button(
                        onClick = {
                            onApplyFilters(draftRating, draftPrice.toInt(), draftCat)
                            showFilters = false
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(2f),
                    ) {
                        Text("Apply Filters")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
