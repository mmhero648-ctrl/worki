package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ── Exact Brand Palette from Attached PDF (Light pp.1–18 & Dark pp.19–36) ──
// Deep Royal Plum / Burgundy (primary brand signature)
val WorkiPlum = Color(0xFF560033)          // Solid primary CTA, headline ink, featured template
val WorkiPlumTop = Color(0xFF66073F)       // Subtle top sheen for primary buttons/featured card (light)
val WorkiPlumBottom = Color(0xFF47002A)    // Deep bottom tone for primary buttons/featured card (light)
val WorkiPlumMid = Color(0xFF840C51)       // Employer hero gradient top (light p.2)
val WorkiPlumMidDeep = Color(0xFF5E0438)   // Employer hero gradient mid (light p.2)
val WorkiPlumDeep = Color(0xFF33001E)      // Employer hero gradient bottom (light p.2)
val WorkiPlumDark = Color(0xFF8F0C55)      // Solid primary CTA / FAB / active chip in dark mode
val WorkiPlumDarkTop = Color(0xFFA01162)   // Subtle top sheen for dark buttons & FAB
val WorkiPlumDarkBottom = Color(0xFF740745)// Deep bottom tone for dark buttons & FAB
val WorkiPlumDarkStart = Color(0xFF9C0E5E) // Employer hero gradient top (dark p.20)
val WorkiPlumDarkMid = Color(0xFF6B0640)   // Employer hero gradient mid (dark p.20)
val WorkiPlumDarkEnd = Color(0xFF3C0023)   // Employer hero gradient bottom (dark p.20)
val WorkiPlumLightText = Color(0xFFF3A7CE) // Crisp rose-plum headline & icon accent in dark mode

// Secondary Soft Blush Tints (active nav pill, icon squares, secondary buttons)
val WorkiBlush = Color(0xFFF4ECF0)
val WorkiBlushBorder = Color(0xFFE7DAE1)
val WorkiBlushPressed = Color(0xFFEADDE4)
val WorkiDarkBlush = Color(0xFF36212C)
val WorkiDarkBlushBorder = Color(0xFF4F3141)

// Obsidian Espresso Ink (role toggle pill, active filter pill, Employee hero card)
val WorkiObsidian = Color(0xFF1F191C)
val WorkiObsidianSoft = Color(0xFF2B2327)
val WorkiPureObsidian = Color(0xFF140F12)

// ── Light Mode Neutrals: Airy Warm Blush-Pearl Canvas × Pure White Cards ──
val TaskyarBackground = Color(0xFFFAF6F8)
val TaskyarSurface = Color(0xFFFFFFFF)
val TaskyarSurfaceSubtle = Color(0xFFF1EBF0)
val TaskyarSurfaceElevated = Color(0xFFFFFFFF)
val TaskyarBorder = Color(0xFFE3D8DF)
val TaskyarDivider = Color(0xFFEEE6EB)
val TaskyarCardRimLight = Color(0xFFF2E9EE)

val TaskyarTextPrimary = Color(0xFF1F191C)
val TaskyarTextSecondary = Color(0xFF5D5258)
val TaskyarTextMuted = Color(0xFF83767C)

// ── Dark Mode Neutrals: Warm Charcoal-Plum Obsidian × Lifted Hairline Surfaces ──
val TaskyarDarkBg = Color(0xFF171215)
val TaskyarDarkSurface = Color(0xFF231C20)
val TaskyarDarkSurfaceHigh = Color(0xFF2C2328)
val TaskyarDarkDialogSurface = Color(0xFF1B1519)
val TaskyarDarkBorder = Color(0xFF3C3138)
val TaskyarDarkDivider = Color(0xFF30262C)
val TaskyarDarkTextPrimary = Color(0xFFF8F3F6)
val TaskyarDarkTextSecondary = Color(0xFFC8B9C1)
val TaskyarDarkTextMuted = Color(0xFF96858F)

// ── Backwards-compatible Semantic Core Aliases Mapped to New Plum System ──
val TaskyarNavy = WorkiObsidian
val TaskyarNavyDeep = WorkiPureObsidian
val TaskyarNavyMid = WorkiObsidianSoft
val TaskyarNavyLight = Color(0xFF3A3035)

val TaskyarSteel = WorkiPlum
val TaskyarSteelBright = WorkiPlumLightText
val TaskyarSteelSoft = WorkiBlush
val TaskyarSteelBorder = WorkiBlushBorder
val TaskyarSteelDark = WorkiPlumDeep

// Harmonized warm semantic colors (status / earnings / warnings)
val TaskyarMint = Color(0xFF1A704B)
val TaskyarMintVibrant = Color(0xFF72D6A7)
val TaskyarMintDark = Color(0xFF135538)
val TaskyarMintSoft = Color(0xFFEDF6F1)
val TaskyarMintBorder = Color(0xFFC1DFD1)

// Employer distinction uses deep royal plum harmoniously with the PDF
val TaskyarCopper = WorkiPlum
val TaskyarCopperDark = WorkiPlumDeep
val TaskyarCopperSoft = WorkiBlush
val TaskyarCopperBorder = WorkiBlushBorder

// Amber for pending / review windows
val TaskyarAmber = Color(0xFF9A6110)
val TaskyarAmberDark = Color(0xFF6F4408)
val TaskyarAmberSoft = Color(0xFFFCF5E9)
val TaskyarAmberBorder = Color(0xFFEBD4AE)

// Crimson for disputes / safety stop
val TaskyarRed = Color(0xFFB3242E)
val TaskyarRedSoft = Color(0xFFFDF0F1)
val TaskyarRedBorder = Color(0xFFEDC2C6)

val TaskyarOrange = Color(0xFFA04E14)
val TaskyarOrangeSoft = Color(0xFFFDF3EB)

val TaskyarBlue = Color(0xFF4F2B5E)
val TaskyarBlueSoft = WorkiBlush
val TaskyarBlueBorder = WorkiBlushBorder

// ── Dark Theme Tinted Semantic Accents ──
val TaskyarDarkSteelSoft = WorkiDarkBlush
val TaskyarDarkSteelBorder = WorkiDarkBlushBorder
val TaskyarDarkSteelText = WorkiPlumLightText

val TaskyarDarkMintSoft = Color(0xFF14271F)
val TaskyarDarkMintBorder = Color(0xFF234737)
val TaskyarDarkMintText = Color(0xFF72D6A7)

val TaskyarDarkAmberSoft = Color(0xFF2A2013)
val TaskyarDarkAmberBorder = Color(0xFF4B371C)
val TaskyarDarkAmberText = Color(0xFFECC47B)

val TaskyarDarkCopperSoft = WorkiDarkBlush
val TaskyarDarkCopperBorder = WorkiDarkBlushBorder
val TaskyarDarkCopperText = WorkiPlumLightText

val TaskyarDarkBlueSoft = WorkiDarkBlush
val TaskyarDarkBlueBorder = WorkiDarkBlushBorder
val TaskyarDarkBlueText = WorkiPlumLightText

val TaskyarDarkOrangeSoft = Color(0xFF2B1C14)
val TaskyarDarkOrangeText = Color(0xFFE8AB7F)

val TaskyarDarkRedSoft = Color(0xFF2E161B)
val TaskyarDarkRedBorder = Color(0xFF562831)
val TaskyarDarkRedText = Color(0xFFF4959C)
