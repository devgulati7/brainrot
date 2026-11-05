package com.antibrainrot.app.ui.theme

import androidx.compose.ui.graphics.Color

// Refined, Learning-First Editorial Palette (Inspired by Clarity & Structure)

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

// Signature Accent: Restrained Evergreen & Pale Sage
val EvergreenPrimary = Color(0xFF265242)  // Deep forest evergreen (signature)
val EvergreenDark = Color(0xFF1B3D31)     // Pressed state
val SageTint = Color(0xFFEDF2EE)          // Pale sage container for active state
val SageLine = Color(0xFFD4DFD6)          // Soft sage boundary line
val OnEvergreen = Color(0xFFFFFFFF)       // Crisp white on evergreen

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

val Mint500 = EvergreenDark
val Mint400 = EvergreenPrimary
val Mint300 = EvergreenPrimary
val MintContainer = SageTint
val MintBorder = SageLine
val OnMint = OnEvergreen

val Sky400 = EvergreenPrimary
val Amber400 = OchreAlert
val Emerald400 = EvergreenPrimary
val Rose400 = RustMuted
val RoseContainer = RustTint
val RoseBorder = LineDivider

val Cyan500 = EvergreenDark
val Cyan400 = EvergreenPrimary
val Indigo400 = EvergreenPrimary
