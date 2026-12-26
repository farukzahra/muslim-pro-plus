package com.farukzahra.muslimplus

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.farukzahra.muslimplus.quran.audio.QuranAudioLibrary
import com.farukzahra.muslimplus.quran.audio.QuranAudioStore
import com.farukzahra.muslimplus.quran.audio.QuranReciters
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Selo de surata baixada na lista: so aparece quando TODOS os versos estao
 * salvos na voz atual; meia surata nao conta.
 */
@RunWith(AndroidJUnit4::class)
class QuranDownloadedBadgeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun savedBadgeOnlyShowsForFullyDownloadedSurah() {
        val context = compose.activity.applicationContext
        val voice = runBlocking {
            QuranReciters.find(ServiceLocator.settings.quranReciterId.first())
                ?: QuranReciters.default
        }
        val store = QuranAudioStore(context, voice)
        runBlocking {
            ServiceLocator.settings.setOnboardingDone()
            ServiceLocator.settings.setQuranSetupDone()
            // Al-Fatihah completa (7 versos) e Al-Baqarah so com metade do primeiro.
            store.prepareDir(1)
            for (ayah in 1..7) store.fileFor(1, ayah).writeBytes(byteArrayOf(1, 2, 3))
            store.prepareDir(2)
            store.fileFor(2, 1).writeBytes(byteArrayOf(1, 2, 3))
            QuranAudioLibrary.get(context).refresh()
        }
        compose.activityRule.scenario.recreate()
        try {
            compose.onAllNodesWithText(compose.activity.getString(R.string.tab_quran))[0]
                .performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithTag("surah_downloaded_1", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            assertTrue(
                "sura parcial nao pode aparecer como baixada",
                compose.onAllNodesWithTag("surah_downloaded_2", useUnmergedTree = true)
                    .fetchSemanticsNodes().isEmpty(),
            )
        } finally {
            runBlocking {
                store.deleteSurah(1)
                store.deleteSurah(2)
                QuranAudioLibrary.get(context).refresh()
            }
        }
    }
}
