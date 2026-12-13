package com.farukzahra.muslimplus.quran

import com.farukzahra.muslimplus.AppLinks

/**
 * Monta o texto de compartilhamento de um verso: arabe, traducao que esta na
 * tela e a referencia com o link do app. Fica fora da composicao para poder ser
 * testado na JVM sem emulador.
 */
object VerseShare {
    fun subject(surahName: String, surah: Int, ayah: Int): String =
        "$surahName $surah:$ayah"

    fun message(
        surahName: String,
        surah: Int,
        ayah: Int,
        arabic: String,
        translation: String?,
    ): String {
        val body = translation?.takeIf { it.isNotBlank() }
            ?.let { "$arabic\n\n$it" }
            ?: arabic
        return "$body\n\n${subject(surahName, surah, ayah)}\n${AppLinks.PLAY_URL}"
    }
}
