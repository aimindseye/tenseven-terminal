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

package org.connectbot.util

import android.content.Context
import android.graphics.Typeface
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

/** TenSeven: the bundled MesloLGS NF loads through every TerminalFontProvider entry point, offline. */
@RunWith(AndroidJUnit4::class)
class TerminalFontProviderBundledTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val provider = TerminalFontProvider(context, Dispatchers.Unconfined)
    private val meslo = BundledFonts.load(context, TerminalFont.MESLO_LGS_NF.assetPath!!)

    @Test
    fun bundledFontLoadsEverywhere() = runBlocking {
        assertNotNull(meslo)
        assertSame(meslo, provider.loadFontSuspend(TerminalFont.MESLO_LGS_NF))
        assertSame(meslo, provider.loadFontFromStoredValueSuspend(null))
        assertSame(meslo, provider.loadFontFromStoredValueSuspend("MESLO_LGS_NF"))
        assertSame(meslo, provider.getTypeface(TerminalFont.MESLO_LGS_NF))
        assertSame(meslo, provider.getCachedTypeface(TerminalFont.MESLO_LGS_NF))
        var viaCallback: Typeface? = null
        provider.loadFont(TerminalFont.MESLO_LGS_NF) { viaCallback = it }
        assertSame(meslo, viaCallback)
        viaCallback = null
        provider.loadFontFromStoredValue(null) { viaCallback = it }
        assertSame(meslo, viaCallback)
    }

    @Test
    fun systemDefaultStaysMonospace() = runBlocking {
        assertEquals(Typeface.MONOSPACE, provider.loadFontSuspend(TerminalFont.SYSTEM_DEFAULT))
        assertEquals(Typeface.MONOSPACE, provider.loadFontFromStoredValueSuspend("SYSTEM_DEFAULT"))
        assertEquals(Typeface.MONOSPACE, provider.getCachedTypeface(TerminalFont.SYSTEM_DEFAULT))
        assertEquals(Typeface.SERIF, provider.getTypeface(TerminalFont.SYSTEM_DEFAULT, Typeface.SERIF))
        var viaCallback: Typeface? = null
        provider.loadFont(TerminalFont.SYSTEM_DEFAULT) { viaCallback = it }
        assertEquals(Typeface.MONOSPACE, viaCallback)
        viaCallback = null
        provider.loadFontFromStoredValue("SYSTEM_DEFAULT") { viaCallback = it }
        assertEquals(Typeface.MONOSPACE, viaCallback)
        assertNotEquals(meslo, Typeface.MONOSPACE)
    }
}
