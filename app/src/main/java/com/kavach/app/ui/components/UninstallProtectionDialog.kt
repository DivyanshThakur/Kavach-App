package com.kavach.app.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kavach.app.ui.components.shared.KavachDialog
import com.kavach.app.ui.components.shared.KavachIconBox
import com.kavach.app.ui.components.shared.KavachPrimaryButton
import com.kavach.app.ui.components.shared.KavachSecondaryButton
import com.kavach.app.ui.theme.KavachError
import com.kavach.app.ui.theme.KavachGreen
import com.kavach.app.ui.theme.KavachPurple

@Composable
fun UninstallProtectionDialog(
        onDismiss: () -> Unit,
        onConfirmConfig: () -> Unit // Launched when user agrees to proceed to system dialog
) {
        KavachDialog(onDismissRequest = onDismiss) {
                Box(
                        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                        contentAlignment = Alignment.Center
                ) {
                        KavachIconBox(
                                icon = Icons.Default.AdminPanelSettings,
                                tint = KavachPurple,
                                containerColor = KavachPurple.copy(alpha = 0.2f),
                                boxSize = 64.dp,
                                iconSize = 32.dp,
                                shape = CircleShape
                        )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                        "Uninstall Protection",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                        text =
                                "To prevent bypassing the blocker, Kavach needs Device Admin permission.",
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Info Cards (What you get / What you lose)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        InfoRow(
                                icon = Icons.Default.Check,
                                iconTint = KavachGreen,
                                text = "Prevents uninstalling Kavach during active blocks"
                        )
                        InfoRow(
                                icon = Icons.Default.Close,
                                iconTint = KavachError,
                                text =
                                        "You’ll need to turn this off in settings before uninstalling"
                        )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                        text = "You can disable this anytime from Kavach settings.",
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                ) {
                        Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                                KavachPrimaryButton(
                                        text = "Enable Uninstall Protection",
                                        onClick = onConfirmConfig
                                )

                                Text(
                                        text = "Required for strict blocking",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center
                                )
                        }

                        KavachSecondaryButton(text = "Cancel", onClick = onDismiss)
                }
        }
}

@Composable
private fun InfoRow(icon: ImageVector, iconTint: Color, text: String) {
        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .background(
                                        Color.White.copy(alpha = 0.05f),
                                        RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
                Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                        text = text,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                )
        }
}
