package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.dp

/**
 * Spatial rhythm aligned with the attached Worki PDF design system.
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
    val dockClearance = 110.dp
}

/**
 * Generous pill-luxury corner radii lifted directly from the PDF component sheet (pp. 18 & 36).
 */
object TaskyarRadius {
    val xxs = 6.dp
    val xs = 10.dp
    val sm = 14.dp
    val md = 18.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 28.dp
    val pill = 999.dp
}

/**
 * Accessibility-safe component dimension tokens (all touch targets ≥ 48dp).
 */
object TaskyarSize {
    val minTouch = 48.dp
    val buttonHeight = 56.dp
    val compactButtonHeight = 48.dp
    val dockHeight = 70.dp
    val maxContentWidth = 600.dp
}

/**
 * Smooth, responsive spring motion specs.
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
