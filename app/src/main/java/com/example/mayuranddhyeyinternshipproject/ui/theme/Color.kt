package com.example.mayuranddhyeyinternshipproject.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// CORE EMERALD-TEAL DESIGN TOKENS (from MedMate_App_Animated_UI.html)
// ============================================================================
val MedMatePrimary = Color(0xFF0F766E)       // --prim
val MedMateTeal = Color(0xFF14B8A6)          // --teal
val MedMateTealDark = Color(0xFF0B5C56)      // today bar gradient bottom stop
val MedMateGlow = Color(0xFF2EE59D)          // --glow
val MedMateRingEnd = Color(0xFF34D399)       // #gRing stop 1

val MedMateWarn = Color(0xFFFBBF24)          // --warn
val MedMateWarnIconBg = Color(0xFFF59E0B)    // .disclaimer .ic
val MedMateWarnText = Color(0xFFB45309)      // .pill.warn text
val MedMateDangerLight = Color(0xFFDC2626)   // --danger (light)
val MedMateDangerLightBg = Color(0xFFFDECEC) // .pill.danger bg (light)
val MedMateDangerDark = Color(0xFFFCA5A5)    // .pill.danger text (dark)
val MedMateDangerDarkBg = Color(0xFF3A1717)  // .pill.danger bg (dark)
val MedMateSuccessLight = Color(0xFF0F766E)  // .pill.ok text (light)
val MedMateSuccessDark = Color(0xFF2EE59D)   // .pill.ok text (dark)

// Backward-compatible semantic aliases (aligned strictly to HTML Emerald-Teal palette — no violet/cyan)
val AuroraEmerald = MedMatePrimary
val AuroraCyan = MedMateTeal
val AuroraViolet = MedMatePrimary
val AuroraHeroVioletSoft = MedMateTeal
val AuroraWarning = MedMateWarn
val AuroraDanger = MedMateDangerLight
val AuroraSuccessLight = MedMateSuccessLight
val AuroraSuccessDark = MedMateSuccessDark

// ============================================================================
// LIGHT MODE DESIGN TOKENS (--bg1 .. --warnline)
// ============================================================================
val EmeraldLightBgStart = Color(0xFFEEF8F4)       // --bg1
val EmeraldLightBgEnd = Color(0xFFE2F1EB)         // --bg2
val EmeraldLightBackground = EmeraldLightBgStart
val EmeraldLightGlowTopRight = Color(0x1C14B8A6)  // soft teal radial ambience
val EmeraldLightGlowBottomLeft = Color(0x142EE59D)// soft mint radial ambience
val EmeraldLightCard = Color(0xE6FFFFFF)          // Crisp zero-cost translucent card @ 90% alpha
val EmeraldLightCard2 = Color(0xFFF5FBF8)         // --card2 (inner rows/tiles)
val EmeraldLightElevatedCard = Color(0xF5FFFFFF)  // Elevated modal/pill surface
val EmeraldLightCardBorder = Color(0x140F2620)    // --line: rgba(15,38,32,.08)
val EmeraldLightCardShadow = Color(0x120F2620)    // --shadow: rgba(15,38,32,.07)
val EmeraldLightTextPrimary = Color(0xFF102A24)   // --ink
val EmeraldLightTextSecondary = Color(0xFF4B6B63) // --muted
val EmeraldLightTextMuted = Color(0xFF6B8A82)
val EmeraldLightAccent = MedMatePrimary           // --prim
val EmeraldLightAccent2 = MedMateTeal             // --teal
val EmeraldLightAccentSoft = Color(0xFFE8F3EE)    // --field
val EmeraldLightButtonText = Color.White          // #FFFFFF on #0F766E -> #14B8A6
val EmeraldLightButtonGlow = Color(0x3D0F766E)
val EmeraldLightTakenBg = Color(0x2410B981)       // rgba(16,185,129,.14)
val EmeraldLightTakenText = MedMateSuccessLight
val EmeraldLightBottomNavBg = Color(0xFFFFFFFF)   // --navbg
val EmeraldLightBottomNavBorder = Color(0x140F2620)// --navline
val EmeraldLightRingTrack = Color(0x1F0F766E)     // rgba(15,118,110,.12)
val EmeraldLightRingBar = MedMatePrimary
val EmeraldLightInputBg = Color(0xFFE8F3EE)       // --field
val EmeraldLightWaveColor = MedMatePrimary
val EmeraldLightWarnBg = Color(0xFFFFF6DA)        // --warnbg
val EmeraldLightWarnLine = Color(0xFFE8C873)      // --warnline

