package dev.sayed.uns.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.consumePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import dev.sayed.uns.billing.BillingEvent
import dev.sayed.uns.billing.BillingService
import dev.sayed.uns.billing.DonationProduct
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class BillingManager(
    context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : BillingService {

    // Donation product IDs from $1 to $100 tiers
    private val productIds = listOf("donate_1", "donate_5", "donate_10", "donate_20", "donate_50", "donate_100")
    // Subscription product IDs
    private val subscriptionProductIds = listOf("uns_monthly_sub", "monthly_subscription")

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    // Prevents processing the same purchase token twice at the same time
    private val processingTokens = mutableSetOf<String>()
    private val processingLock = Mutex()
    private val connectionMutex = Mutex()

    private val _products = MutableStateFlow<List<DonationProduct>>(emptyList())
    override val products = _products.asStateFlow()

    private val _subscriptionProducts = MutableStateFlow<List<DonationProduct>>(emptyList())
    override val subscriptionProducts = _subscriptionProducts.asStateFlow()

    private val _events = MutableSharedFlow<BillingEvent>()
    override val events = _events.asSharedFlow()

    private val _isBillingConnected = MutableStateFlow(false)
    override val isBillingConnected = _isBillingConnected.asStateFlow()

    private val listener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    scope.launch { handlePurchase(purchase) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {}
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch {
                    val active = checkActiveSubscriptions()
                    if (active) {
                        _events.emit(BillingEvent.Success)
                    } else {
                        _events.emit(BillingEvent.GeneralError)
                    }
                }
            }
            else -> {
                scope.launch { _events.emit(BillingEvent.GeneralError) }
            }
        }
    }

    private val billingClient = BillingClient.newBuilder(context)
        .setListener(listener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    init {
        start()
    }

    fun start() {
        scope.launch {
            if (ensureConnected()) {
                loadProducts()
                loadSubscriptionProducts()
                processOwnedPurchases()
            }
        }
    }

    private suspend fun ensureConnected(): Boolean {
        if (billingClient.isReady) {
            _isBillingConnected.value = true
            return true
        }

        return connectionMutex.withLock {
            if (billingClient.isReady) {
                _isBillingConnected.value = true
                return@withLock true
            }

            suspendCancellableCoroutine { continuation ->
                billingClient.startConnection(object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            _isBillingConnected.value = true
                            if (continuation.isActive) continuation.resume(true)
                        } else {
                            _isBillingConnected.value = false
                            if (continuation.isActive) continuation.resume(false)
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _isBillingConnected.value = false
                        if (continuation.isActive) continuation.resume(false)
                    }
                })
            }
        }
    }

    override fun refresh() {
        scope.launch {
            if (ensureConnected()) {
                loadProducts()
                loadSubscriptionProducts()
                processOwnedPurchases()
            }
        }
    }

    private suspend fun loadProducts() {
        if (!ensureConnected()) return

        val productList = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(params)
        }
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val detailsList = result.productDetailsList.orEmpty()
            detailsList.forEach { details ->
                productDetailsMap[details.productId] = details
            }

            _products.value = detailsList.map { details ->
                val offer = details.oneTimePurchaseOfferDetails
                DonationProduct(
                    id = details.productId,
                    title = details.title,
                    description = details.description,
                    price = offer?.formattedPrice ?: "",
                    priceAmountMicros = offer?.priceAmountMicros ?: 0L,
                    rawProduct = details
                )
            }.sortedBy { it.priceAmountMicros }
        }
    }

    private suspend fun loadSubscriptionProducts() {
        if (!ensureConnected()) return

        val productList = subscriptionProductIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(params)
        }
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val detailsList = result.productDetailsList.orEmpty()
            detailsList.forEach { details ->
                productDetailsMap[details.productId] = details
            }

            _subscriptionProducts.value = detailsList.map { details ->
                val subOffer = details.subscriptionOfferDetails?.firstOrNull()
                val pricingPhase = subOffer?.pricingPhases?.pricingPhaseList?.firstOrNull()
                DonationProduct(
                    id = details.productId,
                    title = details.title,
                    description = details.description,
                    price = pricingPhase?.formattedPrice ?: "$2.99",
                    priceAmountMicros = pricingPhase?.priceAmountMicros ?: 2990000L,
                    rawProduct = details
                )
            }
        }
    }

    override fun donate(
        activity: Any,
        productId: String,
        quantity: Int
    ) {
        val activityInstance = activity as? Activity ?: run {
            scope.launch { _events.emit(BillingEvent.GeneralError) }
            return
        }

        scope.launch {
            if (!ensureConnected()) {
                _events.emit(BillingEvent.GeneralError)
                return@launch
            }

            var productDetails = productDetailsMap[productId]

            if (productDetails == null) {
                val productList = listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
                val params = QueryProductDetailsParams.newBuilder()
                    .setProductList(productList)
                    .build()

                val result = withContext(Dispatchers.IO) {
                    billingClient.queryProductDetails(params)
                }

                if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val detailsList = result.productDetailsList.orEmpty()
                    detailsList.forEach { details ->
                        productDetailsMap[details.productId] = details
                    }
                    productDetails = productDetailsMap[productId]
                }
            }

            if (productDetails != null) {
                val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)

                val offerToken = productDetails.oneTimePurchaseOfferDetails?.offerToken
                if (!offerToken.isNullOrEmpty()) {
                    productDetailsParamsBuilder.setOfferToken(offerToken)
                }

                val billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
                    .build()

                val flowResult = withContext(Dispatchers.Main) {
                    billingClient.launchBillingFlow(activityInstance, billingFlowParams)
                }

                if (flowResult.responseCode != BillingClient.BillingResponseCode.OK &&
                    flowResult.responseCode != BillingClient.BillingResponseCode.USER_CANCELED
                ) {
                    _events.emit(BillingEvent.GeneralError)
                }
            } else {
                _events.emit(BillingEvent.GeneralError)
            }
        }
    }

    override fun subscribe(activity: Any, productId: String) {
        val activityInstance = activity as? Activity ?: run {
            scope.launch { _events.emit(BillingEvent.GeneralError) }
            return
        }

        scope.launch {
            if (!ensureConnected()) {
                _events.emit(BillingEvent.GeneralError)
                return@launch
            }

            val targetId = if (productId.isBlank()) "uns_monthly_sub" else productId
            var productDetails = productDetailsMap[targetId]
                ?: productDetailsMap["uns_monthly_sub"]
                ?: productDetailsMap["monthly_subscription"]

            if (productDetails == null) {
                val productList = subscriptionProductIds.map { id ->
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                }
                val params = QueryProductDetailsParams.newBuilder()
                    .setProductList(productList)
                    .build()

                val result = withContext(Dispatchers.IO) {
                    billingClient.queryProductDetails(params)
                }

                if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val detailsList = result.productDetailsList.orEmpty()
                    detailsList.forEach { details ->
                        productDetailsMap[details.productId] = details
                    }
                    productDetails = productDetailsMap[targetId] ?: detailsList.firstOrNull()
                }
            }

            if (productDetails != null) {
                val offerDetails = productDetails.subscriptionOfferDetails?.firstOrNull()
                val offerToken = offerDetails?.offerToken.orEmpty()

                val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)

                if (offerToken.isNotEmpty()) {
                    productDetailsParamsBuilder.setOfferToken(offerToken)
                }

                val billingFlowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
                    .build()

                val flowResult = withContext(Dispatchers.Main) {
                    billingClient.launchBillingFlow(activityInstance, billingFlowParams)
                }

                if (flowResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    if (flowResult.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                        val active = checkActiveSubscriptions()
                        if (active) {
                            _events.emit(BillingEvent.Success)
                        } else {
                            _events.emit(BillingEvent.GeneralError)
                        }
                    } else if (flowResult.responseCode != BillingClient.BillingResponseCode.USER_CANCELED) {
                        _events.emit(BillingEvent.GeneralError)
                    }
                }
            } else {
                _events.emit(BillingEvent.GeneralError)
            }
        }
    }

    override suspend fun checkActiveSubscriptions(): Boolean {
        if (!ensureConnected()) return false

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(params)
        }

        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val activeSub = result.purchasesList.any { purchase ->
                purchase.purchaseState == Purchase.PurchaseState.PURCHASED
            }
            return activeSub
        }
        return false
    }

    private suspend fun processOwnedPurchases() {
        if (!ensureConnected()) return

        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val inAppResult = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(inAppParams)
        }
        if (inAppResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            inAppResult.purchasesList.forEach { purchase ->
                handlePurchase(purchase)
            }
        }

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        val subsResult = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(subsParams)
        }
        if (subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            subsResult.purchasesList.forEach { purchase ->
                handlePurchase(purchase)
            }
        }
    }

    private suspend fun handlePurchase(purchase: Purchase) {
        val token = purchase.purchaseToken

        // Skip if this purchase is already being processed
        val shouldProcess = processingLock.withLock { processingTokens.add(token) }
        if (!shouldProcess) return

        try {
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    val productsList = purchase.products
                    val isSubscription = productsList.any { subscriptionProductIds.contains(it) }

                    if (isSubscription) {
                        if (!purchase.isAcknowledged) {
                            val acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                                .setPurchaseToken(token)
                                .build()
                            withContext(Dispatchers.IO) {
                                billingClient.acknowledgePurchase(acknowledgeParams)
                            }
                        }
                        _events.emit(BillingEvent.Success)
                    } else {
                        val consumeParams = ConsumeParams.newBuilder()
                            .setPurchaseToken(token)
                            .build()

                        val consumeResult = withContext(Dispatchers.IO) {
                            billingClient.consumePurchase(consumeParams)
                        }
                        if (consumeResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _events.emit(BillingEvent.Success)
                        } else {
                            _events.emit(BillingEvent.ProcessingError)
                        }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    _events.emit(BillingEvent.Pending)
                }
                else -> {}
            }
        } finally {
            processingLock.withLock { processingTokens.remove(token) }
        }
    }
}
