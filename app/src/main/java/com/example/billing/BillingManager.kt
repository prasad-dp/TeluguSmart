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
import com.example.BuildConfig
import com.example.ads.AdManager
import com.example.ads.AdPlacements
import com.example.data.KeyboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages the One-Time Ad-Free Lifetime Pass via Google Play Billing (BillingClient v7+).
 * Also gracefully handles pre-Play-Store-launch builds and purchase restoration.
 */
class BillingManager(
    private val context: Context,
    private val repository: KeyboardRepository
) : PurchasesUpdatedListener {

    companion object {
        private const val TAG = "TeluguSmartBilling"
    }

    private val _formattedPrice = MutableStateFlow(AdPlacements.DEFAULT_PRICE_DISPLAY)
    val formattedPrice: StateFlow<String> = _formattedPrice.asStateFlow()

    private val _billingMessage = MutableStateFlow<String?>(null)
    val billingMessage: StateFlow<String?> = _billingMessage.asStateFlow()

    private var productDetails: ProductDetails? = null
    private var isConnected = false

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    fun startConnection() {
        if (isConnected) {
            queryExistingPurchases()
            return
        }
        try {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        isConnected = true
                        queryProductDetails()
                        queryExistingPurchases()
                    } else {
                        Log.d(TAG, "Billing setup returned: ${billingResult.debugMessage}")
                    }
                }

                override fun onBillingServiceDisconnected() {
                    isConnected = false
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "Billing connection error: ${e.message}")
        }
    }

    private fun queryProductDetails() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(AdPlacements.PRODUCT_ID_AD_FREE_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            val productDetailsList = queryProductDetailsResult.productDetailsList
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && productDetailsList.isNotEmpty()) {
                val details = productDetailsList.first()
                productDetails = details
                details.oneTimePurchaseOfferDetails?.formattedPrice?.let { price ->
                    _formattedPrice.value = price
                }
            }
        }
    }

    fun queryExistingPurchases(onResult: ((Boolean) -> Unit)? = null) {
        if (!isConnected) {
            onResult?.invoke(repository.isAdFree.value)
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(params) { billingResult, purchasesList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                var owned = false
                for (purchase in purchasesList) {
                    if (purchase.products.contains(AdPlacements.PRODUCT_ID_AD_FREE_LIFETIME) &&
                        purchase.purchaseState == Purchase.PurchaseState.PURCHASED
                    ) {
                        owned = true
                        acknowledgeIfNeeded(purchase)
                    }
                }
                if (owned) {
                    repository.setAdFreePurchased(true)
                    AdManager.updateAdFreeState(context, true)
                }
                onResult?.invoke(owned || repository.isAdFree.value)
            } else {
                onResult?.invoke(repository.isAdFree.value)
            }
        }
    }

    fun launchAdFreePurchase(activity: Activity, onPreLaunchFallback: () -> Unit = {}) {
        val details = productDetails
        if (isConnected && details != null) {
            val productDetailsParamsList = listOf(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(details)
                    .build()
            )
            val billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList)
                .build()
            billingClient.launchBillingFlow(activity, billingFlowParams)
        } else if (BuildConfig.DEBUG) {
            // In debug / pre-Play-Store testing, allow instant simulation of the One-Time Ad-Free Pass
            repository.setAdFreePurchased(true)
            AdManager.updateAdFreeState(context, true)
            _billingMessage.value = "Ad-Free Lifetime Pass activated (Debug Preview)!"
        } else {
            _billingMessage.value = "Play Store billing will activate once published on Google Play."
            onPreLaunchFallback()
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    if (purchase.products.contains(AdPlacements.PRODUCT_ID_AD_FREE_LIFETIME) &&
                        purchase.purchaseState == Purchase.PurchaseState.PURCHASED
                    ) {
                        acknowledgeIfNeeded(purchase)
                        repository.setAdFreePurchased(true)
                        AdManager.updateAdFreeState(context, true)
                        _billingMessage.value = "Thank you! Ad-Free Lifetime Pass unlocked."
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingMessage.value = "Purchase cancelled."
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                repository.setAdFreePurchased(true)
                AdManager.updateAdFreeState(context, true)
                _billingMessage.value = "Ad-Free Lifetime Pass restored!"
            }
            else -> {
                _billingMessage.value = "Billing unavailable (${billingResult.debugMessage})."
            }
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (!purchase.isAcknowledged) {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(params) { result ->
                Log.d(TAG, "Acknowledge result: ${result.responseCode}")
            }
        }
    }

    fun clearMessage() {
        _billingMessage.value = null
    }

    fun endConnection() {
        try {
            billingClient.endConnection()
        } catch (_: Exception) {
        }
        isConnected = false
    }
}
