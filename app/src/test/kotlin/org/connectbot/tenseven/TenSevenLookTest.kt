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

import android.graphics.Typeface
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.connectbot.data.ColorSchemePresets
import org.connectbot.util.BundledFonts
import org.connectbot.util.TerminalFont
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TenSevenLookTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun unsetFontIsTheBundledNerdFont() {
        assertEquals(TerminalFont.MESLO_LGS_NF, TerminalFont.fromName(null))
        assertEquals("MesloLGS NF (Nerd Font)", TerminalFont.getDisplayName(null))
        assertEquals("fonts/MesloLGS_NF_Regular.ttf", TerminalFont.getAssetPath(null))
        assertEquals("fonts/MesloLGS_NF_Regular.ttf", TerminalFont.getAssetPath("MESLO_LGS_NF"))
        assertNull(TerminalFont.getAssetPath("SYSTEM_DEFAULT"))
        assertNull(TerminalFont.getAssetPath("local:MesloLGS_NF_Regular.ttf"))
        assertEquals(listOf(TerminalFont.MESLO_LGS_NF, TerminalFont.SYSTEM_DEFAULT), TerminalFont.offlineEntries)
    }

    @Test
    fun bundledFontAndLicenseShipInTheApk() {
        val names = context.assets.list("fonts")!!.toList()
        assertTrue(names.contains("MesloLGS_NF_Regular.ttf"))
        assertTrue(names.contains("MesloLGS_NF_LICENSE.txt"))
        val typeface: Typeface? = BundledFonts.loadForStoredValue(context, null)
        assertNotNull(typeface)
        assertNull(BundledFonts.load(context, "fonts/missing.ttf"))
    }

    @Test
    fun zshScriptShipsInTheApk() {
        val script = context.assets.open(ZSH_SETUP_ASSET).bufferedReader().use { it.readText() }
        assertTrue(script.startsWith("#!/usr/bin/env bash"))
        listOf("ohmyzsh", "zsh-autosuggestions", "zsh-syntax-highlighting", "powerlevel10k").forEach {
            assertTrue(it, script.contains(it))
        }
    }

    @Test
    fun tensevenDarkIsTheDefaultSchemeAndOldIdsKeepTheirPlace() {
        val names = ColorSchemePresets.builtInSchemes.map { it.name }
        assertEquals("TenSeven Dark", names[0])
        assertEquals(
            listOf("Solarized Dark", "Solarized Light", "Dracula", "Nord", "Gruvbox Dark", "Monokai", "Tomorrow Night"),
            names.subList(1, 8),
        )
        assertEquals(names.size, names.toSet().size)
        val added = listOf(
            "Classic",
            "TenSeven OLED Amber",
            "Green Phosphor",
            "Catppuccin Mocha",
            "Tokyo Night",
            "One Dark",
            "High Contrast",
        )
        assertTrue(names.containsAll(added))
        ColorSchemePresets.builtInSchemes.forEach {
            assertEquals(it.name, 16, it.colors.size)
            assertTrue(it.name, it.defaultFg in 0..15 && it.defaultBg in 0..15 && it.defaultFg != it.defaultBg)
        }
    }
}
