package com.kavach.app.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kavach.app.ui.components.shared.KavachDialog
import com.kavach.app.ui.components.shared.KavachIconBox
import com.kavach.app.ui.components.shared.KavachPrimaryButton
import com.kavach.app.ui.components.shared.KavachSecondaryButton
import com.kavach.app.ui.theme.KavachPurple

@Composable
fun AccessibilityAuthorizationDialog(
        onDismissRequest: () -> Unit = {},
        onEnableClick: (() -> Unit)? = null
) {
        val context = LocalContext.current
        val showInfoDialog =
                androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

        if (showInfoDialog.value) {
                KavachDialog(onDismissRequest = { showInfoDialog.value = false }) {
                        Text(
                                text =
                                        "Android requires this permission for apps that block or control other apps.",
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                modifier = Modifier.fillMaxWidth().padding(8.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        KavachPrimaryButton(
                                text = "Got it",
                                onClick = { showInfoDialog.value = false }
                        )
                }
        }

        KavachDialog(onDismissRequest = onDismissRequest) {
                Box(
                        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                        contentAlignment = Alignment.Center
                ) {
                        KavachIconBox(
                                icon = Icons.Default.AccessibilityNew,
                                tint = KavachPurple,
                                containerColor = KavachPurple.copy(alpha = 0.2f),
                                boxSize = 64.dp,
                                iconSize = 32.dp,
                                shape = CircleShape
                        )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                        "Setup Required",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                ) {
                        Text(
                                text =
                                        "Kavach uses Android’s Accessibility Service to block selected apps as soon as they open.",
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Info Icon Row
                        androidx.compose.foundation.layout.Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier =
                                        Modifier.clickable { showInfoDialog.value = true }
                                                .padding(4.dp)
                        ) {
                                androidx.compose.material3.Icon(
                                        imageVector =
                                                androidx.compose.material.icons.Icons.Default.Info,
                                        contentDescription = "Info",
                                        tint = KavachPurple,
                                        modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                        text = "Why is this needed?",
                                        color = KavachPurple,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Privacy Reassurance
                        Text(
                                text =
                                        "Kavach does not read your messages, record your screen, or collect personal data.",
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                        )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        KavachPrimaryButton(
                                text = "Enable Accessibility",
                                onClick = {
                                        onEnableClick?.invoke()
                                        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                        context.startActivity(intent)
                                }
                        )

                        KavachSecondaryButton(text = "Not Now", onClick = onDismissRequest)
                }
        }
}
