package com.kavach.app.ui.onboarding

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Stores the position and size of a UI element for spotlight targeting */
data class UIElementPosition(val center: Offset, val size: Size, val radius: Dp = 0.dp) {
  /** Convert to a bounding rectangle */
  fun toRect(): Rect {
    return Rect(
            left = center.x - size.width / 2,
            top = center.y - size.height / 2,
            right = center.x + size.width / 2,
            bottom = center.y + size.height / 2
    )
  }
}
