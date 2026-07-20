package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class NoteAppTheme {
    WARM_PAPER,
    SLATE_GRAPHITE,
    MIDNIGHT_BLUE,
    FOREST_MOSS,
    PROFESSIONAL_POLISH
}

private val WarmPaperColorScheme = lightColorScheme(
    primary = WarmPaperPrimary,
    onPrimary = Color.White,
    secondary = WarmPaperSecondary,
    onSecondary = Color.White,
    background = WarmPaperBg,
    onBackground = WarmPaperText,
    surface = WarmPaperSurface,
    onSurface = WarmPaperText,
    surfaceVariant = Color(0xFFF1EDE4),
    onSurfaceVariant = WarmPaperText,
    outline = WarmPaperSecondary
)

private val SlateGraphiteColorScheme = darkColorScheme(
    primary = SlateGraphitePrimary,
    onPrimary = Color.Black,
    secondary = SlateGraphiteSecondary,
    onSecondary = Color.White,
    background = SlateGraphiteBg,
    onBackground = SlateGraphiteText,
    surface = SlateGraphiteSurface,
    onSurface = SlateGraphiteText,
    surfaceVariant = Color(0xFF252528),
    onSurfaceVariant = SlateGraphiteText,
    outline = SlateGraphiteSecondary
)

private val MidnightBlueColorScheme = darkColorScheme(
    primary = MidnightBluePrimary,
    onPrimary = Color.Black,
    secondary = MidnightBlueSecondary,
    onSecondary = Color.White,
    background = MidnightBlueBg,
    onBackground = MidnightBlueText,
    surface = MidnightBlueSurface,
    onSurface = MidnightBlueText,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = MidnightBlueText,
    outline = MidnightBlueSecondary
)

private val ForestMossColorScheme = lightColorScheme(
    primary = ForestMossPrimary,
    onPrimary = Color.White,
    secondary = ForestMossSecondary,
    onSecondary = Color.White,
    background = ForestMossBg,
    onBackground = ForestMossText,
    surface = ForestMossSurface,
    onSurface = ForestMossText,
    surfaceVariant = Color(0xFFE3E8E2),
    onSurfaceVariant = ForestMossText,
    outline = ForestMossSecondary
)

private val ProfessionalPolishColorScheme = lightColorScheme(
    primary = ProfessionalPolishPrimary,
    onPrimary = Color.White,
    secondary = ProfessionalPolishSecondary,
    onSecondary = Color.White,
    background = ProfessionalPolishBg,
    onBackground = ProfessionalPolishText,
    surface = ProfessionalPolishSurface,
    onSurface = ProfessionalPolishText,
    surfaceVariant = ProfessionalPolishSurfaceVariant,
    onSurfaceVariant = ProfessionalPolishDarkTeal,
    outline = ProfessionalPolishSecondary
)

@Composable
fun NoteAppTheme(
    theme: NoteAppTheme = NoteAppTheme.PROFESSIONAL_POLISH,
    content: @Composable () -> Unit
) {
    val colorScheme = when (theme) {
        NoteAppTheme.WARM_PAPER -> WarmPaperColorScheme
        NoteAppTheme.SLATE_GRAPHITE -> SlateGraphiteColorScheme
        NoteAppTheme.MIDNIGHT_BLUE -> MidnightBlueColorScheme
        NoteAppTheme.FOREST_MOSS -> ForestMossColorScheme
        NoteAppTheme.PROFESSIONAL_POLISH -> ProfessionalPolishColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
