/*
 * TenSeven Terminal
 * Copyright 2026 TenSeven Terminal contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.connectbot.tenseven

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.preference.PreferenceManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.connectbot.HiltComponentActivity
import org.connectbot.ui.theme.ConnectBotTheme
import org.connectbot.util.TerminalTypefaceResult
import org.connectbot.util.rememberTerminalTypefaceResultFromStoredValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TenSevenUiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<HiltComponentActivity>()

    private val prefs get() = PreferenceManager.getDefaultSharedPreferences(compose.activity)
    private val store get() = CommandHistoryStore(compose.activity)

    @Before
    fun setUp() {
        hiltRule.inject()
        prefs.edit().clear().commit()
        store.clearAll()
    }

    @Test
    fun historyDialogSaysWhenHistoryIsOff() {
        compose.setContent { ConnectBotTheme { CommandHistoryDialog("host:1", onSend = { _, _ -> }, onDismiss = {}) } }
        compose.onNodeWithText("Command history is off", substring = true).assertIsDisplayed()
    }

    @Test
    fun historyDialogShowsEmptyState() {
        prefs.edit().putBoolean(CommandHistoryStore.PREF_ENABLED, true).commit()
        compose.setContent { ConnectBotTheme { CommandHistoryDialog("host:1", onSend = { _, _ -> }, onDismiss = {}) } }
        compose.onNodeWithText("No commands saved", substring = true).assertIsDisplayed()
    }

    @Test
    fun historyDialogInsertsRunsAndClears() {
        prefs.edit().putBoolean(CommandHistoryStore.PREF_ENABLED, true).commit()
        store.add("host:1", "uptime")
        val sent = mutableListOf<Pair<String, Boolean>>()
        var dismissed = false
        compose.setContent {
            ConnectBotTheme {
                CommandHistoryDialog(
                    hostKey = "host:1",
                    onSend = { c, run -> sent += c to run },
                    onDismiss = { dismissed = true },
                )
            }
        }
        compose.onNodeWithText("uptime").performClick()
        compose.onNodeWithContentDescription("Run").performClick()
        assertEquals(listOf("uptime" to false, "uptime" to true), sent)
        compose.onNodeWithText("Clear").performClick()
        compose.onNodeWithText("No commands saved", substring = true).assertIsDisplayed()
        assertTrue(store.list("host:1").isEmpty())
        compose.onNodeWithText("Cancel").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun settingsSectionTogglesPreferencesAndClearsHistory() {
        store.add("host:1", "ls")
        compose.setContent { ConnectBotTheme { LazyColumn { tenSevenSettingsItems() } } }
        compose.onNodeWithText("1 command saved on this phone").assertIsDisplayed()
        compose.onNodeWithText("Menu key is Ctrl").performClick()
        compose.onNodeWithText("Remember commands").performClick()
        assertTrue(prefs.getBoolean(TenSevenTerminalKeys.PREF_MENU_CTRL, false))
        assertTrue(prefs.getBoolean(CommandHistoryStore.PREF_ENABLED, false))
        compose.onNodeWithText("Clear command history").performClick()
        compose.onNodeWithText("0 commands saved on this phone").assertIsDisplayed()
        assertEquals(0, store.count())
    }

    @Test
    fun unsetFontResolvesToTheBundledFont() {
        var result: TerminalTypefaceResult? = null
        compose.setContent { result = rememberTerminalTypefaceResultFromStoredValue(null) }
        compose.waitUntil(timeoutMillis = 5_000) { result?.isLoading == false }
        assertEquals(false, result?.loadFailed)
        assertEquals("MesloLGS NF (Nerd Font)", result?.requestedFontName)
        assertTrue(result?.typeface != android.graphics.Typeface.MONOSPACE)
    }

    @Test
    fun zshDialogShowsAndCopiesTheScript() {
        var dismissed = false
        compose.setContent { ConnectBotTheme { ZshSetupDialog(onDismiss = { dismissed = true }) } }
        compose.onNodeWithText("Zsh setup").assertIsDisplayed()
        compose.onNodeWithText("Copy script").performClick()
        val clipboard = compose.activity.getSystemService(android.content.ClipboardManager::class.java)
        assertTrue(clipboard.primaryClip!!.getItemAt(0).text.contains("powerlevel10k"))
        compose.onNodeWithText("OK").performClick()
        assertTrue(dismissed)
    }
}
