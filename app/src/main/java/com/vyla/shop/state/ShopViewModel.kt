package com.vyla.shop.state

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vyla.shop.data.Address
import com.vyla.shop.data.CartItem
import com.vyla.shop.data.CatalogData
import com.vyla.shop.data.FulfillmentOption
import com.vyla.shop.data.OrderRecord
import com.vyla.shop.data.OrderStatus
import com.vyla.shop.data.PreferencesRepository
import com.vyla.shop.data.Product
import com.vyla.shop.data.ProductCategory
import com.vyla.shop.data.ProductReview
import com.vyla.shop.data.SavedPaymentMethod
import com.vyla.shop.data.SortOption
import com.vyla.shop.data.VylaSettingsState
import com.vyla.shop.ui.theme.ThemeMode
import com.vyla.shop.ui.theme.VylaFontOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    HOME("Home"),
    EXPLORE("Explore"),
    WISHLIST("Wishlist"),
    CART("Cart"),
    PROFILE("Profile"),
}

sealed interface OverlayRoute {
    data class ProductDetail(val productId: String) : OverlayRoute
    data object Checkout : OverlayRoute
    data object Settings : OverlayRoute
    data object GlassSettings : OverlayRoute
    data object AppearanceSettings : OverlayRoute
}

data class ShopUiState(
    val activeTab: MainTab = MainTab.HOME,
    val overlayStack: List<OverlayRoute> = emptyList(),
    val products: List<Product> = CatalogData.products,
    val selectedHomeCategory: ProductCategory = ProductCategory.ALL,
    val searchQuery: String = "",
    val exploreCategory: ProductCategory = ProductCategory.ALL,
    val sortOption: SortOption = SortOption.RELEVANCE,
    val minRating: Float = 0f,
    val maxPriceInr: Int = 20000,
    val wishlistIds: Set<String> = setOf("p_02"),
    val cart: List<CartItem> = listOf(
        CartItem(CatalogData.products[0], 1, "Coral Fog", "UK 9"),
    ),
    val appliedCoupon: String? = null,
    val couponMessage: String? = null,
    val couponIsError: Boolean = false,
    val selectedAddressId: String = CatalogData.addresses.first().id,
    val addresses: List<Address> = CatalogData.addresses,
    val orders: List<OrderRecord> = listOf(
        OrderRecord(
            id = "VYL-2041",
            dateLabel = "18 Dec 2026",
            items = listOf(CartItem(CatalogData.products[4], 1, "Clear Smoke", "IN Plug")),
            totalInr = 3499,
            status = OrderStatus.DELIVERED,
            paymentMethod = "UPI · jay@okaxis",
            addressLabel = "Home · Mumbai",
        ),
    ),
    val lastPlacedOrder: OrderRecord? = null,
    val unreadNotifications: Int = 2,
    val toastMessage: String? = null,
    // Phase 2 real shopping features
    val recentlyViewedIds: List<String> = emptyList(),
    val recentSearches: List<String> = listOf("AeroGlass", "ANC", "Hoodie"),
    val savedForLater: List<CartItem> = emptyList(),
    val priceAlertIds: Set<String> = emptySet(),
    val notifyMeKeys: Set<String> = emptySet(),
    val checkedPincode: String = "400050",
    val pincodeEta: String? = "Express delivery by Tomorrow · COD available",
    // Phase 3: Baymard / Apple / Nike UX upgrades
    val giftWrapEnabled: Boolean = false,
    val giftNote: String = "",
    val selectedFulfillment: FulfillmentOption = FulfillmentOption.EXPRESS,
    val gstInvoiceEnabled: Boolean = false,
    val gstNumber: String = "",
    val loyaltyPoints: Int = 1240,
    val savedPayments: List<SavedPaymentMethod> = CatalogData.savedPayments,
    val pickupOnlyFilter: Boolean = false,
) {
    val freeShippingThresholdInr: Int get() = 4999
    val cartCount: Int get() = cart.sumOf { it.quantity }
    val subtotalInr: Int get() = cart.sumOf { it.lineTotalInr }
    val discountInr: Int
        get() = when (appliedCoupon) {
            "VYLA10" -> (subtotalInr * 0.10f).toInt()
            "FIRST200" -> if (subtotalInr >= 500) 200 else 0
            else -> 0
        }
    val deliveryFeeInr: Int
        get() = if (cart.isEmpty() || subtotalInr >= freeShippingThresholdInr || appliedCoupon == "FREESHIP") 0 else 199
    val giftWrapFeeInr: Int get() = if (giftWrapEnabled && cart.isNotEmpty()) 99 else 0
    val taxInr: Int get() = ((subtotalInr - discountInr).coerceAtLeast(0) * 0.05f).toInt()
    val totalInr: Int get() = (subtotalInr - discountInr).coerceAtLeast(0) + deliveryFeeInr + giftWrapFeeInr

    val selectedAddress: Address
        get() = addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.first()

    val currentOverlay: OverlayRoute? get() = overlayStack.lastOrNull()

    val homeProducts: List<Product>
        get() = if (selectedHomeCategory == ProductCategory.ALL) products
        else products.filter { it.category == selectedHomeCategory }

    val filteredProducts: List<Product>
        get() {
            val q = searchQuery.trim().lowercase()
            val base = products.filter { p ->
                (exploreCategory == ProductCategory.ALL || p.category == exploreCategory) &&
                    p.rating >= minRating &&
                    p.priceInr <= maxPriceInr &&
                    (!pickupOnlyFilter || p.isFlashDrop || p.rating >= 4.7f) &&
                    (q.isEmpty() ||
                        p.name.lowercase().contains(q) ||
                        p.brand.lowercase().contains(q) ||
                        p.category.label.lowercase().contains(q))
            }
            return when (sortOption) {
                SortOption.RELEVANCE -> base
                SortOption.PRICE_LOW -> base.sortedBy { it.priceInr }
                SortOption.PRICE_HIGH -> base.sortedByDescending { it.priceInr }
                SortOption.TOP_RATED -> base.sortedByDescending { it.rating }
                SortOption.DISCOUNT -> base.sortedByDescending { it.discountPercent }
            }
        }
}

