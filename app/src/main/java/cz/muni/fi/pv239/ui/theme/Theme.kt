package cz.muni.fi.pv239.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EduLinkColorScheme = lightColorScheme(
    primary = Blue500,
    onPrimary = White,
    primaryContainer = Cloud100,
    onPrimaryContainer = Blue700,
    secondary = Sky500,
    onSecondary = White,
    tertiary = Teal500,
    onTertiary = White,
    background = Cloud50,
    onBackground = Slate900,
    surface = White,
    onSurface = Slate900,
    surfaceVariant = Cloud100,
    onSurfaceVariant = Slate700,
    outline = Cloud300
)

@Composable
fun EduLinkTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EduLinkColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
