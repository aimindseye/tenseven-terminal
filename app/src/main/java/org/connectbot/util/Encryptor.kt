/*
 * ConnectBot: simple, powerful, open-source SSH client for Android
 * Copyright 2007-2026 Kenny Root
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

import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Passphrase encryption for stored private keys.
 *
 * TenSeven: replaces ConnectBot's AES-128-CBC with a key and IV from iterated SHA-256. The format is
 * `MAGIC | salt (16) | nonce (12) | AES-256-GCM ciphertext and tag`, with the key derived by PBKDF2-HMAC-SHA256.
 * GCM authenticates the data, so a wrong passphrase or a changed byte fails instead of decrypting to garbage. There
 * is no reader for ConnectBot's old format: this app never had keys stored in it (backups are off, and imports go
 * through PEM or OpenSSH files).
 */
object Encryptor {
    private val MAGIC = byteArrayOf('T'.code.toByte(), '7'.code.toByte(), 'K'.code.toByte(), 1)
    private const val SALT_BYTES = 16
    private const val NONCE_BYTES = 12
    private const val TAG_BITS = 128
    private const val KEY_BYTES = 32

    /** PBKDF2 rounds: OWASP's 2023 floor for HMAC-SHA256 is 600k; this is a compromise for unlocking on a phone. */
    const val ITERATIONS = 210_000

    private const val HMAC = "HmacSHA256"
    private const val CIPHER = "AES/GCM/NoPadding"

    private val random = SecureRandom()

    @Throws(GeneralSecurityException::class)
    fun encrypt(password: String, cleartext: ByteArray): ByteArray {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val key = deriveKey(password, salt, ITERATIONS)
        try {
            val cipher = Cipher.getInstance(CIPHER)
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, nonce))
            cipher.updateAAD(MAGIC)
            val sealed = cipher.doFinal(cleartext)
            return ByteBuffer.allocate(MAGIC.size + SALT_BYTES + NONCE_BYTES + sealed.size)
                .put(MAGIC)
                .put(salt)
                .put(nonce)
                .put(sealed)
                .array()
        } finally {
            key.fill(0)
        }
    }

    @Throws(GeneralSecurityException::class)
    fun decrypt(password: String, data: ByteArray): ByteArray {
        val header = MAGIC.size + SALT_BYTES + NONCE_BYTES
        if (data.size < header + TAG_BITS / Byte.SIZE_BITS || !data.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) {
            throw GeneralSecurityException("Not an encrypted TenSeven key")
        }
        val salt = data.copyOfRange(MAGIC.size, MAGIC.size + SALT_BYTES)
        val nonce = data.copyOfRange(MAGIC.size + SALT_BYTES, header)
        val key = deriveKey(password, salt, ITERATIONS)
        try {
            val cipher = Cipher.getInstance(CIPHER)
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, nonce))
            cipher.updateAAD(MAGIC)
            return cipher.doFinal(data, header, data.size - header)
        } finally {
            key.fill(0)
        }
    }

    /**
     * PBKDF2-HMAC-SHA256 (RFC 8018) for one 32-byte block. Written out because the platform's
     * PBKDF2WithHmacSHA256 needs API 26 and this app supports API 24.
     */
    internal fun deriveKey(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val mac = Mac.getInstance(HMAC)
        val pw = password.toByteArray(Charsets.UTF_8)
        mac.init(SecretKeySpec(if (pw.isEmpty()) ByteArray(1) else pw, HMAC))
        pw.fill(0)
        mac.update(salt)
        mac.update(byteArrayOf(0, 0, 0, 1))
        var u = mac.doFinal()
        val out = u.copyOf()
        repeat(iterations - 1) {
            u = mac.doFinal(u)
            for (i in out.indices) out[i] = (out[i].toInt() xor u[i].toInt()).toByte()
        }
        return out.copyOf(KEY_BYTES)
    }
}
