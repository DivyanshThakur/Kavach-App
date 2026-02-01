package com.kavach.app.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.android.billingclient.api.BillingClient.BillingResponseCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object BillingManager {
  const val PRODUCT_MONTHLY = "pro_monthly"
  const val PRODUCT_YEARLY = "pro_yearly"
  const val PRODUCT_LIFETIME = "pro_lifetime"

  private val productList =
          listOf(
                  QueryProductDetailsParams.Product.newBuilder()
                          .setProductId(PRODUCT_MONTHLY)
                          .setProductType(BillingClient.ProductType.SUBS)
                          .build(),
                  QueryProductDetailsParams.Product.newBuilder()
                          .setProductId(PRODUCT_YEARLY)
                          .setProductType(BillingClient.ProductType.SUBS)
                          .build(),
                  QueryProductDetailsParams.Product.newBuilder()
                          .setProductId(PRODUCT_LIFETIME)
                          .setProductType(BillingClient.ProductType.INAPP)
                          .build()
          )

  private val _productDetails = MutableStateFlow<Map<String, ProductDetails>>(emptyMap())
  val productDetails: StateFlow<Map<String, ProductDetails>> = _productDetails.asStateFlow()

  private val _isPro = MutableStateFlow(false)
  val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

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
                  scope.launch { _productDetails.value = getMockProductDetails() }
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
    val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()

    withContext(Dispatchers.IO) {
      billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
        if (billingResult.responseCode == BillingResponseCode.OK && productDetailsList.isNotEmpty()
        ) {
          val newMap = productDetailsList.associateBy { it.productId }
          _productDetails.value = newMap
        } else {
          // Fallback if query returns empty (e.g. app not published)
          _productDetails.value = getMockProductDetails()
        }
      }
    }
  }

  // FAILSAFE MOCK for Development/Debug
  // Since we cannot create instances of ProductDetails directly (constructor is package-private),
  // we will rely on the ViewModel to handle missing data gracefully or use a wrapper.
  // However, for the purpose of valid architecture, we will simply populate the map with
  // what we have. API doesn't allow easy mocking of ProductDetails without reflection.
  // Instead, we will Handle the EMPTY state in ViewModel to show Defaults.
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
