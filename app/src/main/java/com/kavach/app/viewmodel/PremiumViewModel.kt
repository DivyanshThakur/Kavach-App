package com.kavach.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.billingclient.api.ProductDetails
import com.kavach.app.BuildConfig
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
                        // Combine flows to react when EITHER products update OR readiness changes
                        kotlinx.coroutines.flow
                                .combine(
                                        BillingManager.productDetails,
                                        BillingManager.isBillingReady
                                ) { products, isReady -> Pair(products, isReady) }
                                .collect { (products, isReady) ->
                                        if (products.isNotEmpty()) {
                                                val plans = mapProductsToPlans(products)
                                                _uiState.value = PremiumUiState.Success(plans)
                                        } else if (isReady) {
                                                // Billing is ready but no products found (e.g. no
                                                // internet or not configured in Console)
                                                // STOP LOADING and show empty state (fallback to
                                                // static content in UI)
                                                _uiState.value = PremiumUiState.Success(emptyList())
                                        } else {
                                                // Still loading/connecting...
                                                _uiState.value = PremiumUiState.Loading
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
                                features =
                                        listOf(
                                                "Basic Blocking",
                                                "5 min Delay Lock",
                                                "Manual Control"
                                        )
                        )
                )

                // Monthly
                products[BillingManager.PRODUCT_MONTHLY]?.let { product ->
                        val offer = product.subscriptionOfferDetails?.firstOrNull()
                        val phaseList = offer?.pricingPhases?.pricingPhaseList
                        // Check for Free Trial
                        val freePhase = phaseList?.find { it.priceAmountMicros == 0L }
                        val regularPhase = phaseList?.find { it.priceAmountMicros > 0L }

                        val price = regularPhase?.formattedPrice ?: "₹59"
                        val badge = if (freePhase != null) "14-DAY FREE TRIAL" else null

                        list.add(
                                PricingPlan(
                                        id = BillingManager.PRODUCT_MONTHLY,
                                        title = "Pro Monthly",
                                        price = price,
                                        period = "/ month",
                                        features =
                                                listOf(
                                                        "Strict Mode",
                                                        "Uninstall Protection",
                                                        "Reboot Block"
                                                ),
                                        badge = badge
                                )
                        )
                }

                // Yearly
                products[BillingManager.PRODUCT_YEARLY]?.let { product ->
                        val offer = product.subscriptionOfferDetails?.firstOrNull()
                        val phaseList = offer?.pricingPhases?.pricingPhaseList
                        // Check for Free Trial
                        val freePhase = phaseList?.find { it.priceAmountMicros == 0L }
                        val regularPhase = phaseList?.find { it.priceAmountMicros > 0L }

                        val price = regularPhase?.formattedPrice ?: "₹399"
                        // prioritize "Best Value" over free trial badge for yearly if we want, or
                        // combine them
                        val badge = if (freePhase != null) "14-DAY FREE TRIAL" else "BEST VALUE"

                        list.add(
                                PricingPlan(
                                        id = BillingManager.PRODUCT_YEARLY,
                                        title = "Pro Yearly",
                                        price = price,
                                        period = "/ year",
                                        subtitle = "Save 44%", // Dynamic calc would be better but
                                        // simple math for now
                                        features =
                                                listOf(
                                                        "All Pro Features",
                                                        "Cognitive Lock",
                                                        "Shorts Blocking"
                                                ),
                                        isHighlighted = true,
                                        badge = badge
                                )
                        )
                }

                // Lifetime
                products[BillingManager.PRODUCT_LIFETIME]?.let { product ->
                        val price = product.oneTimePurchaseOfferDetails?.formattedPrice ?: "₹999"

                        list.add(
                                PricingPlan(
                                        id = BillingManager.PRODUCT_LIFETIME,
                                        title = "Lifetime",
                                        price = price,
                                        period = "one-time",
                                        features =
                                                listOf(
                                                        "Pay Once, Own Forever",
                                                        "Early Supporter Badge"
                                                )
                                )
                        )
                }

                // Fallback for Debug Builds if (and ONLY if) the map is empty
                // This allows us to see the UI in the emulator without a real Play Store connection
                if (list.size == 1 && com.kavach.app.BuildConfig.DEBUG) {
                        list.add(
                                PricingPlan(
                                        BillingManager.PRODUCT_MONTHLY,
                                        "Pro Monthly (Debug)",
                                        "₹59",
                                        "/ month",
                                        listOf("Debug Mode", "Test Feature"),
                                        badge = "14-DAY FREE TRIAL"
                                )
                        )
                        list.add(
                                PricingPlan(
                                        BillingManager.PRODUCT_YEARLY,
                                        "Pro Yearly (Debug)",
                                        "₹399",
                                        "/ year",
                                        listOf("Debug Mode", "Test Feature"),
                                        isHighlighted = true,
                                        badge = "BEST VALUE"
                                )
                        )
                }

                return list
        }
}
