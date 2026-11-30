package com.abang.senaman.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abang.senaman.Categories
import com.abang.senaman.PlanCurrentDay
import com.abang.senaman.PlanDays
import com.abang.senaman.planProgram
import com.abang.senaman.ExType
import com.abang.senaman.Program
import com.abang.senaman.SampleHistory
import com.abang.senaman.SampleWeek
import java.time.LocalDate

@Composable
private fun pagePadding(): PaddingValues {
    val wide = LocalWide.current
    return PaddingValues(
        horizontal = if (wide) 40.dp else 20.dp,
        vertical = if (wide) 28.dp else 20.dp,
    )
}

// ---------------------------------------------------------------- UTAMA

@Composable
fun HomeScreen(
    programs: List<Program>,
    onProgram: (Program) -> Unit,
    onCategory: (String?) -> Unit,
    onOpenPlan: () -> Unit,
) {
    val wide = LocalWide.current
    val isTv = LocalIsTv.current
    val heroFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (isTv) runCatching { heroFocus.requestFocus() }
    }
    val today = planProgram(PlanCurrentDay) ?: programs.first()
    val todayIndex = LocalDate.now().dayOfWeek.value - 1

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = pagePadding(),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Salam, Abang 👋", fontSize = if (wide) 30.sp else 26.sp, fontWeight = FontWeight.Bold)
                    Text("Jom bersenam hari ni", fontSize = 15.sp, color = Palette.muted)
                }
                Box(
                    Modifier
                        .background(Palette.card, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text("🔥 3 hari berturut", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Jalur minggu
        item {
            StaticCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SampleWeek.forEachIndexed { i, (day, min) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                day,
                                fontSize = 12.sp,
                                color = if (i == todayIndex) Palette.accent else Palette.muted,
                                fontWeight = if (i == todayIndex) FontWeight.Bold else FontWeight.Normal,
                            )
                            Spacer(Modifier.height(8.dp))
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .then(if (i == todayIndex) Modifier.border(2.dp, Palette.accent, CircleShape) else Modifier)
                                    .background(if (min > 0) Palette.accent else Palette.track, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (min > 0) Text("✓", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }

        // Cabaran 28 hari
        item {
            FocusCard(
                onClick = { onProgram(today) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (wide) 230.dp else 210.dp)
                    .focusRequester(heroFocus),
                shape = RoundedCornerShape(28.dp),
                focusScale = 1.02f,
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(today.colorA, today.colorB))),
                )
                Text(
                    today.emoji,
                    fontSize = if (wide) 120.sp else 80.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 28.dp),
                )
                Column(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 24.dp),
                ) {
                    Text("CABARAN 28 HARI", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
                    Spacer(Modifier.height(4.dp))
                    Text("Hari $PlanCurrentDay", fontSize = if (wide) 34.sp else 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(today.title, fontSize = 15.sp, color = Color.White.copy(alpha = 0.95f))
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (PlanCurrentDay - 1) / PlanDays.toFloat() },
                        modifier = Modifier
                            .width(if (wide) 280.dp else 190.dp)
                            .height(6.dp),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("${PlanCurrentDay - 1} daripada $PlanDays hari siap", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .background(Color.White, RoundedCornerShape(50))
                            .padding(horizontal = 22.dp, vertical = 9.dp),
                    ) {
                        Text("▶  Mula hari ini", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Palette.accent)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatTile("Minit minggu ini", "102", "⏱️", Modifier.weight(1f))
                StatTile("Kalori dibakar", "830", "🔥", Modifier.weight(1f))
                StatTile("Sesi selesai", "7", "✅", Modifier.weight(1f))
            }
        }

        item {
            FocusCard(onClick = onOpenPlan, modifier = Modifier.fillMaxWidth(), focusScale = 1.02f) {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("📅", fontSize = 28.sp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Lihat pelan 28 hari", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("Jadual latihan setiap hari, termasuk hari rehat", fontSize = 13.sp, color = Palette.muted)
                    }
                    Text("›", fontSize = 26.sp, color = Palette.muted)
                }
            }
        }

        item { SectionTitle("Fokus badan") }
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 6.dp),
            ) {
                items(Categories) { c ->
                    FocusChip(c.name, selected = false, onClick = { onCategory(c.name) }, emoji = c.emoji)
                }
            }
        }

        programRow("Pilates untuk anda", programs.filter { it.category in listOf("Pilates", "Perut", "Lengan", "Kaki") }, wide, onProgram)
        programRow("Yoga & regangan", programs.filter { it.category in listOf("Yoga", "Regangan") }, wide, onProgram)
        programRow("Kardio ringan", programs.filter { it.category == "Kardio" }, wide, onProgram)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.programRow(
    title: String,
    list: List<Program>,
    wide: Boolean,
    onProgram: (Program) -> Unit,
) {
    if (list.isEmpty()) return
    item { SectionTitle(title) }
    item {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 4.dp),
        ) {
            items(list) { p ->
                ProgramCard(p, onClick = { onProgram(p) }, modifier = Modifier.width(if (wide) 300.dp else 250.dp))
            }
        }
    }
}

// ---------------------------------------------------------------- PELAN 28 HARI

