package com.kavach.app.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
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
import com.kavach.app.ui.theme.KavachWarning

@Composable
fun BatteryAuthorizationDialog(
        onDismissResult: (Boolean) -> Unit // true if action taken (flow should verify permission),
        // false if "No Thanks"
        ) {
        val context = LocalContext.current

        KavachDialog(onDismissRequest = { /* No-op, force choice */}) {
                Box(
                        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                        contentAlignment = Alignment.Center
                ) {
                        KavachIconBox(
                                icon = Icons.Default.BatteryAlert,
                                tint = KavachWarning,
                                containerColor = KavachWarning.copy(alpha = 0.1f),
                                boxSize = 64.dp,
                                iconSize = 32.dp,
                                shape = CircleShape
                        )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                        "Prevent Interruptions",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                        text =
                                "Kavach needs to run in the background so blocking isn’t stopped by the system.",
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                ) {
                        KavachPrimaryButton(
                                text = "Allow Background Usage",
                                onClick = {
                                        val intent =
                                                Intent(
                                                                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                                                        )
                                                        .apply {
                                                                data =
                                                                        android.net.Uri.parse(
                                                                                "package:${context.packageName}"
                                                                        )
                                                        }
                                        context.startActivity(intent)
                                        onDismissResult(true)
                                }
                        )

                        KavachSecondaryButton(
                                text = "Not Now",
                                onClick = { onDismissResult(false) }
                        )
                }
        }
}
