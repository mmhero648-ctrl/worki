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
    val textMuted: Color
)

private val LightExtendedColors = TaskyarExtendedColors(
    isDark = false,
    brandInk = TaskyarNavy,
    brandInkInverse = Color.White,
    accentBg = TaskyarSteelSoft,
    accentBorder = TaskyarSteelBorder,
    accentFg = TaskyarSteel,
    accentSolid = TaskyarNavy,
    accentOnSolid = Color.White,
    surfaceElevated = TaskyarSurfaceElevated,
    surfaceMuted = TaskyarSurfaceSubtle,
    inputSurface = Color(0xFFF2F4F7),
    dockSurface = TaskyarSurface,
    dockBorder = TaskyarBorder,
    dockActiveBg = TaskyarSteelSoft,
    dockActiveFg = TaskyarSteel,
    shimmerBase = Color(0xFFE8ECF1),
    shimmerHighlight = Color(0xFFF6F7F9),
    divider = TaskyarDivider,
    hairline = TaskyarBorder,
    heroStart = TaskyarNavy,
    heroEnd = TaskyarNavyMid,
    successBg = TaskyarMintSoft,
    successBorder = TaskyarMintBorder,
    successFg = TaskyarMintDark,
    successSolid = TaskyarMint,
    warningBg = TaskyarAmberSoft,
    warningBorder = TaskyarAmberBorder,
    warningFg = TaskyarAmberDark,
    warningSolid = TaskyarAmber,
    copperBg = TaskyarCopperSoft,
    copperBorder = TaskyarCopperBorder,
    copperFg = TaskyarCopperDark,
    copperSolid = TaskyarCopper,
    infoBg = TaskyarBlueSoft,
    infoBorder = TaskyarBlueBorder,
    infoFg = TaskyarBlue,
    infoSolid = TaskyarBlue,
    orangeBg = TaskyarOrangeSoft,
    orangeFg = TaskyarOrange,
    dangerBg = TaskyarRedSoft,
    dangerBorder = TaskyarRedBorder,
    dangerFg = TaskyarRed,
    dangerSolid = TaskyarRed,
    selectedChipBg = TaskyarNavy,
    selectedChipFg = Color.White,
    textMuted = TaskyarTextMuted
)

private val DarkExtendedColors = TaskyarExtendedColors(
    isDark = true,
    brandInk = TaskyarDarkTextPrimary,
    brandInkInverse = TaskyarNavyDeep,
    accentBg = TaskyarDarkSteelSoft,
    accentBorder = TaskyarDarkSteelBorder,
    accentFg = TaskyarDarkSteelText,
    accentSolid = TaskyarDarkTextPrimary,
    accentOnSolid = TaskyarNavyDeep,
    surfaceElevated = TaskyarDarkSurfaceHigh,
    surfaceMuted = Color(0xFF171C26),
    inputSurface = Color(0xFF161B24),
    dockSurface = TaskyarDarkSurface,
    dockBorder = TaskyarDarkBorder,
    dockActiveBg = TaskyarDarkSteelSoft,
    dockActiveFg = TaskyarDarkSteelText,
    shimmerBase = Color(0xFF161B24),
    shimmerHighlight = Color(0xFF212836),
    divider = TaskyarDarkDivider,
    hairline = TaskyarDarkBorder,
    heroStart = Color(0xFF141820),
    heroEnd = Color(0xFF1B202B),
    successBg = TaskyarDarkMintSoft,
    successBorder = TaskyarDarkMintBorder,
    successFg = TaskyarDarkMintText,
    successSolid = TaskyarMintVibrant,
    warningBg = TaskyarDarkAmberSoft,
    warningBorder = TaskyarDarkAmberBorder,
    warningFg = TaskyarDarkAmberText,
    warningSolid = TaskyarAmber,
    copperBg = TaskyarDarkCopperSoft,
    copperBorder = TaskyarDarkCopperBorder,
    copperFg = TaskyarDarkCopperText,
    copperSolid = TaskyarCopper,
    infoBg = TaskyarDarkBlueSoft,
    infoBorder = TaskyarDarkBlueBorder,
    infoFg = TaskyarDarkBlueText,
    infoSolid = TaskyarDarkBlueText,
    orangeBg = TaskyarDarkOrangeSoft,
    orangeFg = TaskyarDarkOrangeText,
    dangerBg = TaskyarDarkRedSoft,
    dangerBorder = TaskyarDarkRedBorder,
    dangerFg = TaskyarDarkRedText,
    dangerSolid = Color(0xFFDC5A52),
    selectedChipBg = TaskyarDarkTextPrimary,
    selectedChipFg = TaskyarNavyDeep,
    textMuted = TaskyarDarkTextMuted
)

val LocalTaskyarColors = staticCompositionLocalOf { LightExtendedColors }
val LocalHasFloatingDock = staticCompositionLocalOf { false }

private val TaskyarLightColorScheme = lightColorScheme(
    primary = TaskyarSteel,
    onPrimary = Color.White,
    primaryContainer = TaskyarSteelSoft,
    onPrimaryContainer = TaskyarNavy,
    secondary = TaskyarNavy,
    onSecondary = Color.White,
    secondaryContainer = TaskyarSurfaceSubtle,
    onSecondaryContainer = TaskyarNavy,
    tertiary = TaskyarCopper,
    onTertiary = Color.White,
    tertiaryContainer = TaskyarCopperSoft,
    onTertiaryContainer = TaskyarCopperDark,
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
    primary = TaskyarDarkSteelText,
    onPrimary = TaskyarNavyDeep,
    primaryContainer = TaskyarDarkSteelSoft,
    onPrimaryContainer = TaskyarDarkSteelText,
    secondary = TaskyarDarkTextPrimary,
    onSecondary = TaskyarNavyDeep,
    secondaryContainer = TaskyarDarkSurfaceHigh,
    onSecondaryContainer = TaskyarDarkTextPrimary,
    tertiary = TaskyarDarkCopperText,
    onTertiary = TaskyarNavyDeep,
    tertiaryContainer = TaskyarDarkCopperSoft,
    onTertiaryContainer = TaskyarDarkCopperText,
    background = TaskyarDarkBg,
    onBackground = TaskyarDarkTextPrimary,
    surface = TaskyarDarkSurface,
    onSurface = TaskyarDarkTextPrimary,
    surfaceVariant = TaskyarDarkSurfaceHigh,
    onSurfaceVariant = TaskyarDarkTextSecondary,
    outline = TaskyarDarkBorder,
    outlineVariant = TaskyarDarkDivider,
    error = TaskyarDarkRedText,
    onError = TaskyarNavyDeep,
    errorContainer = TaskyarDarkRedSoft,
    onErrorContainer = TaskyarDarkRedText
)

val TaskyarShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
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