@Composable
fun PlanScreen(onProgram: (Program) -> Unit) {
    val today = planProgram(PlanCurrentDay)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = pagePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text("Cabaran 28 Hari", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Pilates, yoga dan kardio ringan. Hari ke-7 setiap minggu ialah hari rehat.", fontSize = 14.sp, color = Palette.muted)
            }
        }
        item {
            StaticCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("Hari $PlanCurrentDay daripada $PlanDays", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (PlanCurrentDay - 1) / PlanDays.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = Palette.accent,
                        trackColor = Palette.track,
                    )
                }
            }
        }
        if (today != null) {
            item {
                PrimaryButton(
                    "Mula Hari $PlanCurrentDay: ${today.title}",
                    onClick = { onProgram(today) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Filled.PlayArrow,
                )
            }
        }
        items(4) { w ->
            Column {
                Text("Minggu ${w + 1}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Palette.muted)
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.widthIn(max = 560.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (d in 1..7) DayCell(w * 7 + d, onProgram)
                }
            }
        }
        item {
            Text(
                "Kemajuan hari adalah contoh buat masa ni. Nanti disambung ke rekod sebenar.",
                fontSize = 12.sp,
                color = Palette.muted,
            )
        }
    }
}

@Composable
private fun RowScope.DayCell(day: Int, onProgram: (Program) -> Unit) {
    val program = planProgram(day)
    val done = day < PlanCurrentDay
    val isToday = day == PlanCurrentDay
    FocusCard(
        onClick = { program?.let(onProgram) },
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f),
        shape = CircleShape,
        color = when {
            done -> Palette.accent
            isToday -> Palette.accent2
            else -> Palette.card
        },
        focusScale = 1.1f,
    ) {
        Text(
            if (program == null) "💤" else if (done) "✓" else "$day",
            modifier = Modifier.align(Alignment.Center),
            color = if (done || isToday) Color.White else Palette.text,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
    }
}

// ---------------------------------------------------------------- PROGRAM

