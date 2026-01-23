package com.example.kavach.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun InsightsScreen() {
  Box(
          modifier =
                  Modifier.fillMaxSize()
                          .background(
                                  brush =
                                          Brush.verticalGradient(
                                                  colors =
                                                          listOf(
                                                                  Color(0xFF1a1a2e),
                                                                  Color(0xFF16213e)
                                                          )
                                          )
                          ),
          contentAlignment = Alignment.Center
  ) {
    Text(
            text = "Insights Coming Soon",
            color = Color.White.copy(alpha = 0.7f),
            fontWeight = FontWeight.Light,
            fontSize = 20.sp,
            letterSpacing = 2.sp
    )
  }
}
