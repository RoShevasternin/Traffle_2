package com.quenloria615.beton.util

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import kotlinx.coroutines.*

class BillingManager(private val context: Context) {

    // Колбек в LibGDX після успішної покупки
    var onCoinsGranted: (coins: Int) -> Unit = {}

    private var billingClient: BillingClient? = null
    private val coroutine = CoroutineScope(Dispatchers.Main)
    private val cachedProducts = mutableListOf<ProductDetails>()

    // ------------------------------------------------------------------------
    // Продукти — ID мають точно збігатись з Google Play Console
    // ------------------------------------------------------------------------
    enum class Product(val id: String, val coins: Int) {
        COINS_1K ("1000coins",  1_000),
        COINS_5K ("5000coins",  5_000),
        COINS_1M ("1000000coins",  1_000_000),
    }

    // ------------------------------------------------------------------------
    // Init
    // ------------------------------------------------------------------------

    fun initialize() {
        billingClient = BillingClient.newBuilder(context)
            .setListener { billingResult, purchases ->
                handlePurchases(billingResult, purchases)
            }
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .enableAutoServiceReconnection()
            .build()

        connect()
    }

    private fun connect() {
        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    coroutine.launch {
                        loadProducts()
                        restorePurchases()
                    }
                } else {
                    log("Billing setup failed: ${result.debugMessage}")
                }
            }

            override fun onBillingServiceDisconnected() {
                // enableAutoServiceReconnection() сам перепідключить
            }
        })
    }

    // ------------------------------------------------------------------------
    // Завантаження продуктів з Google Play
    // ------------------------------------------------------------------------

    private suspend fun loadProducts() {
        val productList = Product.entries.map { product ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(product.id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient?.queryProductDetails(params)
        } ?: return

        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            cachedProducts.clear()
            result.productDetailsList?.let { cachedProducts.addAll(it) }
            log("Products loaded: ${cachedProducts.map { it.productId }}")
        } else {
            log("Failed to load products: ${result.billingResult.debugMessage}")
        }
    }

    // ------------------------------------------------------------------------
    // Купівля
    // ------------------------------------------------------------------------

    fun purchase(activity: Activity, product: Product) {
        val productDetails = cachedProducts.find { it.productId == product.id }

        if (productDetails == null) {
            log("Product ${product.id} not found in cache — reloading...")
            coroutine.launch { loadProducts() }
            return
        }

        val offerToken = productDetails.oneTimePurchaseOfferDetailsList
            ?.firstOrNull()
            ?.offerToken

        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .apply { offerToken?.let { setOfferToken(it) } }
            .build()

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        val result = billingClient?.launchBillingFlow(activity, billingFlowParams)
        if (result?.responseCode != BillingClient.BillingResponseCode.OK) {
            log("launchBillingFlow failed: ${result?.debugMessage}")
        }
    }

    // ------------------------------------------------------------------------
    // Обробка покупки
    // ------------------------------------------------------------------------

    private fun handlePurchases(result: BillingResult, purchases: List<Purchase>?) {
        if (result.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) return

        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            log("Purchase error: ${result.debugMessage}")
            return
        }

        purchases?.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                coroutine.launch { consumeAndGrant(purchase) }
            }
        }
    }

    // Consumable — consume щоб можна було купити знову
    private suspend fun consumeAndGrant(purchase: Purchase) {
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient?.consumePurchase(params)
        }

        if (result?.billingResult?.responseCode == BillingClient.BillingResponseCode.OK) {
            // Нараховуємо монети за кожен куплений продукт
            purchase.products.forEach { productId ->
                val coins = Product.entries.find { it.id == productId }?.coins ?: 0
                if (coins > 0) {
                    log("Purchase success: $productId → +$coins coins")
                    onCoinsGranted(coins)
                }
            }
        } else {
            log("Consume failed: ${result?.billingResult?.debugMessage}")
        }
    }

    // ------------------------------------------------------------------------
    // Відновлення незавершених покупок
    // ------------------------------------------------------------------------

    private suspend fun restorePurchases() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient?.queryPurchasesAsync(params)
        } ?: return

        result.purchasesList.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                coroutine.launch { consumeAndGrant(purchase) }
            }
        }
    }

    // ------------------------------------------------------------------------
    // Cleanup
    // ------------------------------------------------------------------------

    fun destroy() {
        coroutine.cancel()
        billingClient?.endConnection()
        billingClient = null
    }
}