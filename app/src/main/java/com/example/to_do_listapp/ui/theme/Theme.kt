package com.example.to_do_listapp.ui.theme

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

// Premium color palette
val Indigo = Color(0xFF4F46E5)
val IndigoLight = Color(0xFF6366F1)
val Teal = Color(0xFF0D9488)
val TealLight = Color(0xFF14B8A6)

val DarkGray = Color(0xFF0F172A)
val MediumGray = Color(0xFF1E293B)
val LightGray = Color(0xFF334155)

val White = Color(0xFFFFFFFF)
val OffWhite = Color(0xFFF8FAFC)
val LightSlate = Color(0xFFE2E8F0)

// Priority colors
val PriorityHigh = Color(0xFFEF4444)
val PriorityMedium = Color(0xFFF59E0B)
val PriorityLow = Color(0xFF10B981)

private val DarkColorScheme = darkColorScheme(
    primary = Indigo,
    secondary = Teal,
    background = DarkGray,
    surface = MediumGray,
    onPrimary = White,
    onSecondary = White,
    onBackground = OffWhite,
    onSurface = OffWhite,
    primaryContainer = IndigoLight,
    surfaceVariant = LightGray,
    onSurfaceVariant = LightSlate
)

private val LightColorScheme = lightColorScheme(
    primary = Indigo,
    secondary = Teal,
    background = OffWhite,
    surface = White,
    onPrimary = White,
    onSecondary = White,
    onBackground = DarkGray,
    onSurface = DarkGray,
    primaryContainer = IndigoLight,
    surfaceVariant = LightSlate,
    onSurfaceVariant = LightGray
)

@Composable
fun ToDoListTheme(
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
        content = content
    )
}
