package com.abang.senaman

import androidx.compose.ui.graphics.Color

enum class ExType { TIME, REPS }

/**
 * Satu senaman.
 * value = saat (kalau TIME) atau bilangan ulangan (kalau REPS).
 * Nanti bila abang dah ada video/gif, tambah medan `media` di sini.
 */
data class Exercise(
    val name: String,
    val emoji: String,
    val type: ExType,
    val value: Int,
    val tip: String,
)

data class Program(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val level: String,
    val kcalPerMin: Int,
    val emoji: String,
    val colorA: Color,
    val colorB: Color,
    val exercises: List<Exercise>,
) {
    val minutes: Int
        get() {
            val secs = exercises.sumOf { if (it.type == ExType.TIME) it.value else it.value * 3 } +
                exercises.size * 10
            return ((secs + 30) / 60).coerceAtLeast(1)
        }
    val kcal: Int get() = minutes * kcalPerMin
}

data class Category(val name: String, val emoji: String)

data class HistoryItem(val title: String, val whenText: String, val minutes: Int, val kcal: Int)

private fun t(name: String, emoji: String, secs: Int, tip: String) =
    Exercise(name, emoji, ExType.TIME, secs, tip)

private fun r(name: String, emoji: String, reps: Int, tip: String) =
    Exercise(name, emoji, ExType.REPS, reps, tip)

val Categories = listOf(
    Category("Seluruh Badan", "🔥"),
    Category("Kardio", "❤️"),
    Category("Perut", "🎯"),
    Category("Atas Badan", "💪"),
    Category("Bawah Badan", "🦵"),
    Category("Regangan", "🧘"),
)

