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
    Category("Pilates", "🌸"),
    Category("Yoga", "🧘"),
    Category("Perut", "🎯"),
    Category("Lengan", "💪"),
    Category("Kaki", "🦵"),
    Category("Regangan", "🌙"),
    Category("Kardio", "❤️"),
)

private val Pink = Color(0xFFFF7FA6) to Color(0xFFE0457B)
private val Mint = Color(0xFF3FC9A8) to Color(0xFF1E9C86)
private val Lavender = Color(0xFF9B8CF0) to Color(0xFF6A5BD6)
private val Peach = Color(0xFFFF9F7A) to Color(0xFFF2655C)
private val Sky = Color(0xFF5EC2F0) to Color(0xFF3A8FE0)
private val Rose = Color(0xFFF5A3B8) to Color(0xFFD9738F)

val Programs = listOf(
    Program(
        id = "pilates-seluruh",
        title = "Pilates Seluruh Badan",
        subtitle = "Kuatkan teras, panjangkan otot",
        category = "Pilates", level = "Pemula", kcalPerMin = 5, emoji = "🌸",
        colorA = Pink.first, colorB = Pink.second,
        exercises = listOf(
            t("The Hundred", "🫁", 40, "Baring, kaki diangkat, kepak tangan kecil sambil bernafas ritma 5 kira."),
            r("Roll Up", "🌀", 8, "Gulung tulang belakang perlahan, satu ruas demi satu ruas."),
            r("Single Leg Circle", "⭕", 8, "Bulatan kecil dengan kaki, pinggul kekal diam."),
            t("Single Leg Stretch", "🦵", 40, "Tukar lutut bergilir, perut ketat."),
            t("Double Leg Stretch", "🙆", 40, "Hulur tangan dan kaki, tarik semula ke dada."),
            t("Swimming", "🏊", 30, "Telungkup, angkat tangan dan kaki bertentangan bergilir."),
            t("Plank Pilates", "🧘", 30, "Badan lurus, tarik pusat ke tulang belakang."),
            t("Mermaid Stretch", "🧜", 30, "Regang sisi badan, nafas panjang."),
        ),
    ),
    Program(
        id = "pilates-perut",
        title = "Pilates Perut Rata",
        subtitle = "Fokus otot teras dan perut",
        category = "Perut", level = "Sederhana", kcalPerMin = 6, emoji = "🎯",
        colorA = Peach.first, colorB = Peach.second,
        exercises = listOf(
            t("The Hundred", "🫁", 40, "Kekalkan bahu sedikit terangkat."),
            t("Criss Cross", "🚴", 40, "Siku ke lutut bertentangan, pusing dari rusuk."),
            r("Leg Raise", "🦵", 12, "Turunkan kaki perlahan, bawah belakang kekal rapat."),
            t("Scissors", "✂️", 30, "Kaki bersilang bergilir, kawal gerakan."),
            r("Teaser", "🔺", 6, "Naik bentuk V, seimbang atas punggung."),
            t("Plank Goyang", "🧘", 30, "Goyang ke depan dan belakang sedikit."),
            t("Mermaid Stretch", "🧜", 30, "Regang sisi, rusuk terbuka."),
        ),
    ),
    Program(
        id = "pilates-lengan",
        title = "Pilates Lengan Langsing",
        subtitle = "Bentuk lengan dan bahu",
        category = "Lengan", level = "Pemula", kcalPerMin = 5, emoji = "💪",
        colorA = Lavender.first, colorB = Lavender.second,
        exercises = listOf(
            r("Arm Circle", "🔄", 20, "Bulatan besar, bahu santai."),
            r("Tricep Dip (Kerusi)", "🪑", 12, "Siku ke belakang, turun terkawal."),
            r("Tekan Tubi Lutut", "💪", 10, "Badan lurus dari kepala ke lutut."),
            t("Plank Shoulder Tap", "👋", 30, "Sentuh bahu bergilir, pinggul stabil."),
            t("Swimming", "🏊", 30, "Angkat tangan dan kaki bertentangan."),
            t("Regang Lengan", "🙆", 30, "Angkat satu siku di belakang kepala, tarik dengan tangan sebelah."),
        ),
    ),
    Program(
        id = "pilates-kaki",
        title = "Pilates Kaki Jenjang",
        subtitle = "Paha, punggung dan betis",
        category = "Kaki", level = "Sederhana", kcalPerMin = 6, emoji = "🦵",
        colorA = Rose.first, colorB = Rose.second,
        exercises = listOf(
            t("Side Leg Lift (Kiri)", "↙️", 40, "Pinggul bertindih, angkat kaki atas perlahan."),
            t("Side Leg Lift (Kanan)", "↘️", 40, "Ulang sebelah lagi."),
            r("Clamshell", "🐚", 15, "Buka lutut seperti kerang, tumit rapat."),
            r("Glute Bridge", "🌉", 15, "Angkat pinggul, ketatkan punggung."),
            t("Inner Thigh Lift", "🦵", 40, "Angkat kaki bawah, rasa di paha dalam."),
            r("Leg Pull Front", "🔻", 10, "Dalam posisi plank, sepak kaki ke atas."),
            t("Child's Pose", "🧎", 30, "Rehat, nafas dalam."),
        ),
    ),
    Program(
        id = "yoga-pagi",
        title = "Yoga Pagi Segar",
        subtitle = "Bangun tidur, badan terasa ringan",
        category = "Yoga", level = "Pemula", kcalPerMin = 3, emoji = "🧘",
        colorA = Mint.first, colorB = Mint.second,
        exercises = listOf(
            t("Mountain Pose", "⛰️", 20, "Berdiri tegak, bahu santai, nafas dalam."),
            t("Cat-Cow", "🐈", 40, "Selang lengkung dan bulat tulang belakang."),
            t("Downward Dog", "🐕", 30, "Pinggul tinggi, tekan tapak tangan."),
            t("Warrior I", "🛡️", 30, "Lutut depan 90°, tangan ke atas."),
            t("Warrior II", "⚔️", 30, "Tangan terbuka, pandang jari depan."),
            t("Tree Pose", "🌳", 30, "Seimbang satu kaki, tumpu satu titik."),
            t("Child's Pose", "🧎", 40, "Rehat, punggung santai."),
        ),
    ),
    Program(
        id = "regangan-malam",
        title = "Regangan Sebelum Tidur",
        subtitle = "Lepaskan tegang, tidur lena",
        category = "Regangan", level = "Pemula", kcalPerMin = 2, emoji = "🌙",
        colorA = Sky.first, colorB = Sky.second,
        exercises = listOf(
            t("Regang Leher", "🙂", 30, "Perlahan, jangan paksa."),
            t("Regang Bahu", "🙆", 30, "Tarik tangan melintang dada."),
            t("Seated Forward Fold", "🤸", 40, "Hulur ke hujung kaki, lutut sedikit bengkok."),
            t("Butterfly", "🦋", 40, "Tapak kaki bertemu, lutut jatuh ke sisi."),
            t("Supine Twist", "🌀", 40, "Baring, pusing lutut ke sisi, bahu rapat lantai."),
            t("Legs Up The Wall", "🧱", 60, "Angkat kaki ke dinding, pejam mata."),
        ),
    ),
    Program(
        id = "kardio-ringan",
        title = "Kardio Ringan Tanpa Lompat",
        subtitle = "Naikkan nadi, lembut pada lutut",
        category = "Kardio", level = "Sederhana", kcalPerMin = 8, emoji = "❤️",
        colorA = Pink.second, colorB = Lavender.second,
        exercises = listOf(
            t("March di Tempat", "🚶", 40, "Angkat lutut tinggi, ayun tangan."),
            t("Step Jack", "🤸", 40, "Langkah ke sisi, tangan ke atas."),
            t("Skater Slide", "⛸️", 40, "Luncur sisi ke sisi."),
            t("Knee Lift", "🦵", 40, "Tarik lutut ke siku bertentangan."),
            t("Shadow Boxing", "🥊", 40, "Tumbuk bergilir, kaki ringan."),
            r("Squat Reach", "🏋️", 12, "Turun squat, hulur tangan ke atas."),
        ),
    ),
)

