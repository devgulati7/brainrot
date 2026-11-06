package com.antibrainrot.app.ui.theme

import androidx.compose.ui.graphics.Color

// Refined, Learning-First Editorial Palette (Calm, Restrained Blue & Warm Ivory)

// Canvas & Surfaces
val CanvasWarm = Color(0xFFF7F5F0)        // Warm paper/ivory canvas
val SurfaceClean = Color(0xFFFFFFFF)      // Pure white surface for key groups
val SurfaceSubtle = Color(0xFFEFECE5)     // Recessed subtle fill
val LineDivider = Color(0xFFE5E1D8)       // Thin, calm hairline divider
val LineBorder = Color(0xFFDFD9CD)        // Subtle structural border

// Typography Hierarchy (Ink & Warm Graphite)
val InkPrimary = Color(0xFF1C2522)        // Deep editorial ink
val InkSecondary = Color(0xFF6C756E)      // Muted warm graphite
val InkTertiary = Color(0xFF8F9790)       // Small metadata & quiet captions

// Signature Accent: Restrained Blue & Pale Blue Containers
val PrimaryBlue = Color(0xFF315F85)       // Primary restrained blue (#315F85)
val BlueDark = Color(0xFF244765)          // Darker shade for pressed state
val BlueContainer = Color(0xFFEAF1F5)     // Pale blue active container (#EAF1F5)
val BlueBorder = Color(0xFFD7E3EB)        // Subtle blue border (#D7E3EB)
val OnPrimaryBlue = Color(0xFFFFFFFF)     // Crisp white text on primary blue

// Centrally mapped legacy/evergreen tokens so screens without local edits adopt the blue accent
val EvergreenPrimary = PrimaryBlue
val EvergreenDark = BlueDark
val SageTint = BlueContainer
val SageLine = BlueBorder
val OnEvergreen = OnPrimaryBlue

// Subdued Alert & Destructive (Non-neon, grounded)
val OchreAlert = Color(0xFF8A6729)        // Setup required indicator
val OchreTint = Color(0xFFF9F5EC)
val RustMuted = Color(0xFF8A3E3E)         // Subdued destructive action
val RustTint = Color(0xFFF7EEEE)

// Backward-compatible aliases
val IvoryBackground = CanvasWarm
val IvorySurface = SurfaceClean
val IvorySurfaceMuted = SurfaceSubtle
val IvoryBorder = LineDivider
val IvoryDivider = LineDivider
val GraySecondary = InkSecondary
val GrayTertiary = InkTertiary
val SageBackground = SageTint
val SageBorder = SageLine
val WarmOchre = OchreAlert
val MutedRust = RustMuted
val MutedRustContainer = RustTint
val MutedRustBorder = LineDivider

val Slate950 = InkPrimary
val Slate900 = CanvasWarm
val Slate850 = SurfaceClean
val Slate800 = SurfaceSubtle
val Slate700 = LineDivider
val Slate600 = InkSecondary
val Slate400 = InkSecondary
val Slate300 = InkSecondary
val Slate200 = InkTertiary
val Slate50  = InkPrimary

val Mint500 = BlueDark
val Mint400 = PrimaryBlue
val Mint300 = PrimaryBlue
val MintContainer = BlueContainer
val MintBorder = BlueBorder
val OnMint = OnPrimaryBlue

val Sky400 = PrimaryBlue
val Amber400 = OchreAlert
val Emerald400 = PrimaryBlue
val Rose400 = RustMuted
val RoseContainer = RustTint
val RoseBorder = LineDivider

val Cyan500 = BlueDark
val Cyan400 = PrimaryBlue
val Indigo400 = PrimaryBlue
