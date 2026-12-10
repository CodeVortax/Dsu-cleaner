package com.dsu.cleaner

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Same seed palette as Dsu Snap: electric blue, expressive teal, warm orange.
private val Primary = Color(0xFF0066FF)
private val PrimaryContainer = Color(0xFFD6E3FF)
private val OnPrimaryContainer = Color(0xFF001A41)
private val PrimaryDark = Color(0xFFADC6FF)
private val PrimaryContainerDark = Color(0xFF004494)
private val OnPrimaryContainerDark = Color(0xFFD6E3FF)

private val Secondary = Color(0xFF00BFA5)
private val SecondaryContainer = Color(0xFFB2FFF0)
private val OnSecondaryContainer = Color(0xFF002019)
private val SecondaryDark = Color(0xFF4FDBC7)
private val SecondaryContainerDark = Color(0xFF005142)
private val OnSecondaryContainerDark = Color(0xFFB2FFF0)

private val Tertiary = Color(0xFFFF6D00)
private val TertiaryContainer = Color(0xFFFFDBCF)
private val OnTertiaryContainer = Color(0xFF341100)
private val TertiaryDark = Color(0xFFFFB599)
private val TertiaryContainerDark = Color(0xFF793200)
private val OnTertiaryContainerDark = Color(0xFFFFDBCF)

private val Error = Color(0xFFBA1A1A)
private val ErrorContainer = Color(0xFFFFDAD6)
private val OnErrorContainer = Color(0xFF410002)
private val ErrorDark = Color(0xFFFFB4AB)
private val ErrorContainerDark = Color(0xFF93000A)
private val OnErrorContainerDark = Color(0xFFFFDAD6)

private val Background = Color(0xFFFDFCFF)
private val OnBackground = Color(0xFF1A1C1E)
private val SurfaceVariant = Color(0xFFE0E2EC)
private val OnSurfaceVariant = Color(0xFF44474E)
private val Outline = Color(0xFF74777F)
private val OutlineVariant = Color(0xFFC4C6D0)
private val SurfaceContainerLowest = Color(0xFFFFFFFF)
private val SurfaceContainerLow = Color(0xFFF7F8FC)
private val SurfaceContainer = Color(0xFFF1F2F6)
private val SurfaceContainerHigh = Color(0xFFEBECF0)
private val SurfaceContainerHighest = Color(0xFFE5E6EA)

private val BackgroundDark = Color(0xFF1A1C1E)
private val OnBackgroundDark = Color(0xFFE3E2E6)
private val SurfaceVariantDark = Color(0xFF44474E)
private val OnSurfaceVariantDark = Color(0xFFC4C6D0)
private val OutlineDark = Color(0xFF8E9099)
private val OutlineVariantDark = Color(0xFF44474E)
private val SurfaceContainerLowestDark = Color(0xFF0F1113)
private val SurfaceContainerLowDark = Color(0xFF1A1C1E)
private val SurfaceContainerDark = Color(0xFF1E2022)
private val SurfaceContainerHighDark = Color(0xFF292A2D)
private val SurfaceContainerHighestDark = Color(0xFF333538)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = Color.White,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = Color.White,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    error = Error,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Background,
    onSurface = OnBackground,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
)

private val DarkColors = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = Color(0xFF002E69),
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = Color(0xFF00382D),
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = Color(0xFF552100),
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    error = ErrorDark,
    onError = Color(0xFF690005),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = BackgroundDark,
    onSurface = OnBackgroundDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
)

/** Material 3 Expressive shapes, matching Dsu Snap. */
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)

object CleanerShapes {
    val Card = RoundedCornerShape(18.dp)
    val Chip = RoundedCornerShape(10.dp)
}

object CleanerGradients {
    val Primary = listOf(Color(0xFF0066FF), Color(0xFF00AAFF))
    val Secondary = listOf(Color(0xFF00BFA5), Color(0xFF00E5CC))
    val Error = listOf(Color(0xFFFF5252), Color(0xFFFF8A80))
    val Warning = listOf(Color(0xFFFF9800), Color(0xFFFFCC80))
}

@OptIn(ExperimentalTextApi::class)
private fun googleSansFlex(weight: Int, width: Float = 100f, rounding: Float = 100f) = FontFamily(
    Font(
        resId = R.font.google_sans_flex_variable,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(weight),
            FontVariation.width(width),
            FontVariation.Setting("ROND", rounding),
        ),
    ),
)

private val DisplayFont = googleSansFlex(weight = 950, width = 85f, rounding = 100f)
private val HeadlineFont = googleSansFlex(weight = 700, width = 115f, rounding = 60f)
private val BodyFont = googleSansFlex(weight = 450, width = 100f, rounding = 0f)

private val ExpressiveTypography = Typography(
    displayLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Normal, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.25).sp),
    displayMedium = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Normal, fontSize = 45.sp, lineHeight = 52.sp),
    displaySmall = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Normal, fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    bodyLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    labelLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DsuCleanerTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        motionScheme = MotionScheme.expressive(),
        typography = ExpressiveTypography,
        shapes = ExpressiveShapes,
        content = content,
    )
}
