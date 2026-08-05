package com.qdpay.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = QdpayBlue,
    onPrimary = Color.White,
    primaryContainer = QdpayBlueDeep,
    onPrimaryContainer = QdpayOnDark,
    secondary = QdpayTeal,
    onSecondary = Color(0xFF00332C),
    secondaryContainer = QdpayTealDeep,
    onSecondaryContainer = QdpayOnDark,
    background = QdpayBackgroundDark,
    onBackground = QdpayOnDark,
    surface = QdpaySurfaceDark,
    onSurface = QdpayOnDark,
    surfaceVariant = QdpaySurfaceVariantDark,
    onSurfaceVariant = QdpayOnDark,
    outline = QdpayOutlineDark,
    error = QdpayError,
    onError = Color(0xFF3B0907)
)

private val LightColors = lightColorScheme(
    primary = QdpayBlueOnLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FF),
    onPrimaryContainer = Color(0xFF0A2A6B),
    secondary = QdpayTealOnLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFF4EE),
    onSecondaryContainer = Color(0xFF04372F),
    background = QdpayBackgroundLight,
    onBackground = QdpayOnLight,
    surface = Color.White,
    onSurface = QdpayOnLight,
    error = QdpayErrorOnLight
)

/** The mark's own blue-to-teal glow, for hero surfaces (balance card, primary CTAs, splash accent). */
object QdpayBrand {
    val heroGradient = Brush.linearGradient(listOf(QdpayBlue, QdpayTeal))
}

@Composable
fun QDpayTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QdpayTypography,
        content = content
    )
}
