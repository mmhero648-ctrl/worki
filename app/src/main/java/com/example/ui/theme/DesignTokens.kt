package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.dp

/**
 * Consistent 4dp / 8dp spatial grid tokens for Worki (ورکی).
 */
object TaskyarSpace {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val section = 28.dp
    val dockClearance = 24.dp
}

/**
 * Crisp, disciplined corner radius scale (no overly puffy rounding).
 */
object TaskyarRadius {
    val xxs = 4.dp
    val xs = 6.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 14.dp
    val xl = 16.dp
    val xxl = 20.dp
    val pill = 999.dp
}

/**
 * Accessibility-safe component dimension tokens (all touch targets ≥ 48dp).
 */
object TaskyarSize {
    val minTouch = 48.dp
    val buttonHeight = 50.dp
    val compactButtonHeight = 48.dp
    val dockHeight = 64.dp
    val maxContentWidth = 860.dp
}

/**
 * Restrained, snappy spring motion specs used consistently across the app.
 */
object TaskyarMotion {
    const val durationShort = 160
    const val durationMedium = 240
    const val durationLong = 360

    fun <T> snappySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> softSpring() = spring<T>(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessMediumLow
    )
}
