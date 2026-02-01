package com.kavach.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.billingclient.api.ProductDetails
import com.kavach.app.data.billing.BillingManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PricingPlan(
        val id: String,
        val title: String,
        val price: String,
        val period: String,
        val features: List<String>,
        val badge: String? = null,
        val isHighlighted: Boolean = false,
        val subtitle: String? = null
)

sealed class PremiumUiState {
  object Loading : PremiumUiState()
  data class Success(val plans: List<PricingPlan>) : PremiumUiState()
  data class Error(val message: String) : PremiumUiState()
}

class PremiumViewModel : ViewModel() {

  private val _uiState = MutableStateFlow<PremiumUiState>(PremiumUiState.Loading)
  val uiState: StateFlow<PremiumUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      BillingManager.productDetails.collect { products ->
        if (products.isNotEmpty()) {
          val plans = mapProductsToPlans(products)
          _uiState.value = PremiumUiState.Success(plans)
        } else {
          // In a real app we might show error or keep loading,
          // but for now we wait (BillingManager might be retrying)
          // If it takes too long, we could show a retry button.

          // Fallback for development if no products found (Optional but good for debug)
          // _uiState.value = PremiumUiState.Error("No products found")
        }
      }
    }
  }

  private fun mapProductsToPlans(products: Map<String, ProductDetails>): List<PricingPlan> {
    val list = mutableListOf<PricingPlan>()

    // Free Plan (Static)
    list.add(
            PricingPlan(
                    id = "free",
                    title = "Free",
                    price = "₹0",
                    period = "Forever",
                    features = listOf("Basic Blocking", "Default Rules", "No Login Required")
            )
    )

    // Monthly
    products["pro_monthly"]?.let { product ->
      val offer = product.subscriptionOfferDetails?.firstOrNull()
      val price = offer?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice ?: "₹59"

      list.add(
              PricingPlan(
                      id = "pro_monthly",
                      title = "Pro Monthly",
                      price = price,
                      period = "/ month",
                      features = listOf("Deep Protection", "Unlimited Rules", "Priority Support")
              )
      )
    }

    // Yearly
    products["pro_yearly"]?.let { product ->
      val offer = product.subscriptionOfferDetails?.firstOrNull()
      val price = offer?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice ?: "₹399"

      list.add(
              PricingPlan(
                      id = "pro_yearly",
                      title = "Pro Yearly",
                      price = price,
                      period = "/ year",
                      subtitle = "Best Value", // We could calculate savings dynamically here
                      features = listOf("Save 72%", "All Pro Features", "Best Value"),
                      isHighlighted = true,
                      badge = "BEST VALUE"
              )
      )
    }

    // Lifetime
    products["pro_lifetime"]?.let { product ->
      val price = product.oneTimePurchaseOfferDetails?.formattedPrice ?: "₹999"

      list.add(
              PricingPlan(
                      id = "pro_lifetime",
                      title = "Lifetime",
                      price = price,
                      period = "one-time",
                      features = listOf("Pay Once, Own Forever", "Early Supporter Badge")
              )
      )
    }

    return list
  }
}
