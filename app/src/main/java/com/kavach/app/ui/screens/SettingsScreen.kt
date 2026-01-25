package com.kavach.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kavach.app.ui.components.shared.KavachIconBox
import com.kavach.app.ui.theme.KavachBlueDark
import com.kavach.app.ui.theme.KavachBlueMedium

@Composable
fun SettingsScreen() {
  Box(
          modifier =
                  Modifier.fillMaxSize()
                          .background(
                                  brush =
                                          Brush.verticalGradient(
                                                  colors = listOf(KavachBlueDark, KavachBlueMedium)
                                          )
                          )
  ) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
      Spacer(modifier = Modifier.height(32.dp))

      // Header
      Text(
              text = "Settings",
              style =
                      MaterialTheme.typography.headlineMedium.copy(
                              fontWeight = FontWeight.Bold,
                              color = Color.White
                      )
      )

      Spacer(modifier = Modifier.height(24.dp))

      // Placeholder Items
      SettingsItem(icon = Icons.Default.Info, title = "About", subtitle = "Version 1.0.0")

      Spacer(modifier = Modifier.height(16.dp))

      SettingsItem(
              icon = Icons.Default.Settings,
              title = "Preferences",
              subtitle = "App configuration coming soon"
      )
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
    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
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
