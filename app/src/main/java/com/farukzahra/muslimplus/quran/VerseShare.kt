package com.farukzahra.muslimplus.quran

/**
 * Monta o texto de compartilhamento de um verso: todas as camadas visiveis na
 * tela (arabe, transliteracao e traducoes), na ordem em que aparecem, mais a
 * referencia e a assinatura do app. Fica fora da composicao para poder ser
 * testado na JVM sem emulador.
 */
object VerseShare {
    fun subject(surahName: String, surah: Int, ayah: Int): String =
        "$surahName $surah:$ayah"

    fun message(
        surahName: String,
        surah: Int,
        ayah: Int,
        layers: List<String>,
        promo: String,
    ): String = buildString {
        layers.map { it.trim() }.filter { it.isNotEmpty() }.forEach { layer ->
            append(layer).append("\n\n")
        }
        append(subject(surahName, surah, ayah)).append('\n')
        append(promo.trim())
    }
}
