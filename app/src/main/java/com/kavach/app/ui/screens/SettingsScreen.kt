package com.kavach.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kavach.app.ui.components.shared.KavachDialog
import com.kavach.app.ui.components.shared.KavachIconBox
import com.kavach.app.ui.components.shared.KavachPrimaryButton
import com.kavach.app.ui.theme.KavachBlueDark
import com.kavach.app.ui.theme.KavachBlueMedium
import com.kavach.app.ui.theme.KavachPurple

@Composable
fun SettingsScreen(onGoPremium: () -> Unit = {}) {
        var showAboutDialog by remember { mutableStateOf(false) }
        var showSupportDialog by remember { mutableStateOf(false) }
        var showExperimentalSettings by remember { mutableStateOf(false) }
        val isExperimentalModeEnabled by
                com.kavach.app.data.repository.KavachRepository.isExperimentalModeEnabled.collectAsState()

        Box(
                modifier =
                        Modifier.fillMaxSize()
                                .background(
                                        brush =
                                                Brush.verticalGradient(
                                                        colors =
                                                                listOf(
                                                                        KavachBlueDark,
                                                                        KavachBlueMedium
                                                                )
                                                )
                                )
        ) {
                Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                        Spacer(modifier = Modifier.height(32.dp))

                        // Premium Section
                        PremiumBanner(onGoPremium)

                        Spacer(modifier = Modifier.height(24.dp))

                        // Settings Items
                        SettingsItem(
                                icon = Icons.Default.Info,
                                title = "About",
                                subtitle = "App info",
                                onClick = { showAboutDialog = true }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SettingsItem(
                                icon = Icons.Default.Email,
                                title = "Support",
                                subtitle = "Contact us",
                                onClick = { showSupportDialog = true }
                        )

                        if (isExperimentalModeEnabled) {
                                Spacer(modifier = Modifier.height(16.dp))
                                SettingsItem(
                                        icon = Icons.Default.Science,
                                        title = "God Mode",
                                        subtitle = "Extreme safety for power users",
                                        onClick = { showExperimentalSettings = true }
                                )
                        }
                }

                if (showAboutDialog) {
                        AboutDialog(onDismiss = { showAboutDialog = false })
                }

                if (showSupportDialog) {
                        SupportDialog(onDismiss = { showSupportDialog = false })
                }

                if (showExperimentalSettings) {
                        GodModeScreen(onBack = { showExperimentalSettings = false })
                }
        }
}

@Composable
fun PremiumBanner(onClick: () -> Unit) {
        Surface(
                onClick = onClick,
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
        ) {
                Box(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .background(
                                                brush =
                                                        Brush.linearGradient(
                                                                colors =
                                                                        listOf(
                                                                                KavachPurple.copy(
                                                                                        alpha = 0.3f
                                                                                ),
                                                                                Color(0xFF9333EA)
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.2f
                                                                                        )
                                                                        )
                                                        ),
                                                shape = RoundedCornerShape(20.dp)
                                        )
                                        .border(
                                                width = 1.dp,
                                                color = KavachPurple.copy(alpha = 0.4f),
                                                shape = RoundedCornerShape(20.dp)
                                        )
                ) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Box(
                                        modifier =
                                                Modifier.size(48.dp)
                                                        .background(
                                                                KavachPurple.copy(alpha = 0.3f),
                                                                CircleShape
                                                        )
                                                        .border(
                                                                1.dp,
                                                                KavachPurple.copy(alpha = 0.5f),
                                                                CircleShape
                                                        ),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Icon(
                                                imageVector = Icons.Default.Diamond,
                                                contentDescription = "Premium",
                                                tint = KavachPurple,
                                                modifier = Modifier.size(24.dp)
                                        )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column {
                                        Text(
                                                text = "Go Premium",
                                                style =
                                                        MaterialTheme.typography.titleMedium.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White
                                                        )
                                        )
                                        Text(
                                                text = "Unlock advanced protection",
                                                style =
                                                        MaterialTheme.typography.bodySmall.copy(
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.7f
                                                                        )
                                                        )
                                        )
                                }
                        }
                }
        }
}

