package com.utkarshkabra.mangalsarthi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.utkarshkabra.mangalsarthi.R
import com.utkarshkabra.mangalsarthi.i18n.S

/**
 * The app's colour skins. Kumkum is the default; people pick one when they start the app
 * and can change it any time in Settings.
 */
enum class Skin(
    val code: String,
    val primary: Color,
    val deep: Color,
    val accent: Color,
    val tint: Color,
    val tint2: Color,
) {
    KUMKUM("kum", Color(0xFFA3142F), Color(0xFF6E0B1F), Color(0xFFE89B00), Color(0xFFFDF3EE), Color(0xFFF8E4DC)),
    GENDA("genda", Color(0xFFC9450A), Color(0xFF8A2C05), Color(0xFF7A1FA2), Color(0xFFFFF5EC), Color(0xFFFFE6CF)),
    MOR("mor", Color(0xFF0D6B73), Color(0xFF06414A), Color(0xFFE09A10), Color(0xFFEEF8F7), Color(0xFFD6EEEC));

    companion object {
        fun of(code: String?): Skin = entries.firstOrNull { it.code == code } ?: KUMKUM
    }
}

val LocalSkin = staticCompositionLocalOf { Skin.KUMKUM }

/** The current skin's main colour (kept under its old name so older screens follow the skin). */
val Maroon: Color
    @Composable @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.primary

/** Gold / accent colour of the current skin, for stars and highlights. */
val Accent: Color
    @Composable @ReadOnlyComposable
    get() = LocalSkin.current.accent

val LeafGreen = Color(0xFF2E7D32)
val WhatsAppGreen = Color(0xFF128C4A)
val Muted = Color(0xFF6F5F63)

private fun schemeOf(k: Skin) = lightColorScheme(
    primary = k.primary,
    onPrimary = Color.White,
    primaryContainer = k.tint2,
    onPrimaryContainer = k.deep,
    inversePrimary = k.tint2,
    secondary = k.deep,
    onSecondary = Color.White,
    secondaryContainer = k.tint2,
    onSecondaryContainer = k.deep,
    tertiary = LeafGreen,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE2F2E3),
    onTertiaryContainer = Color(0xFF1B5E20),
    background = Color.White,
    onBackground = Color(0xFF231519),
    surface = Color.White,
    onSurface = Color(0xFF231519),
    surfaceVariant = k.tint2,
    onSurfaceVariant = Muted,
    surfaceTint = Color.Transparent,
    surfaceBright = Color.White,
    surfaceDim = k.tint2,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = k.tint,
    surfaceContainer = k.tint,
    surfaceContainerHigh = k.tint2,
    surfaceContainerHighest = k.tint2,
    outline = Color(0xFFCDBBBF),
    outlineVariant = Color(0xFFEFE4E5),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFDE4E4),
    onErrorContainer = Color(0xFF8C1D18),
)

/** Mukta is made for Devanagari, so Hindi and Marathi read as clearly as English. */
val Mukta = FontFamily(
    Font(R.font.mukta_regular, FontWeight.Normal),
    Font(R.font.mukta_medium, FontWeight.Medium),
    Font(R.font.mukta_semibold, FontWeight.SemiBold),
    Font(R.font.mukta_bold, FontWeight.Bold),
    Font(R.font.mukta_bold, FontWeight.ExtraBold),
)

private val TiroHindi = FontFamily(Font(R.font.tiro_hindi, FontWeight.Normal))
private val TiroMarathi = FontFamily(Font(R.font.tiro_marathi, FontWeight.Normal))

/**
 * Traditional lettering for the app's name and large headings (24 sp and above), in the letter shapes of the
 * chosen language. It has one thickness only, so it is never made bold and small headings stay in Mukta.
 * Its matras reach far above and below the letters: a line needs 1.4 times the letter size.
 */
@Composable
fun headingStyle(size: Int): TextStyle = MaterialTheme.typography.headlineSmall.copy(
    fontFamily = if (S.code == "mr") TiroMarathi else TiroHindi,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = (size * 1.42f).sp,
)

/** Header colour band of the current skin, from its main colour to its deep shade. */
@Composable
fun skinBrush(): Brush = Brush.linearGradient(listOf(LocalSkin.current.primary, LocalSkin.current.deep))

private fun TextStyle.m(size: Int? = null, line: Int? = null): TextStyle = copy(
    fontFamily = Mukta,
    fontSize = size?.sp ?: fontSize,
    lineHeight = line?.sp ?: lineHeight,
)

/** Slightly larger text than default, for elders reading at a busy function. */
private val base = Typography()
private val type = Typography(
    displayLarge = base.displayLarge.m(),
    displayMedium = base.displayMedium.m(),
    displaySmall = base.displaySmall.m(),
    headlineLarge = base.headlineLarge.m(),
    headlineMedium = base.headlineMedium.m(28, 34),
    headlineSmall = base.headlineSmall.m(25, 31),
    titleLarge = base.titleLarge.m(22, 28),
    titleMedium = base.titleMedium.m(17, 23),
    titleSmall = base.titleSmall.m(15, 20),
    bodyLarge = base.bodyLarge.m(16, 22),
    bodyMedium = base.bodyMedium.m(15, 20),
    bodySmall = base.bodySmall.m(14, 19),
    labelLarge = base.labelLarge.m(15, 20),
    labelMedium = base.labelMedium.m(13, 18),
    labelSmall = base.labelSmall.m(12, 16),
)

@Composable
fun MangalTheme(skin: Skin = Skin.KUMKUM, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSkin provides skin) {
        MaterialTheme(colorScheme = schemeOf(skin), typography = type, content = content)
    }
}
