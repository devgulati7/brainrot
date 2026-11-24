package com.antibrainrot.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =========================================================================
// Strict Design System Hex Tokens
// =========================================================================

// 1. Canvas & Surfaces
val CanvasSlate = Color(0xFFF8FAFC)        // Slate 50 background canvas (not pure white)
val CanvasWarm = CanvasSlate               // App-wide screen canvas
val SurfaceClean = Color(0xFFFFFFFF)       // Pure White (#FFFFFF) for Bento Cards & Surfaces
val SurfaceSubtle = Color(0xFFF1F5F9)      // Slate 100 subtle container / fill
val LineDivider = Color(0xFFE2E8F0)        // Slate 200 hairline border (1px solid #E2E8F0)
val LineBorder = Color(0xFFE2E8F0)

// 2. Primary / Brand (Sky 600)
val BrandSky = Color(0xFF0284C7)           // Main: #0284C7 (Sky 600)
val PrimaryBlue = BrandSky
val BlueDark = Color(0xFF0369A1)           // Sky 700 pressed state
val BlueContainer = Color(0xFFF0F9FF)      // Subtle Tint / Container: #F0F9FF (Sky 50)
val BlueBorder = Color(0xFFBAE6FD)         // Border: #BAE6FD (Sky 200)
val OnPrimaryBlue = Color(0xFFFFFFFF)      // Crisp white text on primary

val BrandIndigo = Color(0xFF4F46E5)        // Indigo 600 for gradient accent
val BrandGradient = Brush.linearGradient(
    listOf(BrandSky, BrandIndigo)
)

// 3. Clinical Status Colors (Semantic)
// Green (Normal / Adherence / Active)
val StatusGreenText = Color(0xFF059669)    // Text: #059669
val StatusGreenBg = Color(0xFFECFDF5)      // Background: #ECFDF5
val StatusGreenBorder = Color(0xFFA7F3D0)  // Border: #A7F3D0

// Amber (Review / Attention / Setup Needed)
val StatusAmberText = Color(0xFFD97706)    // Text: #D97706
val StatusAmberBg = Color(0xFFFFFBEB)      // Background: #FFFBEB
val StatusAmberBorder = Color(0xFFFDE68A)  // Border: #FDE68A

// Red (Critical Safety / Paused / Destructive)
val StatusRedText = Color(0xFFDC2626)      // Text: #DC2626
val StatusRedBg = Color(0xFFFEF2F2)        // Background: #FEF2F2
val StatusRedBorder = Color(0xFFFECACA)    // Border: #FECACA

// 4. Typography Neutrals
val Slate900 = Color(0xFF0F172A)           // Headings / Primary: #0F172A (Slate 900)
val Slate700 = Color(0xFF334155)           // Body / Secondary: #334155 (Slate 700)
val Slate500 = Color(0xFF64748B)           // Captions / Meta: #64748B (Slate 500)
val Slate400 = Color(0xFF94A3B8)           // Disabled / Placeholder: #94A3B8 (Slate 400)
val Slate300 = Color(0xFFCBD5E1)           // Slate 300 checkbox border / divider

val InkPrimary = Slate900
val InkSecondary = Slate700
val InkTertiary = Slate500
val PlaceholderColor = Slate400

// 5. Semantic / Central Mappings
val OchreAlert = StatusAmberText
val OchreTint = StatusAmberBg
val RustMuted = StatusRedText
val RustTint = StatusRedBg

val EvergreenPrimary = StatusGreenText
val EvergreenDark = Color(0xFF047857)
val SageTint = StatusGreenBg
val SageLine = StatusGreenBorder
val OnEvergreen = Color.White

// Backward-compatible aliases
val IvoryBackground = CanvasSlate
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

val Slate950 = Slate900
val Slate850 = SurfaceClean
val Slate800 = SurfaceSubtle
val Slate600 = InkSecondary
val Slate200 = LineDivider
val Slate50  = CanvasSlate

val Mint500 = StatusGreenText
val Mint400 = StatusGreenText
val Mint300 = PrimaryBlue
val MintContainer = StatusGreenBg
val MintBorder = StatusGreenBorder
val OnMint = OnPrimaryBlue

val Sky400 = PrimaryBlue
