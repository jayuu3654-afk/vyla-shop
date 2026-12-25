package com.vyla.shop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vyla.shop.state.MainTab
import com.vyla.shop.state.OverlayRoute
import com.vyla.shop.state.ShopViewModel
import com.vyla.shop.ui.component.LocalAppBackdrop
import com.vyla.shop.ui.component.LocalGlassEffectConfig
import com.vyla.shop.ui.component.backdrop.backdrops.LayerBackdrop
import com.vyla.shop.ui.component.backdrop.backdrops.layerBackdrop
import com.vyla.shop.ui.component.backdrop.backdrops.rememberLayerBackdrop
import com.vyla.shop.ui.components.FloatingGlassTabBar
import com.vyla.shop.ui.screens.AppearanceSettingsScreen
import com.vyla.shop.ui.screens.CartScreen
import com.vyla.shop.ui.screens.CheckoutScreen
import com.vyla.shop.ui.screens.ExploreScreen
import com.vyla.shop.ui.screens.GlassEffectSettingsScreen
import com.vyla.shop.ui.screens.HomeScreen
import com.vyla.shop.ui.screens.ProductDetailScreen
import com.vyla.shop.ui.screens.ProfileScreen
import com.vyla.shop.ui.screens.SettingsScreen
import com.vyla.shop.ui.screens.WishlistScreen
import com.vyla.shop.ui.theme.VylaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ShopViewModel = viewModel()
            val settings by vm.settings.collectAsState()

            // Disable Liquid Glass automatically when Nothing OS theme is active (Echo Music rule)
            val effectiveGlass = remember(settings.glass, settings.isNothingTheme) {
                if (settings.isNothingTheme) settings.glass.copy(globalEnabled = false)
                else settings.glass
            }

            VylaTheme(
                themeMode = settings.themeMode,
                pureBlack = settings.pureBlack,
                isMonochrome = settings.isMonochrome,
                isNothingTheme = settings.isNothingTheme,
                isCyberpunkTheme = settings.isCyberpunkTheme,
                useDynamicColor = settings.useDynamicColor,
                seedColor = settings.seedColor,
                fontOption = settings.fontOption,
            ) {
                val appBackdrop = rememberLayerBackdrop()
                CompositionLocalProvider(
                    LocalGlassEffectConfig provides effectiveGlass,
                    LocalAppBackdrop provides appBackdrop,
                ) {
                    VylaRootApp(vm = vm, appBackdrop = appBackdrop)
                }
            }
        }
    }
}

