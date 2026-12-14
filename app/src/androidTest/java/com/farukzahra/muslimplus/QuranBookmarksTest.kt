package com.farukzahra.muslimplus

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.farukzahra.muslimplus.quran.VerseRef
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Meus marcadores: abre pelo icone ao lado da busca, mostra o verso salvo,
 * leva ao leitor no ponto e remove pelo proprio marcador.
 */
@RunWith(AndroidJUnit4::class)
class QuranBookmarksTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val ref = VerseRef(2, 255)

    @Test
    fun listShowsSavedVerseAndRemovesIt() {
        val originalBookmarked = runBlocking { ref in ServiceLocator.readerState.bookmarks.first() }
        runBlocking {
            ServiceLocator.settings.setOnboardingDone()
            ServiceLocator.settings.setQuranSetupDone()
            ServiceLocator.readerState.saveLastRead(1, 1)
            if (!originalBookmarked) {
                ServiceLocator.readerState.toggleBookmark(ref.surah, ref.ayah)
            }
        }
        compose.activityRule.scenario.recreate()
        val context = compose.activity
        val verseText = requireNotNull(ServiceLocator.quran.verse(ref.surah, ref.ayah)).text

        try {
            compose.onAllNodesWithText(context.getString(R.string.tab_quran))[0].performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithTag("open_bookmarks").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("open_bookmarks").performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithTag("bookmarks_list").fetchSemanticsNodes().isNotEmpty()
            }
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag("bookmark_row_${ref.surah}_${ref.ayah}")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            compose.onNodeWithTag("bookmark_row_${ref.surah}_${ref.ayah}").performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithText(verseText).fetchSemanticsNodes().isNotEmpty()
            }

            compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag("bookmark_remove_${ref.surah}_${ref.ayah}")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("bookmark_remove_${ref.surah}_${ref.ayah}")
                .performScrollTo()
                .performClick()
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag("bookmarks_empty").fetchSemanticsNodes().isNotEmpty()
            }
            assertTrue(
                runBlocking { ref !in ServiceLocator.readerState.bookmarks.first() },
            )
        } finally {
            runBlocking {
                val current = ServiceLocator.readerState.bookmarks.first()
                val present = ref in current
                if (originalBookmarked != present) {
                    ServiceLocator.readerState.toggleBookmark(ref.surah, ref.ayah)
                }
            }
        }
    }
}
