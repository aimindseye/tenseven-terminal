/*
 * TenSeven Terminal: ConnectBot for the Unihertz Titan 2, for keyboards without a Ctrl or Esc key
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

import android.view.KeyEvent
import org.connectbot.service.TerminalKeyListener

/** What a key does in the console on a keyboard with no Ctrl or Esc (the Titan 2 has neither). */
enum class TenSevenTerminalKey { Ctrl, Esc, Swallow, None }

/**
 * The Menu-as-Ctrl mapping is optional (Settings, off by default). When on, in the console the Menu (BlackBerry) key is a sticky Ctrl, as the
 * on-screen Ctrl is: press it, then C, for Ctrl+C; twice locks it, three times releases it. Back
 * while Ctrl is on sends Esc instead of leaving the console. Everything else is untouched.
 */
object TenSevenTerminalKeys {
    /** Preference key (default off): Menu is a sticky Ctrl and Back-with-Ctrl is Esc. */
    const val PREF_MENU_CTRL = "tenseven_menu_ctrl"
    const val KEYCODE_BACK = 4
    const val KEYCODE_MENU = 82

    /** Back sent Esc on key-down; its repeats and key-up must not leave the console. */
    private var escapePending = false
    private var lastEvent: KeyEvent? = null
    private var lastResult = false

    fun decide(
        keyCode: Int,
        down: Boolean,
        repeat: Int,
        ctrlActive: Boolean,
        escapePending: Boolean,
    ): TenSevenTerminalKey = when {
        keyCode == KEYCODE_MENU -> if (down && repeat == 0) TenSevenTerminalKey.Ctrl else TenSevenTerminalKey.Swallow
        keyCode == KEYCODE_BACK && down && repeat == 0 && ctrlActive -> TenSevenTerminalKey.Esc
        keyCode == KEYCODE_BACK && escapePending -> TenSevenTerminalKey.Swallow
        else -> TenSevenTerminalKey.None
    }

    /** True when the key was used here. The same event may arrive twice (preview and intercept). */
    fun handle(event: KeyEvent, keys: TerminalKeyListener?): Boolean {
        if (event === lastEvent) return lastResult
        lastEvent = event
        val down = event.action == KeyEvent.ACTION_DOWN
        val action =
            if (keys == null) {
                TenSevenTerminalKey.None
            } else {
                decide(event.keyCode, down, event.repeatCount, keys.isCtrlActive(), escapePending)
            }
        when (action) {
            TenSevenTerminalKey.Ctrl -> keys?.metaPress(TerminalKeyListener.CTRL_ON, true)

            TenSevenTerminalKey.Esc -> {
                escapePending = true
                // Esc alone: drop the Ctrl that asked for it, locked or not.
                while (keys?.isCtrlActive() == true) keys.metaPress(TerminalKeyListener.CTRL_ON, true)
                keys?.sendEscape()
            }

            TenSevenTerminalKey.Swallow, TenSevenTerminalKey.None -> Unit
        }
        if (event.keyCode == KEYCODE_BACK && !down) escapePending = false
        lastResult = action != TenSevenTerminalKey.None
        return lastResult
    }
}
