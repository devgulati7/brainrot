package com.antibrainrot.app.ui.theme

import androidx.compose.ui.graphics.Color

// Refined Editorial Attention & Learning Palette

// Primary Surfaces & Backgrounds
val IvoryBackground = Color(0xFFF6F4EF)   // Warm pale ivory screen background
val IvorySurface = Color(0xFFFFFFFF)      // Crisp elevated surface
val IvorySurfaceMuted = Color(0xFFEFECE5) // Slightly recessed panel surface
val IvoryBorder = Color(0xFFE2DDD5)       // Thin warm hairline border
val IvoryDivider = Color(0xFFEAE6DF)      // Subtle horizontal divider

// Text Hierarchy (Ink & Warm Grays)
val InkPrimary = Color(0xFF19231F)        // Deep editorial ink for main text
val GraySecondary = Color(0xFF747A73)     // Muted warm gray for secondary body
val GrayTertiary = Color(0xFF9CA29B)      // Light warm gray for subtle captions & timestamps

// Signature Accent: Restrained Deep Evergreen & Pale Sage
val EvergreenDark = Color(0xFF1E4638)     // Pressed / deeper evergreen
val EvergreenPrimary = Color(0xFF285B4A)  // Signature deep evergreen accent
val EvergreenLight = Color(0xFF3B7360)    // Active interactive tint
val SageBackground = Color(0xFFEAEFEA)    // Pale sage container for active protection
val SageBorder = Color(0xFFCAD7CC)        // Soft sage boundary border
val OnEvergreen = Color(0xFFFFFFFF)       // High-contrast clean text on evergreen

// Supporting Muted Tones (Non-neon, subdued, dignified)
val WarmOchre = Color(0xFF8F6B27)         // Subtle reminder / action needed
val MutedRust = Color(0xFF8B3A3A)         // Muted destructive text (non-neon)
val MutedRustContainer = Color(0xFFF5EBEB)// Muted container for destructive confirmation
val MutedRustBorder = Color(0xFFE0CACA)

// Backward-compatible aliases for legacy imports
val Slate950 = InkPrimary
val Slate900 = IvoryBackground
val Slate850 = IvorySurface
val Slate800 = IvorySurfaceMuted
val Slate700 = IvoryBorder
val Slate600 = GraySecondary
val Slate400 = GraySecondary
val Slate300 = GraySecondary
val Slate200 = GrayTertiary
val Slate50  = InkPrimary

val Mint500 = EvergreenDark
val Mint400 = EvergreenPrimary
val Mint300 = EvergreenPrimary
val MintContainer = SageBackground
val MintBorder = SageBorder
val OnMint = OnEvergreen

val Sky400 = EvergreenPrimary
val Amber400 = WarmOchre
val Emerald400 = EvergreenPrimary
val Rose400 = MutedRust
val RoseContainer = MutedRustContainer
val RoseBorder = MutedRustBorder

val Cyan500 = EvergreenDark
val Cyan400 = EvergreenPrimary
val Indigo400 = EvergreenPrimary
