package com.sistemkp.app.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// ── Light palette ──────────────────────────────────────────────────────────────
val Navy900 = Color(0xFF0D47A1)
val Navy900On = Color(0xFFFFFFFF)
val Navy900Container = Color(0xFFD6E4FF)
val Navy900ContainerOn = Color(0xFF001A41)

val Teal700 = Color(0xFF00796B)
val Teal700On = Color(0xFFFFFFFF)
val Teal700Container = Color(0xFFB2DFDB)
val Teal700ContainerOn = Color(0xFF00201C)

val Brown700 = Color(0xFF5D4037)
val Brown700On = Color(0xFFFFFFFF)
val Brown700Container = Color(0xFFD7CCC8)
val Brown700ContainerOn = Color(0xFF1A0A06)

val SurfaceLight = Color(0xFFFAFBFC)
val SurfaceVariantLight = Color(0xFFE7E9EE)
val BackgroundLight = Color(0xFFFAFBFC)
val OutlineLight = Color(0xFF79747E)
val OutlineVariantLight = Color(0xFFCAC4D0)
val ErrorLight = Color(0xFFB3261E)
val ErrorOnLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFF9DEDC)
val ErrorContainerOnLight = Color(0xFF410E0B)

// ── Dark palette ───────────────────────────────────────────────────────────────
val Navy900Dark = Color(0xFF90CAF9)
val Navy900DarkOn = Color(0xFF0D2E5A)
val Navy900DarkContainer = Color(0xFF1B3C7A)
val Navy900DarkContainerOn = Color(0xFFD6E4FF)

val Teal700Dark = Color(0xFF80CBC4)
val Teal700DarkOn = Color(0xFF003731)
val Teal700DarkContainer = Color(0xFF005048)
val Teal700DarkContainerOn = Color(0xFFB2DFDB)

val Brown700Dark = Color(0xFFBCAAA4)
val Brown700DarkOn = Color(0xFF3E2723)
val Brown700DarkContainer = Color(0xFF4E342E)
val Brown700DarkContainerOn = Color(0xFFD7CCC8)

val SurfaceDark = Color(0xFF101418)
val SurfaceVariantDark = Color(0xFF2A2F36)
val BackgroundDark = Color(0xFF101418)
val OutlineDark = Color(0xFF938F94)
val OutlineVariantDark = Color(0xFF49454F)
val ErrorDark = Color(0xFFF2B8B5)
val ErrorDarkOn = Color(0xFF601410)
val ErrorDarkContainer = Color(0xFF8C1D18)
val ErrorDarkContainerOn = Color(0xFFF9DEDC)

// ── Extended / semantic colors (not part of Material 3 ColorScheme) ────────────
/** Used by KpStatusChip for "Sah" / "Diverifikasi" status. */
val SuccessLight = Color(0xFF2E7D32)
val SuccessDark = Color(0xFF81C784)

/** Used by KpStatusChip for "Revisi" status. */
val WarningLight = Color(0xFFED6C02)
val WarningDark = Color(0xFFFFB74D)

// ── Color schemes ──────────────────────────────────────────────────────────────
val KpLightColorScheme = lightColorScheme(
    primary = Navy900,
    onPrimary = Navy900On,
    primaryContainer = Navy900Container,
    onPrimaryContainer = Navy900ContainerOn,
    secondary = Teal700,
    onSecondary = Teal700On,
    secondaryContainer = Teal700Container,
    onSecondaryContainer = Teal700ContainerOn,
    tertiary = Brown700,
    onTertiary = Brown700On,
    tertiaryContainer = Brown700Container,
    onTertiaryContainer = Brown700ContainerOn,
    background = BackgroundLight,
    onBackground = Color(0xFF1A1C1E),
    surface = SurfaceLight,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Color(0xFF44474E),
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorLight,
    onError = ErrorOnLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorContainerOnLight,
)

val KpDarkColorScheme = darkColorScheme(
    primary = Navy900Dark,
    onPrimary = Navy900DarkOn,
    primaryContainer = Navy900DarkContainer,
    onPrimaryContainer = Navy900DarkContainerOn,
    secondary = Teal700Dark,
    onSecondary = Teal700DarkOn,
    secondaryContainer = Teal700DarkContainer,
    onSecondaryContainer = Teal700DarkContainerOn,
    tertiary = Brown700Dark,
    onTertiary = Brown700DarkOn,
    tertiaryContainer = Brown700DarkContainer,
    onTertiaryContainer = Brown700DarkContainerOn,
    background = BackgroundDark,
    onBackground = Color(0xFFE2E2E6),
    surface = SurfaceDark,
    onSurface = Color(0xFFE2E2E6),
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFC4C7CF),
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = ErrorDarkOn,
    errorContainer = ErrorDarkContainer,
    onErrorContainer = ErrorDarkContainerOn,
)
