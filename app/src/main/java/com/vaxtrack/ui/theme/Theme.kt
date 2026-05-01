package com.vaxtrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import com.vaxtrack.R

// ─── Google Fonts ────────────────────────────────────────────────────────────

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val MontserratFont = GoogleFont("Montserrat")

val MontserratFontFamily = FontFamily(
    Font(googleFont = MontserratFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = MontserratFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = MontserratFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = MontserratFont, fontProvider = provider, weight = FontWeight.Bold),
)

// ─── Palette Santé Publique ──────────────────────────────────────────────────

// Bleu médical - couleur primaire
val MedicalBlue = Color(0xFF0277BD)
val MedicalBlueLight = Color(0xFF58A5F0)
val MedicalBlueDark = Color(0xFF004C8C)
val OnMedicalBlue = Color(0xFFFFFFFF)
val MedicalBlueContainer = Color(0xFFC9E6FF)
val OnMedicalBlueContainer = Color(0xFF001E30)

// Cyan pur - couleur secondaire
val MedicalCyan = Color(0xFF00838F)
val MedicalCyanContainer = Color(0xFF97F0FF)
val OnMedicalCyan = Color(0xFFFFFFFF)
val OnMedicalCyanContainer = Color(0xFF001F24)

// Vert santé - couleur tertiaire
val HealthGreen = Color(0xFF2E7D32)
val HealthGreenContainer = Color(0xFFB8F5B1)
val OnHealthGreen = Color(0xFFFFFFFF)
val OnHealthGreenContainer = Color(0xFF002105)

// Couleurs neutres
val SurgicalWhite = Color(0xFFF8FDFF)
val LightSurface = Color(0xFFEBF4FC)
val OnSurface = Color(0xFF001F25)
val SurfaceVariant = Color(0xFFDCE3E9)
val OnSurfaceVariant = Color(0xFF40484D)
val Outline = Color(0xFF70787D)

// Erreur
val ErrorRed = Color(0xFFBA1A1A)
val ErrorContainer = Color(0xFFFFDAD6)

// ─── Color Schemes ───────────────────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    primary = MedicalBlue,
    onPrimary = OnMedicalBlue,
    primaryContainer = MedicalBlueContainer,
    onPrimaryContainer = OnMedicalBlueContainer,
    secondary = MedicalCyan,
    onSecondary = OnMedicalCyan,
    secondaryContainer = MedicalCyanContainer,
    onSecondaryContainer = OnMedicalCyanContainer,
    tertiary = HealthGreen,
    onTertiary = OnHealthGreen,
    tertiaryContainer = HealthGreenContainer,
    onTertiaryContainer = OnHealthGreenContainer,
    error = ErrorRed,
    errorContainer = ErrorContainer,
    background = SurgicalWhite,
    onBackground = OnSurface,
    surface = SurgicalWhite,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
)

private val DarkColorScheme = darkColorScheme(
    primary = MedicalBlueLight,
    onPrimary = Color(0xFF003352),
    primaryContainer = MedicalBlueDark,
    onPrimaryContainer = MedicalBlueContainer,
    secondary = Color(0xFF4FD8EB),
    onSecondary = Color(0xFF00363D),
    secondaryContainer = Color(0xFF004F58),
    onSecondaryContainer = MedicalCyanContainer,
    tertiary = Color(0xFF9DEBB6),
    onTertiary = Color(0xFF00391A),
    background = Color(0xFF001F25),
    onBackground = Color(0xFFA6EEFF),
    surface = Color(0xFF001F25),
    onSurface = Color(0xFFA6EEFF),
)

// ─── Typography ──────────────────────────────────────────────────────────────

val VaxTrackTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
)

// ─── Shapes ──────────────────────────────────────────────────────────────────

val VaxTrackShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// ─── Theme Composable ────────────────────────────────────────────────────────

@Composable
fun VaxTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VaxTrackTypography,
        shapes = VaxTrackShapes,
        content = content
    )
}
