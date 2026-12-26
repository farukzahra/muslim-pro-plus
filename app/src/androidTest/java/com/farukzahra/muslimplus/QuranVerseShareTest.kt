package com.farukzahra.muslimplus

import android.accessibilityservice.AccessibilityService
import android.app.Instrumentation
import android.content.Intent
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compartilhar verso no leitor: o botao fica ao lado do marcador e abre a folha
 * do sistema com o texto do verso (arabe, traducao e referencia).
 */
@RunWith(AndroidJUnit4::class)
class QuranVerseShareTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun shareButtonSitsNextToBookmarkAndSendsTheVerse() {
        val originalModes = runBlocking { ServiceLocator.settings.quranModes.first() }
        runBlocking {
            ServiceLocator.settings.setOnboardingDone()
            ServiceLocator.settings.setQuranSetupDone()
            ServiceLocator.settings.setQuranModes(setOf("ar", "translit", "pt-BR"))
            // Fixa o inicio do leitor em 1:1 para nao depender de outra sessao.
            ServiceLocator.readerState.saveLastRead(1, 1)
        }
        compose.activityRule.scenario.recreate()
        val context = compose.activity

        compose.onAllNodesWithText(context.getString(R.string.tab_quran))[0].performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText("Al-Fatihah").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodesWithText("Al-Fatihah")[0].performClick()
        val firstVerse = requireNotNull(ServiceLocator.quran.verse(1, 1)).text
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(firstVerse).fetchSemanticsNodes().isNotEmpty()
        }

        val bookmark = compose.onAllNodesWithTag("verse_bookmark")[0]
            .fetchSemanticsNode().boundsInRoot
        val share = compose.onAllNodesWithTag("verse_share")[0]
            .fetchSemanticsNode().boundsInRoot
        assertTrue("compartilhar deve ficar a direita do marcador", share.left > bookmark.left)

        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val monitor = object : Instrumentation.ActivityMonitor() {
            @Volatile var chooser: Intent? = null

            override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult? {
                if (intent.action == Intent.ACTION_CHOOSER) chooser = intent
                return null
            }
        }
        instrumentation.addMonitor(monitor)
        try {
            compose.onAllNodesWithTag("verse_share")[0].performClick()
            compose.waitUntil(10_000) { monitor.chooser != null }

            val chooser = requireNotNull(monitor.chooser)
            @Suppress("DEPRECATION")
            val send = requireNotNull(chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT))
            assertEquals(Intent.ACTION_SEND, send.action)
            assertEquals("text/plain", send.type)
            val text = send.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            val translit = requireNotNull(ServiceLocator.quran.layer("translit", "1:1"))
            val translation = requireNotNull(ServiceLocator.quran.layer("pt-BR", "1:1"))
            assertTrue(text.contains(firstVerse))
            assertTrue(text.contains(translit))
            assertTrue(text.contains(translation))
            assertTrue(text.contains("Al-Fatihah 1:1"))
            assertTrue(text.contains(context.getString(R.string.share_message, AppLinks.PLAY_URL)))
        } finally {
            instrumentation.removeMonitor(monitor)
            instrumentation.uiAutomation
                .performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)
            runBlocking { ServiceLocator.settings.setQuranModes(originalModes) }
        }
    }
}
