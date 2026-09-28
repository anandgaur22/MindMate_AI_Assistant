package com.anandgaur.mindmateassistant.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ---- Brand palette (indigo → violet → purple → magenta) ----
val BrandIndigo = Color(0xFF6366F1)
val BrandViolet = Color(0xFF8B5CF6)
val BrandPurple = Color(0xFFA855F7)
val BrandMagenta = Color(0xFFD946EF)

// ---- Light scheme ----
val LightPrimary = Color(0xFF5A4BE0)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE6E1FF)
val LightOnPrimaryContainer = Color(0xFF190B4D)
val LightSecondary = Color(0xFF7C5CE6)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFEDE6FF)
val LightOnSecondaryContainer = Color(0xFF221049)
val LightTertiary = Color(0xFFC026D3)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFBDDFF)
val LightOnTertiaryContainer = Color(0xFF3A0A44)
val LightBackground = Color(0xFFF7F6FE)
val LightOnBackground = Color(0xFF1A1730)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF1A1730)
val LightSurfaceVariant = Color(0xFFEAE7F8)
val LightOnSurfaceVariant = Color(0xFF605B7A)
val LightOutline = Color(0xFFC9C4E4)
val LightOutlineVariant = Color(0xFFE4E0F4)
val LightError = Color(0xFFDC2626)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFE1E1)
val LightOnErrorContainer = Color(0xFF5A0A0A)

// ---- Dark scheme ----
val DarkPrimary = Color(0xFFBBB0FF)
val DarkOnPrimary = Color(0xFF261568)
val DarkPrimaryContainer = Color(0xFF3C2E8A)
val DarkOnPrimaryContainer = Color(0xFFE6E1FF)
val DarkSecondary = Color(0xFFCFC1FF)
val DarkOnSecondary = Color(0xFF2C1A5E)
val DarkSecondaryContainer = Color(0xFF3E2E78)
val DarkOnSecondaryContainer = Color(0xFFEDE6FF)
val DarkTertiary = Color(0xFFF3ADFF)
val DarkOnTertiary = Color(0xFF54105F)
val DarkTertiaryContainer = Color(0xFF7A2A86)
val DarkOnTertiaryContainer = Color(0xFFFBDDFF)
val DarkBackground = Color(0xFF0E0B1A)
val DarkOnBackground = Color(0xFFECEAF8)
val DarkSurface = Color(0xFF17132A)
val DarkOnSurface = Color(0xFFECEAF8)
val DarkSurfaceVariant = Color(0xFF2A2542)
val DarkOnSurfaceVariant = Color(0xFFBBB4D6)
val DarkOutline = Color(0xFF463F66)
val DarkOutlineVariant = Color(0xFF2E2A46)
val DarkError = Color(0xFFFF6B6B)
val DarkOnError = Color(0xFF470B0B)
val DarkErrorContainer = Color(0xFF5C1A1A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)

// ---- Fixed brand gradients (buttons, the user bubble, badges) ----
val BrandGradient = Brush.linearGradient(listOf(BrandIndigo, BrandViolet, BrandPurple))
val BrandGradientVivid = Brush.linearGradient(listOf(BrandViolet, BrandPurple, BrandMagenta))

// Soft glow tints for the ambient background.
val GlowViolet = BrandViolet.copy(alpha = 0.20f)
val GlowIndigo = BrandIndigo.copy(alpha = 0.18f)
val GlowMagenta = BrandMagenta.copy(alpha = 0.14f)
