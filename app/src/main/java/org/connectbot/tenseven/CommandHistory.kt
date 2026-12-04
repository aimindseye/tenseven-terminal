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

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONException

/**
 * Rebuilds the command line the user types from the bytes the terminal sends, so a finished line
 * can be offered again later. It is careful rather than complete: a line is dropped when the user
 * moved the cursor, used Tab or the shell's own history (anything with Esc or another control
 * key), when the text is not echoed on screen (a password prompt), or when the screen asks for a
 * password, passphrase, PIN, token or code. Lines that start with a space are not kept either, as
 * zsh and bash do with HIST_IGNORE_SPACE.
 */
class CommandLineTracker(private val textBeforeCursor: () -> String) {
    private val line = StringBuilder()
    private var dirty = false

    /** Feed bytes sent to the host; returns the finished lines that are safe to keep. */
    fun feed(data: ByteArray): List<String> {
        val done = mutableListOf<String>()
        String(data, Charsets.UTF_8).forEach { ch ->
            when {
                ch == '\r' || ch == '\n' -> {
                    commit()?.let(done::add)
                    reset()
                }

                ch == DEL || ch == BACKSPACE -> if (line.isNotEmpty()) line.setLength(line.length - 1)

                ch == CTRL_U -> line.setLength(0)

                ch == CTRL_C -> reset()

                ch < ' ' || ch == '�' -> dirty = true

                else -> {
                    line.append(ch)
                    if (line.length > MAX_LENGTH) dirty = true
                }
            }
        }
        return done
    }

    /** The user put [text] on the command line from the history list, without pressing Enter. */
    fun prime(text: String) {
        line.setLength(0)
        line.append(text)
        dirty = false
    }

    private fun reset() {
        line.setLength(0)
        dirty = false
    }

    private fun commit(): String? {
        val command = line.toString()
        if (dirty || command.isBlank() || command.startsWith(' ')) return null
        val screen = textBeforeCursor()
        return command.trimEnd().takeIf { isEchoed(command, screen) && !looksLikeSecretPrompt(screen) }
    }

    companion object {
        const val MAX_LENGTH = 1000
        private const val DEL = '\u007f'
        private const val BACKSPACE = '\b'
        private const val CTRL_U = '\u0015'
        private const val CTRL_C = '\u0003'
        private val SECRET_PROMPT = Regex(
            "(?i)(pass(word|phrase|code)?|\\bpin\\b|token|secret|otp|one-time|verification code|2fa)" +
                "[^\\n]*[:?>]\\s*\\S*$",
        )

        /** The typed text is on the cursor row (or the row is its wrapped tail), so the host echoed it. */
        fun isEchoed(command: String, screen: String): Boolean {
            if (screen.isEmpty()) return false
            return screen.endsWith(command) || (command.length > screen.length && command.endsWith(screen))
        }

        fun looksLikeSecretPrompt(screen: String): Boolean = SECRET_PROMPT.containsMatchIn(screen)
    }
}

/**
 * Per-host command history kept only on this phone, in the app's private storage. It is off
 * unless the user turns it on in Settings, is excluded from backups (the app allows none), and
 * can be cleared per host or all at once.
 */
class CommandHistoryStore(context: Context) {
    private val store: SharedPreferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun list(hostKey: String): List<String> {
        val raw = store.getString(hostKey, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { array.getString(it) }
        } catch (_: JSONException) {
            emptyList()
        }
    }

    /** Add [command] as the most recent entry, dropping an older copy and the oldest past [MAX_ENTRIES]. */
    fun add(hostKey: String, command: String) {
        val entries = (listOf(command) + list(hostKey).filterNot { it == command }).take(MAX_ENTRIES)
        store.edit { putString(hostKey, JSONArray(entries).toString()) }
    }

    fun remove(hostKey: String, command: String) {
        store.edit { putString(hostKey, JSONArray(list(hostKey).filterNot { it == command }).toString()) }
    }

    fun clear(hostKey: String) = store.edit { remove(hostKey) }

    fun clearAll() = store.edit { clear() }

    fun count(): Int = store.all.keys.sumOf { list(it).size }

    companion object {
        /** Preference key (default off) in the app's default preferences. */
        const val PREF_ENABLED = "tenseven_command_history"
        const val FILE = "tenseven_command_history"
        const val MAX_ENTRIES = 200

        fun hostKey(hostId: Long, nickname: String): String = if (hostId > 0) "host:$hostId" else "nick:$nickname"
    }
}
