package com.abang.senaman.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

object Palette {
    val bg = Color(0xFF0E1116)
    val surface = Color(0xFF151A21)
    val card = Color(0xFF1C222B)
    val accent = Color(0xFFFF6B2C)
    val accent2 = Color(0xFF2DD4BF)
    val focus = Color(0xFFFFFFFF)
    val text = Color(0xFFF2F4F8)
    val muted = Color(0xFF9AA4B2)
}

/** true bila skrin lebar (TV / tablet landskap): guna side rail + susun atur dua lajur. */
val LocalWide = compositionLocalOf { false }

/** true bila peranti ialah Android TV (kawalan guna remote / D-pad). */
val LocalIsTv = compositionLocalOf { false }

@Composable
fun SenamanTheme(wide: Boolean, isTv: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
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