@Composable
fun SettingsItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit = {}) {
        Surface(
                onClick = onClick,
                shape = MaterialTheme.shapes.medium,
                color = Color.White.copy(alpha = 0.05f),
                modifier = Modifier.fillMaxWidth()
        ) {
                Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                        KavachIconBox(
                                icon = icon,
                                tint = Color.White,
                                containerColor = Color.White.copy(alpha = 0.1f),
                                boxSize = 40.dp,
                                iconSize = 20.dp
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                                Text(
                                        text = title,
                                        style =
                                                MaterialTheme.typography.titleMedium.copy(
                                                        color = Color.White,
                                                        fontWeight = FontWeight.SemiBold
                                                )
                                )
                                Text(
                                        text = subtitle,
                                        style =
                                                MaterialTheme.typography.bodySmall.copy(
                                                        color = Color.White.copy(alpha = 0.6f)
                                                )
                                )
                        }
                }
        }
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
        val context = LocalContext.current
        val versionName = remember {
                try {
                        context.packageManager.getPackageInfo(context.packageName, 0).versionName
                                ?: "Unknown"
                } catch (e: Exception) {
                        "1.0"
                }
        }

        val deviceName = remember {
                val manufacturer = Build.MANUFACTURER
                val model = Build.MODEL
                if (model.startsWith(manufacturer, ignoreCase = true)) {
                        model.replace("_", " ")
                } else {
                        "$manufacturer $model".replace("_", " ")
                }
        }

        // Secret Tap Counter
        var tapCount by remember { mutableStateOf(0) }
        val isExperimentalEnabled by
                com.kavach.app.data.repository.KavachRepository.isExperimentalModeEnabled.collectAsState()

        KavachDialog(onDismissRequest = onDismiss) {
                Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                ) {
                        // App Icon / Logo Placeholder
                        Box(
                                modifier =
                                        Modifier.size(80.dp)
                                                .background(
                                                        KavachPurple.copy(alpha = 0.1f),
                                                        CircleShape
                                                )
                                                .border(
                                                        1.dp,
                                                        KavachPurple.copy(alpha = 0.3f),
                                                        CircleShape
                                                ),
                                contentAlignment = Alignment.Center
                        ) {
                                Icon(
                                        imageVector = Icons.Outlined.Smartphone,
                                        contentDescription = null,
                                        tint = KavachPurple,
                                        modifier = Modifier.size(40.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                                text = "Kavach",
                                style =
                                        MaterialTheme.typography.headlineMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                        )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                                text = "Version $versionName",
                                style =
                                        MaterialTheme.typography.bodySmall.copy(
                                                color = Color.White.copy(alpha = 0.4f),
                                                fontWeight = FontWeight.Medium
                                        ),
                                modifier =
                                        Modifier.clickable {
                                                if (!isExperimentalEnabled) {
                                                        tapCount++
                                                        if (tapCount >= 7) {
                                                                com.kavach.app.data.repository.KavachRepository
                                                                        .updateExperimentalModeEnabled(
                                                                                true
                                                                        )
                                                                android.widget.Toast.makeText(
                                                                                context,
                                                                                "God Mode Enabled",
                                                                                android.widget.Toast
                                                                                        .LENGTH_SHORT
                                                                        )
                                                                        .show()
                                                        }
                                                }
                                        }
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Info Card
                        Box(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color.White.copy(alpha = 0.05f))
                                                .padding(20.dp)
                        ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                                text = "Your Digital Wellbeing Guardian",
                                                style =
                                                        MaterialTheme.typography.titleMedium.copy(
                                                                color = KavachPurple,
                                                                fontWeight = FontWeight.Bold
                                                        ),
                                                textAlign = TextAlign.Center
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Text(
                                                text =
                                                        "Take control of your digital habits. Kavach intelligently blocks distracting apps and content, helping you stay focused and build healthier smartphone habits.",
                                                style =
                                                        MaterialTheme.typography.bodyMedium.copy(
                                                                color =
                                                                        Color.White.copy(
                                                                                alpha = 0.75f
                                                                        ),
                                                                lineHeight = 20.sp
                                                        ),
                                                textAlign = TextAlign.Center
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Button(
                                onClick = onDismiss,
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = KavachPurple,
                                                contentColor = Color.White
                                        ),
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(16.dp)
                        ) { Text("Close", fontWeight = FontWeight.Bold) }
                }
        }
}

