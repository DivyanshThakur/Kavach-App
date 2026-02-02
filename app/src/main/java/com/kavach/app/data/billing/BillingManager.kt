package com.kavach.app.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.android.billingclient.api.BillingClient.BillingResponseCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object BillingManager {
  const val PRODUCT_MONTHLY = "kavach_pro_monthly"
  const val PRODUCT_YEARLY = "kavach_pro_yearly"
  const val PRODUCT_LIFETIME = "kavach_pro_lifetime"

  private val subsProductList =
          listOf(
                  QueryProductDetailsParams.Product.newBuilder()
                          .setProductId(PRODUCT_MONTHLY)
                          .setProductType(BillingClient.ProductType.SUBS)
                          .build(),
                  QueryProductDetailsParams.Product.newBuilder()
                          .setProductId(PRODUCT_YEARLY)
                          .setProductType(BillingClient.ProductType.SUBS)
                          .build()
          )

  private val inAppProductList =
          listOf(
                  QueryProductDetailsParams.Product.newBuilder()
                          .setProductId(PRODUCT_LIFETIME)
                          .setProductType(BillingClient.ProductType.INAPP)
                          .build()
          )

  private val productList = subsProductList + inAppProductList

  private val _productDetails = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())
  val productDetails: StateFlow<Map<String, ProductDetails>> = _productDetails.asStateFlow()

  private val _isPro = MutableStateFlow(false)
  val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

  private val _isBillingReady = MutableStateFlow(false)
  val isBillingReady: StateFlow<Boolean> = _isBillingReady.asStateFlow()

  private lateinit var billingClient: BillingClient

  fun initialize(context: Context, scope: CoroutineScope) {
    billingClient =
            BillingClient.newBuilder(context)
                    .setListener(purchasesUpdatedListener)
                    .enablePendingPurchases()
                    .build()

    startConnection(scope)
  }

  private fun startConnection(scope: CoroutineScope) {
    billingClient.startConnection(
            object : BillingClientStateListener {
              override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingResponseCode.OK) {
                  scope.launch {
                    queryProductDetails()
                    queryPurchases()
                  }
                } else {
                  // Fallback for debug/development if connection fails
                  scope.launch {
                    _productDetails.value = getMockProductDetails()
                    _isBillingReady.value = true
                  }
                }
              }

              override fun onBillingServiceDisconnected() {
                // Retry logic or Fallback
                // For now, let's just ensure we don't crash and maybe retry later
              }
            }
    )
  }

  private suspend fun queryProductDetails() {
    withContext(Dispatchers.IO) {
      // Query Subscriptions
      if (subsProductList.isNotEmpty()) {
        val params = QueryProductDetailsParams.newBuilder().setProductList(subsProductList).build()
        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
          if (billingResult.responseCode == BillingResponseCode.OK) {
            _productDetails.update { current ->
              current + productDetailsList.associateBy { it.productId }
            }
          }
        }
      }

      // Query One-Time Purchases (Lifetime)
      if (inAppProductList.isNotEmpty()) {
        val params = QueryProductDetailsParams.newBuilder().setProductList(inAppProductList).build()
        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
          if (billingResult.responseCode == BillingResponseCode.OK) {
            _productDetails.update { current ->
              current + productDetailsList.associateBy { it.productId }
            }
          }
        }
      }
      // Give a small moment for async queries to likely return before marking ready,
      // though typically we should count callbacks. for simplicity we just mark ready
      // after launching the requests or we can use a small delay or check both logic.
      // Since queryProductDetailsAsync is async and the callback is where we receive data,
      // setting ready immediately here might be too fast if we want data to pop in.
      // However, we want to AVOID indefinite loading.
      // Let's add a small delay to allow callbacks to fire naturally, then forcing ready.
        delay(1000)
      _isBillingReady.value = true
    }
  }

  // FAILSAFE MOCK for Development/Debug
  // We can't easily mock ProductDetails, but we can rely on PremiumViewModel's debug fallback
  // if this map remains empty.
  private fun getMockProductDetails(): Map<String, ProductDetails> {
    return emptyMap()
  }

  fun launchBillingFlow(activity: Activity, productId: String) {
    val productDetails = _productDetails.value[productId] ?: return

    val productDetailsParamsList =
            listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails)
                            .apply {
                              if (productDetails.productType == BillingClient.ProductType.SUBS) {
                                setOfferToken(
                                        productDetails.subscriptionOfferDetails?.firstOrNull()
                                                ?.offerToken
                                                ?: ""
                                )
                              }
                            }
                            .build()
            )

    val billingFlowParams =
            BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(productDetailsParamsList)
                    .build()

    billingClient.launchBillingFlow(activity, billingFlowParams)
  }

  private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
    if (billingResult.responseCode == BillingResponseCode.OK && purchases != null) {
      for (purchase in purchases) {
        handlePurchase(purchase)
      }
    }
  }

  private fun handlePurchase(purchase: Purchase) {
    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
      if (!purchase.isAcknowledged) {
        val acknowledgePurchaseParams =
                AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()

        billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
          if (billingResult.responseCode == BillingResponseCode.OK) {
            _isPro.value = true
          }
        }
      } else {
        _isPro.value = true
      }
    }
  }

  private suspend fun queryPurchases() {
    val params =
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()

    billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
      if (billingResult.responseCode == BillingResponseCode.OK) {
        for (purchase in purchases) {
          if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            _isPro.value = true
            return@queryPurchasesAsync
          }
        }
      }
    }

    val inAppParams =
            QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()

    billingClient.queryPurchasesAsync(inAppParams) { billingResult, purchases ->
      if (billingResult.responseCode == BillingResponseCode.OK) {
        for (purchase in purchases) {
          if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            _isPro.value = true
            return@queryPurchasesAsync
          }
        }
      }
    }
  }
}
