package com.northfield.lanedeck.billing

enum class AppTier {
    FREE,
    PRO,
}

enum class ProPlan(
    val productId: String,
    val fallbackPrice: String,
    val title: String,
    val billingPeriodLabel: String,
    val isBestValue: Boolean = false,
    val isOneTime: Boolean = false,
) {
    MONTHLY(
        productId = "lanedeck_pro_monthly",
        fallbackPrice = "$4.99",
        title = "Monthly Pro",
        billingPeriodLabel = "/ month",
    ),
    YEARLY(
        productId = "lanedeck_pro_yearly",
        fallbackPrice = "$29.99",
        title = "Annual Pro",
        billingPeriodLabel = "/ year",
        isBestValue = true,
    ),
    LIFETIME(
        productId = "lanedeck_pro_lifetime",
        fallbackPrice = "$54.99",
        title = "Lifetime Unlock",
        billingPeriodLabel = "one-time",
        isOneTime = true,
    ),
}

data class PlanOfferUi(
    val plan: ProPlan,
    val formattedPrice: String,
    val isStoreAvailable: Boolean,
)

data class BillingUiState(
    val tier: AppTier = AppTier.FREE,
    val isBillingConnected: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val debugPreviewEnabled: Boolean = false,
    val activeProductId: String? = null,
    val offers: List<PlanOfferUi> = ProPlan.entries.map {
        PlanOfferUi(plan = it, formattedPrice = it.fallbackPrice, isStoreAvailable = false)
    },
    val statusMessage: String? = null,
) {
    val isPro: Boolean get() = tier == AppTier.PRO
}
