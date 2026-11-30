package com.abang.senaman.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
) {
    val wide = LocalWide.current
    val isTv = LocalIsTv.current
    val heroFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (isTv) runCatching { heroFocus.requestFocus() }
    }
    val hero = programs.first()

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

        item {
            FocusCard(
                onClick = { onProgram(hero) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (wide) 230.dp else 200.dp)
                    .focusRequester(heroFocus),
                shape = RoundedCornerShape(28.dp),
                focusScale = 1.02f,
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(hero.colorA, hero.colorB))),
                )
                Text(
                    hero.emoji,
                    fontSize = if (wide) 120.sp else 84.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 28.dp),
                )
                Column(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 26.dp),
                ) {
                    Text("CADANGAN HARI INI", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(6.dp))
                    Text(hero.title, fontSize = if (wide) 34.sp else 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(
                        "${hero.minutes} min  •  ${hero.kcal} kcal  •  ${hero.level}",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        Modifier
                            .background(Color.White, RoundedCornerShape(50))
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                    ) {
                        Text("▶  Mula", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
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

        item { SectionTitle("Kategori") }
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

        item { SectionTitle("Program popular") }
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 4.dp),
            ) {
                items(programs) { p ->
                    ProgramCard(p, onClick = { onProgram(p) }, modifier = Modifier.width(if (wide) 300.dp else 250.dp))
                }
            }
        }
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
                        .background(Palette.bg, CircleShape),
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
        item { Text("Tetapan", fontSize = 28.sp, fontWeight = FontWeight.Bold) }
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
