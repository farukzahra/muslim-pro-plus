package com.farukzahra.muslimplus

import com.farukzahra.muslimplus.quran.audio.QuranAutoAdvance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuranAutoAdvanceTest {
    @Test
    fun nextSurahFollowsTheMushafOrder() {
        assertEquals(2, QuranAutoAdvance.nextSurah(1))
        assertEquals(114, QuranAutoAdvance.nextSurah(113))
    }

    @Test
    fun stopsAfterAnNas() {
        assertNull(QuranAutoAdvance.nextSurah(114))
        assertNull(QuranAutoAdvance.nextSurah(0))
    }
}
