package com.abang.senaman.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abang.senaman.ExType
import com.abang.senaman.Exercise
import com.abang.senaman.Program
import kotlinx.coroutines.delay

private enum class Phase { READY, WORK, REST }

private const val READY_SECS = 5

@Composable
fun PlayerScreen(
    program: Program,
    restSecs: Int,
    onExit: () -> Unit,
    onFinish: () -> Unit,
) {
    val wide = LocalWide.current
    val isTv = LocalIsTv.current
    val exercises = program.exercises

    var phase by remember { mutableStateOf(Phase.READY) }
    var index by remember { mutableIntStateOf(0) }
    var remaining by remember { mutableIntStateOf(READY_SECS) }
    var total by remember { mutableIntStateOf(READY_SECS) }
    var paused by remember { mutableStateOf(false) }

    fun workSecs(e: Exercise) = if (e.type == ExType.TIME) e.value else 0

    fun begin(p: Phase, i: Int, secs: Int) {
        phase = p
        index = i
        remaining = secs
        total = secs.coerceAtLeast(1)
    }

    fun goNext() {
        when (phase) {
            Phase.READY -> begin(Phase.WORK, 0, workSecs(exercises[0]))
            Phase.WORK ->
                if (index >= exercises.lastIndex) onFinish()
                else begin(Phase.REST, index, restSecs)
            Phase.REST -> begin(Phase.WORK, index + 1, workSecs(exercises[index + 1]))
        }
    }

    fun goPrev() {
        val target = if (phase == Phase.WORK && index > 0) index - 1 else index
        begin(Phase.WORK, target, workSecs(exercises[target]))
    }

    val repsWork = phase == Phase.WORK && exercises[index].type == ExType.REPS

    // Detik: jalan setiap saat bila tak jeda dan bukan senaman jenis ulangan.
    LaunchedEffect(phase, index, paused) {
        if (paused || repsWork) return@LaunchedEffect
        while (remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        goNext()
    }

    // Senaman yang dipaparkan (semasa, atau yang akan datang bila bersedia/rehat)
    val shownIndex = when (phase) {
        Phase.READY -> 0
        Phase.WORK -> index
        Phase.REST -> index + 1
    }
    val shown = exercises[shownIndex]

    val title = when (phase) {
        Phase.READY -> "Bersedia!"
        Phase.WORK -> shown.name
        Phase.REST -> "Rehat"
    }
    val subtitle = when (phase) {
        Phase.READY -> "Pertama: ${shown.name}"
        Phase.WORK -> shown.tip
        Phase.REST -> "Seterusnya: ${shown.name}"
    }
    val ringColor = when (phase) {
        Phase.WORK -> Palette.accent
        Phase.REST -> Palette.accent2
        Phase.READY -> Color(0xFFFACC15)
    }

    val playFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (isTv) runCatching { playFocus.requestFocus() }
    }

    @Composable
    fun Visual(modifier: Modifier) {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(program.colorA, program.colorB)),
                RoundedCornerShape(28.dp),
            ),
        ) {
            Text(shown.emoji, fontSize = if (wide) 140.sp else 96.sp, modifier = Modifier.align(Alignment.Center))
            Text(
                "Ruang video / animasi senaman",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp),
            )
        }
    }

    @Composable
    fun Timer(size: Dp) {
        if (repsWork) {
            TimerRing(1f, "× ${shown.value}", "ulangan", ringColor, size)
        } else {
            TimerRing(remaining.toFloat() / total, "$remaining", "saat", ringColor, size)
        }
    }

    @Composable
    fun Controls() {
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(Icons.Filled.SkipPrevious, "Sebelum", { goPrev() }, size = 60.dp)
            RoundIconButton(
                if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                if (paused) "Sambung" else "Jeda",
                { paused = !paused },
                modifier = Modifier.focusRequester(playFocus),
                size = 76.dp,
                primary = true,
            )
            RoundIconButton(Icons.Filled.SkipNext, "Seterusnya", { goNext() }, size = 60.dp)
        }
    }

    val doneCount = shownIndex
    val progress = doneCount.toFloat() / exercises.size

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = if (wide) 40.dp else 18.dp, vertical = if (wide) 24.dp else 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(Icons.Filled.Close, "Keluar", onExit, size = 48.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(program.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Senaman ${shownIndex + 1} / ${exercises.size}", fontSize = 13.sp, color = Palette.muted)
            }
            if (paused) {
                Text("⏸ DIJEDA", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Palette.accent)
            }
        }
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = Palette.accent,
            trackColor = Palette.track,
        )
        Spacer(Modifier.height(16.dp))

        if (wide) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(36.dp),
            ) {
                Visual(Modifier.weight(1.15f).fillMaxHeight())
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Text(title, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    Text(subtitle, fontSize = 16.sp, color = Palette.muted, textAlign = TextAlign.Center)
                    Timer(190.dp)
                    if (repsWork) {
                        PrimaryButton("Siap", { goNext() }, icon = Icons.Filled.Check, color = Palette.accent2)
                    }
                    Controls()
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Visual(
                    Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, fontSize = 15.sp, color = Palette.muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Timer(170.dp)
                Spacer(Modifier.height(16.dp))
                if (repsWork) {
                    PrimaryButton("Siap", { goNext() }, icon = Icons.Filled.Check, color = Palette.accent2)
                    Spacer(Modifier.height(16.dp))
                }
                Controls()
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TimerRing(progress: Float, big: String, small: String, color: Color, size: Dp) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 14.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = Palette.track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(stroke),
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(big, fontSize = (size.value * 0.32f).sp, fontWeight = FontWeight.ExtraBold)
            Text(small, fontSize = 14.sp, color = Palette.muted)
        }
    }
}

@Composable
fun DoneScreen(program: Program, onDone: () -> Unit, onRepeat: () -> Unit) {
    val isTv = LocalIsTv.current
    val doneFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (isTv) runCatching { doneFocus.requestFocus() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🎉", fontSize = 80.sp)
        Spacer(Modifier.height(8.dp))
        Text("Tahniah, Abang!", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
        Text("Siap ${program.title}", fontSize = 16.sp, color = Palette.muted)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.width(420.dp)) {
            StatTile("Minit", "${program.minutes}", "⏱️", Modifier.weight(1f))
            StatTile("Kalori", "${program.kcal}", "🔥", Modifier.weight(1f))
            StatTile("Senaman", "${program.exercises.size}", "💪", Modifier.weight(1f))
        }
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PrimaryButton("Selesai", onDone, modifier = Modifier.focusRequester(doneFocus), icon = Icons.Filled.Check)
            PrimaryButton("Ulang", onRepeat, icon = Icons.Filled.Refresh, color = Palette.accent2)
        }
    }
}
