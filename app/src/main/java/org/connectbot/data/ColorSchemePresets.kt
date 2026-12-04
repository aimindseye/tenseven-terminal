/*
 * ConnectBot: simple, powerful, open-source SSH client for Android
 * Copyright 2025-2026 Kenny Root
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

package org.connectbot.data

/**
 * Built-in color scheme presets for terminal emulation.
 * Each preset defines 16 colors in the terminal palette.
 */
object ColorSchemePresets {

    /**
     * ConnectBot's original terminal colors. TenSeven lists it as "Classic"; the default
     * scheme (id -1) is [tensevenDark]. Palette editing still starts from these colors.
     */
    val default = PresetScheme(
        name = "Classic",
        description = "ConnectBot's original terminal colors",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff000000.toInt(), // black
            0xffcc0000.toInt(), // red
            0xff00cc00.toInt(), // green
            0xffcccc00.toInt(), // brown
            0xff0000cc.toInt(), // blue
            0xffcc00cc.toInt(), // purple
            0xff00cccc.toInt(), // cyan
            0xffcccccc.toInt(), // light grey
            0xff444444.toInt(), // dark grey
            0xffff4444.toInt(), // light red
            0xff44ff44.toInt(), // light green
            0xffffff44.toInt(), // yellow
            0xff4444ff.toInt(), // light blue
            0xffff44ff.toInt(), // light purple
            0xff44ffff.toInt(), // light cyan
            0xffffffff.toInt(), // white
        ),
    )

    /**
     * Solarized Dark - Popular low-contrast color scheme
     * Official colors from https://github.com/altercation/solarized
     */
    val solarizedDark = PresetScheme(
        name = "Solarized Dark",
        description = "Precision colors for machines and people",
        defaultFg = 12, // base0 (#839496)
        defaultBg = 8, // base03 (#002b36)
        colors = intArrayOf(
            // ANSI colors (0-15) - Official Solarized Dark mapping
            0xff073642.toInt(), // black: base02
            0xffdc322f.toInt(), // red
            0xff859900.toInt(), // green
            0xffb58900.toInt(), // yellow
            0xff268bd2.toInt(), // blue
            0xffd33682.toInt(), // magenta
            0xff2aa198.toInt(), // cyan
            0xffeee8d5.toInt(), // white: base2
            0xff002b36.toInt(), // bright black: base03
            0xffcb4b16.toInt(), // bright red: orange
            0xff586e75.toInt(), // bright green: base01
            0xff657b83.toInt(), // bright yellow: base00
            0xff839496.toInt(), // bright blue: base0
            0xff6c71c4.toInt(), // bright magenta: violet
            0xff93a1a1.toInt(), // bright cyan: base1
            0xfffdf6e3.toInt(), // bright white: base3
        ),
    )

    /**
     * Solarized Light - Light variant of Solarized
     * Official colors from https://github.com/altercation/solarized
     */
    val solarizedLight = PresetScheme(
        name = "Solarized Light",
        description = "Solarized with light background",
        defaultFg = 10, // base1 (#586e75)
        defaultBg = 15, // base3 (#fdf6e3)
        colors = intArrayOf(
            // ANSI colors (0-15) - Official Solarized Light mapping
            // Note: Light variant swaps dark/light base colors
            0xff073642.toInt(), // black: base02
            0xffdc322f.toInt(), // red
            0xff859900.toInt(), // green
            0xffb58900.toInt(), // yellow
            0xff268bd2.toInt(), // blue
            0xffd33682.toInt(), // magenta
            0xff2aa198.toInt(), // cyan
            0xffeee8d5.toInt(), // white: base2
            0xff002b36.toInt(), // bright black: base03
            0xffcb4b16.toInt(), // bright red: orange
            0xff586e75.toInt(), // bright green: base01
            0xff657b83.toInt(), // bright yellow: base00
            0xff839496.toInt(), // bright blue: base0
            0xff6c71c4.toInt(), // bright magenta: violet
            0xff93a1a1.toInt(), // bright cyan: base1
            0xfffdf6e3.toInt(), // bright white: base3
        ),
    )

    /**
     * Dracula - Dark theme with vibrant colors
     */
    val dracula = PresetScheme(
        name = "Dracula",
        description = "A dark theme for the terminal",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff282a36.toInt(), // background
            0xffff5555.toInt(), // red
            0xff50fa7b.toInt(), // green
            0xfff1fa8c.toInt(), // yellow
            0xffbd93f9.toInt(), // purple
            0xffff79c6.toInt(), // pink
            0xff8be9fd.toInt(), // cyan
            0xfff8f8f2.toInt(), // foreground
            0xff6272a4.toInt(), // selection
            0xffff6e6e.toInt(), // bright red
            0xff69ff94.toInt(), // bright green
            0xfffffa65.toInt(), // bright yellow
            0xffd6acff.toInt(), // bright purple
            0xffff92df.toInt(), // bright pink
            0xffa4ffff.toInt(), // bright cyan
            0xffffffff.toInt(), // bright white
        ),
    )

    /**
     * Nord - Arctic, north-bluish color palette
     */
    val nord = PresetScheme(
        name = "Nord",
        description = "An arctic, north-bluish color palette",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff2e3440.toInt(), // polar night
            0xffbf616a.toInt(), // red
            0xffa3be8c.toInt(), // green
            0xffebcb8b.toInt(), // yellow
            0xff81a1c1.toInt(), // blue
            0xffb48ead.toInt(), // purple
            0xff88c0d0.toInt(), // cyan
            0xffe5e9f0.toInt(), // snow storm
            0xff4c566a.toInt(), // polar night bright
            0xffbf616a.toInt(), // bright red
            0xffa3be8c.toInt(), // bright green
            0xffebcb8b.toInt(), // bright yellow
            0xff81a1c1.toInt(), // bright blue
            0xffb48ead.toInt(), // bright purple
            0xff8fbcbb.toInt(), // bright cyan
            0xffeceff4.toInt(), // bright white
        ),
    )

    /**
     * Gruvbox Dark - Retro groove color scheme
     */
    val gruvboxDark = PresetScheme(
        name = "Gruvbox Dark",
        description = "Retro groove color scheme",
        defaultFg = 15,
        defaultBg = 0,
        colors = intArrayOf(
            0xff282828.toInt(), // dark0
            0xffcc241d.toInt(), // red
            0xff98971a.toInt(), // green
            0xffd79921.toInt(), // yellow
            0xff458588.toInt(), // blue
            0xffb16286.toInt(), // purple
            0xff689d6a.toInt(), // aqua
            0xffa89984.toInt(), // gray
            0xff928374.toInt(), // dark gray
            0xfffb4934.toInt(), // bright red
            0xffb8bb26.toInt(), // bright green
            0xfffabd2f.toInt(), // bright yellow
            0xff83a598.toInt(), // bright blue
            0xffd3869b.toInt(), // bright purple
            0xff8ec07c.toInt(), // bright aqua
            0xffebdbb2.toInt(), // light
        ),
    )

    /**
     * Monokai - Sublime Text default color scheme
     */
    val monokai = PresetScheme(
        name = "Monokai",
        description = "Sublime Text inspired theme",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff272822.toInt(), // background
            0xfff92672.toInt(), // red
            0xffa6e22e.toInt(), // green
            0xfff4bf75.toInt(), // yellow
            0xff66d9ef.toInt(), // blue
            0xffae81ff.toInt(), // purple
            0xffa1efe4.toInt(), // cyan
            0xfff8f8f2.toInt(), // foreground
            0xff75715e.toInt(), // comment
            0xfffd971f.toInt(), // orange
            0xffa6e22e.toInt(), // bright green
            0xffe6db74.toInt(), // bright yellow
            0xff66d9ef.toInt(), // bright blue
            0xffae81ff.toInt(), // bright purple
            0xffa1efe4.toInt(), // bright cyan
            0xfff9f8f5.toInt(), // bright white
        ),
    )

    /**
     * Tomorrow Night - Clean, comfortable theme
     */
    val tomorrowNight = PresetScheme(
        name = "Tomorrow Night",
        description = "A clean and comfortable dark theme",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff1d1f21.toInt(), // background
            0xffcc6666.toInt(), // red
            0xffb5bd68.toInt(), // green
            0xfff0c674.toInt(), // yellow
            0xff81a2be.toInt(), // blue
            0xffb294bb.toInt(), // purple
            0xff8abeb7.toInt(), // cyan
            0xffc5c8c6.toInt(), // foreground
            0xff969896.toInt(), // bright black
            0xffcc6666.toInt(), // bright red
            0xffb5bd68.toInt(), // bright green
            0xfff0c674.toInt(), // bright yellow
            0xff81a2be.toInt(), // bright blue
            0xffb294bb.toInt(), // bright purple
            0xff8abeb7.toInt(), // bright cyan
            0xffffffff.toInt(), // bright white
        ),
    )

    /**
     * TenSeven: TenSeven Dark, the default: true black-ish background for OLED, TenSeven blue (#2E9BD6) for blue.
     */
    val tensevenDark = PresetScheme(
        name = "TenSeven Dark",
        description = "TenSeven default: near-black with the TenSeven blue accent",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff0b0d10.toInt(), // black
            0xffe5534b.toInt(), // red
            0xff57c785.toInt(), // green
            0xffe3b341.toInt(), // yellow
            0xff2e9bd6.toInt(), // blue
            0xffc678dd.toInt(), // magenta
            0xff39c5cf.toInt(), // cyan
            0xffd8dee6.toInt(), // white
            0xff4a5361.toInt(), // bright black
            0xffff6b63.toInt(), // bright red
            0xff7ee2a8.toInt(), // bright green
            0xfff5cc5a.toInt(), // bright yellow
            0xff5cb8ee.toInt(), // bright blue
            0xffd99bf0.toInt(), // bright magenta
            0xff6fdce4.toInt(), // bright cyan
            0xffffffff.toInt(), // bright white
        ),
    )

    /**
     * TenSeven: Amber monochrome on true black (OLED pixels off).
     */
    val oledAmber = PresetScheme(
        name = "TenSeven OLED Amber",
        description = "Amber on true black, easy on the eyes at night",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff000000.toInt(), // black
            0xffcc5500.toInt(), // red
            0xffe09b00.toInt(), // green
            0xffffb000.toInt(), // yellow
            0xffb37a00.toInt(), // blue
            0xffd98200.toInt(), // magenta
            0xffffc233.toInt(), // cyan
            0xffffb000.toInt(), // white
            0xff5c3d00.toInt(), // bright black
            0xffff7a33.toInt(), // bright red
            0xffffc94d.toInt(), // bright green
            0xffffd166.toInt(), // bright yellow
            0xffe6a100.toInt(), // bright blue
            0xffff9f40.toInt(), // bright magenta
            0xffffe08a.toInt(), // bright cyan
            0xffffe8b0.toInt(), // bright white
        ),
    )

    /**
     * TenSeven: Green phosphor monochrome on true black.
     */
    val greenPhosphor = PresetScheme(
        name = "Green Phosphor",
        description = "Classic green phosphor on true black",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff000000.toInt(), // black
            0xff1f8f3a.toInt(), // red
            0xff33ff66.toInt(), // green
            0xff66ff33.toInt(), // yellow
            0xff1a9950.toInt(), // blue
            0xff2eb85c.toInt(), // magenta
            0xff4dffa6.toInt(), // cyan
            0xff33ff66.toInt(), // white
            0xff0f4d1f.toInt(), // bright black
            0xff4dcc66.toInt(), // bright red
            0xff80ff9f.toInt(), // bright green
            0xffa6ff80.toInt(), // bright yellow
            0xff40cc80.toInt(), // bright blue
            0xff5ce68a.toInt(), // bright magenta
            0xff99ffcc.toInt(), // bright cyan
            0xffccffd9.toInt(), // bright white
        ),
    )

    /**
     * TenSeven: Catppuccin Mocha. Black is the base colour (#1E1E2E) so it can be the background; MIT licensed palette.
     */
    val catppuccinMocha = PresetScheme(
        name = "Catppuccin Mocha",
        description = "Soothing pastel theme (catppuccin.com)",
        defaultFg = 15,
        defaultBg = 0,
        colors = intArrayOf(
            0xff1e1e2e.toInt(), // black
            0xfff38ba8.toInt(), // red
            0xffa6e3a1.toInt(), // green
            0xfff9e2af.toInt(), // yellow
            0xff89b4fa.toInt(), // blue
            0xfff5c2e7.toInt(), // magenta
            0xff94e2d5.toInt(), // cyan
            0xffbac2de.toInt(), // white
            0xff585b70.toInt(), // bright black
            0xfff38ba8.toInt(), // bright red
            0xffa6e3a1.toInt(), // bright green
            0xfff9e2af.toInt(), // bright yellow
            0xff89b4fa.toInt(), // bright blue
            0xfff5c2e7.toInt(), // bright magenta
            0xff94e2d5.toInt(), // bright cyan
            0xffcdd6f4.toInt(), // bright white
        ),
    )

    /**
     * TenSeven: Tokyo Night. Black is the background colour (#1A1B26).
     */
    val tokyoNight = PresetScheme(
        name = "Tokyo Night",
        description = "Dark theme inspired by Tokyo at night",
        defaultFg = 15,
        defaultBg = 0,
        colors = intArrayOf(
            0xff1a1b26.toInt(), // black
            0xfff7768e.toInt(), // red
            0xff9ece6a.toInt(), // green
            0xffe0af68.toInt(), // yellow
            0xff7aa2f7.toInt(), // blue
            0xffbb9af7.toInt(), // magenta
            0xff7dcfff.toInt(), // cyan
            0xffa9b1d6.toInt(), // white
            0xff414868.toInt(), // bright black
            0xfff7768e.toInt(), // bright red
            0xff9ece6a.toInt(), // bright green
            0xffe0af68.toInt(), // bright yellow
            0xff7aa2f7.toInt(), // bright blue
            0xffbb9af7.toInt(), // bright magenta
            0xff7dcfff.toInt(), // bright cyan
            0xffc0caf5.toInt(), // bright white
        ),
    )

    /**
     * TenSeven: One Dark. Black is the background colour (#282C34).
     */
    val oneDark = PresetScheme(
        name = "One Dark",
        description = "Atom's One Dark",
        defaultFg = 7,
        defaultBg = 0,
        colors = intArrayOf(
            0xff282c34.toInt(), // black
            0xffe06c75.toInt(), // red
            0xff98c379.toInt(), // green
            0xffe5c07b.toInt(), // yellow
            0xff61afef.toInt(), // blue
            0xffc678dd.toInt(), // magenta
            0xff56b6c2.toInt(), // cyan
            0xffabb2bf.toInt(), // white
            0xff5c6370.toInt(), // bright black
            0xffe06c75.toInt(), // bright red
            0xff98c379.toInt(), // bright green
            0xffe5c07b.toInt(), // bright yellow
            0xff61afef.toInt(), // bright blue
            0xffc678dd.toInt(), // bright magenta
            0xff56b6c2.toInt(), // bright cyan
            0xffffffff.toInt(), // bright white
        ),
    )

    /**
     * TenSeven: High contrast for bright sunlight and low vision.
     */
    val highContrast = PresetScheme(
        name = "High Contrast",
        description = "Pure white on black with bright, distinct colours",
        defaultFg = 15,
        defaultBg = 0,
        colors = intArrayOf(
            0xff000000.toInt(), // black
            0xffff3b3b.toInt(), // red
            0xff00ff66.toInt(), // green
            0xffffff00.toInt(), // yellow
            0xff4da6ff.toInt(), // blue
            0xffff66ff.toInt(), // magenta
            0xff00ffff.toInt(), // cyan
            0xffffffff.toInt(), // white
            0xff808080.toInt(), // bright black
            0xffff7070.toInt(), // bright red
            0xff66ff99.toInt(), // bright green
            0xffffff80.toInt(), // bright yellow
            0xff80c0ff.toInt(), // bright blue
            0xffff99ff.toInt(), // bright magenta
            0xff80ffff.toInt(), // bright cyan
            0xffffffff.toInt(), // bright white
        ),
    )

    /**
     * List of all built-in color scheme presets. A preset's id is -(index + 1), so existing
     * entries keep their place; new ones go at the end.
     */
    val builtInSchemes = listOf(
        tensevenDark, // id -1, the default scheme of every new profile
        solarizedDark,
        solarizedLight,
        dracula,
        nord,
        gruvboxDark,
        monokai,
        tomorrowNight,
        default, // ConnectBot's original colours, now "Classic"
        oledAmber,
        greenPhosphor,
        catppuccinMocha,
        tokyoNight,
        oneDark,
        highContrast,
    )

    /**
     * Represents a preset color scheme definition.
     */
    data class PresetScheme(
        val name: String,
        val description: String,
        val defaultFg: Int,
        val defaultBg: Int,
        val colors: IntArray,
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as PresetScheme

            if (defaultFg != other.defaultFg) return false
            if (defaultBg != other.defaultBg) return false
            if (name != other.name) return false
            if (description != other.description) return false
            if (!colors.contentEquals(other.colors)) return false

            return true
        }

        override fun hashCode(): Int {
            var result = defaultFg
            result = 31 * result + defaultBg
            result = 31 * result + name.hashCode()
            result = 31 * result + description.hashCode()
            result = 31 * result + colors.contentHashCode()
            return result
        }
    }
}
