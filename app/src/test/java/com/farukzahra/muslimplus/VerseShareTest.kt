package com.farukzahra.muslimplus

import com.farukzahra.muslimplus.quran.VerseShare
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VerseShareTest {
    @Test
    fun messageHasArabicTranslationReferenceAndLink() {
        val text = VerseShare.message(
            surahName = "Al-Baqarah",
            surah = 2,
            ayah = 255,
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ",
            translation = "Allah, there is no deity except Him.",
        )
        assertTrue(text.startsWith("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ"))
        assertTrue(text.contains("Allah, there is no deity except Him."))
        assertTrue(text.contains("Al-Baqarah 2:255"))
        assertTrue(text.contains(AppLinks.PLAY_URL))
    }

    @Test
    fun messageWithoutTranslationKeepsArabicAndReference() {
        val text = VerseShare.message(
            surahName = "Al-Fatihah",
            surah = 1,
            ayah = 1,
            arabic = "بِسْمِ اللَّهِ",
            translation = null,
        )
        assertEquals(
            "بِسْمِ اللَّهِ\n\nAl-Fatihah 1:1\n${AppLinks.PLAY_URL}",
            text,
        )
    }

    @Test
    fun blankTranslationIsOmitted() {
        val text = VerseShare.message(
            surahName = "Al-Fatihah",
            surah = 1,
            ayah = 2,
            arabic = "الْحَمْدُ",
            translation = "   ",
        )
        assertEquals("الْحَمْدُ\n\nAl-Fatihah 1:2\n${AppLinks.PLAY_URL}", text)
    }

    @Test
    fun subjectCarriesTheReference() {
        assertEquals("An-Nas 114:6", VerseShare.subject("An-Nas", 114, 6))
    }
}
