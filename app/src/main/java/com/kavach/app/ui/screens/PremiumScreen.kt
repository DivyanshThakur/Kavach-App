package com.kavach.app.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kavach.app.data.billing.BillingManager
import com.kavach.app.ui.theme.KavachBackgroundGradient
import com.kavach.app.ui.theme.KavachPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
        onBack: () -> Unit,
        viewModel: com.kavach.app.viewmodel.PremiumViewModel =
                androidx.lifecycle.viewmodel.compose.viewModel()
) {
        val context = LocalContext.current
        val scrollState = rememberScrollState()
        val uiState by viewModel.uiState.collectAsState()

        BackHandler(onBack = onBack)

        Scaffold(
                topBar = {
                        TopAppBar(
                                title = {
                                        Text(
                                                "Kavach Premium",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                        )
                                },
                                navigationIcon = {
                                        IconButton(onClick = onBack) {
                                                Icon(
                                                        imageVector =
                                                                Icons.AutoMirrored.Filled.ArrowBack,
                                                        contentDescription = "Back",
                                                        tint = Color.White
                                                )
                                        }
                                },
                                colors =
                                        TopAppBarDefaults.topAppBarColors(
                                                containerColor = Color.Transparent
                                        )
                        )
                },
                containerColor = Color.Transparent
        ) { padding ->
                Box(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(brush = KavachBackgroundGradient)
                                        .padding(padding)
                ) {
                        if (uiState is com.kavach.app.viewmodel.PremiumUiState.Loading) {
                                Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator(color = Color.White) }
                        } else {
                                val plans =
                                        (uiState as?
                                                        com.kavach.app.viewmodel.PremiumUiState.Success)
                                                ?.plans
                                                ?: emptyList()

                                Column(
                                        modifier =
                                                Modifier.fillMaxSize()
                                                        .verticalScroll(scrollState)
                                                        .padding(24.dp),
                                        verticalArrangement = Arrangement.spacedBy(24.dp)
                                ) {
                                        // Header / Value Prop
                                        Text(
                                                text = "Unlock Your Focus Potential",
                                                style =
                                                        MaterialTheme.typography.headlineMedium
                                                                .copy(
                                                                        fontWeight =
                                                                                FontWeight
                                                                                        .ExtraBold,
                                                                        color = Color.White
                                                                ),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                        )

                                        // Benefits Section
                                        BenefitsSection()

                                        Spacer(modifier = Modifier.height(8.dp))

                                        if (plans.isEmpty()) {
                                                // Should rare happen with fallback, but good to
                                                // have
                                                Text(
                                                        "Unable to load plans. Please check your connection.",
                                                        color = Color.White
                                                )
                                        } else {
                                                // Pricing Grid
                                                Text(
                                                        text = "Choose Your Plan",
                                                        style =
                                                                MaterialTheme.typography.titleLarge
                                                                        .copy(
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .Bold,
                                                                                color = Color.White
                                                                        ),
                                                        modifier =
                                                                Modifier.padding(
                                                                        start = 4.dp,
                                                                        bottom = 8.dp
                                                                )
                                                )

                                                plans.forEach { plan ->
                                                        PricingCard(
                                                                title = plan.title,
                                                                price = plan.price,
                                                                period = plan.period,
                                                                subtitle = plan.subtitle,
                                                                features = plan.features,
                                                                isHighlighted = plan.isHighlighted,
                                                                badgeText = plan.badge,
                                                                isCurrent =
                                                                        plan.id ==
                                                                                "free", // Logic can
                                                                // be
                                                                // improved
                                                                // to check
                                                                // actual
                                                                // subscription
                                                                onClick = {
                                                                        if (plan.id != "free") {
                                                                                BillingManager
                                                                                        .launchBillingFlow(
                                                                                                context as
                                                                                                        Activity,
                                                                                                plan.id
                                                                                        )
                                                                        }
                                                                }
                                                        )
                                                }
                                        }

                                        Spacer(modifier = Modifier.height(32.dp))

                                        Text(
                                                text =
                                                        "Recurring billing, cancel anytime in Play Store.",
                                                style =
                                                        MaterialTheme.typography.bodySmall.copy(
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.5f
                                                                        )
                                                        ),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                        )
                                }
                        }
                }
        }
}