// ============================================================================
// DARK MODE DESIGN TOKENS (body.dark)
// ============================================================================
val EmeraldDarkBgStart = Color(0xFF061310)        // --bg1
val EmeraldDarkBgEnd = Color(0xFF0B201B)          // --bg2
val EmeraldDarkBackground = EmeraldDarkBgStart
val EmeraldDarkGlowTopRight = Color(0x1F14B8A6)
val EmeraldDarkGlowBottomLeft = Color(0x142EE59D)
val EmeraldDarkCard = Color(0xD90D221D)           // Crisp zero-cost translucent card @ 85% alpha
val EmeraldDarkCard2 = Color(0xFF122E27)          // --card2
val EmeraldDarkElevatedCard = Color(0xEB112A24)
val EmeraldDarkCardBorder = Color(0x2434D399)     // --line: rgba(52,211,153,.14)
val EmeraldDarkCardShadow = Color(0x59000000)     // --shadow: rgba(0,0,0,.35)
val EmeraldDarkCardGlow = Color.Transparent
val EmeraldDarkTextPrimary = Color(0xFFECFDF5)    // --ink
val EmeraldDarkTextSecondary = Color(0xFF8FB8AA)  // --muted
val EmeraldDarkTextMuted = Color(0xFF6B9488)
val EmeraldDarkAccent = MedMateGlow               // --glow on dark surfaces
val EmeraldDarkAccent2 = MedMateTeal              // --teal
val EmeraldDarkAccentSoft = Color(0xFF122E27)     // --field
val EmeraldDarkButtonText = Color.White           // #FFFFFF on #0F766E -> #14B8A6
val EmeraldDarkButtonGlow = Color(0x590F766E)
val EmeraldDarkTakenBg = Color(0x2410B981)        // rgba(16,185,129,.14)
val EmeraldDarkTakenText = MedMateGlow
val EmeraldDarkBottomNavBg = Color(0xFF0C1916)    // --navbg
val EmeraldDarkBottomNavBorder = Color(0x2434D399)// --navline
val EmeraldDarkRingTrack = Color(0x1F34D399)      // rgba(52,211,153,.12)
val EmeraldDarkRingBar = MedMateGlow
val EmeraldDarkInputBg = Color(0xFF122E27)        // --field
val EmeraldDarkWaveColor = MedMateGlow
val EmeraldDarkWarnBg = Color(0xFF2A2410)         // --warnbg
val EmeraldDarkWarnLine = Color(0xFF6B5A1E)       // --warnline

// ============================================================================
// EYE-COMFORT WARM FILTER & SEMANTIC STATUS TOKENS
// ============================================================================
val EyeComfortWarmOverlay = Color(0x24FFA244)     // rgba(255,162,68,0.14)

val RefillAmberLight = MedMateWarnText
val RefillAmberLightBg = EmeraldLightWarnBg
val RefillAmberDark = MedMateWarn
val RefillAmberDarkBg = EmeraldDarkWarnBg

// Backward-compatible semantic aliases
val TealPrimary = MedMatePrimary
val TealPrimaryLight = MedMateGlow
val TealPrimaryDark = MedMateTealDark
val TealSecondary = MedMateTeal
val MintAccent = MedMateRingEnd

val SoftBackground = EmeraldLightBackground
val SoftSurface = EmeraldLightCard
val SoftSurfaceVariant = EmeraldLightInputBg
val CardBorder = EmeraldLightCardBorder

val TextPrimary = EmeraldLightTextPrimary
val TextSecondary = EmeraldLightTextSecondary
val TextMuted = EmeraldLightTextMuted

val StatusSuccess = MedMateSuccessLight
val StatusSuccessBg = EmeraldLightTakenBg
val StatusWarning = MedMateWarnText
val StatusWarningBg = EmeraldLightWarnBg
val StatusError = MedMateDangerLight
val StatusErrorBg = MedMateDangerLightBg
val StatusPending = Color(0xFF0288D1)
val StatusPendingBg = Color(0xFFE1F5FE)

val DarkBackground = EmeraldDarkBackground
val DarkSurface = EmeraldDarkCard
val DarkSurfaceVariant = EmeraldDarkElevatedCard
val DarkTextPrimary = EmeraldDarkTextPrimary
val DarkTextSecondary = EmeraldDarkTextSecondary
