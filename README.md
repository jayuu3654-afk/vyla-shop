# VYLA

Modern industrial-level Android shopping app built with **Kotlin**, **Jetpack Compose**, and a custom **Liquid Glass** design system adapted (read-only copy) from **Echo Music**.

## Phase 1 (Current — `v0.1.0-alpha1`)
- **Liquid Glass Pipeline:** RenderEffect blur, vibrancy saturation, lens refraction, specular highlight rim, and resolution scaling on Android 12+ (with frosted fallback on older versions).
- **Theme Engine:** Dynamic Material You (API 31+), Coral/Cobalt/Emerald/Violet/Amber/Rose seed colors, Pure Black OLED, Monochrome, **Nothing OS** theme, and **Cyberpunk** theme.
- **Persistent Settings (DataStore):** Account-first searchable Settings, Appearance, and **Liquid Glass Studio** with a pinned live preview card.
- **Shopping Flows:**
  - **Home:** Delivery address switcher, glass search pill, editorial hero carousel, category chips, live Flash Drop countdown, 2-column product grid.
  - **Explore:** Live search, category/sort chips, price & rating filter bottom sheet, empty state.
  - **Product Detail:** Variant color swatches, size selector with OOS states, highlights, reviews, sticky Liquid Glass action bar.
  - **Wishlist & Cart:** Move all to Bag, quantity steppers, free-shipping progress bar, coupon validation (`VYLA10`, `FIRST200`, `FREESHIP`), live totals.
  - **Checkout & Orders:** Local Phase 1 order confirmation flow saved under Profile → Recent Orders.

## Phase 3 (Current — `v0.3.0-alpha`)
Deep-browsed **Baymard Institute (2026)**, **Apple Store (AirPods Pro 3 PDP)**, and **Nike** and closed high-impact mobile e-commerce UX gaps:
- **Home & Discovery:** Global trust strip (`0% EMI`, `Free Express Dispatch`, `7-Day Easy Returns`, `100% Authentic SKU`) + Nike-style inline colorway swatch dots on product cards.
- **Explore:** Explicit `Go` submit button next to search (Baymard: 90% fail) + `Pick Up Today` quick fulfillment toggle.
- **PDP:** **Pinch-to-Zoom hero** (Baymard: 80% fail), EMI + cashback line, **Copy SKU** pill, **Personalize for Free** engraving toggle, **Protection Plan selector** (`VYLA Care` / `Care+`), **What's in the Box**, **Inline Comparison Table**, and **Expandable FAQ Accordion**.
- **Cart & Checkout:** **Live Order Cutoff Countdown** (Baymard: 83% fail), **Exact Estimated Arrival Date** (48% fail), **Gift Wrap & Note** (68% fail), **Collapsible Accordion Checkout** (72% fail), **Unified Fulfillment Selector** (53% fail), phone-number rationale (47% fail), and optional **GSTIN Invoice** toggle.
- **Account & Orders:** **Cancel Order**, **VYLA Black Rewards** card, **Inline-Editable Saved Payment Methods** (Baymard: 75% prevent editing), and **Help Center & FAQs** sheet.

## Phase 2 (`v0.2.0-alpha`)
Added real-world industrial shopping app UX patterns inspired by Amazon, Myntra, Flipkart & Nike:
- **PDP Depth:** 6-digit Pincode Delivery & COD checker, interactive Size Guide sheet (CM/IN + fit advice), Out-of-Stock **Notify Me** restock alert, **Price-Drop Alert** toggle, 5★→1★ **Rating Breakdown Histogram**, **Write a Review** modal sheet, and **You Might Also Like** rail.
- **Bag / Cart:** **Save for Later** bucket (move back or remove), inline **Size Quick-Change** sheet without leaving the bag, and **Frequently Bought Together** cross-sell rail.
- **Discovery:** **Recently Viewed** rail on Home + **Recent Search History** chips with clear controls on Explore.
- **Post-Purchase & Account:** Full **Address Book CRUD** (Add / Delete), **Interactive Order Tracking Timeline** (`Placed → Confirmed → Packed → Shipped → Out for Delivery → Delivered`), **1-Tap Reorder**, and **Self-Serve Return / Exchange** reason flow.

> **Roadmap Note:** Live backend API, Room offline DB, Phone OTP/Auth, Razorpay/Stripe payments, and real product photography CDN (`Coil 3`) are scheduled for Weeks 3–4.

## Build
```bash
./gradlew assembleDebug
```
Requires JDK 17+, Android SDK (`compileSdk = 37`, `targetSdk = 36`, `minSdk = 26`).
