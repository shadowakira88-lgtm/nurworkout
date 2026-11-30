package com.abang.senaman.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abang.senaman.update.Updater
import kotlinx.coroutines.launch
import java.io.File

private sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val remote: Updater.Remote) : UpdateState
    data class Downloading(val progress: Float) : UpdateState
    data class Ready(val file: File, val needPermission: Boolean) : UpdateState
    data class Error(val message: String) : UpdateState
}

/** Kad "Kemas kini app" dalam Tetapan: semak, muat turun dan pasang terus dari GitHub. */
@Composable
fun UpdateCard() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    val current = remember { Updater.installedName(ctx) }

    fun check() {
        state = UpdateState.Checking
        scope.launch {
            state = try {
                val r = Updater.fetchLatest()
                if (r.code > Updater.installedCode(ctx)) UpdateState.Available(r) else UpdateState.UpToDate
            } catch (e: Exception) {
                UpdateState.Error(e.message ?: "Gagal semak kemas kini")
            }
        }
    }

    fun tryInstall(file: File) {
        if (Updater.canInstall(ctx)) {
            state = UpdateState.Ready(file, needPermission = false)
            Updater.install(ctx, file)
        } else {
            state = UpdateState.Ready(file, needPermission = true)
            Updater.openInstallPermission(ctx)
        }
    }

    fun download(r: Updater.Remote) {
        state = UpdateState.Downloading(0f)
        scope.launch {
            try {
                val f = Updater.download(ctx, r.url) { p -> state = UpdateState.Downloading(p) }
                tryInstall(f)
            } catch (e: Exception) {
                state = UpdateState.Error(e.message ?: "Muat turun gagal")
            }
        }
    }

    val status = when (val s = state) {
        UpdateState.Idle -> "Versi semasa $current"
        UpdateState.Checking -> "Menyemak di GitHub..."
        UpdateState.UpToDate -> "Versi $current ialah yang terbaru ✅"
        is UpdateState.Available -> "Versi baru ada: ${s.remote.name} (sekarang $current)"
        is UpdateState.Downloading -> "Memuat turun... ${(s.progress * 100).toInt()}%"
        is UpdateState.Ready ->
            if (s.needPermission) "Benarkan Senaman memasang app di skrin tetapan yang dibuka, kemudian tekan Pasang."
            else "Siap dimuat turun. Teruskan pasang."
        is UpdateState.Error -> "Ralat: ${s.message}"
    }

    StaticCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text("Kemas kini app", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(status, fontSize = 13.sp, color = Palette.muted)
            val notes = (state as? UpdateState.Available)?.remote?.notes.orEmpty()
            if (notes.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(notes.take(200), fontSize = 12.sp, color = Palette.muted)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (val s = state) {
                    UpdateState.Checking, is UpdateState.Downloading -> Text("Sila tunggu...", fontSize = 14.sp)
                    is UpdateState.Available ->
                        PrimaryButton("Kemas kini sekarang", { download(s.remote) }, icon = Icons.Filled.Refresh)
                    is UpdateState.Ready ->
                        PrimaryButton("Pasang", { tryInstall(s.file) }, color = Palette.accent2)
                    else -> PrimaryButton("Semak kemas kini", { check() }, icon = Icons.Filled.Refresh)
                }
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}
