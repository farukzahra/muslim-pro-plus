package com.farukzahra.muslimplus

import com.farukzahra.muslimplus.quran.VerseShare
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VerseShareTest {
    private val promo = "Muslim Plus — orações e Alcorão offline.\n${AppLinks.PLAY_URL}"

    @Test
    fun messageKeepsAllVisibleLayersInOrderAndAddsPromo() {
        val text = VerseShare.message(
            surahName = "Al-Baqarah",
            surah = 2,
            ayah = 255,
            layers = listOf(
                "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ",
                "Allahu la ilaha illa huwa",
                "Allah, there is no deity except Him.",
            ),
            promo = promo,
        )
        assertEquals(
            "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ\n\n" +
                "Allahu la ilaha illa huwa\n\n" +
                "Allah, there is no deity except Him.\n\n" +
                "Al-Baqarah 2:255\n" +
                promo,
            text,
        )
    }

    @Test
    fun blankLayersAreDropped() {
        val text = VerseShare.message(
            surahName = "Al-Fatihah",
            surah = 1,
            ayah = 1,
            layers = listOf("بِسْمِ اللَّهِ", "   ", ""),
            promo = promo,
        )
        assertEquals("بِسْمِ اللَّهِ\n\nAl-Fatihah 1:1\n$promo", text)
    }

    @Test
    fun messageAlwaysCarriesReferenceAndPlayLink() {
        val text = VerseShare.message(
            surahName = "An-Nas",
            surah = 114,
            ayah = 6,
            layers = listOf("مِنَ الْجِنَّةِ وَالنَّاسِ"),
            promo = promo,
        )
        assertTrue(text.contains("An-Nas 114:6"))
        assertTrue(text.contains(AppLinks.PLAY_URL))
    }

    @Test
    fun subjectCarriesTheReference() {
        assertEquals("An-Nas 114:6", VerseShare.subject("An-Nas", 114, 6))
    }
}
