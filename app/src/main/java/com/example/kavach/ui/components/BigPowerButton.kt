package com.example.kavach.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.theme.KavachBlueDark
import com.example.kavach.ui.theme.KavachGreen
import com.example.kavach.ui.theme.KavachPurple

@Composable
fun BigPowerButton(
        isLocked: Boolean,
        onClick: () -> Unit,
        streakStartTime: Long = 0L,
        currentTime: Long = 0L,
        modifier: Modifier = Modifier
) {
  Box(
          contentAlignment = Alignment.Center,
          modifier =
                  modifier.size(240.dp)
                          .shadow(
                                  elevation = if (isLocked) 32.dp else 16.dp,
                                  shape = CircleShape,
                                  spotColor = if (isLocked) KavachPurple else Color.Black
                          )
                          .clip(CircleShape)
                          .background(
                                  brush =
                                          Brush.radialGradient(
                                                  colors =
                                                          if (isLocked)
                                                                  listOf(
                                                                          KavachPurple.copy(
                                                                                  alpha = 0.2f
                                                                          ),
                                                                          KavachBlueDark
                                                                  )
                                                          else
                                                                  listOf(
                                                                          Color(0xFF2a2a40),
                                                                          KavachBlueDark
                                                                  )
                                          )
                          )
                          .clickable(onClick = onClick)
  ) {
    // Inner Ring
    Box(
            modifier =
                    Modifier.size(200.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      if (isLocked) {
        Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = KavachGreen,
                modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
                text = "PROTECTED",
                color = KavachGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
        )
      } else {
        Icon(
                imageVector = Icons.Default.PowerSettingsNew,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
                text = "START",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
        )
      }
    }
  }
}
