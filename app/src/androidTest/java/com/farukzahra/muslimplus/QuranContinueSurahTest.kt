package com.farukzahra.muslimplus

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Opcao "Continuar na proxima surata": liga na folha do leitor e no Ajuste do Alcorao. */
@RunWith(AndroidJUnit4::class)
class QuranContinueSurahTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val settings = ServiceLocator.settings

    @Test
    fun continueToggleIsOffByDefaultAndPersistsInReaderAndDisplay() {
        val original = runBlocking { settings.quranContinueSurah.first() }
        runBlocking {
            settings.setOnboardingDone()
            settings.setQuranSetupDone()
            settings.setQuranContinueSurah(false)
            ServiceLocator.readerState.saveLastRead(1, 1)
        }
        compose.activityRule.scenario.recreate()
        val context = compose.activity

        try {
            // Folha de exibicao dentro do leitor.
            compose.onAllNodesWithText(context.getString(R.string.tab_quran))[0].performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithText("Al-Fatihah").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onAllNodesWithText("Al-Fatihah")[0].performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithText(
                    requireNotNull(ServiceLocator.quran.verse(1, 1)).text,
                ).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithContentDescription(context.getString(R.string.quran_display)).performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithTag("reader_sheet").fetchSemanticsNodes().isNotEmpty()
            }
            assertFalse(runBlocking { settings.quranContinueSurah.first() })
            compose.onNodeWithTag("reader_continue_surah").performScrollTo().performClick()
            compose.waitUntil(5_000) {
                runBlocking { settings.quranContinueSurah.first() }
            }
            assertTrue(runBlocking { settings.quranContinueSurah.first() })
            compose.onNodeWithTag("reader_sheet_close").performScrollTo().performClick()
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag("reader_sheet").fetchSemanticsNodes().isEmpty()
            }

            // Ajuste global do Alcorao (Mais > exibicao).
            compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag("open_bookmarks").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onAllNodesWithText(context.getString(R.string.tab_more))[0].performClick()
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag("more_quran_display").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("more_quran_display").performClick()
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag("display_continue_surah").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("display_continue_surah").performClick()
            compose.waitUntil(5_000) {
                !runBlocking { settings.quranContinueSurah.first() }
            }
        } finally {
            runBlocking { settings.setQuranContinueSurah(original) }
        }
    }
}