class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesRepository(application)

    val settings: StateFlow<VylaSettingsState> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VylaSettingsState(),
    )

    private val _ui = MutableStateFlow(ShopUiState())
    val ui: StateFlow<ShopUiState> = _ui.asStateFlow()

    fun selectTab(tab: MainTab) {
        _ui.update { it.copy(activeTab = tab, overlayStack = emptyList()) }
    }

    fun openOverlay(route: OverlayRoute) {
        _ui.update { s ->
            val nextRecent = if (route is OverlayRoute.ProductDetail) {
                (listOf(route.productId) + s.recentlyViewedIds.filter { it != route.productId }).take(8)
            } else s.recentlyViewedIds
            s.copy(
                overlayStack = s.overlayStack + route,
                recentlyViewedIds = nextRecent,
            )
        }
    }

    fun popOverlay() {
        _ui.update {
            if (it.overlayStack.isEmpty()) it
            else it.copy(overlayStack = it.overlayStack.dropLast(1))
        }
    }

    fun clearOverlays() {
        _ui.update { it.copy(overlayStack = emptyList()) }
    }

    fun openCategoryInExplore(category: ProductCategory) {
        _ui.update {
            it.copy(
                activeTab = MainTab.EXPLORE,
                exploreCategory = category,
                overlayStack = emptyList(),
            )
        }
    }

    fun setHomeCategory(category: ProductCategory) {
        _ui.update { it.copy(selectedHomeCategory = category) }
    }

    fun setSearchQuery(query: String) {
        _ui.update { it.copy(searchQuery = query) }
    }

    fun setExploreCategory(category: ProductCategory) {
        _ui.update { it.copy(exploreCategory = category) }
    }

    fun setSortOption(option: SortOption) {
        _ui.update { it.copy(sortOption = option) }
    }

    fun applyFilters(minRating: Float, maxPriceInr: Int, category: ProductCategory) {
        _ui.update {
            it.copy(
                minRating = minRating,
                maxPriceInr = maxPriceInr,
                exploreCategory = category,
            )
        }
    }

    fun resetFilters() {
        _ui.update {
            it.copy(
                searchQuery = "",
                exploreCategory = ProductCategory.ALL,
                sortOption = SortOption.RELEVANCE,
                minRating = 0f,
                maxPriceInr = 20000,
            )
        }
    }

    fun toggleWishlist(productId: String) {
        _ui.update { s ->
            val added = productId !in s.wishlistIds
            val next = if (added) s.wishlistIds + productId else s.wishlistIds - productId
            s.copy(
                wishlistIds = next,
                toastMessage = if (added) "Saved to Wishlist" else "Removed from Wishlist",
            )
        }
    }

    fun addToCart(product: Product, color: String? = null, size: String? = null, silent: Boolean = false) {
        val chosenColor = color ?: product.colors.first().name
        val chosenSize = size ?: product.sizes.firstOrNull { it !in product.outOfStockSizes } ?: product.sizes.first()
        _ui.update { s ->
            val idx = s.cart.indexOfFirst {
                it.product.id == product.id && it.selectedColor == chosenColor && it.selectedSize == chosenSize
            }
            val nextCart = if (idx >= 0) {
                s.cart.toMutableList().also {
                    val cur = it[idx]
                    it[idx] = cur.copy(quantity = (cur.quantity + 1).coerceAtMost(10))
                }
            } else {
                s.cart + CartItem(product, 1, chosenColor, chosenSize)
            }
            s.copy(
                cart = nextCart,
                toastMessage = if (silent) s.toastMessage else "Added ${product.name} to Bag",
            )
        }
    }

    fun updateCartQty(item: CartItem, delta: Int) {
        _ui.update { s ->
            val next = s.cart.mapNotNull { cur ->
                if (cur.product.id == item.product.id &&
                    cur.selectedColor == item.selectedColor &&
                    cur.selectedSize == item.selectedSize
                ) {
                    val q = cur.quantity + delta
                    if (q <= 0) null else cur.copy(quantity = q.coerceAtMost(10))
                } else cur
            }
            s.copy(cart = next)
        }
    }

    fun clearCart() {
        _ui.update { it.copy(cart = emptyList(), appliedCoupon = null, couponMessage = null) }
    }

    fun moveAllWishlistToCart() {
        _ui.update { s ->
            val saved = s.products.filter { it.id in s.wishlistIds }
            var nextCart = s.cart
            saved.forEach { product ->
                val color = product.colors.first().name
                val size = product.sizes.firstOrNull { it !in product.outOfStockSizes } ?: product.sizes.first()
                val idx = nextCart.indexOfFirst {
                    it.product.id == product.id && it.selectedColor == color && it.selectedSize == size
                }
                nextCart = if (idx >= 0) {
                    nextCart.toMutableList().also { it[idx] = it[idx].copy(quantity = (it[idx].quantity + 1).coerceAtMost(10)) }
                } else {
                    nextCart + CartItem(product, 1, color, size)
                }
            }
            s.copy(cart = nextCart, toastMessage = "Moved ${saved.size} items to Bag")
        }
    }

    fun applyCoupon(raw: String) {
        val code = raw.trim().uppercase()
        _ui.update { s ->
            when {
                code.isEmpty() -> s.copy(couponMessage = "Enter a coupon code", couponIsError = true)
                code !in CatalogData.validCoupons -> s.copy(couponMessage = "Invalid code. Try VYLA10 or FIRST200", couponIsError = true)
                code == "FIRST200" && s.subtotalInr < 500 -> s.copy(couponMessage = "Minimum order ₹500 required", couponIsError = true)
                else -> s.copy(
                    appliedCoupon = code,
                    couponMessage = "Applied: ${CatalogData.validCoupons[code]}",
                    couponIsError = false,
                )
            }
        }
    }

    fun removeCoupon() {
        _ui.update { it.copy(appliedCoupon = null, couponMessage = null, couponIsError = false) }
    }

    fun selectAddress(id: String) {
        _ui.update { it.copy(selectedAddressId = id) }
    }

    fun placeOrder(paymentMethod: String) {
        _ui.update { s ->
            if (s.cart.isEmpty()) return@update s
            val newId = "VYL-${2042 + s.orders.size}"
            val order = OrderRecord(
                id = newId,
                dateLabel = "Just now",
                items = s.cart,
                totalInr = s.totalInr,
                status = OrderStatus.CONFIRMED,
                paymentMethod = paymentMethod,
                addressLabel = "${s.selectedAddress.label} · ${s.selectedAddress.cityPincode}",
            )
            s.copy(
                orders = listOf(order) + s.orders,
                lastPlacedOrder = order,
                cart = emptyList(),
                appliedCoupon = null,
                couponMessage = null,
                toastMessage = "Order $newId confirmed (local Phase 1)",
            )
        }
    }

    fun dismissOrderConfirmation() {
        _ui.update { it.copy(lastPlacedOrder = null, activeTab = MainTab.HOME, overlayStack = emptyList()) }
    }

    fun clearNotifications() {
        _ui.update { it.copy(unreadNotifications = 0, toastMessage = "All notifications marked read") }
    }

    fun showToast(msg: String) {
        _ui.update { it.copy(toastMessage = msg) }
    }

    fun consumeToast() {
        _ui.update { it.copy(toastMessage = null) }
    }

    // --- Phase 2: Search history, Save for later, Variant edit, Pincode, Reviews, Notify Me, Address CRUD, Returns ---
    fun commitSearch(raw: String) {
        val q = raw.trim()
        if (q.length < 2) return
        _ui.update { s ->
            val next = (listOf(q) + s.recentSearches.filterNot { it.equals(q, ignoreCase = true) }).take(8)
            s.copy(recentSearches = next, searchQuery = q)
        }
    }

    fun removeRecentSearch(term: String) {
        _ui.update { s -> s.copy(recentSearches = s.recentSearches.filterNot { it == term }) }
    }

    fun clearRecentSearches() {
        _ui.update { it.copy(recentSearches = emptyList()) }
    }

    fun saveForLater(item: CartItem) {
        _ui.update { s ->
            val nextCart = s.cart.filterNot {
                it.product.id == item.product.id && it.selectedColor == item.selectedColor && it.selectedSize == item.selectedSize
            }
            val nextSaved = (listOf(item) + s.savedForLater.filterNot {
                it.product.id == item.product.id && it.selectedColor == item.selectedColor && it.selectedSize == item.selectedSize
            })
            s.copy(cart = nextCart, savedForLater = nextSaved, toastMessage = "Saved ${item.product.name} for later")
        }
    }

    fun moveSavedToCart(item: CartItem) {
        _ui.update { s ->
            val nextSaved = s.savedForLater.filterNot {
                it.product.id == item.product.id && it.selectedColor == item.selectedColor && it.selectedSize == item.selectedSize
            }
            s.copy(savedForLater = nextSaved)
        }
        addToCart(item.product, item.selectedColor, item.selectedSize)
    }

    fun removeSavedForLater(item: CartItem) {
        _ui.update { s ->
            s.copy(
                savedForLater = s.savedForLater.filterNot {
                    it.product.id == item.product.id && it.selectedColor == item.selectedColor && it.selectedSize == item.selectedSize
                },
            )
        }
    }

    fun updateCartItemSize(item: CartItem, newSize: String) {
        if (newSize == item.selectedSize) return
        _ui.update { s ->
            val next = s.cart.map { cur ->
                if (cur.product.id == item.product.id && cur.selectedColor == item.selectedColor && cur.selectedSize == item.selectedSize) {
                    cur.copy(selectedSize = newSize)
                } else cur
            }
            s.copy(cart = next, toastMessage = "Updated size to $newSize")
        }
    }

    fun togglePriceAlert(productId: String) {
        _ui.update { s ->
            val added = productId !in s.priceAlertIds
            val next = if (added) s.priceAlertIds + productId else s.priceAlertIds - productId
            s.copy(
                priceAlertIds = next,
                toastMessage = if (added) "Price-drop alert ON" else "Price-drop alert OFF",
            )
        }
    }

    fun toggleNotifyMe(productId: String, size: String) {
        val key = "$productId:$size"
        _ui.update { s ->
            val added = key !in s.notifyMeKeys
            val next = if (added) s.notifyMeKeys + key else s.notifyMeKeys - key
            s.copy(
                notifyMeKeys = next,
                toastMessage = if (added) "We'll notify you when $size is back" else "Restock alert removed",
            )
        }
    }

    fun checkPincode(raw: String) {
        val pin = raw.filter { it.isDigit() }.take(6)
        _ui.update { s ->
            if (pin.length != 6) {
                s.copy(checkedPincode = pin, pincodeEta = "Enter a valid 6-digit pincode")
            } else {
                val fast = pin.startsWith("4") || pin.startsWith("5") || pin.startsWith("1")
                val msg = if (fast) "Express delivery by Tomorrow · COD available"
                else "Standard delivery in 3–5 days · COD available"
                s.copy(checkedPincode = pin, pincodeEta = msg)
            }
        }
    }

    fun addReview(productId: String, author: String, rating: Int, title: String, body: String) {
        val review = ProductReview(
            author = author.ifBlank { "Verified Buyer" },
            rating = rating.coerceIn(1, 5),
            title = title.ifBlank { "Great product" },
            body = body.trim(),
            date = "Just now",
            verified = true,
        )
        _ui.update { s ->
            val updated = s.products.map { p ->
                if (p.id == productId) {
                    val newCount = p.reviewCount + 1
                    val newAvg = (((p.rating * p.reviewCount) + review.rating) / newCount)
                    p.copy(
                        rating = ((newAvg * 10).toInt() / 10f),
                        reviewCount = newCount,
                        reviews = listOf(review) + p.reviews,
                    )
                } else p
            }
            s.copy(products = updated, toastMessage = "Thanks! Review submitted")
        }
    }

    fun addAddress(label: String, name: String, line1: String, cityPincode: String, phone: String) {
        val newAddr = Address(
            id = "addr_${System.currentTimeMillis()}",
            label = label.ifBlank { "Other" },
            name = name.ifBlank { "Jayu" },
            line1 = line1.trim(),
            cityPincode = cityPincode.trim(),
            phone = phone.ifBlank { "+91 98200 11223" },
        )
        _ui.update { s ->
            s.copy(
                addresses = listOf(newAddr) + s.addresses,
                selectedAddressId = newAddr.id,
                toastMessage = "Saved ${newAddr.label} address",
            )
        }
    }

    fun deleteAddress(id: String) {
        _ui.update { s ->
            if (s.addresses.size <= 1) {
                return@update s.copy(toastMessage = "Keep at least one delivery address")
            }
            val next = s.addresses.filterNot { it.id == id }
            val nextSel = if (s.selectedAddressId == id) next.first().id else s.selectedAddressId
            s.copy(addresses = next, selectedAddressId = nextSel, toastMessage = "Address removed")
        }
    }

    fun reorder(order: OrderRecord) {
        order.items.forEach { addToCart(it.product, it.selectedColor, it.selectedSize, silent = true) }
        _ui.update { it.copy(activeTab = MainTab.CART, overlayStack = emptyList(), toastMessage = "Added ${order.id} items to Bag") }
    }

    fun requestReturn(orderId: String, reason: String) {
        _ui.update { s ->
            val updated = s.orders.map { o ->
                if (o.id == orderId) o.copy(status = OrderStatus.RETURN_REQUESTED, returnReason = reason)
                else o
            }
            s.copy(orders = updated, toastMessage = "Return requested for $orderId")
        }
    }

    // --- Phase 3 mutations ---
    fun togglePickupOnly() = _ui.update { it.copy(pickupOnlyFilter = !it.pickupOnlyFilter) }
    fun setGiftWrap(enabled: Boolean) = _ui.update { it.copy(giftWrapEnabled = enabled) }
    fun setGiftNote(note: String) = _ui.update { it.copy(giftNote = note.take(120)) }
    fun setFulfillment(option: FulfillmentOption) = _ui.update { it.copy(selectedFulfillment = option) }
    fun setGstInvoice(enabled: Boolean) = _ui.update { it.copy(gstInvoiceEnabled = enabled) }
    fun setGstNumber(num: String) = _ui.update { it.copy(gstNumber = num.uppercase().take(15)) }

    fun cancelOrder(orderId: String) {
        _ui.update { s ->
            val updated = s.orders.map { o ->
                if (o.id == orderId && o.status != OrderStatus.DELIVERED && o.status != OrderStatus.CANCELLED) {
                    o.copy(status = OrderStatus.CANCELLED)
                } else o
            }
            s.copy(orders = updated, toastMessage = "Order $orderId cancelled")
        }
    }

    fun editSavedPayment(id: String, newLabel: String, newExpiry: String) {
        _ui.update { s ->
            val next = s.savedPayments.map { pm ->
                if (pm.id == id) pm.copy(label = newLabel.ifBlank { pm.label }, expiry = newExpiry.ifBlank { pm.expiry })
                else pm
            }
            s.copy(savedPayments = next, toastMessage = "Payment method updated")
        }
    }

    fun deleteSavedPayment(id: String) {
        _ui.update { s ->
            if (s.savedPayments.size <= 1) return@update s.copy(toastMessage = "Keep at least one payment method")
            s.copy(savedPayments = s.savedPayments.filterNot { it.id == id }, toastMessage = "Payment method removed")
        }
    }

    // --- Settings mutations (persisted via DataStore) ---
    fun setThemeMode(m: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(m) }
    fun setPureBlack(v: Boolean) = viewModelScope.launch { prefs.setPureBlack(v) }
    fun setMonochrome(v: Boolean) = viewModelScope.launch { prefs.setMonochrome(v) }
    fun setNothingTheme(v: Boolean) = viewModelScope.launch { prefs.setNothingTheme(v) }
    fun setCyberpunkTheme(v: Boolean) = viewModelScope.launch { prefs.setCyberpunkTheme(v) }
    fun setDynamicColor(v: Boolean) = viewModelScope.launch { prefs.setDynamicColor(v) }
    fun setSeedColor(c: Color) = viewModelScope.launch { prefs.setSeedColor(c) }
    fun setFontOption(f: VylaFontOption) = viewModelScope.launch { prefs.setFontOption(f) }

    fun setGlassGlobal(v: Boolean) = viewModelScope.launch { prefs.setGlassGlobal(v) }
    fun setGlassVibrancy(v: Float) = viewModelScope.launch { prefs.setGlassVibrancy(v) }
    fun setGlassBlur(v: Float) = viewModelScope.launch { prefs.setGlassBlur(v) }
    fun setGlassLensHeight(v: Float) = viewModelScope.launch { prefs.setGlassLensHeight(v) }
    fun setGlassLensAmount(v: Float) = viewModelScope.launch { prefs.setGlassLensAmount(v) }
    fun setGlassDepth(v: Boolean) = viewModelScope.launch { prefs.setGlassDepth(v) }
    fun setGlassOpacity(v: Float) = viewModelScope.launch { prefs.setGlassOpacity(v) }
    fun setGlassNavBar(v: Boolean) = viewModelScope.launch { prefs.setGlassNavBar(v) }
    fun setGlassTopBar(v: Boolean) = viewModelScope.launch { prefs.setGlassTopBar(v) }
    fun setGlassDetailBar(v: Boolean) = viewModelScope.launch { prefs.setGlassDetailBar(v) }
    fun setGlassCards(v: Boolean) = viewModelScope.launch { prefs.setGlassCards(v) }
    fun resetGlassDefaults() = viewModelScope.launch {
        prefs.resetGlassDefaults()
        showToast("Liquid Glass reset to Echo defaults")
    }

    fun setHaptics(v: Boolean) = viewModelScope.launch { prefs.setHaptics(v) }
    fun setReducedMotion(v: Boolean) = viewModelScope.launch { prefs.setReducedMotion(v) }
    fun setCurrency(v: String) = viewModelScope.launch { prefs.setCurrency(v) }
    fun setOrderAlerts(v: Boolean) = viewModelScope.launch { prefs.setOrderAlerts(v) }
    fun setDropAlerts(v: Boolean) = viewModelScope.launch { prefs.setDropAlerts(v) }
    fun setPromoAlerts(v: Boolean) = viewModelScope.launch { prefs.setPromoAlerts(v) }
    fun resetAllSettings() = viewModelScope.launch {
        prefs.resetAll()
        showToast("All settings reset")
    }
}
