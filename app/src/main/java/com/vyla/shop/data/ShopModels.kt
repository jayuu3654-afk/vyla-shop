package com.vyla.shop.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DevicesOther
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.IceSkating
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class ProductCategory(val label: String) {
    ALL("All"),
    FOOTWEAR("Footwear"),
    AUDIO("Audio"),
    APPAREL("Apparel"),
    ACCESSORIES("Accessories"),
    TECH("Tech"),
}

enum class SortOption(val label: String) {
    RELEVANCE("Relevance"),
    PRICE_LOW("Price: Low → High"),
    PRICE_HIGH("Price: High → Low"),
    TOP_RATED("Top Rated"),
    DISCOUNT("Biggest Discount"),
}

data class ProductColorVariant(
    val name: String,
    val color: Color,
)

data class ProductReview(
    val author: String,
    val rating: Int,
    val title: String,
    val body: String,
    val date: String,
    val verified: Boolean = true,
)

data class Product(
    val id: String,
    val sku: String,
    val brand: String,
    val name: String,
    val category: ProductCategory,
    val priceInr: Int,
    val mrpInr: Int,
    val rating: Float,
    val reviewCount: Int,
    val description: String,
    val highlights: List<String>,
    val colors: List<ProductColorVariant>,
    val sizes: List<String>,
    val outOfStockSizes: Set<String> = emptySet(),
    val gradientStart: Color,
    val gradientEnd: Color,
    val icon: ImageVector,
    val badge: String? = null,
    val isFlashDrop: Boolean = false,
    val reviews: List<ProductReview> = emptyList(),
) {
    val discountPercent: Int
        get() = if (mrpInr > priceInr) (((mrpInr - priceInr) * 100f) / mrpInr).toInt() else 0
}

data class CartItem(
    val product: Product,
    val quantity: Int,
    val selectedColor: String,
    val selectedSize: String,
) {
    val lineTotalInr: Int get() = product.priceInr * quantity
}

data class Address(
    val id: String,
    val label: String,
    val name: String,
    val line1: String,
    val cityPincode: String,
    val phone: String,
)

enum class OrderStatus(val label: String) {
    PLACED("Placed"),
    CONFIRMED("Confirmed"),
    PACKED("Packed"),
    SHIPPED("Shipped"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
    RETURN_REQUESTED("Return Requested"),
}

enum class FulfillmentOption(val label: String, val subtitle: String, val extraFeeInr: Int) {
    EXPRESS("Express Delivery", "Arrives tomorrow · Priority dispatch", 0),
    STANDARD("Standard Delivery", "Arrives in 3–4 days · Eco-packed", 0),
    PICKUP("Store Pickup Today", "Ready in 2 hours at nearest hub", 0),
}

enum class ProtectionPlan(val label: String, val subtitle: String, val priceInr: Int) {
    NONE("No extra protection", "Standard 1-year brand warranty included", 0),
    CARE_1Y("VYLA Care · 1 Year", "Accidental damage + express swap", 399),
    CARE_PLUS_2Y("VYLA Care+ · 2 Years", "Unlimited claims + 24/7 specialist", 699),
}

data class SavedPaymentMethod(
    val id: String,
    val label: String,
    val detail: String,
    val expiry: String,
    val isDefault: Boolean = false,
)

data class OrderRecord(
    val id: String,
    val dateLabel: String,
    val items: List<CartItem>,
    val totalInr: Int,
    val status: OrderStatus,
    val paymentMethod: String,
    val addressLabel: String,
    val returnReason: String? = null,
)

data class HeroDrop(
    val id: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    val targetCategory: ProductCategory,
    val startColor: Color,
    val endColor: Color,
    val icon: ImageVector,
)

object CatalogData {
    val heroDrops = listOf(
        HeroDrop(
            id = "drop_04",
            tag = "DROP 04 · LIVE",
            title = "AeroGlass Series",
            subtitle = "Translucent industrial silhouettes engineered for all-day movement.",
            cta = "Shop Footwear",
            targetCategory = ProductCategory.FOOTWEAR,
            startColor = Color(0xFFED5564),
            endColor = Color(0xFF231942),
            icon = Icons.Outlined.IceSkating,
        ),
        HeroDrop(
            id = "drop_audio",
            tag = "STUDIO AUDIO",
            title = "Lossless, Everywhere",
            subtitle = "Adaptive ANC headphones & planar IEMs tuned for deep detail.",
            cta = "Explore Audio",
            targetCategory = ProductCategory.AUDIO,
            startColor = Color(0xFF3B82F6),
            endColor = Color(0xFF0F172A),
            icon = Icons.Outlined.Headphones,
        ),
        HeroDrop(
            id = "drop_mono",
            tag = "CAPSULE 2026",
            title = "Monochrome Techwear",
            subtitle = "Storm-sealed shells and merino layers in matte obsidian.",
            cta = "Shop Apparel",
            targetCategory = ProductCategory.APPAREL,
            startColor = Color(0xFF10B981),
            endColor = Color(0xFF0B1F19),
            icon = Icons.Outlined.Checkroom,
        ),
    )

