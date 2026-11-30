package com.abang.senaman.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

object Palette {
    val bg = Color(0xFFFFF1F5)
    val surface = Color(0xFFFFFFFF)
    val card = Color(0xFFFFFFFF)
    val track = Color(0xFFFFDCE6)
    val outline = Color(0xFFFFE3EB)
    val accent = Color(0xFFF0608A)
    val accent2 = Color(0xFF1FA894)
    val focus = Color(0xFF3B2A4A)
    val text = Color(0xFF2B2430)
    val muted = Color(0xFF8A7F93)
}

/** true bila skrin lebar (TV / tablet landskap): guna side rail + susun atur dua lajur. */
val LocalWide = compositionLocalOf { false }

/** true bila peranti ialah Android TV (kawalan guna remote / D-pad). */
val LocalIsTv = compositionLocalOf { false }

@Composable
fun SenamanTheme(wide: Boolean, isTv: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.accent,
            onPrimary = Color.White,
            secondary = Palette.accent2,
            background = Palette.bg,
            onBackground = Palette.text,
            surface = Palette.surface,
            onSurface = Palette.text,
        ),
    ) {
        CompositionLocalProvider(LocalWide provides wide, LocalIsTv provides isTv) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Palette.bg,
                contentColor = Palette.text,
                content = content,
            )
        }
    }
}
