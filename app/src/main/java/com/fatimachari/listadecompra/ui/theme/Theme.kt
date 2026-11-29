package com.fatimachari.listadecompra.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Colores que utiliza la aplicación.
private val ColoresApp = lightColorScheme(
    primary = Principal,
    onPrimary = Blanco,
    primaryContainer = PrincipalClaro,
    onPrimaryContainer = Principal,

    secondary = PrincipalOscuro,
    onSecondary = Blanco,
    secondaryContainer = PrincipalClaro,
    onSecondaryContainer = Principal,

    tertiary = Acento,

    background = Fondo,
    onBackground = Texto,

    surface = Fondo,
    onSurface = Texto,
    surfaceVariant = PrincipalClaro,
    onSurfaceVariant = Gris,

    surfaceContainer = Blanco,
    surfaceContainerLow = Blanco,
    surfaceContainerHigh = Blanco,
    surfaceContainerHighest = Blanco,

    outline = Gris,
    outlineVariant = Borde,
    error = Rojo
)

// Tema principal de la aplicación.
@Composable
fun ListadeCompraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ColoresApp,
        typography = Typography,
        content = content
    )
}