    val addresses = listOf(
        Address("addr_1", "Home", "Jayu", "42 Marine Drive, Bandra West", "Mumbai · 400050", "+91 98200 11223"),
        Address("addr_2", "Studio", "Jayu", "18 Indiranagar 100ft Rd", "Bengaluru · 560038", "+91 98200 11223"),
    )

    val products = listOf(
        Product(
            id = "p_01",
            sku = "VYL-FT-101",
            brand = "VYLA LAB",
            name = "AeroGlass Runner v2",
            category = ProductCategory.FOOTWEAR,
            priceInr = 7499,
            mrpInr = 9999,
            rating = 4.8f,
            reviewCount = 412,
            description = "Featherweight engineered mesh upper over a dual-density nitrogen foam midsole with translucent TPU heel stability clip.",
            highlights = listOf("238g ultralight build", "Breathable ripstop knit", "All-weather grip outsole", "7-day easy returns"),
            colors = listOf(
                ProductColorVariant("Coral Fog", Color(0xFFED5564)),
                ProductColorVariant("Obsidian", Color(0xFF1E1E24)),
                ProductColorVariant("Cloud", Color(0xFFE5E7EB)),
            ),
            sizes = listOf("UK 7", "UK 8", "UK 9", "UK 10", "UK 11"),
            outOfStockSizes = setOf("UK 11"),
            gradientStart = Color(0xFFED5564),
            gradientEnd = Color(0xFF591D38),
            icon = Icons.Outlined.IceSkating,
            badge = "NEW DROP",
            isFlashDrop = true,
            reviews = listOf(
                ProductReview("Rohan K.", 5, "Insane cushion", "Wore them for 14k steps straight out of the box. Zero break-in needed.", "2d ago"),
                ProductReview("Meera S.", 5, "Clean silhouette", "The translucent heel cage looks even sharper in person.", "5d ago"),
            ),
        ),
        Product(
            id = "p_02",
            sku = "VYL-AU-204",
            brand = "ECHO ACOUSTICS",
            name = "Pulse Pro ANC Over-Ear",
            category = ProductCategory.AUDIO,
            priceInr = 12990,
            mrpInr = 17990,
            rating = 4.9f,
            reviewCount = 689,
            description = "40mm bio-cellulose drivers with hybrid 48dB adaptive noise cancellation, 60-hour battery, and machined aluminum hinges.",
            highlights = listOf("LDAC + USB-C lossless", "60h playback (ANC off)", "Multipoint Bluetooth 5.4", "Memory-foam earpads"),
            colors = listOf(
                ProductColorVariant("Titanium", Color(0xFF64748B)),
                ProductColorVariant("Midnight", Color(0xFF111827)),
                ProductColorVariant("Sand", Color(0xFFD6C7B2)),
            ),
            sizes = listOf("Standard"),
            gradientStart = Color(0xFF3B82F6),
            gradientEnd = Color(0xFF1E1B4B),
            icon = Icons.Outlined.Headphones,
            badge = "BESTSELLER",
            isFlashDrop = true,
            reviews = listOf(
                ProductReview("Aman P.", 5, "Better than flagship", "Sub-bass is tight and ANC kills metro noise completely.", "1d ago"),
            ),
        ),
        Product(
            id = "p_03",
            sku = "VYL-AP-309",
            brand = "NORTHLINE",
            name = "StormSeal Shell Jacket",
            category = ProductCategory.APPAREL,
            priceInr = 5899,
            mrpInr = 8499,
            rating = 4.7f,
            reviewCount = 204,
            description = "3-layer waterproof breathable shell with taped seams, magnetic storm flap, and articulated sleeves for urban layering.",
            highlights = listOf("20K waterproof rating", "YKK AquaGuard zippers", "Packable hood", "Relaxed boxy fit"),
            colors = listOf(
                ProductColorVariant("Pine", Color(0xFF0F766E)),
                ProductColorVariant("Charcoal", Color(0xFF27272A)),
                ProductColorVariant("Slate", Color(0xFF475569)),
            ),
            sizes = listOf("S", "M", "L", "XL"),
            gradientStart = Color(0xFF10B981),
            gradientEnd = Color(0xFF064E3B),
            icon = Icons.Outlined.Checkroom,
            badge = "LIMITED",
            isFlashDrop = true,
        ),
        Product(
            id = "p_04",
            sku = "VYL-AC-411",
            brand = "CHRONO DOT",
            name = "Matrix Field Watch 42mm",
            category = ProductCategory.ACCESSORIES,
            priceInr = 8999,
            mrpInr = 11499,
            rating = 4.6f,
            reviewCount = 158,
            description = "Brushed 316L stainless steel case with sapphire crystal, high-contrast dot-matrix sub-dial, and quick-release fluoroelastomer strap.",
            highlights = listOf("100m water resistance", "Sapphire AR glass", "Swiss quartz movement", "2-year warranty"),
            colors = listOf(
                ProductColorVariant("Matte Black", Color(0xFF18181B)),
                ProductColorVariant("Signal Red", Color(0xFFD71921)),
                ProductColorVariant("Steel", Color(0xFF94A3B8)),
            ),
            sizes = listOf("40mm", "42mm"),
            gradientStart = Color(0xFF8B5CF6),
            gradientEnd = Color(0xFF1E1B4B),
            icon = Icons.Outlined.Watch,
        ),
        Product(
            id = "p_05",
            sku = "VYL-TC-502",
            brand = "GLOW LABS",
            name = "GaN 140W Transparent Charger",
            category = ProductCategory.TECH,
            priceInr = 3499,
            mrpInr = 4999,
            rating = 4.8f,
            reviewCount = 523,
            description = "Clear polycarbonate chassis revealing precision heat sinks. Three USB-C PD 3.1 ports plus USB-A to power laptop, tablet, and phone.",
            highlights = listOf("PD 3.1 140W max output", "Foldable travel prongs", "Real-time thermal guard", "Includes 2m braided cable"),
            colors = listOf(
                ProductColorVariant("Clear Smoke", Color(0xFF334155)),
                ProductColorVariant("Frost", Color(0xFFE2E8F0)),
            ),
            sizes = listOf("IN Plug", "Global Kit"),
            gradientStart = Color(0xFFF59E0B),
            gradientEnd = Color(0xFF451A03),
            icon = Icons.Outlined.DevicesOther,
            isFlashDrop = true,
        ),
        Product(
            id = "p_06",
            sku = "VYL-FT-108",
            brand = "VYLA LAB",
            name = "Drift Slip-On Mule",
            category = ProductCategory.FOOTWEAR,
            priceInr = 3299,
            mrpInr = 4599,
            rating = 4.5f,
            reviewCount = 310,
            description = "One-piece molded recovery mule with contoured arch support and perforated airflow channels.",
            highlights = listOf("Water-friendly EVA", "Zero-stitch comfort", "Anti-slip tread"),
            colors = listOf(
                ProductColorVariant("Oat", Color(0xFFD6C7B2)),
                ProductColorVariant("Graphite", Color(0xFF374151)),
            ),
            sizes = listOf("UK 7", "UK 8", "UK 9", "UK 10"),
            gradientStart = Color(0xFFF43F5E),
            gradientEnd = Color(0xFF4C0519),
            icon = Icons.Outlined.IceSkating,
        ),
        Product(
            id = "p_07",
            sku = "VYL-AP-322",
            brand = "NORTHLINE",
            name = "Heavyweight Box Hoodie 480gsm",
            category = ProductCategory.APPAREL,
            priceInr = 2999,
            mrpInr = 4299,
            rating = 4.9f,
            reviewCount = 812,
            description = "Combed French terry cotton hoodie garment-dyed for a rich matte fade with double-lined hood and hidden phone pocket.",
            highlights = listOf("480gsm organic cotton", "Pre-shrunk relaxed fit", "Drop-shoulder cut"),
            colors = listOf(
                ProductColorVariant("Washed Black", Color(0xFF1F2937)),
                ProductColorVariant("Crimson", Color(0xFFBE123C)),
                ProductColorVariant("Moss", Color(0xFF3F6212)),
            ),
            sizes = listOf("XS", "S", "M", "L", "XL"),
            gradientStart = Color(0xFF6366F1),
            gradientEnd = Color(0xFF1E1B4B),
            icon = Icons.Outlined.Checkroom,
            badge = "TOP PICK",
        ),
        Product(
            id = "p_08",
            sku = "VYL-AU-219",
            brand = "ECHO ACOUSTICS",
            name = "AirBuds Clear Mini",
            category = ProductCategory.AUDIO,
            priceInr = 4299,
            mrpInr = 5999,
            rating = 4.6f,
            reviewCount = 391,
            description = "Ultra-compact semi-transparent earbuds with 11mm custom titanium drivers, dual-mic ENC, and wireless charging case.",
            highlights = listOf("38h total battery", "IP55 sweat & dust", "Low-latency gaming mode"),
            colors = listOf(
                ProductColorVariant("Ice White", Color(0xFFE2E8F0)),
                ProductColorVariant("Carbon", Color(0xFF18181B)),
            ),
            sizes = listOf("Standard"),
            gradientStart = Color(0xFF06B6D4),
            gradientEnd = Color(0xFF083344),
            icon = Icons.Outlined.Headphones,
        ),
    )

