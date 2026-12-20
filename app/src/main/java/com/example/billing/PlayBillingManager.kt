package com.example.billing

import android.app.Activity
import android.content.Context
import android.util.Log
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
import com.example.data.StoreSubscriptionSku
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayBillingState(
    val isConnecting: Boolean = false,
    val isPlayAvailable: Boolean = false,
    val isSkuConfigured: Boolean = false,
    val isLaunchingFlow: Boolean = false,
    val activeLaunchingSku: String? = null,
    val formattedPrice: String = "₺119,00 / ay",
    val formattedPrices: Map<String, String> = mapOf(
        StoreSubscriptionSku.PRIVATE_LESSONS.skuId to "₺15,00 / ay",
        StoreSubscriptionSku.PLUS_GAMEPASS.skuId to "₺59,00 / ay",
        StoreSubscriptionSku.PRO_GAMEPASS.skuId to "₺119,00 / ay"
    ),
    val configuredSkus: Set<String> = emptySet(),
    val statusNote: String? = null,
    val errorNote: String? = null
)

class PlayBillingManager(
    context: Context,
    private val onVerifiedSubscription: (skuId: String, purchaseToken: String, orderId: String) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _billingState = MutableStateFlow(PlayBillingState())
    val billingState: StateFlow<PlayBillingState> = _billingState.asStateFlow()

    @Volatile
    private var cachedProductDetailsMap: Map<String, ProductDetails> = emptyMap()

    @Volatile
    private var pendingRequestedSku: String = StoreSubscriptionSku.PRO_GAMEPASS.skuId

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        handlePurchaseUpdates(billingResult, purchases)
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            querySubscriptionCatalog()
            restoreActiveSubscriptions()
            return
        }
        _billingState.update { it.copy(isConnecting = true, errorNote = null) }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _billingState.update {
                        it.copy(
                            isConnecting = false,
                            isPlayAvailable = true,
                            errorNote = null
                        )
                    }
                    querySubscriptionCatalog()
                    restoreActiveSubscriptions()
                } else {
                    Log.w(TAG, "Play Billing setup unavailable: ${billingResult.responseCode} ${billingResult.debugMessage}")
                    _billingState.update {
                        it.copy(
                            isConnecting = false,
                            isPlayAvailable = false,
                            isSkuConfigured = false
                        )
                    }
                }
            }

            override fun onBillingServiceDisconnected() {
                _billingState.update { it.copy(isConnecting = false) }
            }
        })
    }

    fun clearNotices() {
        _billingState.update { it.copy(statusNote = null, errorNote = null) }
    }

    fun launchProGamepassPurchase(activity: Activity) {
        launchSubscriptionPurchase(activity, StoreSubscriptionSku.PRO_GAMEPASS)
    }

    fun launchSubscriptionPurchase(activity: Activity, sku: StoreSubscriptionSku) {
        pendingRequestedSku = sku.skuId
        _billingState.update {
            it.copy(
                isLaunchingFlow = true,
                activeLaunchingSku = sku.skuId,
                errorNote = null,
                statusNote = null
            )
        }

        if (!billingClient.isReady) {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        fetchAndLaunchOnPlayStore(activity, sku)
                    } else {
                        _billingState.update {
                            it.copy(
                                isLaunchingFlow = false,
                                activeLaunchingSku = null,
                                isPlayAvailable = false,
                                errorNote = "Bu cihazda veya emülatörde Google Play Faturalandırma hizmeti aktif değil. Gerçek Play Store hesabıyla Google Play'den yüklenen sürümde ${sku.titleTr} (₺${sku.monthlyPriceTry}/ay) ödeme ekranı otomatik açılır."
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _billingState.update {
                        it.copy(
                            isLaunchingFlow = false,
                            activeLaunchingSku = null,
                            errorNote = "Google Play Store bağlantısı kesildi. Lütfen tekrar dene."
                        )
                    }
                }
            })
        } else {
            fetchAndLaunchOnPlayStore(activity, sku)
        }
    }

    private fun querySubscriptionCatalog() {
        val productList = StoreSubscriptionSku.entries.map { sku ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(sku.skuId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val map = productDetailsResult.productDetailsList.associateBy { it.productId }
                cachedProductDetailsMap = map
                val updatedPrices = _billingState.value.formattedPrices.toMutableMap()
                StoreSubscriptionSku.entries.forEach { sku ->
                    val livePrice = map[sku.skuId]?.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                    if (!livePrice.isNullOrBlank()) {
                        updatedPrices[sku.skuId] = livePrice
                    }
                }

                _billingState.update {
                    it.copy(
                        isPlayAvailable = true,
                        isSkuConfigured = map.containsKey(StoreSubscriptionSku.PRO_GAMEPASS.skuId),
                        configuredSkus = map.keys,
                        formattedPrice = updatedPrices[StoreSubscriptionSku.PRO_GAMEPASS.skuId] ?: "₺119,00 / ay",
                        formattedPrices = updatedPrices
                    )
                }
            }
        }
    }

    private fun fetchAndLaunchOnPlayStore(activity: Activity, sku: StoreSubscriptionSku) {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(sku.skuId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsResult ->
            scope.launch {
                if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    _billingState.update {
                        it.copy(
                            isLaunchingFlow = false,
                            activeLaunchingSku = null,
                            errorNote = "Google Play ödeme ekranı başlatılamadı (Kod ${billingResult.responseCode}). Cihazda Google Play Store hesabı oturumu açık olmalıdır."
                        )
                    }
                    return@launch
                }

                val product = productDetailsResult.productDetailsList.firstOrNull { it.productId == sku.skuId }
                    ?: productDetailsResult.productDetailsList.firstOrNull()
                val offerToken = product?.subscriptionOfferDetails?.firstOrNull()?.offerToken

                if (product == null || offerToken.isNullOrBlank()) {
                    _billingState.update {
                        it.copy(
                            isLaunchingFlow = false,
                            activeLaunchingSku = null,
                            isPlayAvailable = true,
                            isSkuConfigured = false,
                            errorNote = "Google Play Console'da '${sku.skuId}' (₺${sku.monthlyPriceTry}/ay) abonelik ürünü henüz yayınlanmamış. Play Console Dahili Test'e yükleyip bu ürün kimliğini oluşturduğunda ödeme doğrudan Play Store hesabına aktarılır."
                        )
                    }
                    return@launch
                }

                cachedProductDetailsMap = cachedProductDetailsMap + (sku.skuId to product)
                val flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(
                        listOf(
                            BillingFlowParams.ProductDetailsParams.newBuilder()
                                .setProductDetails(product)
                                .setOfferToken(offerToken)
                                .build()
                        )
                    )
                    .build()

                if (activity.isFinishing || activity.isDestroyed) {
                    _billingState.update {
                        it.copy(isLaunchingFlow = false, activeLaunchingSku = null)
                    }
                    return@launch
                }

                val launchResult = runCatching {
                    billingClient.launchBillingFlow(activity, flowParams)
                }.getOrNull()
                if (launchResult == null || launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    val codeText = launchResult?.responseCode?.toString() ?: "EXCEPTION"
                    _billingState.update {
                        it.copy(
                            isLaunchingFlow = false,
                            activeLaunchingSku = null,
                            errorNote = "Google Play ödeme penceresi açılamadı (Kod $codeText)."
                        )
                    }
                } else {
                    _billingState.update {
                        it.copy(isLaunchingFlow = false, activeLaunchingSku = null)
                    }
                }
            }
        }
    }

    fun restoreActiveSubscriptions() {
        if (!billingClient.isReady) return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                purchases.forEach { purchase ->
                    val matchedSku = purchase.products.firstOrNull { StoreSubscriptionSku.fromSku(it) != null }
                    if (matchedSku != null && purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        acknowledgeAndNotify(purchase, matchedSku)
                    }
                }
            }
        }
    }

    private fun handlePurchaseUpdates(
        billingResult: BillingResult,
        purchases: List<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases.orEmpty().forEach { purchase ->
                    val matchedSku = purchase.products.firstOrNull { StoreSubscriptionSku.fromSku(it) != null }
                        ?: pendingRequestedSku
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> acknowledgeAndNotify(purchase, matchedSku)
                        Purchase.PurchaseState.PENDING -> {
                            _billingState.update {
                                it.copy(
                                    isLaunchingFlow = false,
                                    activeLaunchingSku = null,
                                    statusNote = "Ödemen Google Play Store'da onay bekliyor. Onaylandığında paketin otomatik aktifleşecek."
                                )
                            }
                        }
                        else -> Unit
                    }
                }
            }

            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingState.update {
                    it.copy(
                        isLaunchingFlow = false,
                        activeLaunchingSku = null,
                        statusNote = "Google Play ödeme penceresi iptal edildi."
                    )
                }
            }

            else -> {
                _billingState.update {
                    it.copy(
                        isLaunchingFlow = false,
                        activeLaunchingSku = null,
                        errorNote = "Google Play işlem hatası (Kod ${billingResult.responseCode}): ${billingResult.debugMessage}"
                    )
                }
            }
        }
    }

    private fun acknowledgeAndNotify(purchase: Purchase, skuId: String) {
        val skuTitle = StoreSubscriptionSku.fromSku(skuId)?.titleTr ?: "Abonelik"
        if (!purchase.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ackParams) { ackResult ->
                scope.launch {
                    if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                        _billingState.update {
                            it.copy(
                                isLaunchingFlow = false,
                                activeLaunchingSku = null,
                                errorNote = "Google Play ödeme onayı (acknowledge) tamamlanamadı."
                            )
                        }
                    } else {
                        _billingState.update {
                            it.copy(
                                isLaunchingFlow = false,
                                activeLaunchingSku = null,
                                statusNote = "Google Play ödemen onaylandı! $skuTitle aktif.",
                                errorNote = null
                            )
                        }
                        onVerifiedSubscription(
                            skuId,
                            purchase.purchaseToken.take(512),
                            (purchase.orderId ?: "").take(128)
                        )
                    }
                }
            }
        } else {
            _billingState.update {
                it.copy(
                    isLaunchingFlow = false,
                    activeLaunchingSku = null,
                    statusNote = "Google Play ödemen onaylandı! $skuTitle aktif.",
                    errorNote = null
                )
            }
            onVerifiedSubscription(
                skuId,
                purchase.purchaseToken.take(512),
                (purchase.orderId ?: "").take(128)
            )
        }
    }

    fun endConnection() {
        runCatching {
            if (billingClient.isReady) {
                billingClient.endConnection()
            }
        }
        scope.cancel()
    }

    companion object {
        private const val TAG = "PlayBillingManager"
        const val PRO_SUBSCRIPTION_SKU = "lingohop_pro_gamepass_monthly"
        const val PLUS_SUBSCRIPTION_SKU = "lingohop_plus_gamepass_monthly"
        const val PRIVATE_LESSONS_SKU = "lingohop_private_lessons_monthly"
    }
}