@Composable
fun ProgramsScreen(
    programs: List<Program>,
    category: String?,
    onCategory: (String?) -> Unit,
    onProgram: (Program) -> Unit,
) {
    val list = if (category == null) programs else programs.filter { it.category == category }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(300.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = pagePadding(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text("Program Senaman", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 6.dp),
                ) {
                    item { FocusChip("Semua", category == null, { onCategory(null) }) }
                    items(Categories) { c ->
                        FocusChip(c.name, category == c.name, { onCategory(c.name) }, c.emoji)
                    }
                }
            }
        }
        if (list.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                StaticCard(Modifier.fillMaxWidth()) {
                    Text(
                        "Belum ada program dalam kategori ini.",
                        modifier = Modifier.padding(24.dp),
                        color = Palette.muted,
                    )
                }
            }
        }
        items(list) { p ->
            ProgramCard(p, onClick = { onProgram(p) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

// ---------------------------------------------------------------- BUTIRAN

@Composable
fun DetailScreen(program: Program, onBack: () -> Unit, onStart: () -> Unit) {
    val wide = LocalWide.current
    val isTv = LocalIsTv.current
    val startFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (isTv) runCatching { startFocus.requestFocus() }
    }

    @Composable
    fun Header(modifier: Modifier = Modifier) {
        Column(modifier) {
            RoundIconButton(Icons.Filled.ArrowBack, "Kembali", onBack, size = 52.dp)
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(if (wide) 160.dp else 150.dp)
                    .background(
                        Brush.linearGradient(listOf(program.colorA, program.colorB)),
                        RoundedCornerShape(26.dp),
                    ),
            ) {
                Text(program.emoji, fontSize = 88.sp, modifier = Modifier.align(Alignment.Center))
            }
            Spacer(Modifier.height(16.dp))
            Text(program.title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text(program.subtitle, fontSize = 15.sp, color = Palette.muted)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("Minit", "${program.minutes}", "⏱️", Modifier.weight(1f))
                StatTile("Kalori", "${program.kcal}", "🔥", Modifier.weight(1f))
                StatTile("Tahap", program.level, "📈", Modifier.weight(1f))
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                "Mula Senaman",
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(startFocus),
                icon = Icons.Filled.PlayArrow,
            )
        }
    }

    @Composable
    fun ExerciseRow(index: Int, name: String, emoji: String, detail: String) {
        FocusCard(onClick = {}, modifier = Modifier.fillMaxWidth(), focusScale = 1.02f) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(34.dp)
                        .background(Palette.track, CircleShape),
                ) {
                    Text("${index + 1}", modifier = Modifier.align(Alignment.Center), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(14.dp))
                Text(emoji, fontSize = 26.sp)
                Spacer(Modifier.width(12.dp))
                Text(name, modifier = Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(detail, fontSize = 15.sp, color = Palette.accent2, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (wide) {
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            Header(
                Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
            )
            LazyColumn(
                modifier = Modifier.weight(0.58f),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { SectionTitle("${program.exercises.size} senaman") }
                items(program.exercises.size) { i ->
                    val e = program.exercises[i]
                    ExerciseRow(i, e.name, e.emoji, if (e.type == ExType.TIME) "${e.value} saat" else "× ${e.value}")
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = pagePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Header() }
            item { Spacer(Modifier.height(6.dp)) }
            item { SectionTitle("${program.exercises.size} senaman") }
            items(program.exercises.size) { i ->
                val e = program.exercises[i]
                ExerciseRow(i, e.name, e.emoji, if (e.type == ExType.TIME) "${e.value} saat" else "× ${e.value}")
            }
        }
    }
}

// ---------------------------------------------------------------- KEMAJUAN

@Composable
fun ProgressScreen() {
    val todayIndex = LocalDate.now().dayOfWeek.value - 1 // Isnin = 0
    val maxMin = (SampleWeek.maxOf { it.second }).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = pagePadding(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { Text("Kemajuan", fontSize = 28.sp, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatTile("Hari berturut", "3", "🔥", Modifier.weight(1f))
                StatTile("Jumlah sesi", "24", "✅", Modifier.weight(1f))
                StatTile("Jumlah minit", "310", "⏱️", Modifier.weight(1f))
            }
        }
        item {
            StaticCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("Minit minggu ini", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        SampleWeek.forEachIndexed { i, (day, min) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(if (min > 0) "$min" else "", fontSize = 12.sp, color = Palette.muted)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier
                                        .width(26.dp)
                                        .height((6 + 90 * min / maxMin).dp)
                                        .background(
                                            if (i == todayIndex) Palette.accent else Palette.accent2.copy(alpha = 0.7f),
                                            RoundedCornerShape(8.dp),
                                        ),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    day,
                                    fontSize = 12.sp,
                                    color = if (i == todayIndex) Palette.accent else Palette.muted,
                                    fontWeight = if (i == todayIndex) FontWeight.Bold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }
        item { SectionTitle("Sejarah terkini") }
        items(SampleHistory) { h ->
            FocusCard(onClick = {}, modifier = Modifier.fillMaxWidth(), focusScale = 1.02f) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(h.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(h.whenText, fontSize = 13.sp, color = Palette.muted)
                    }
                    Text("${h.minutes} min  •  ${h.kcal} kcal", fontSize = 14.sp, color = Palette.accent2, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Text(
                "Data di atas ialah contoh. Nanti disambung ke rekod sebenar.",
                fontSize = 12.sp,
                color = Palette.muted,
            )
        }
    }
}

// ---------------------------------------------------------------- TETAPAN

@Composable
fun SettingsScreen(restSecs: Int, onRestChange: (Int) -> Unit) {
    var goal by remember { mutableStateOf("Tegap & kuat") }
    var sound by remember { mutableStateOf(true) }
    var countdown by remember { mutableStateOf(true) }
    var keepOn by remember { mutableStateOf(true) }

    @Composable
    fun ToggleRow(label: String, desc: String, value: Boolean, onToggle: () -> Unit) {
        FocusCard(onClick = onToggle, modifier = Modifier.fillMaxWidth(), focusScale = 1.02f) {
            Row(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(desc, fontSize = 13.sp, color = Palette.muted)
                }
                Switch(
                    checked = value,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(checkedTrackColor = Palette.accent, checkedThumbColor = Color.White),
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = pagePadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Text("Saya", fontSize = 28.sp, fontWeight = FontWeight.Bold) }
        item {
            StaticCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .background(Palette.track, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Text("🧘", fontSize = 32.sp) }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Abang", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Matlamat: $goal", fontSize = 13.sp, color = Palette.muted)
                    }
                }
            }
        }
        item { SectionTitle("Matlamat") }
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 6.dp),
            ) {
                items(listOf("Kurus", "Tegap & kuat", "Fleksibel", "Segar")) { g ->
                    FocusChip(g, goal == g, { goal = g })
                }
            }
        }
        item { SectionTitle("Tetapan") }
        item {
            StaticCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Masa rehat", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("Antara satu senaman ke senaman lain", fontSize = 13.sp, color = Palette.muted)
                    }
                    RoundIconButton(Icons.Filled.Remove, "Kurang", { onRestChange((restSecs - 5).coerceAtLeast(5)) }, size = 44.dp)
                    Text("$restSecs s", modifier = Modifier.padding(horizontal = 16.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    RoundIconButton(Icons.Filled.Add, "Tambah", { onRestChange((restSecs + 5).coerceAtMost(60)) }, size = 44.dp)
                }
            }
        }
        item { UpdateCard() }
        item { ToggleRow("Bunyi", "Bunyi bila tukar senaman (belum disambung)", sound) { sound = !sound } }
        item { ToggleRow("Kira detik 3-2-1", "Kira detik sebelum senaman bermula (belum disambung)", countdown) { countdown = !countdown } }
        item { ToggleRow("Skrin sentiasa hidup", "Skrin tak tutup masa bersenam", keepOn) { keepOn = !keepOn } }
        item {
            StaticCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("FitGirl Workout Buddy", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Versi antara muka sahaja. Video/gambar senaman dan data sebenar akan ditambah kemudian.",
                        fontSize = 13.sp,
                        color = Palette.muted,
                    )
                }
            }
        }
    }
}
