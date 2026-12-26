package com.farukzahra.muslimplus.quran.audio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Reproducao continua entre suratas: decide qual e a proxima surata e guarda o
 * pedido de download quando ela ainda nao esta no aparelho. O servico de audio
 * avanca sozinho; a UI observa [downloadPrompt] para perguntar ao usuario.
 */
object QuranAutoAdvance {
    /** Proxima surata na ordem do mushaf; `null` depois de An-Nas (114). */
    fun nextSurah(current: Int): Int? = if (current in 1 until 114) current + 1 else null

    private val _downloadPrompt = MutableStateFlow<Int?>(null)
    val downloadPrompt: StateFlow<Int?> = _downloadPrompt.asStateFlow()

    fun askDownload(surah: Int) {
        _downloadPrompt.value = surah
    }

    fun dismiss() {
        _downloadPrompt.value = null
    }
}