@Composable
private fun VylaRootApp(vm: ShopViewModel, appBackdrop: LayerBackdrop) {
    val ui by vm.ui.collectAsState()
    val settings by vm.settings.collectAsState()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(ui.toastMessage) {
        ui.toastMessage?.let { msg ->
            snackbarHost.showSnackbar(msg)
            vm.consumeToast()
        }
    }

    BackHandler(enabled = ui.overlayStack.isNotEmpty() || ui.activeTab != MainTab.HOME) {
        if (ui.overlayStack.isNotEmpty()) {
            vm.popOverlay()
        } else {
            vm.selectTab(MainTab.HOME)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Recorded backdrop content (sampled by Liquid Glass bottom bar & pills)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(appBackdrop),
        ) {
            val animDuration = if (settings.reducedMotion) 0 else 220
            AnimatedContent(
                targetState = ui.activeTab,
                transitionSpec = {
                    fadeIn(tween(animDuration)) togetherWith fadeOut(tween(animDuration))
                },
                label = "mainTabs",
            ) { tab ->
                when (tab) {
                    MainTab.HOME -> HomeScreen(
                        ui = ui,
                        currency = settings.currency,
                        hapticsEnabled = settings.hapticsEnabled,
                        onSearchTap = { vm.selectTab(MainTab.EXPLORE) },
                        onOpenSettings = { vm.openOverlay(OverlayRoute.Settings) },
                        onClearNotifications = vm::clearNotifications,
                        onSelectAddress = vm::selectAddress,
                        onSelectCategory = vm::setHomeCategory,
                        onOpenCategoryInExplore = vm::openCategoryInExplore,
                        onOpenProduct = { vm.openOverlay(OverlayRoute.ProductDetail(it)) },
                        onToggleWishlist = vm::toggleWishlist,
                        onQuickAdd = { vm.addToCart(it) },
                    )
                    MainTab.EXPLORE -> ExploreScreen(
                        ui = ui,
                        currency = settings.currency,
                        hapticsEnabled = settings.hapticsEnabled,
                        onQueryChange = vm::setSearchQuery,
                        onCommitSearch = vm::commitSearch,
                        onRemoveRecentSearch = vm::removeRecentSearch,
                        onClearRecentSearches = vm::clearRecentSearches,
                        onTogglePickupOnly = vm::togglePickupOnly,
                        onSelectCategory = vm::setExploreCategory,
                        onSelectSort = vm::setSortOption,
                        onApplyFilters = vm::applyFilters,
                        onResetFilters = vm::resetFilters,
                        onOpenProduct = { vm.openOverlay(OverlayRoute.ProductDetail(it)) },
                        onToggleWishlist = vm::toggleWishlist,
                        onQuickAdd = { vm.addToCart(it) },
                    )
                    MainTab.WISHLIST -> WishlistScreen(
                        ui = ui,
                        currency = settings.currency,
                        hapticsEnabled = settings.hapticsEnabled,
                        onMoveAllToCart = vm::moveAllWishlistToCart,
                        onExplore = { vm.selectTab(MainTab.EXPLORE) },
                        onOpenProduct = { vm.openOverlay(OverlayRoute.ProductDetail(it)) },
                        onToggleWishlist = vm::toggleWishlist,
                        onQuickAdd = { vm.addToCart(it) },
                    )
                    MainTab.CART -> CartScreen(
                        ui = ui,
                        currency = settings.currency,
                        onUpdateQty = vm::updateCartQty,
                        onSaveForLater = vm::saveForLater,
                        onMoveSavedToCart = vm::moveSavedToCart,
                        onRemoveSaved = vm::removeSavedForLater,
                        onChangeSize = vm::updateCartItemSize,
                        onQuickAddProduct = { vm.addToCart(it) },
                        onClearCart = vm::clearCart,
                        onApplyCoupon = vm::applyCoupon,
                        onRemoveCoupon = vm::removeCoupon,
                        onToggleGiftWrap = vm::setGiftWrap,
                        onGiftNoteChange = vm::setGiftNote,
                        onProceedToCheckout = { vm.openOverlay(OverlayRoute.Checkout) },
                        onExplore = { vm.selectTab(MainTab.EXPLORE) },
                    )
                    MainTab.PROFILE -> ProfileScreen(
                        ui = ui,
                        currency = settings.currency,
                        onOpenSettings = { vm.openOverlay(OverlayRoute.Settings) },
                        onOpenGlassSettings = { vm.openOverlay(OverlayRoute.GlassSettings) },
                        onOpenAppearanceSettings = { vm.openOverlay(OverlayRoute.AppearanceSettings) },
                        onAddAddress = vm::addAddress,
                        onDeleteAddress = vm::deleteAddress,
                        onEditPayment = vm::editSavedPayment,
                        onDeletePayment = vm::deleteSavedPayment,
                        onReorder = vm::reorder,
                        onCancelOrder = vm::cancelOrder,
                        onRequestReturn = vm::requestReturn,
                    )
                }
            }
        }

        // Floating Liquid Glass Bottom Bar (visible on root tabs)
        if (ui.overlayStack.isEmpty()) {
            FloatingGlassTabBar(
                activeTab = ui.activeTab,
                cartCount = ui.cartCount,
                wishlistCount = ui.wishlistIds.size,
                hapticsEnabled = settings.hapticsEnabled,
                onSelect = vm::selectTab,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        // Overlay stack (Product Detail, Checkout, Settings, Glass Studio, Appearance)
        AnimatedContent(
            targetState = ui.currentOverlay,
            transitionSpec = {
                val dur = if (settings.reducedMotion) 0 else 260
                if (targetState != null) {
                    (slideInHorizontally(tween(dur)) { it / 4 } + fadeIn(tween(dur))) togetherWith fadeOut(tween(dur))
                } else {
                    fadeIn(tween(dur)) togetherWith (slideOutHorizontally(tween(dur)) { it / 4 } + fadeOut(tween(dur)))
                }
            },
            label = "overlays",
        ) { route ->
            when (route) {
                is OverlayRoute.ProductDetail -> {
                    val product = ui.products.firstOrNull { it.id == route.productId }
                    if (product != null) {
                        ProductDetailScreen(
                            product = product,
                            similarProducts = ui.products.filter { it.id != product.id }.take(5),
                            currency = settings.currency,
                            isWishlisted = product.id in ui.wishlistIds,
                            hasPriceAlert = product.id in ui.priceAlertIds,
                            notifyMeKeys = ui.notifyMeKeys,
                            checkedPincode = ui.checkedPincode,
                            pincodeEta = ui.pincodeEta,
                            onBack = vm::popOverlay,
                            onToggleWishlist = { vm.toggleWishlist(product.id) },
                            onTogglePriceAlert = { vm.togglePriceAlert(product.id) },
                            onToggleNotifyMe = { sz -> vm.toggleNotifyMe(product.id, sz) },
                            onCheckPincode = vm::checkPincode,
                            onSubmitReview = { author, rating, title, body ->
                                vm.addReview(product.id, author, rating, title, body)
                            },
                            onOpenSimilar = { vm.openOverlay(OverlayRoute.ProductDetail(it)) },
                            onShare = { vm.showToast("Share link copied for ${product.name}") },
                            onAddToCart = { c, s -> vm.addToCart(product, c, s) },
                            onBuyNow = { c, s ->
                                vm.addToCart(product, c, s, silent = true)
                                vm.openOverlay(OverlayRoute.Checkout)
                            },
                        )
                    }
                }
                OverlayRoute.Checkout -> CheckoutScreen(
                    ui = ui,
                    currency = settings.currency,
                    onBack = vm::popOverlay,
                    onSelectAddress = vm::selectAddress,
                    onSelectFulfillment = vm::setFulfillment,
                    onToggleGst = vm::setGstInvoice,
                    onGstNumberChange = vm::setGstNumber,
                    onPlaceOrder = vm::placeOrder,
                    onContinueShopping = vm::dismissOrderConfirmation,
                )
                OverlayRoute.Settings -> SettingsScreen(
                    settings = settings,
                    vm = vm,
                    onBack = vm::popOverlay,
                    onOpenGlass = { vm.openOverlay(OverlayRoute.GlassSettings) },
                    onOpenAppearance = { vm.openOverlay(OverlayRoute.AppearanceSettings) },
                )
                OverlayRoute.GlassSettings -> GlassEffectSettingsScreen(
                    settings = settings,
                    vm = vm,
                    onBack = vm::popOverlay,
                )
                OverlayRoute.AppearanceSettings -> AppearanceSettingsScreen(
                    settings = settings,
                    vm = vm,
                    onBack = vm::popOverlay,
                )
                null -> Unit
            }
        }

        SnackbarHost(
            hostState = snackbarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (ui.overlayStack.isEmpty()) 90.dp else 88.dp),
        )
    }
}
