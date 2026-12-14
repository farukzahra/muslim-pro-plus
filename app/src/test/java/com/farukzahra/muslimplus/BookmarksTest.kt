package com.farukzahra.muslimplus

import com.farukzahra.muslimplus.quran.Bookmarks
import com.farukzahra.muslimplus.quran.VerseRef
import org.junit.Assert.assertEquals
import org.junit.Test

class BookmarksTest {
    @Test
    fun sortsBySurahThenAyah() {
        val refs = setOf(
            VerseRef(2, 255),
            VerseRef(1, 7),
            VerseRef(2, 1),
            VerseRef(114, 6),
        )
        assertEquals(
            listOf(VerseRef(1, 7), VerseRef(2, 1), VerseRef(2, 255), VerseRef(114, 6)),
            Bookmarks.sorted(refs),
        )
    }

    @Test
    fun emptyStaysEmpty() {
        assertEquals(emptyList<VerseRef>(), Bookmarks.sorted(emptySet()))
    }
}
