package com.kavach.app.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kavach.app.ui.components.shared.KavachDialog
import com.kavach.app.ui.components.shared.KavachIconBox
import com.kavach.app.ui.components.shared.KavachPrimaryButton
import com.kavach.app.ui.components.shared.KavachSecondaryButton
import com.kavach.app.ui.theme.KavachError
import com.kavach.app.ui.theme.KavachPurple

@Composable
fun StrictLockConfirmationDialog(
        lockType: String,
        durationLabel: String,
        unlockCondition: String,
        onConfirm: () -> Unit,
        onDismiss: () -> Unit
) {
  KavachDialog(onDismissRequest = onDismiss) {
    // Warning Icon
    KavachIconBox(
            icon = Icons.Default.Warning,
            tint = KavachError,
            containerColor = KavachError.copy(alpha = 0.1f),
            boxSize = 64.dp,
            iconSize = 32.dp
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(
            text = "Are you sure?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
            buildAnnotatedString {
              append("You are about to enable ")
              withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = KavachPurple)) {
                append(lockType)
              }
              append(" for ")
              withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) {
                append(durationLabel)
              }
              append(".")
            },
            fontSize = 15.sp,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Important Warning
    Text(
            text = unlockCondition,
            fontSize = 14.sp,
            color = KavachError.copy(alpha = 0.9f),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(24.dp))

    KavachPrimaryButton(text = "Yes, I'm sure", onClick = onConfirm)

    Spacer(modifier = Modifier.height(12.dp))

    KavachSecondaryButton(text = "Go Back", onClick = onDismiss)
  }
}
