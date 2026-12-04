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

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CommandHistoryTest {
    private var screen = ""
    private val tracker = CommandLineTracker { screen }

    private fun type(text: String): List<String> {
        screen = "me@host ~ % $text"
        return tracker.feed(text.toByteArray()) + tracker.feed("\r".toByteArray())
    }

    @Test
    fun keepsAnEchoedLine() {
        assertEquals(listOf("ls -la"), type("ls -la"))
    }

    @Test
    fun backspaceAndCtrlUEditTheLine() {
        screen = "% git status"
        val done = tracker.feed("git sx\u007ftatus".toByteArray()) + tracker.feed("\r".toByteArray())
        assertEquals(listOf("git status"), done)
        screen = "% pwd"
        assertEquals(listOf("pwd"), tracker.feed("oops\u0015pwd\r".toByteArray()))
    }

    @Test
    fun dropsLinesEditedWithEscapeTabOrCtrlC() {
        screen = "% ls"
        assertTrue(tracker.feed("l\u001b[Ds\r".toByteArray()).isEmpty())
        assertTrue(tracker.feed("gi\tstatus\r".toByteArray()).isEmpty())
        assertTrue(tracker.feed("rm -rf x\u0003".toByteArray()).isEmpty())
        assertEquals(listOf("ls"), tracker.feed("ls\r".toByteArray()))
    }

    @Test
    fun dropsBlankAndSpacePrefixedLines() {
        assertTrue(type("   ").isEmpty())
        assertTrue(type(" export TOKEN=1").isEmpty())
    }

    @Test
    fun dropsTextThatWasNotEchoed() {
        screen = "[sudo] password for me: "
        assertTrue(tracker.feed("hunter2\r".toByteArray()).isEmpty())
        screen = ""
        assertTrue(tracker.feed("hunter2\r".toByteArray()).isEmpty())
    }

    @Test
    fun dropsEchoedTextAtASecretPrompt() {
        screen = "Enter PIN: 1234"
        assertTrue(tracker.feed("1234\r".toByteArray()).isEmpty())
        assertTrue(CommandLineTracker.looksLikeSecretPrompt("Enter passphrase for key: abc"))
        assertFalse(CommandLineTracker.looksLikeSecretPrompt("me@host ~ % sudo passwd"))
    }

    @Test
    fun wrappedLineCountsAsEchoed() {
        assertTrue(CommandLineTracker.isEchoed("echo a-very-long-command", "long-command"))
        assertFalse(CommandLineTracker.isEchoed("abc", "xyz"))
    }

    @Test
    fun overlongLinesAreDropped() {
        val long = "x".repeat(CommandLineTracker.MAX_LENGTH + 1)
        assertTrue(type(long).isEmpty())
    }

    @Test
    fun primedLineIsKeptOnEnter() {
        tracker.prime("make test")
        screen = "% make test"
        assertEquals(listOf("make test"), tracker.feed("\r".toByteArray()))
    }

    @Test
    fun storeKeepsNewestFirstWithoutDuplicates() {
        val store = CommandHistoryStore(ApplicationProvider.getApplicationContext())
        store.clearAll()
        val key = CommandHistoryStore.hostKey(7, "box")
        store.add(key, "ls")
        store.add(key, "pwd")
        store.add(key, "ls")
        assertEquals(listOf("ls", "pwd"), store.list(key))
        assertEquals(2, store.count())
        store.remove(key, "pwd")
        assertEquals(listOf("ls"), store.list(key))
        store.clear(key)
        assertTrue(store.list(key).isEmpty())
    }

    @Test
    fun storeIsCappedAndKeyedPerHost() {
        val store = CommandHistoryStore(ApplicationProvider.getApplicationContext())
        store.clearAll()
        repeat(CommandHistoryStore.MAX_ENTRIES + 5) { store.add("host:1", "cmd $it") }
        assertEquals(CommandHistoryStore.MAX_ENTRIES, store.list("host:1").size)
        assertEquals("cmd ${CommandHistoryStore.MAX_ENTRIES + 4}", store.list("host:1").first())
        assertTrue(store.list("host:2").isEmpty())
        assertEquals("nick:quick", CommandHistoryStore.hostKey(0, "quick"))
    }
}
