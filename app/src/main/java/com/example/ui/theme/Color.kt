package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AccentColorOption(
  val key: String,
  val label: String,
  val primaryLight: Color,
  val onPrimaryLight: Color,
  val primaryContainerLight: Color,
  val onPrimaryContainerLight: Color,
  val primaryDark: Color,
  val onPrimaryDark: Color,
  val primaryContainerDark: Color,
  val onPrimaryContainerDark: Color,
) {
  OCEAN_BLUE(
    key = "ocean_blue",
    label = "Ocean Blue",
    primaryLight = Color(0xFF0284C7),
    onPrimaryLight = Color(0xFFFFFFFF),
    primaryContainerLight = Color(0xFFE0F2FE),
    onPrimaryContainerLight = Color(0xFF0C4A6E),
    primaryDark = Color(0xFF38BDF8),
    onPrimaryDark = Color(0xFF082F49),
    primaryContainerDark = Color(0xFF075985),
    onPrimaryContainerDark = Color(0xFFE0F2FE),
  ),
  INDIGO_SLATE(
    key = "indigo_slate",
    label = "Indigo",
    primaryLight = Color(0xFF4F46E5),
    onPrimaryLight = Color(0xFFFFFFFF),
    primaryContainerLight = Color(0xFFE0E7FF),
    onPrimaryContainerLight = Color(0xFF1E1B4B),
    primaryDark = Color(0xFF818CF8),
    onPrimaryDark = Color(0xFF1E1B4B),
    primaryContainerDark = Color(0xFF3730A3),
    onPrimaryContainerDark = Color(0xFFE0E7FF),
  ),
  TEAL_MINT(
    key = "teal_mint",
    label = "Teal",
    primaryLight = Color(0xFF0D9488),
    onPrimaryLight = Color(0xFFFFFFFF),
    primaryContainerLight = Color(0xFFCCFBF1),
    onPrimaryContainerLight = Color(0xFF134E4A),
    primaryDark = Color(0xFF2DD4BF),
    onPrimaryDark = Color(0xFF042F2E),
    primaryContainerDark = Color(0xFF115E59),
    onPrimaryContainerDark = Color(0xFFCCFBF1),
  ),
  FOREST_GREEN(
    key = "forest_green",
    label = "Emerald",
    primaryLight = Color(0xFF059669),
    onPrimaryLight = Color(0xFFFFFFFF),
    primaryContainerLight = Color(0xFFD1FAE5),
    onPrimaryContainerLight = Color(0xFF064E3B),
    primaryDark = Color(0xFF34D399),
    onPrimaryDark = Color(0xFF022C22),
    primaryContainerDark = Color(0xFF065F46),
    onPrimaryContainerDark = Color(0xFFD1FAE5),
  ),
  CORAL_AMBER(
    key = "coral_amber",
    label = "Amber",
    primaryLight = Color(0xFFD97706),
    onPrimaryLight = Color(0xFFFFFFFF),
    primaryContainerLight = Color(0xFFFEF3C7),
    onPrimaryContainerLight = Color(0xFF78350F),
    primaryDark = Color(0xFFFBBF24),
    onPrimaryDark = Color(0xFF451A03),
    primaryContainerDark = Color(0xFF92400E),
    onPrimaryContainerDark = Color(0xFFFEF3C7),
  ),
  ROSE_CORAL(
    key = "rose_coral",
    label = "Coral",
    primaryLight = Color(0xFFE11D48),
    onPrimaryLight = Color(0xFFFFFFFF),
    primaryContainerLight = Color(0xFFFFE4E6),
    onPrimaryContainerLight = Color(0xFF881337),
    primaryDark = Color(0xFFFB7185),
    onPrimaryDark = Color(0xFF4C0519),
    primaryContainerDark = Color(0xFF9F1239),
    onPrimaryContainerDark = Color(0xFFFFE4E6),
  );

  companion object {
    fun fromKey(key: String?): AccentColorOption =
      entries.firstOrNull { it.key == key } ?: OCEAN_BLUE
  }
}

val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightSurfaceContainer = Color(0xFFE2E8F0)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFCBD5E1)
val LightOutlineVariant = Color(0xFFE2E8F0)

val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF111827)
val DarkSurfaceVariant = Color(0xFF1E293B)
val DarkSurfaceContainer = Color(0xFF283548)
val DarkOnSurface = Color(0xFFF8FAFC)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF334155)
val DarkOutlineVariant = Color(0xFF1E293B)

val SemanticSuccess = Color(0xFF10B981)
val SemanticWarning = Color(0xFFF59E0B)
val SemanticError = Color(0xFFEF4444)
