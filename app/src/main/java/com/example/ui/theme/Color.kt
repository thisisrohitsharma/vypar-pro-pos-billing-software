package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Authentic Vyapar-Inspired Commercial Fintech Palette
val VyaparBrandRed = Color(0xFFED1C24)       // Primary Brand Red (Header accents, FAB, active tabs)
val VyaparBrandRedPressed = Color(0xFFD9161E)
val VyaparRedSoftBg = Color(0xFFFEF2F2)

val VyaparDeepNavy = Color(0xFF1E293B)       // Secondary Deep Navy/Charcoal (Headings, high-contrast text)
val VyaparSlateElevated = Color(0xFF334155)

val ActionBlue = Color(0xFF2563EB)           // Secondary Controls ("Add Stock", "Verify UPI", info tags)
val ActionBlueSoftBg = Color(0xFFEFF6FF)
val ActionBlueOnSoft = Color(0xFF1E40AF)

val EmeraldMoneyIn = Color(0xFF059669)       // Deep Emerald: Money In / Paid / Profit
val EmeraldSoftBg = Color(0xFFECFDF5)
val EmeraldDarkText = Color(0xFF065F46)

val AlertCrimsonRed = Color(0xFFDC2626)      // Alert Red: Udhaar / Overdue / Low Stock
val AlertRedSoftBg = Color(0xFFFEF2F2)
val AlertRedDarkText = Color(0xFF991B1B)

val WhatsAppGreen = Color(0xFF25D366)        // Official WhatsApp Direct Send
val AmberWarning = Color(0xFFD97706)
val AmberSoftBg = Color(0xFFFFFBEB)
val AmberDarkText = Color(0xFF92400E)

val AppCanvasGray = Color(0xFFF1F5F9)        // Clean App Canvas
val CrispWhiteCard = Color(0xFFFFFFFF)       // Crisp Flat Cards
val SubtleSurface = Color(0xFFF8FAFC)
val HairlineBorder = Color(0xFFE2E8F0)       // 1dp hairline card borders
val StrongHairline = Color(0xFFCBD5E1)
val TextPrimaryCharcoal = Color(0xFF1E293B)
val TextSecondarySlate = Color(0xFF475569)
val TextMutedSlate = Color(0xFF64748B)

// Legacy aliases so existing imports compile cleanly while using the authentic Vyapar palette
val DeepSlateNavy = VyaparDeepNavy
val SlateNavyElevated = VyaparSlateElevated
val RoyalFintechBlue = ActionBlue
val RoyalBlueContainer = ActionBlueSoftBg
val CrimsonUdhaar = AlertCrimsonRed
val CrimsonSoftBg = AlertRedSoftBg
val CrimsonDarkText = AlertRedDarkText
val AmberPartial = AmberWarning
val CoolLightGrayBg = AppCanvasGray
val PureWhiteSurface = CrispWhiteCard
val SubtleSlateSurface = SubtleSurface
val BorderSlate = HairlineBorder
