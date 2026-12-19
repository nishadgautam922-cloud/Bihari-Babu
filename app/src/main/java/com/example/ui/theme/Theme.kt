package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = TerracottaOnPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = IndigoSecondary,
    onSecondary = IndigoOnSecondary,
    secondaryContainer = IndigoContainer,
    onSecondaryContainer = IndigoOnContainer,
    tertiary = MarigoldTertiary,
    onTertiary = MarigoldOnTertiary,
    tertiaryContainer = MarigoldContainer,
    onTertiaryContainer = MarigoldOnContainer,
    background = WarmCreamBackground,
    onBackground = WarmCreamOnBackground,
    surface = WarmCreamSurface,
    onSurface = WarmCreamOnBackground,
    surfaceVariant = WarmCreamSurfaceVariant,
    onSurfaceVariant = WarmCreamOnSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaDarkPrimary,
    onPrimary = TerracottaDarkOnPrimary,
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = TerracottaDarkOnContainer,
    secondary = IndigoDarkSecondary,
    onSecondary = IndigoDarkOnSecondary,
    secondaryContainer = IndigoDarkContainer,
    onSecondaryContainer = IndigoDarkOnContainer,
    tertiary = MarigoldDarkTertiary,
    onTertiary = MarigoldDarkOnTertiary,
    tertiaryContainer = MarigoldDarkContainer,
    onTertiaryContainer = MarigoldDarkOnContainer,
    background = DarkClayBackground,
    onBackground = DarkClayOnBackground,
    surface = DarkClaySurface,
    onSurface = DarkClayOnBackground,
    surfaceVariant = DarkClaySurfaceVariant,
    onSurfaceVariant = DarkClayOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val BihariBabuShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BihariBabuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BihariBabuTypography,
        shapes = BihariBabuShapes,
        content = content
    )
}
