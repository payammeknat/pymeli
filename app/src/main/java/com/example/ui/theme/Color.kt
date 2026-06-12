package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Editorial Aesthetic Core Theme Colors:
// Background: #F7F2FA, Text: #1C1B1F, Primary: #6750A4, Header: White,
// Active banner: bg-[#EADDFF] text-[#21005D], Success Green: #386a20, Border: #CAC4D0
val EditorialPrimary = Color(0xFF6750A4)       // M3 Editorial Purple
val EditorialSecondary = Color(0xFF21005D)     // Dark Editorial Purple
val EditorialTertiary = Color(0xFFEADDFF)      // Light Purple Action/Card
val EditorialBackground = Color(0xFFF7F2FA)    // Soft Sand-Purple Background
val EditorialSurface = Color(0xFFFFFFFF)       // Crisp White Card/Header Surface
val EditorialSurfaceVariant = Color(0xFFF2F0F4) // Soft Gray-Purple
val EditorialBorder = Color(0xFFCAC4D0)        // Neutral Border Outline
val EditorialTextDark = Color(0xFF1C1B1F)      // Editorial Dark Text
val EditorialTextMuted = Color(0xFF49454F)     // Muted Supporting Text
val EditorialSuccessGreen = Color(0xFF386A20)  // Editorial Forest Success Green
val EditorialWarningRed = Color(0xFFB3261E)    // Editorial Crimson Risk Red
val EditorialPillContainer = Color(0xFFE8DEF8)  // Active Navigation Pill Accent
val EditorialNavigationBg = Color(0xFFF3EDF7)   // Soft Bottom Bar Lavender-Gray

// Map existing variables for backwards-compatibility and instant UI transformation:
val ScientificTeal = EditorialSuccessGreen
val IndustrialSlate = EditorialTextMuted
val AcademicCyan = EditorialPrimary

val LightBackground = EditorialBackground
val LightSurface = EditorialSurface

val DarkBackground = Color(0xFF1D1B20)         // Midnight Slate Purple
val DarkSurface = Color(0xFF141218)            // Absolute Onyx
val AccentAmber = Color(0xFFE65100)            // High-Contrast Amber Action Accent

