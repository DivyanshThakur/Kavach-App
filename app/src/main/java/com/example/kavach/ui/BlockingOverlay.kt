package com.example.kavach.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BlockingScreen(onClose: () -> Unit) {
  Box(
          modifier =
                  Modifier.fillMaxSize()
                          .background(
                                  brush =
                                          Brush.verticalGradient(
                                                  colors =
                                                          listOf(
                                                                  Color(0xFF1a1a2e),
                                                                  Color(0xFF16213e),
                                                                  Color(0xFF0f0f23)
                                                          )
                                          )
                          ),
          contentAlignment = Alignment.Center
  ) {
    Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
    ) {
      // Shield Icon with glow effect
      Box(
              contentAlignment = Alignment.Center,
              modifier =
                      Modifier.size(120.dp)
                              .background(
                                      color = Color(0xFF4a00e0).copy(alpha = 0.3f),
                                      shape = CircleShape
                              )
      ) {
        Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "Protected",
                tint = Color(0xFF8e2de2),
                modifier = Modifier.size(72.dp)
        )
      }

      Spacer(modifier = Modifier.height(40.dp))

      // Main message
      Text(
              text = "Don't leave your\nsafe zone",
              fontSize = 28.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              textAlign = TextAlign.Center,
              lineHeight = 36.sp
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Sub message
      Text(
              text = "Power actions are blocked by Kavach",
              fontSize = 14.sp,
              color = Color.White.copy(alpha = 0.6f),
              textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(60.dp))

      // Close button
      FilledTonalButton(
              onClick = onClose,
              modifier = Modifier.size(64.dp),
              shape = CircleShape,
              colors =
                      ButtonDefaults.filledTonalButtonColors(
                              containerColor = Color.White.copy(alpha = 0.1f),
                              contentColor = Color.White
                      )
      ) {
        Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                modifier = Modifier.size(32.dp)
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(text = "Tap to close", fontSize = 12.sp, color = Color.White.copy(alpha = 0.4f))
    }
  }
}