    val validCoupons = mapOf(
        "VYLA10" to "10% off your order",
        "FIRST200" to "₹200 flat discount",
        "FREESHIP" to "Free express shipping",
    )

    val savedPayments = listOf(
        SavedPaymentMethod("pm_1", "UPI Primary", "jay@okaxis", "Instant", isDefault = true),
        SavedPaymentMethod("pm_2", "HDFC Visa", "•••• 4242", "09/29"),
    )

    val helpFaqs = listOf(
        "How fast is Express Delivery?" to "Orders placed before 8:00 PM dispatch the same day and arrive tomorrow in metro pincodes (400xxx, 560xxx, 110xxx).",
        "How do returns & exchanges work?" to "Open Profile → Orders, tap your order, and pick Return. Free doorstep pickup within 7 days of delivery.",
        "Are all items 100% authentic?" to "Yes. Every product ships brand-sealed with verified SKU serial tracking and official warranty.",
        "What does VYLA Care+ cover?" to "Accidental damage, liquid spills, express replacement unit, and priority 24/7 specialist support for up to 2 years.",
    )
}

fun formatPrice(amountInr: Int, currency: String): String {
    return if (currency == "USD") {
        val usd = (amountInr / 84.0).toInt().coerceAtLeast(1)
        "$$usd"
    } else {
        val formatted = "%,d".format(amountInr)
        "₹$formatted"
    }
}