fun String.capitalizeWords(): String =
        split(" ").joinToString(" ") {
                it.lowercase().replaceFirstChar { char -> char.uppercase() }
        }

@Composable
fun SupportDialog(onDismiss: () -> Unit) {
        val context = LocalContext.current
        val subjects = remember {
                listOf(
                        "Blocking related",
                        "Premium related",
                        "Feedback/suggestion",
                        "New feature request",
                        "Report a bug/issue",
                        "Other"
                )
        }
        var selectedSubject by remember { mutableStateOf(subjects[0]) }

        KavachDialog(onDismissRequest = onDismiss) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Text(
                                        text = "Choose a subject",
                                        style =
                                                MaterialTheme.typography.titleLarge.copy(
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold
                                                )
                                )
                                IconButton(onClick = onDismiss) {
                                        Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Close",
                                                tint = Color.White
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        subjects.forEach { subject ->
                                Row(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .clickable { selectedSubject = subject }
                                                        .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        RadioButton(
                                                selected = (subject == selectedSubject),
                                                onClick = { selectedSubject = subject },
                                                colors =
                                                        RadioButtonDefaults.colors(
                                                                selectedColor = KavachPurple,
                                                                unselectedColor =
                                                                        Color.White.copy(
                                                                                alpha = 0.6f
                                                                        )
                                                        )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                                text = subject,
                                                style =
                                                        MaterialTheme.typography.bodyMedium.copy(
                                                                color = Color.White
                                                        )
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        KavachPrimaryButton(
                                text = "Send Email",
                                onClick = {
                                        val appVersion =
                                                try {
                                                        context.packageManager.getPackageInfo(
                                                                        context.packageName,
                                                                        0
                                                                )
                                                                .versionName
                                                } catch (e: Exception) {
                                                        "Unknown"
                                                }

                                        val deviceName =
                                                try {
                                                        val manufacturer = Build.MANUFACTURER
                                                        val model = Build.MODEL
                                                        if (model.startsWith(
                                                                        manufacturer,
                                                                        ignoreCase = true
                                                                )
                                                        ) {
                                                                model.replace("_", " ")
                                                        } else {
                                                                "$manufacturer $model".replace(
                                                                        "_",
                                                                        " "
                                                                )
                                                        }
                                                } catch (e: Exception) {
                                                        "Unknown Device"
                                                }

                                        val androidVersion = Build.VERSION.RELEASE

                                        val emailBody =
                                                "App Version: $appVersion\nDevice: $deviceName, Android $androidVersion\n\n------------------------------------\n\nMy Query: "

                                        val intent =
                                                Intent(Intent.ACTION_SENDTO).apply {
                                                        data = Uri.parse("mailto:")
                                                        putExtra(
                                                                Intent.EXTRA_EMAIL,
                                                                arrayOf(
                                                                        "shreedivyanshofficial@gmail.com"
                                                                )
                                                        )
                                                        putExtra(
                                                                Intent.EXTRA_SUBJECT,
                                                                selectedSubject
                                                        )
                                                        putExtra(Intent.EXTRA_TEXT, emailBody)
                                                }

                                        try {
                                                context.startActivity(intent)
                                        } catch (e: Exception) {
                                                android.widget.Toast.makeText(
                                                                context,
                                                                "No email app found",
                                                                android.widget.Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        }
                                        onDismiss()
                                }
                        )
                }
        }
}