fun programById(id: String): Program = Programs.first { it.id == id }

// ---- Cabaran 28 hari (hari ke-7, 14, 21, 28 ialah hari rehat)
const val PlanDays = 28
const val PlanCurrentDay = 6 // contoh; nanti disimpan sebenar

private val PlanOrder = listOf(
    "pilates-seluruh", "pilates-perut", "pilates-lengan", "pilates-kaki", "yoga-pagi", "kardio-ringan",
)

/** Program untuk hari tertentu; null kalau hari rehat. */
fun planProgram(day: Int): Program? {
    if (day % 7 == 0) return null
    val idx = (day - day / 7 - 1) % PlanOrder.size
    return programById(PlanOrder[idx])
}

// Data contoh untuk skrin Kemajuan (belum sebenar, nanti disambung ke storan).
val SampleWeek = listOf("Isn" to 20, "Sel" to 0, "Rab" to 15, "Kha" to 25, "Jum" to 0, "Sab" to 30, "Aha" to 12)

val SampleHistory = listOf(
    HistoryItem("Pilates Seluruh Badan", "Semalam", 12, 96),
    HistoryItem("Kardio Ringan Tanpa Lompat", "2 hari lepas", 14, 154),
    HistoryItem("Pilates Perut Rata", "4 hari lepas", 10, 70),
    HistoryItem("Regangan Sebelum Tidur", "5 hari lepas", 6, 18),
)
