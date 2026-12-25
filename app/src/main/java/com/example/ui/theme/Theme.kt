package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class ThemeMode(val labelFa: String) {
    SYSTEM("سیستم"),
    LIGHT("روشن"),
    DARK("تیره");

    companion object {
        fun fromRaw(raw: String): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

@Immutable
data class TaskyarExtendedColors(
    val isDark: Boolean,
    val brandInk: Color,
    val brandInkInverse: Color,
    val accentBg: Color,
    val accentBorder: Color,
    val accentFg: Color,
    val accentSolid: Color,
    val accentOnSolid: Color,
    val surfaceElevated: Color,
    val surfaceMuted: Color,
    val inputSurface: Color,
    val dockSurface: Color,
    val dockBorder: Color,
    val dockActiveBg: Color,
    val dockActiveFg: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val divider: Color,
    val hairline: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val successBg: Color,
    val successBorder: Color,
    val successFg: Color,
    val successSolid: Color,
    val warningBg: Color,
    val warningBorder: Color,
    val warningFg: Color,
    val warningSolid: Color,
    val copperBg: Color,
    val copperBorder: Color,
    val copperFg: Color,
    val copperSolid: Color,
    val infoBg: Color,
    val infoBorder: Color,
    val infoFg: Color,
    val infoSolid: Color,
    val orangeBg: Color,
    val orangeFg: Color,
    val dangerBg: Color,
    val dangerBorder: Color,
    val dangerFg: Color,
    val dangerSolid: Color,
    val selectedChipBg: Color,
    val selectedChipFg: Color,
    val textMuted: Color,
    // PDF-specific luxury plum tokens
    val plumHeadline: Color,
    val cardShadow: Color,
    val cardShadowAmbient: Color,
    val cardShadowSpot: Color,
    val cardBorderLight: Color,
    val inputBorder: Color,
    val dialogSurface: Color,
    val dialogInnerSurface: Color,
    val primaryButtonTop: Color,
    val primaryButtonBottom: Color,
    val fabGradientTop: Color,
    val fabGradientBottom: Color,
    val employeeHeroBg: Color,
    val employeeHeroTop: Color,
    val employeeHeroBottom: Color,
    val toggleTrack: Color,
    val toggleActiveBg: Color,
    val toggleActiveFg: Color,
    val secondaryButtonBg: Color,
    val secondaryButtonFg: Color,
    val iconTileBg: Color,
    val iconTileFg: Color
)

private val LightExtendedColors = TaskyarExtendedColors(
    isDark = false,
    brandInk = WorkiObsidian,
    brandInkInverse = Color.White,
    accentBg = WorkiBlush,
    accentBorder = WorkiBlushBorder,
    accentFg = WorkiPlum,
    accentSolid = WorkiPlum,
    accentOnSolid = Color.White,
    surfaceElevated = TaskyarSurfaceElevated,
    surfaceMuted = TaskyarSurfaceSubtle,
    inputSurface = Color.White,
    dockSurface = Color.White,
    dockBorder = Color(0xFFEEE3EA),
    dockActiveBg = WorkiBlush,
    dockActiveFg = WorkiPlum,
    shimmerBase = Color(0xFFEDE5E9),
    shimmerHighlight = Color(0xFFF9F6F8),
    divider = TaskyarDivider,
    hairline = TaskyarBorder,
    heroStart = WorkiPlumMid,
    heroMid = WorkiPlumMidDeep,
    heroEnd = WorkiPlumDeep,
    successBg = TaskyarMintSoft,
    successBorder = TaskyarMintBorder,
    successFg = TaskyarMintDark,
    successSolid = TaskyarMint,
    warningBg = TaskyarAmberSoft,
    warningBorder = TaskyarAmberBorder,
    warningFg = TaskyarAmberDark,
    warningSolid = TaskyarAmber,
    copperBg = WorkiBlush,
    copperBorder = WorkiBlushBorder,
    copperFg = WorkiPlum,
    copperSolid = WorkiPlum,
    infoBg = WorkiBlush,
    infoBorder = WorkiBlushBorder,
    infoFg = WorkiPlum,
    infoSolid = WorkiPlum,
    orangeBg = TaskyarOrangeSoft,
    orangeFg = TaskyarOrange,
    dangerBg = TaskyarRedSoft,
    dangerBorder = TaskyarRedBorder,
    dangerFg = TaskyarRed,
    dangerSolid = TaskyarRed,
    selectedChipBg = WorkiObsidian,
    selectedChipFg = Color.White,
    textMuted = TaskyarTextMuted,
    plumHeadline = WorkiPlum,
    cardShadow = Color(0x20560033),
    cardShadowAmbient = Color(0x16560033),
    cardShadowSpot = Color(0x24560033),
    cardBorderLight = TaskyarCardRimLight,
    inputBorder = TaskyarBorder,
    dialogSurface = Color.White,
    dialogInnerSurface = Color.White,
    primaryButtonTop = WorkiPlumTop,
    primaryButtonBottom = WorkiPlumBottom,
    fabGradientTop = Color(0xFF8C0D56),
    fabGradientBottom = Color(0xFF5A0336),
    employeeHeroBg = WorkiObsidian,
    employeeHeroTop = Color(0xFF2B2327),
    employeeHeroBottom = Color(0xFF1C161A),
    toggleTrack = Color(0xFFECE4E9),
    toggleActiveBg = WorkiObsidian,
    toggleActiveFg = Color.White,
    secondaryButtonBg = WorkiBlush,
    secondaryButtonFg = WorkiPlum,
    iconTileBg = WorkiBlush,
    iconTileFg = WorkiPlum
)

private val DarkExtendedColors = TaskyarExtendedColors(
    isDark = true,
    brandInk = TaskyarDarkTextPrimary,
    brandInkInverse = WorkiPureObsidian,
    accentBg = WorkiDarkBlush,
    accentBorder = WorkiDarkBlushBorder,
    accentFg = WorkiPlumLightText,
    accentSolid = WorkiPlumDark,
    accentOnSolid = Color.White,
    surfaceElevated = TaskyarDarkSurfaceHigh,
    surfaceMuted = Color(0xFF2B2227),
    inputSurface = Color(0xFF1E181C),
    dockSurface = Color(0xFF211A1E),
    dockBorder = Color(0xFF3E323A),
    dockActiveBg = WorkiDarkBlush,
    dockActiveFg = WorkiPlumLightText,
    shimmerBase = Color(0xFF241C21),
    shimmerHighlight = Color(0xFF32272E),
    divider = TaskyarDarkDivider,
    hairline = TaskyarDarkBorder,
    heroStart = WorkiPlumDarkStart,
    heroMid = WorkiPlumDarkMid,
    heroEnd = WorkiPlumDarkEnd,
    successBg = TaskyarDarkMintSoft,
    successBorder = TaskyarDarkMintBorder,
    successFg = TaskyarDarkMintText,
    successSolid = TaskyarMintVibrant,
    warningBg = TaskyarDarkAmberSoft,
    warningBorder = TaskyarDarkAmberBorder,
    warningFg = TaskyarDarkAmberText,
    warningSolid = TaskyarAmber,
    copperBg = WorkiDarkBlush,
    copperBorder = WorkiDarkBlushBorder,
    copperFg = WorkiPlumLightText,
    copperSolid = WorkiPlumDark,
    infoBg = WorkiDarkBlush,
    infoBorder = WorkiDarkBlushBorder,
    infoFg = WorkiPlumLightText,
    infoSolid = WorkiPlumDark,
    orangeBg = TaskyarDarkOrangeSoft,
    orangeFg = TaskyarDarkOrangeText,
    dangerBg = TaskyarDarkRedSoft,
    dangerBorder = TaskyarDarkRedBorder,
    dangerFg = TaskyarDarkRedText,
    dangerSolid = Color(0xFFDC5A62),
    selectedChipBg = Color(0xFFF8F3F6),
    selectedChipFg = WorkiObsidian,
    textMuted = TaskyarDarkTextMuted,
    plumHeadline = WorkiPlumLightText,
    cardShadow = Color(0x40000000),
    cardShadowAmbient = Color(0x34000000),
    cardShadowSpot = Color(0x4D000000),
    cardBorderLight = TaskyarDarkBorder,
    inputBorder = Color(0xFF43373F),
    dialogSurface = TaskyarDarkDialogSurface,
    dialogInnerSurface = Color(0xFF241D22),
    primaryButtonTop = WorkiPlumDarkTop,
    primaryButtonBottom = WorkiPlumDarkBottom,
    fabGradientTop = Color(0xFFA71367),
    fabGradientBottom = Color(0xFF720644),
    employeeHeroBg = Color(0xFF231C20),
    employeeHeroTop = Color(0xFF2A2127),
    employeeHeroBottom = Color(0xFF1E181C),
    toggleTrack = Color(0xFF2F262C),
    toggleActiveBg = Color(0xFFF8F3F6),
    toggleActiveFg = WorkiObsidian,
    secondaryButtonBg = Color(0xFF33212C),
    secondaryButtonFg = WorkiPlumLightText,
    iconTileBg = WorkiDarkBlush,
    iconTileFg = WorkiPlumLightText
)

val LocalTaskyarColors = staticCompositionLocalOf { LightExtendedColors }
val LocalHasFloatingDock = staticCompositionLocalOf { false }

private val TaskyarLightColorScheme = lightColorScheme(
    primary = WorkiPlum,
    onPrimary = Color.White,
    primaryContainer = WorkiBlush,
    onPrimaryContainer = WorkiPlum,
    secondary = WorkiObsidian,
    onSecondary = Color.White,
    secondaryContainer = WorkiBlush,
    onSecondaryContainer = WorkiPlum,
    tertiary = WorkiPlumMid,
    onTertiary = Color.White,
    tertiaryContainer = WorkiBlush,
    onTertiaryContainer = WorkiPlumDeep,
    background = TaskyarBackground,
    onBackground = TaskyarTextPrimary,
    surface = TaskyarSurface,
    onSurface = TaskyarTextPrimary,
    surfaceVariant = TaskyarSurfaceSubtle,
    onSurfaceVariant = TaskyarTextSecondary,
    outline = TaskyarBorder,
    outlineVariant = TaskyarDivider,
    error = TaskyarRed,
    onError = Color.White,
    errorContainer = TaskyarRedSoft,
    onErrorContainer = TaskyarRed
)

private val TaskyarDarkColorScheme = darkColorScheme(
    primary = WorkiPlumLightText,
    onPrimary = WorkiPureObsidian,
    primaryContainer = WorkiDarkBlush,
    onPrimaryContainer = WorkiPlumLightText,
    secondary = TaskyarDarkTextPrimary,
    onSecondary = WorkiPureObsidian,
    secondaryContainer = TaskyarDarkSurfaceHigh,
    onSecondaryContainer = TaskyarDarkTextPrimary,
    tertiary = WorkiPlumDark,
    onTertiary = Color.White,
    tertiaryContainer = WorkiDarkBlush,
    onTertiaryContainer = WorkiPlumLightText,
    background = TaskyarDarkBg,
    onBackground = TaskyarDarkTextPrimary,
    surface = TaskyarDarkSurface,
    onSurface = TaskyarDarkTextPrimary,
    surfaceVariant = TaskyarDarkSurfaceHigh,
    onSurfaceVariant = TaskyarDarkTextSecondary,
    outline = TaskyarDarkBorder,
    outlineVariant = TaskyarDarkDivider,
    error = TaskyarDarkRedText,
    onError = WorkiPureObsidian,
    errorContainer = TaskyarDarkRedSoft,
    onErrorContainer = TaskyarDarkRedText
)

val TaskyarShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object TaskyarTheme {
    val colors: TaskyarExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTaskyarColors.current
}

@Composable
fun TaskyarTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) TaskyarDarkColorScheme else TaskyarLightColorScheme
    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalTaskyarColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = TaskyarShapes,
            content = content
        )
    }
}
