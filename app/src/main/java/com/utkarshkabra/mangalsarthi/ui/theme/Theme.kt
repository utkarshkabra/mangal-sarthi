package com.utkarshkabra.mangalsarthi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

val Saffron = Color(0xFFE8710A)
val Maroon = Color(0xFF8E1B2B)
val Cream = Color(0xFFFFFAF3)
val Marigold = Color(0xFFFFC93C)
val LeafGreen = Color(0xFF2E7D32)

private val colors = lightColorScheme(
    primary = Maroon,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF3B0710),
    secondary = Saffron,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE3C9),
    onSecondaryContainer = Color(0xFF4A2300),
    tertiary = LeafGreen,
    background = Cream,
    surface = Cream,
    surfaceVariant = Color(0xFFF7E9DD),
    surfaceContainer = Color(0xFFFBEFE4),
    surfaceContainerHigh = Color(0xFFF7E9DD),
    surfaceContainerLow = Color(0xFFFFF4EA),
)

/** Slightly larger text than default, for elders reading at a busy function. */
private val base = Typography()
private val type = Typography(
    headlineSmall = base.headlineSmall.copy(fontSize = 24.sp),
    titleLarge = base.titleLarge.copy(fontSize = 22.sp),
    titleMedium = base.titleMedium.copy(fontSize = 18.sp),
    bodyLarge = base.bodyLarge.copy(fontSize = 17.sp, lineHeight = 24.sp),
    bodyMedium = base.bodyMedium.copy(fontSize = 15.sp, lineHeight = 21.sp),
    labelLarge = base.labelLarge.copy(fontSize = 15.sp),
)

@Composable
fun MangalTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
