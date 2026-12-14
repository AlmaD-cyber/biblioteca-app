package com.biblioteca.shared.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// Paleta tomada del diseño: fondo azul oscuro y acento ámbar
val Fondo = Color(0xFF131622)
val Tarjeta = Color(0xFF22263A)
val Chip = Color(0xFF3B4058)
val Ambar = Color(0xFFF2B342)
val Texto = Color(0xFFF3F1FA)
val TextoSuave = Color(0xFFA9AEC6)
val TextoSobreAmbar = Color(0xFF1B1B1B)

/** Misma tipografía de Material pero con la fuente normal del sistema (sin sans-serif especial). */
private fun tipografia(): Typography {
    val base = Typography()
    val f = FontFamily.Default
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = f),
        displayMedium = base.displayMedium.copy(fontFamily = f),
        displaySmall = base.displaySmall.copy(fontFamily = f),
        headlineLarge = base.headlineLarge.copy(fontFamily = f),
        headlineMedium = base.headlineMedium.copy(fontFamily = f),
        headlineSmall = base.headlineSmall.copy(fontFamily = f),
        titleLarge = base.titleLarge.copy(fontFamily = f),
        titleMedium = base.titleMedium.copy(fontFamily = f),
        titleSmall = base.titleSmall.copy(fontFamily = f),
        bodyLarge = base.bodyLarge.copy(fontFamily = f),
        bodyMedium = base.bodyMedium.copy(fontFamily = f),
        bodySmall = base.bodySmall.copy(fontFamily = f),
        labelLarge = base.labelLarge.copy(fontFamily = f),
        labelMedium = base.labelMedium.copy(fontFamily = f),
        labelSmall = base.labelSmall.copy(fontFamily = f)
    )
}

@Composable
fun BibliotecaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Ambar,
            onPrimary = TextoSobreAmbar,
            background = Fondo,
            onBackground = Texto,
            surface = Fondo,
            onSurface = Texto,
            surfaceVariant = Tarjeta,
            onSurfaceVariant = TextoSuave,
            secondaryContainer = Chip,
            onSecondaryContainer = Texto,
            outline = Chip,
            error = Color(0xFFFF8A80)
        ),
        typography = tipografia()
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Fondo, contentColor = Texto) {
            content()
        }
    }
}
