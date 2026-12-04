/*
 * TenSeven Terminal: ConnectBot for the Unihertz Titan 2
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

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.security.GeneralSecurityException

class EncryptorTest {
    private val secret = "correct horse battery staple".toByteArray()

    @Test
    fun roundTrips() {
        val sealed = Encryptor.encrypt("pass phrase", secret)
        assertArrayEquals(secret, Encryptor.decrypt("pass phrase", sealed))
    }

    @Test
    fun eachEncryptionIsFresh() {
        assertFalse(Encryptor.encrypt("p", secret).contentEquals(Encryptor.encrypt("p", secret)))
    }

    @Test(expected = GeneralSecurityException::class)
    fun wrongPassphraseFails() {
        Encryptor.decrypt("wrong", Encryptor.encrypt("right", secret))
    }

    @Test(expected = GeneralSecurityException::class)
    fun tamperingFails() {
        val sealed = Encryptor.encrypt("p", secret)
        sealed[sealed.size - 1] = (sealed[sealed.size - 1].toInt() xor 1).toByte()
        Encryptor.decrypt("p", sealed)
    }

    @Test(expected = GeneralSecurityException::class)
    fun rejectsOtherFormats() {
        Encryptor.decrypt("p", ByteArray(64))
    }

    @Test
    fun pbkdf2MatchesRfc7914Vector() {
        // RFC 7914 section 11: PBKDF2-HMAC-SHA256, P="passwd", S="salt", c=1, first 32 bytes.
        val expected = "55ac046e56e3089fec1691c22544b605f94185216dde0465e68b9d57c20dacbc"
        val key = Encryptor.deriveKey("passwd", "salt".toByteArray(), 1)
        assertEquals(expected, key.joinToString("") { "%02x".format(it) })
    }
}