val Programs = listOf(
    Program(
        id = "full-body-pemula",
        title = "Full Body Pemula",
        subtitle = "Gerakkan semua otot, sesuai untuk mula",
        category = "Seluruh Badan",
        level = "Pemula",
        kcalPerMin = 8,
        emoji = "🔥",
        colorA = Color(0xFFFF6B2C),
        colorB = Color(0xFFB8321A),
        exercises = listOf(
            t("Jumping Jack", "🤸", 40, "Lompat dan buka tangan serta kaki serentak."),
            r("Squat", "🏋️", 15, "Punggung lurus, turun macam nak duduk kerusi."),
            r("Tekan Tubi Lutut", "💪", 10, "Lutut di lantai, badan lurus dari kepala ke lutut."),
            t("Plank", "🧘", 30, "Perut ketat, jangan lendut belakang."),
            t("Mountain Climber", "🧗", 30, "Tarik lutut ke dada bergilir, laju tapi terkawal."),
            r("Lunge", "🦵", 12, "Langkah ke depan, lutut belakang hampir cecah lantai."),
            t("Regangan Penutup", "🙆", 30, "Tarik nafas dalam, lepaskan perlahan."),
        ),
    ),
    Program(
        id = "kardio-bakar-lemak",
        title = "Kardio Bakar Lemak",
        subtitle = "Peluh bercucuran, nadi naik",
        category = "Kardio",
        level = "Sederhana",
        kcalPerMin = 11,
        emoji = "❤️",
        colorA = Color(0xFFE5395B),
        colorB = Color(0xFF7B1E5A),
        exercises = listOf(
            t("High Knees", "🏃", 40, "Angkat lutut setinggi pinggang."),
            t("Jumping Jack", "🤸", 40, "Kekalkan rentak yang sama."),
            t("Butt Kicks", "🦶", 40, "Tumit cecah punggung bergilir."),
            t("Skater Hop", "⛸️", 40, "Lompat sisi ke sisi, imbang badan."),
            t("Burpee", "💥", 30, "Turun, tolak, lompat. Perlahan pun tak apa."),
            t("Lari Tempat", "🏃", 45, "Ayun tangan, pijak ringan."),
        ),
    ),
    Program(
        id = "perut-padu",
        title = "Perut Padu",
        subtitle = "Fokus otot teras dan perut",
        category = "Perut",
        level = "Sederhana",
        kcalPerMin = 7,
        emoji = "🎯",
        colorA = Color(0xFF2DD4BF),
        colorB = Color(0xFF0F766E),
        exercises = listOf(
            r("Sit-up", "🙆", 15, "Jangan tarik leher, guna perut."),
            t("Plank", "🧘", 40, "Siku di bawah bahu."),
            r("Leg Raise", "🦵", 12, "Angkat kaki perlahan, turun tanpa cecah lantai."),
            t("Bicycle Crunch", "🚴", 40, "Siku ke lutut bertentangan."),
            t("Side Plank (Kiri)", "↙️", 25, "Pinggul tinggi, badan lurus."),
            t("Side Plank (Kanan)", "↘️", 25, "Pinggul tinggi, badan lurus."),
        ),
    ),
    Program(
        id = "tangan-dada",
        title = "Tangan & Dada",
        subtitle = "Kuatkan bahagian atas badan",
        category = "Atas Badan",
        level = "Sederhana",
        kcalPerMin = 7,
        emoji = "💪",
        colorA = Color(0xFF6366F1),
        colorB = Color(0xFF312E81),
        exercises = listOf(
            r("Tekan Tubi", "💪", 12, "Badan lurus, dada hampir cecah lantai."),
            r("Diamond Push-up", "💎", 8, "Tangan rapat membentuk berlian."),
            r("Tricep Dip (Kerusi)", "🪑", 12, "Siku ke belakang, turun terkawal."),
            t("Pike Hold", "🔺", 30, "Pinggul ke atas, tolak bahu."),
            r("Arm Circle", "🔄", 20, "Bulatan besar, bahu santai."),
        ),
    ),
    Program(
        id = "kaki-punggung",
        title = "Kaki & Punggung",
        subtitle = "Squat, lunge dan kawan-kawan",
        category = "Bawah Badan",
        level = "Sederhana",
        kcalPerMin = 8,
        emoji = "🦵",
        colorA = Color(0xFFF59E0B),
        colorB = Color(0xFFB45309),
        exercises = listOf(
            r("Squat", "🏋️", 20, "Berat di tumit."),
            r("Reverse Lunge", "🦵", 12, "Langkah ke belakang, badan tegak."),
            t("Wall Sit", "🧱", 40, "Paha selari lantai."),
            r("Glute Bridge", "🌉", 15, "Angkat pinggul, ketatkan punggung."),
            r("Calf Raise", "🦶", 20, "Naik jari kaki, tahan sekejap."),
            t("Jump Squat", "⬆️", 30, "Mendarat lembut."),
        ),
    ),
    Program(
        id = "regangan-pagi",
        title = "Regangan Pagi",
        subtitle = "Bangun tidur, lega satu badan",
        category = "Regangan",
        level = "Pemula",
        kcalPerMin = 3,
        emoji = "🧘",
        colorA = Color(0xFF38BDF8),
        colorB = Color(0xFF1D4ED8),
        exercises = listOf(
            t("Regang Leher", "🙂", 30, "Perlahan, jangan paksa."),
            t("Regang Bahu", "🙆", 30, "Tarik tangan melintang dada."),
            t("Cat-Cow", "🐈", 40, "Selang lengkung dan bulat tulang belakang."),
            t("Child's Pose", "🧎", 40, "Punggung santai, nafas dalam."),
            t("Regang Paha Depan", "🦵", 30, "Tarik tumit ke punggung."),
            t("Regang Hamstring", "🤸", 30, "Sentuh hujung kaki, lutut sedikit bengkok."),
        ),
    ),
)

fun programById(id: String): Program = Programs.first { it.id == id }

// Data contoh untuk skrin Kemajuan (belum sebenar, nanti disambung ke storan).
val SampleWeek = listOf("Isn" to 20, "Sel" to 0, "Rab" to 15, "Kha" to 25, "Jum" to 0, "Sab" to 30, "Aha" to 12)

val SampleHistory = listOf(
    HistoryItem("Full Body Pemula", "Semalam", 12, 96),
    HistoryItem("Kardio Bakar Lemak", "2 hari lepas", 14, 154),
    HistoryItem("Perut Padu", "4 hari lepas", 10, 70),
    HistoryItem("Regangan Pagi", "5 hari lepas", 6, 18),
)
