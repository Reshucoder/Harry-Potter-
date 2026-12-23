package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GothicDarkColorScheme = darkColorScheme(
    primary = CandleGold,
    onPrimary = ObsidianDeep,
    primaryContainer = AntiqueBrass,
    onPrimaryContainer = ParchmentIvory,
    secondary = HearthAmber,
    onSecondary = ObsidianDeep,
    secondaryContainer = CarvedStone,
    onSecondaryContainer = ParchmentIvory,
    tertiary = SpellUmbra,
    onTertiary = ObsidianDeep,
    background = ObsidianBg,
    onBackground = ParchmentIvory,
    surface = SmokedBasalt,
    onSurface = ParchmentIvory,
    surfaceVariant = CarvedStone,
    onSurfaceVariant = AgedPewter,
    outline = BrassHairline,
    outlineVariant = StoneHighlight,
    error = DangerCrimson,
    onError = ParchmentIvory
)

val AlderwyckShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun AlderwyckTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GothicDarkColorScheme,
        typography = AlderwyckTypography,
        shapes = AlderwyckShapes,
        content = content
    )
}
