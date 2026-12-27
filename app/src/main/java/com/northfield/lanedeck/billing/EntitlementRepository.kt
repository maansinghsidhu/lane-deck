package com.northfield.lanedeck.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.lanedeck.BuildConfig
import com.northfield.lanedeck.data.local.LaneDeckPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface EntitlementRepository {
    val state: StateFlow<BillingUiState>
    fun initialize()
    fun onResumeRefresh()
    fun launchPurchase(activity: Activity, plan: ProPlan)
    fun restorePurchases()
    fun setDebugProPreview(enabled: Boolean)
    fun clearStatusMessage()
}

class PlayBillingEntitlementRepository(
    context: Context,
    private val preferences: LaneDeckPreferences,
) : EntitlementRepository,
    PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(BillingUiState())
    override val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()
    private var hasPlayPurchase = false
    private var isInitialized = false

    private val billingClient: BillingClient by lazy {
        BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build(),
            )
            .build()
    }

    override fun initialize() {
        if (isInitialized) return
        isInitialized = true
        scope.launch {
            val snapshot = preferences.getSnapshot()
            val preview = BuildConfig.DEBUG && snapshot.debugProPreview
            _state.update {
                it.copy(
                    debugPreviewEnabled = preview,
                    tier = if (hasPlayPurchase || preview) AppTier.PRO else AppTier.FREE,
                )
            }
        }
        connectBillingClient()
    }

    override fun onResumeRefresh() {
        if (!isInitialized) {
            initialize()
            return
        }
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            connectBillingClient()
        }
    }

    private fun connectBillingClient() {
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isBillingConnected = true) }
                            queryCatalog()
                            queryActivePurchases()
                        } else {
                            _state.update { it.copy(isBillingConnected = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isBillingConnected = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(isBillingConnected = false) }
        }
    }

    private fun queryCatalog() {
        queryCatalogType(
            productIds = listOf(ProPlan.MONTHLY.productId, ProPlan.YEARLY.productId),
            productType = BillingClient.ProductType.SUBS,
        )
        queryCatalogType(
            productIds = listOf(ProPlan.LIFETIME.productId),
            productType = BillingClient.ProductType.INAPP,
        )
    }

    private fun queryCatalogType(productIds: List<String>, productType: String) {
        val products = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { details ->
                    productDetailsById[details.productId] = details
                }
                refreshOfferUi()
            }
        }
    }

    private fun refreshOfferUi() {
        val updatedOffers = ProPlan.entries.map { plan ->
            val details = productDetailsById[plan.productId]
            val price = if (details != null) {
                if (plan.isOneTime) {
                    details.oneTimePurchaseOfferDetails?.formattedPrice ?: plan.fallbackPrice
                } else {
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                        ?: plan.fallbackPrice
                }
            } else {
                plan.fallbackPrice
            }
            PlanOfferUi(
                plan = plan,
                formattedPrice = price,
                isStoreAvailable = details != null,
            )
        }
        _state.update { it.copy(offers = updatedOffers) }
    }

    private fun queryActivePurchases() {
        if (!billingClient.isReady) return
        val combined = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
        ) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                combined.addAll(subsPurchases)
            }
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
            ) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    combined.addAll(inAppPurchases)
                }
                processPurchases(combined)
            }
        }
    }

    override fun launchPurchase(activity: Activity, plan: ProPlan) {
        val details = productDetailsById[plan.productId]
        if (!billingClient.isReady || details == null) {
            val msg = "Google Play Billing is unavailable on this device. Connect to Play Store to subscribe."
            _state.update { it.copy(statusMessage = msg) }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (!plan.isOneTime) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusMessage = "No active subscription offer found.") }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update {
                it.copy(statusMessage = "Could not open Play Billing sheet (${result.debugMessage}).")
            }
        }
    }

    override fun restorePurchases() {
        if (!billingClient.isReady) {
            connectBillingClient()
            _state.update {
                it.copy(statusMessage = "Reconnecting to Google Play to check purchases...")
            }
            return
        }
        queryActivePurchases()
        _state.update { it.copy(statusMessage = "Checked Google Play purchases for active Pro unlocks.") }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    processPurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Billing notice: ${billingResult.debugMessage}")
                }
            }
        }
    }

    private fun processPurchases(purchases: List<Purchase>) {
        val validIds = ProPlan.entries.map { it.productId }.toSet()
        val relevant = purchases.filter { p -> p.products.any { it in validIds } }
        val pending = relevant.any { it.purchaseState == Purchase.PurchaseState.PENDING }
        val purchasedList = relevant.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val purchased = purchasedList.firstOrNull()

        purchasedList.filter { !it.isAcknowledged }.forEach { unacknowledged ->
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(unacknowledged.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ackParams) { ackResult ->
                if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    _state.update {
                        it.copy(statusMessage = "Play purchase acknowledgment pending retry.")
                    }
                }
            }
        }

        hasPlayPurchase = purchased != null
        _state.update { current ->
            val unlocked = hasPlayPurchase || (BuildConfig.DEBUG && current.debugPreviewEnabled)
            current.copy(
                tier = if (unlocked) AppTier.PRO else AppTier.FREE,
                isPendingPurchase = pending && purchased == null,
                activeProductId = purchased?.products?.firstOrNull { it in validIds },
                statusMessage = when {
                    purchased != null -> "LaneDeck Pro active via Google Play."
                    pending -> "Purchase is pending clearance. Pro unlocks once Play confirms payment."
                    else -> current.statusMessage
                },
            )
        }
    }

    override fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        _state.update { current ->
            val unlocked = hasPlayPurchase || enabled
            current.copy(
                debugPreviewEnabled = enabled,
                tier = if (unlocked) AppTier.PRO else AppTier.FREE,
                statusMessage = if (enabled) {
                    "Debug Pro Preview enabled for verification."
                } else {
                    "Returned to Free tier preview."
                },
            )
        }
        scope.launch {
            preferences.setDebugProPreview(enabled)
        }
    }

    override fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }
}
