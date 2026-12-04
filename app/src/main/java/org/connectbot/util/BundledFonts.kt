/*
 * TenSeven Terminal
 * Copyright 2026 TenSeven contributors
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
import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap

/**
 * TenSeven: fonts shipped inside the APK (assets/fonts). They load offline, so the
 * default terminal font works on a phone without Google Play Services.
 */
object BundledFonts {
    private val cache = ConcurrentHashMap<String, Typeface>()

    /** Load the bundled typeface at [assetPath], or null when the asset is missing or invalid. */
    fun load(context: Context, assetPath: String): Typeface? {
        cache[assetPath]?.let { return it }
        // createFromAsset throws a plain RuntimeException when the asset is missing or not a font.
        return runCatching { Typeface.createFromAsset(context.applicationContext.assets, assetPath) }
            .onSuccess { cache[assetPath] = it }
            .onFailure { Timber.w(it, "Bundled font missing: $assetPath") }
            .getOrNull()
    }

    /** Load the typeface for a stored font value if it names a bundled font. */
    fun loadForStoredValue(context: Context, storedValue: String?): Typeface? {
        val assetPath = TerminalFont.getAssetPath(storedValue) ?: return null
        return load(context, assetPath)
    }
}
