package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SkyCubColorScheme = lightColorScheme(
    primary = ApricotPrimary,
    onPrimary = Color.White,
    primaryContainer = ApricotContainer,
    onPrimaryContainer = OnApricotContainer,
    secondary = SkySecondary,
    onSecondary = Color.White,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = OnSkyContainer,
    tertiary = MeadowTertiary,
    onTertiary = Color.White,
    tertiaryContainer = MeadowContainer,
    onTertiaryContainer = OnMeadowContainer,
    background = CreamPaper,
    onBackground = DeepCocoa,
    surface = SoftCloudSurface,
    onSurface = DeepCocoa,
    surfaceVariant = WarmLinen,
    onSurfaceVariant = MutedCocoa,
    outline = GentleOutline,
    outlineVariant = LinenBorder
)

val SkyCubShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp)
)

@Composable
fun SkyCubTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SkyCubColorScheme,
        typography = SkyCubTypography,
        shapes = SkyCubShapes,
        content = content
    )
}
