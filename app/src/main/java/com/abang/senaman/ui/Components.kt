package com.abang.senaman.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.abang.senaman.Program

/**
 * Kad yang boleh ditekan DAN nampak fokus bila guna remote TV (D-pad):
 * border putih + sedikit membesar bila difokus.
 */
@Composable
fun FocusCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    color: Color = Palette.card,
    focusScale: Float = 1.05f,
    content: @Composable BoxScope.() -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) focusScale else 1f, label = "focusScale")
    Box(
        modifier = modifier
            .zIndex(if (focused) 1f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .border(BorderStroke(if (focused) 3.dp else 1.dp, if (focused) Palette.focus else Palette.outline), shape)
            .clip(shape)
            .background(color)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
        content = content,
    )
}

/** Kad tanpa klik, tapi boleh difokus supaya D-pad boleh scroll skrin. */
@Composable
fun StaticCard(
    modifier: Modifier = Modifier,
    color: Color = Palette.card,
    content: @Composable BoxScope.() -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .border(BorderStroke(if (focused) 3.dp else 1.dp, if (focused) Palette.focus else Palette.outline), shape)
            .clip(shape)
            .background(color)
            .onFocusChanged { focused = it.isFocused }
            .focusable(),
        content = content,
    )
}

@Composable
fun FocusChip(text: String, selected: Boolean, onClick: () -> Unit, emoji: String? = null) {
    FocusCard(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) Palette.accent else Palette.card,
        focusScale = 1.08f,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (emoji != null) {
                Text(emoji, fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else Palette.text,
            )
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = Palette.text,
    )
}

@Composable
fun StatTile(label: String, value: String, emoji: String, modifier: Modifier = Modifier) {
    StaticCard(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 13.sp, color = Palette.muted)
        }
    }
}

@Composable
fun ProgramCard(program: Program, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FocusCard(onClick = onClick, modifier = modifier.height(170.dp)) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(program.colorA, program.colorB))),
        )
        Text(
            program.emoji,
            fontSize = 64.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp),
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
        ) {
            Text(
                program.title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${program.minutes} min  •  ${program.kcal} kcal  •  ${program.level}",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
fun RoundIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    primary: Boolean = false,
) {
    FocusCard(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = CircleShape,
        color = if (primary) Palette.accent else Palette.card,
        focusScale = 1.12f,
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (primary) Color.White else Palette.text,
            modifier = Modifier
                .align(Alignment.Center)
                .size(size * 0.5f),
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    color: Color = Palette.accent,
) {
    FocusCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color,
        focusScale = 1.06f,
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(10.dp))
            }
            Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
