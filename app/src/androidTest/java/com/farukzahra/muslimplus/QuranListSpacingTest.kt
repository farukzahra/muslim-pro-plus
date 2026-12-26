package com.farukzahra.muslimplus

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regra de layout da aba Alcorão: o campo de busca não pode encostar no
 * conteúdo da lista abaixo. O mínimo é 8dp (o layout usa 12dp).
 */
@RunWith(AndroidJUnit4::class)
class QuranListSpacingTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun searchFieldKeepsBreathingRoomAboveTheList() {
        runBlocking {
            ServiceLocator.settings.setOnboardingDone()
            ServiceLocator.settings.setQuranSetupDone()
        }
        compose.activityRule.scenario.recreate()
        val context = compose.activity

        compose.onAllNodesWithText(context.getString(R.string.tab_quran))[0].performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithTag("quran_search_field").fetchSemanticsNodes().isNotEmpty() &&
                compose.onAllNodesWithTag("quran_list").fetchSemanticsNodes().isNotEmpty()
        }

        val fieldBottom = compose.onNodeWithTag("quran_search_field")
            .fetchSemanticsNode().boundsInRoot.bottom
        val listTop = compose.onNodeWithTag("quran_list")
            .fetchSemanticsNode().boundsInRoot.top
        val minGap = 8 * compose.activity.resources.displayMetrics.density
        assertTrue(
            "campo de busca e lista precisam de pelo menos 8dp de espaco (gap=${listTop - fieldBottom}px)",
            listTop - fieldBottom >= minGap,
        )
    }
}