@Composable
fun BenefitsSection() {
        Column(
                modifier =
                        Modifier.fillMaxWidth()
                                .background(
                                        Color.White.copy(alpha = 0.05f),
                                        RoundedCornerShape(16.dp)
                                )
                                .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
                BenefitItem("Unlimited App Blocks", true)
                BenefitItem("Advanced Schedule Rules", true)
                BenefitItem("Strict Mode (Cannot Unblock)", true)
                BenefitItem("App Uninstall Protection", true)
        }
}

@Composable
fun BenefitItem(text: String, included: Boolean) {
        Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                        imageVector = if (included) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (included) Color(0xFF4ade80) else Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                        text = text,
                        style =
                                MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White.copy(alpha = 0.9f)
                                )
                )
        }
}

@Composable
fun PricingCard(
        title: String,
        price: String,
        period: String,
        subtitle: String? = null,
        features: List<String>,
        isHighlighted: Boolean = false,
        isCurrent: Boolean = false,
        badgeText: String? = null,
        onClick: () -> Unit
) {
        Box(modifier = Modifier.fillMaxWidth()) {
                Card(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .padding(top = if (badgeText != null) 12.dp else 0.dp)
                                        .clickable(enabled = !isCurrent, onClick = onClick),
                        shape = RoundedCornerShape(16.dp),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor =
                                                if (isHighlighted) KavachPurple.copy(alpha = 0.15f)
                                                else Color.White.copy(alpha = 0.05f)
                                ),
                        border = if (isHighlighted) BorderStroke(2.dp, KavachPurple) else null
                ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Column {
                                                Text(
                                                        text = title,
                                                        style =
                                                                MaterialTheme.typography.titleMedium
                                                                        .copy(
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .SemiBold,
                                                                                color =
                                                                                        if (isHighlighted
                                                                                        )
                                                                                                KavachPurple
                                                                                        else
                                                                                                Color.White
                                                                        )
                                                )
                                                Row(verticalAlignment = Alignment.Bottom) {
                                                        Text(
                                                                text = price,
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .headlineMedium
                                                                                .copy(
                                                                                        fontWeight =
                                                                                                FontWeight
                                                                                                        .Bold,
                                                                                        color =
                                                                                                Color.White
                                                                                )
                                                        )
                                                        Text(
                                                                text = " $period",
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .bodyMedium.copy(
                                                                                color =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.7f
                                                                                                )
                                                                        ),
                                                                modifier =
                                                                        Modifier.padding(
                                                                                bottom = 4.dp
                                                                        )
                                                        )
                                                }
                                                if (subtitle != null) {
                                                        Text(
                                                                text = subtitle,
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .bodySmall.copy(
                                                                                color =
                                                                                        Color(
                                                                                                0xFF4ade80
                                                                                        ),
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .Medium
                                                                        )
                                                        )
                                                }
                                        }

                                        if (isCurrent) {
                                                Surface(
                                                        color = Color.White.copy(alpha = 0.1f),
                                                        shape = RoundedCornerShape(50),
                                                        modifier = Modifier.padding(start = 8.dp)
                                                ) {
                                                        Text(
                                                                text = "Current",
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .labelMedium,
                                                                color = Color.White,
                                                                modifier =
                                                                        Modifier.padding(
                                                                                horizontal = 12.dp,
                                                                                vertical = 6.dp
                                                                        )
                                                        )
                                                }
                                        }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                features.forEach { feature ->
                                        Row(
                                                modifier = Modifier.padding(bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = null,
                                                        tint =
                                                                if (isHighlighted) KavachPurple
                                                                else Color.White.copy(alpha = 0.5f),
                                                        modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                        text = feature,
                                                        style =
                                                                MaterialTheme.typography.bodySmall
                                                                        .copy(
                                                                                color =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.8f
                                                                                                )
                                                                        )
                                                )
                                        }
                                }
                        }
                }

                if (badgeText != null) {
                        Surface(
                                color = KavachPurple,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.align(Alignment.TopCenter)
                        ) {
                                Text(
                                        text = badgeText,
                                        style =
                                                MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                ),
                                        modifier =
                                                Modifier.padding(
                                                        horizontal = 12.dp,
                                                        vertical = 4.dp
                                                )
                                )
                        }
                }
        }
}
