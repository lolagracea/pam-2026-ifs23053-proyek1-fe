package org.delcom.pam_2026_ifs23053_proyek1_fe.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary              = Brand400,
    onPrimary            = White,
    primaryContainer     = Brand700,
    onPrimaryContainer   = Brand100,

    secondary            = Accent400,
    onSecondary          = Neutral900,
    secondaryContainer   = Color(0xFF164E63),
    onSecondaryContainer = Accent300,

    tertiary             = Success500,
    onTertiary           = White,

    background           = Neutral950,
    onBackground         = Neutral100,

    surface              = Neutral900,
    onSurface            = Neutral100,
    surfaceVariant       = Neutral800,
    onSurfaceVariant     = Neutral400,

    outline              = Neutral700,
    outlineVariant       = Neutral800,

    error                = Error500,
    onError              = White,
    errorContainer       = Color(0xFF7F1D1D),
    onErrorContainer     = Error100
)

private val LightColorScheme = lightColorScheme(
    primary              = Brand500,
    onPrimary            = White,
    primaryContainer     = Brand50,
    onPrimaryContainer   = Brand700,

    secondary            = Accent500,
    onSecondary          = White,
    secondaryContainer   = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF0E7490),

    tertiary             = Success500,
    onTertiary           = White,

    background           = Neutral50,
    onBackground         = Neutral900,

    surface              = White,
    onSurface            = Neutral900,
    surfaceVariant       = Neutral100,
    onSurfaceVariant     = Neutral600,

    outline              = Neutral300,
    outlineVariant       = Neutral200,

    error                = Error500,
    onError              = White,
    errorContainer       = Error100,
    onErrorContainer     = Color(0xFF991B1B)
)

@Composable
fun DelcomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
