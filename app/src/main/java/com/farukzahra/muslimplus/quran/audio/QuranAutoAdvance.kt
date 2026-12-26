package com.farukzahra.muslimplus.quran.audio

/**
 * Reproducao continua entre suratas: decide qual e a proxima surata na ordem
 * do mushaf. O servico de audio avanca sozinho e guarda o audio ouvido na voz.
 */
object QuranAutoAdvance {
    /** Proxima surata na ordem do mushaf; `null` depois de An-Nas (114). */
    fun nextSurah(current: Int): Int? = if (current in 1 until 114) current + 1 else null
}
