package com.example.laboratoria.ui.theme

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
    primary = Gold40, //wazne elementy
    secondary = BlueGrey40, // mniej wazne przyciski
    tertiary = LightBlue80, //mniej mniej wazne przyciski
    background = Blue40, //tło
    surface = BlueGrey40, //elementy pomocnicze (okna itp)
    onPrimary =  DarkGold40,//kolor tekstu w primary
    onSecondary = Grey40,//kolor tekstu na secondary
    onSurface = Grey40,
    onTertiary = Grey42,
    onBackground = Grey40,
)

private val LightColorScheme = lightColorScheme(
    primary = Yellow80,
    secondary = Blue80,
    tertiary = LightBlue80,
    background = LightBlue80,
    surface = Blue80,
    onPrimary = DarkGold40,
    onSecondary = Grey40,
    onSurface = Grey40,
    onTertiary = Grey42,
    onBackground = DarkTeal82,
)


@Composable
fun LaboratoriaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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
