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
import dev.sayed.uns.billing.SubscriptionCheckResult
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
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

class BillingManager(
    context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : BillingService {

    // Donation product IDs from $1 to $100 tiers
    private val productIds = listOf("donate_1", "donate_5", "donate_10", "donate_20", "donate_50", "donate_100")

    // Active monthly subscription product ID configured in Google Play Console
    private val subscriptionProductIds = listOf("uns_monthly_sub")

    private val productDetailsMap = ConcurrentHashMap<String, ProductDetails>()

    // Tracks which purchase flow was launched last so listener callbacks route errors/cancellations accurately
    @Volatile
    private var lastFlowType: FlowType? = null

    private enum class FlowType { DONATION, SUBSCRIPTION }

    // Prevents processing the same purchase token twice at the same time
    private val processingTokens = mutableSetOf<String>()
    private val processingLock = Mutex()
    private val connectionMutex = Mutex()

    private val _products = MutableStateFlow<List<DonationProduct>>(emptyList())
    override val products = _products.asStateFlow()

    private val _subscriptionProducts = MutableStateFlow<List<DonationProduct>>(emptyList())
    override val subscriptionProducts = _subscriptionProducts.asStateFlow()

    private val _donationEvents = MutableSharedFlow<BillingEvent>(extraBufferCapacity = 4)
    override val donationEvents = _donationEvents.asSharedFlow()

    private val _subscriptionEvents = MutableSharedFlow<BillingEvent>(extraBufferCapacity = 4)
    override val subscriptionEvents = _subscriptionEvents.asSharedFlow()

    private val _isBillingConnected = MutableStateFlow(false)
    override val isBillingConnected = _isBillingConnected.asStateFlow()

    override val isPlatformSupported: Boolean = true

    private val listener = PurchasesUpdatedListener { result, purchases ->
        val flowType = lastFlowType
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    scope.launch { handlePurchase(purchase, emitSuccessEvent = true) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                scope.launch { emitForFlow(flowType, BillingEvent.UserCancelled) }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch {
                    if (flowType == FlowType.SUBSCRIPTION) {
                        when (val active = checkActiveSubscriptions()) {
                            is SubscriptionCheckResult.Active -> _subscriptionEvents.emit(
                                BillingEvent.Success(
                                    productId = active.productId,
                                    purchaseToken = active.purchaseToken
                                )
                            )
                            SubscriptionCheckResult.Inactive,
                            SubscriptionCheckResult.Error -> _subscriptionEvents.emit(BillingEvent.GeneralError)
                        }
                    } else {
                        emitForFlow(flowType, BillingEvent.GeneralError)
                    }
                }
            }
            else -> {
                scope.launch { emitForFlow(flowType, BillingEvent.GeneralError) }
            }
        }
    }

    private suspend fun emitForFlow(flowType: FlowType?, event: BillingEvent) {
        when (flowType) {
            FlowType.SUBSCRIPTION -> _subscriptionEvents.emit(event)
            FlowType.DONATION -> _donationEvents.emit(event)
            null -> Unit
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
                    price = offer?.formattedPrice.orEmpty(),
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

            val orderedDetails = subscriptionProductIds.mapNotNull { id ->
                detailsList.find { it.productId == id }
            }

            _subscriptionProducts.value = orderedDetails.map { details ->
                val subOffer = selectPreferredOffer(details)
                // Use the last pricing phase (base recurring price) instead of a potential free trial phase
                val recurringPhase = subOffer?.pricingPhases?.pricingPhaseList?.lastOrNull()
                DonationProduct(
                    id = details.productId,
                    title = details.title,
                    description = details.description,
                    price = recurringPhase?.formattedPrice.orEmpty(),
                    priceAmountMicros = recurringPhase?.priceAmountMicros ?: 0L,
                    rawProduct = details
                )
            }
        }
    }

    private fun selectPreferredOffer(details: ProductDetails): ProductDetails.SubscriptionOfferDetails? {
        val offers = details.subscriptionOfferDetails.orEmpty()
        if (offers.isEmpty()) return null
        // Prefer standard base plan offer (offerId == null) or fall back to first available offer
        return offers.firstOrNull { it.offerId == null } ?: offers.firstOrNull()
    }

    private fun hashAccountId(accountId: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(accountId.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(64)
    }

    override fun donate(
        activity: Any,
        productId: String,
        quantity: Int
    ) {
        val activityInstance = activity as? Activity ?: run {
            scope.launch { _donationEvents.emit(BillingEvent.GeneralError) }
            return
        }

        scope.launch {
            if (!ensureConnected()) {
                _donationEvents.emit(BillingEvent.GeneralError)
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

                lastFlowType = FlowType.DONATION
                val flowResult = withContext(Dispatchers.Main) {
                    billingClient.launchBillingFlow(activityInstance, billingFlowParams)
                }

                if (flowResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
                    _donationEvents.emit(BillingEvent.UserCancelled)
                } else if (flowResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    _donationEvents.emit(BillingEvent.GeneralError)
                }
            } else {
                _donationEvents.emit(BillingEvent.GeneralError)
            }
        }
    }

    override fun subscribe(activity: Any, productId: String, accountId: String?) {
        val activityInstance = activity as? Activity ?: run {
            scope.launch { _subscriptionEvents.emit(BillingEvent.GeneralError) }
            return
        }

        scope.launch {
            if (!ensureConnected()) {
                _subscriptionEvents.emit(BillingEvent.GeneralError)
                return@launch
            }

            val targetId = productId.ifBlank { subscriptionProductIds.first() }
            var productDetails = productDetailsMap[targetId]
                ?: subscriptionProductIds.firstNotNullOfOrNull { productDetailsMap[it] }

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
                    productDetails = productDetailsMap[targetId]
                        ?: subscriptionProductIds.firstNotNullOfOrNull { productDetailsMap[it] }
                }
            }

            if (productDetails != null) {
                val offerDetails = selectPreferredOffer(productDetails)
                val offerToken = offerDetails?.offerToken.orEmpty()
                if (offerToken.isEmpty()) {
                    _subscriptionEvents.emit(BillingEvent.GeneralError)
                    return@launch
                }

                val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)
                    .setOfferToken(offerToken)

                val billingFlowParamsBuilder = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))

                if (!accountId.isNullOrBlank()) {
                    billingFlowParamsBuilder.setObfuscatedAccountId(hashAccountId(accountId))
                }

                lastFlowType = FlowType.SUBSCRIPTION
                val flowResult = withContext(Dispatchers.Main) {
                    billingClient.launchBillingFlow(activityInstance, billingFlowParamsBuilder.build())
                }

                when (flowResult.responseCode) {
                    BillingClient.BillingResponseCode.OK -> Unit
                    BillingClient.BillingResponseCode.USER_CANCELED -> {
                        _subscriptionEvents.emit(BillingEvent.UserCancelled)
                    }
                    BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                        when (val active = checkActiveSubscriptions()) {
                            is SubscriptionCheckResult.Active -> _subscriptionEvents.emit(
                                BillingEvent.Success(
                                    productId = active.productId,
                                    purchaseToken = active.purchaseToken
                                )
                            )
                            SubscriptionCheckResult.Inactive,
                            SubscriptionCheckResult.Error -> _subscriptionEvents.emit(BillingEvent.GeneralError)
                        }
                    }
                    else -> {
                        _subscriptionEvents.emit(BillingEvent.GeneralError)
                    }
                }
            } else {
                _subscriptionEvents.emit(BillingEvent.GeneralError)
            }
        }
    }

    override suspend fun checkActiveSubscriptions(): SubscriptionCheckResult {
        if (!ensureConnected()) return SubscriptionCheckResult.Error

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(params)
        }

        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            return SubscriptionCheckResult.Error
        }

        val matchingPurchases = result.purchasesList.filter { purchase ->
            purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                purchase.products.any { it in subscriptionProductIds }
        }

        // Ensure any unacknowledged active subscription gets acknowledged promptly
        matchingPurchases.filter { !it.isAcknowledged }.forEach { purchase ->
            handlePurchase(purchase, emitSuccessEvent = false)
        }

        val activePurchase = matchingPurchases.firstOrNull()
        return if (activePurchase != null) {
            SubscriptionCheckResult.Active(
                productId = activePurchase.products.firstOrNull { it in subscriptionProductIds },
                purchaseToken = activePurchase.purchaseToken
            )
        } else {
            SubscriptionCheckResult.Inactive
        }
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
                handlePurchase(purchase, emitSuccessEvent = false)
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
                handlePurchase(purchase, emitSuccessEvent = false)
            }
        }
    }

    private suspend fun handlePurchase(purchase: Purchase, emitSuccessEvent: Boolean) {
        val token = purchase.purchaseToken

        // Skip if this purchase is already being processed
        val shouldProcess = processingLock.withLock { processingTokens.add(token) }
        if (!shouldProcess) return

        val isSubscription = purchase.products.any { it in subscriptionProductIds }
        val targetEvents = if (isSubscription) _subscriptionEvents else _donationEvents

        try {
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    if (isSubscription) {
                        var acknowledged = purchase.isAcknowledged
                        if (!acknowledged) {
                            val acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                                .setPurchaseToken(token)
                                .build()
                            val ackResult = withContext(Dispatchers.IO) {
                                billingClient.acknowledgePurchase(acknowledgeParams)
                            }
                            acknowledged = ackResult.responseCode == BillingClient.BillingResponseCode.OK
                        }
                        if (acknowledged) {
                            if (emitSuccessEvent) {
                                targetEvents.emit(
                                    BillingEvent.Success(
                                        productId = purchase.products.firstOrNull { it in subscriptionProductIds },
                                        purchaseToken = token
                                    )
                                )
                            }
                        } else if (emitSuccessEvent) {
                            targetEvents.emit(BillingEvent.ProcessingError)
                        }
                    } else {
                        val consumeParams = ConsumeParams.newBuilder()
                            .setPurchaseToken(token)
                            .build()

                        val consumeResult = withContext(Dispatchers.IO) {
                            billingClient.consumePurchase(consumeParams)
                        }
                        if (consumeResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            if (emitSuccessEvent) {
                                targetEvents.emit(
                                    BillingEvent.Success(
                                        productId = purchase.products.firstOrNull(),
                                        purchaseToken = token
                                    )
                                )
                            }
                        } else if (emitSuccessEvent) {
                            targetEvents.emit(BillingEvent.ProcessingError)
                        }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    if (emitSuccessEvent) {
                        targetEvents.emit(BillingEvent.Pending)
                    }
                }
                else -> Unit
            }
        } finally {
            processingLock.withLock { processingTokens.remove(token) }
        }
    }
}
