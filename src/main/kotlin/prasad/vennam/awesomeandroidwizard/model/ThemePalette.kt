package prasad.vennam.awesomeandroidwizard.model

import java.awt.Color
import kotlin.math.pow

data class ThemePalette(
    val primaryLightHex: String,
    val onPrimaryLightHex: String,
    val primaryContainerLightHex: String,
    val onPrimaryContainerLightHex: String,
    val secondaryLightHex: String,
    val onSecondaryLightHex: String,
    val secondaryContainerLightHex: String,
    val onSecondaryContainerLightHex: String,
    val tertiaryLightHex: String,
    val onTertiaryLightHex: String,
    val tertiaryContainerLightHex: String,
    val onTertiaryContainerLightHex: String,
    val backgroundLightHex: String,
    val surfaceLightHex: String,
    val surfaceVariantLightHex: String,
    val outlineLightHex: String,
    val primaryDarkHex: String,
    val onPrimaryDarkHex: String,
    val primaryContainerDarkHex: String,
    val onPrimaryContainerDarkHex: String,
    val secondaryDarkHex: String,
    val onSecondaryDarkHex: String,
    val secondaryContainerDarkHex: String,
    val onSecondaryContainerDarkHex: String,
    val tertiaryDarkHex: String,
    val onTertiaryDarkHex: String,
    val tertiaryContainerDarkHex: String,
    val onTertiaryContainerDarkHex: String,
    val backgroundDarkHex: String,
    val surfaceDarkHex: String,
    val surfaceVariantDarkHex: String,
    val outlineDarkHex: String
) {
    fun minimumBrandTextContrastRatio(): Double = listOf(
        primaryLightHex to onPrimaryLightHex,
        secondaryLightHex to onSecondaryLightHex,
        tertiaryLightHex to onTertiaryLightHex,
        primaryDarkHex to onPrimaryDarkHex,
        secondaryDarkHex to onSecondaryDarkHex,
        tertiaryDarkHex to onTertiaryDarkHex,
        primaryContainerLightHex to onPrimaryContainerLightHex,
        secondaryContainerLightHex to onSecondaryContainerLightHex,
        tertiaryContainerLightHex to onTertiaryContainerLightHex,
        primaryContainerDarkHex to onPrimaryContainerDarkHex,
        secondaryContainerDarkHex to onSecondaryContainerDarkHex,
        tertiaryContainerDarkHex to onTertiaryContainerDarkHex
    ).minOf { (background, foreground) -> contrastRatio(background, foreground) }

    companion object {
        private val seedPattern = Regex("^#?([A-Fa-f0-9]{6})$")

        fun normalizeSeedHex(seedHex: String): String? =
            seedPattern.matchEntire(seedHex.trim())?.groupValues?.get(1)?.uppercase()?.let { "#$it" }

        fun from(preset: ColorPreset, seedHex: String = "#6750A4"): ThemePalette =
            if (preset == ColorPreset.CUSTOM_SEED) {
                fromSeed(normalizeSeedHex(seedHex) ?: throw IllegalArgumentException("Seed color must be a 6-digit hex value."))
            } else {
                fromPreset(preset)
            }

        fun contrastRatio(backgroundHex: String, foregroundHex: String): Double {
            fun luminance(hex: String): Double {
                val rgb = hex.removePrefix("0x").removePrefix("#").toLong(16)
                fun channel(shift: Int): Double {
                    val value = ((rgb shr shift) and 0xFF).toDouble() / 255.0
                    return if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
                }
                return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
            }

            val first = luminance(backgroundHex)
            val second = luminance(foregroundHex)
            return (maxOf(first, second) + 0.05) / (minOf(first, second) + 0.05)
        }

        private fun fromPreset(preset: ColorPreset) = ThemePalette(
            primaryLightHex = preset.primaryLightHex,
            onPrimaryLightHex = preset.onPrimaryLightHex,
            primaryContainerLightHex = preset.primaryContainerLightHex,
            onPrimaryContainerLightHex = preset.onPrimaryContainerLightHex,
            secondaryLightHex = preset.secondaryLightHex,
            onSecondaryLightHex = preset.onSecondaryLightHex,
            secondaryContainerLightHex = preset.secondaryContainerLightHex,
            onSecondaryContainerLightHex = preset.onSecondaryContainerLightHex,
            tertiaryLightHex = preset.tertiaryLightHex,
            onTertiaryLightHex = preset.onTertiaryLightHex,
            tertiaryContainerLightHex = preset.tertiaryContainerLightHex,
            onTertiaryContainerLightHex = preset.onTertiaryContainerLightHex,
            backgroundLightHex = preset.backgroundLightHex,
            surfaceLightHex = preset.surfaceLightHex,
            surfaceVariantLightHex = preset.surfaceVariantLightHex,
            outlineLightHex = preset.outlineLightHex,
            primaryDarkHex = preset.primaryDarkHex,
            onPrimaryDarkHex = preset.onPrimaryDarkHex,
            primaryContainerDarkHex = preset.primaryContainerDarkHex,
            onPrimaryContainerDarkHex = preset.onPrimaryContainerDarkHex,
            secondaryDarkHex = preset.secondaryDarkHex,
            onSecondaryDarkHex = preset.onSecondaryDarkHex,
            secondaryContainerDarkHex = preset.secondaryContainerDarkHex,
            onSecondaryContainerDarkHex = preset.onSecondaryContainerDarkHex,
            tertiaryDarkHex = preset.tertiaryDarkHex,
            onTertiaryDarkHex = preset.onTertiaryDarkHex,
            tertiaryContainerDarkHex = preset.tertiaryContainerDarkHex,
            onTertiaryContainerDarkHex = preset.onTertiaryContainerDarkHex,
            backgroundDarkHex = preset.backgroundDarkHex,
            surfaceDarkHex = preset.surfaceDarkHex,
            surfaceVariantDarkHex = preset.surfaceVariantDarkHex,
            outlineDarkHex = preset.outlineDarkHex
        )

        private fun fromSeed(seedHex: String): ThemePalette {
            val seed = Color(seedHex.removePrefix("#").toInt(16))
            val hsb = Color.RGBtoHSB(seed.red, seed.green, seed.blue, null)
            fun hueColor(offset: Float): Color {
                val hue = (hsb[0] + offset / 360f) % 1f
                val saturation = if (hsb[1] < 0.08f) hsb[1] else (hsb[1] * 0.62f).coerceIn(0.18f, 0.72f)
                val brightness = (hsb[2] * 0.74f).coerceIn(0.38f, 0.76f)
                return Color.getHSBColor(hue, saturation, brightness)
            }

            val secondaryLight = hueColor(34f)
            val tertiaryLight = hueColor(66f)
            val primaryDark = mix(seed, Color.WHITE, 0.44)
            val secondaryDark = mix(secondaryLight, Color.WHITE, 0.44)
            val tertiaryDark = mix(tertiaryLight, Color.WHITE, 0.44)
            val primaryContainerLight = mix(seed, Color.WHITE, 0.84)
            val secondaryContainerLight = mix(secondaryLight, Color.WHITE, 0.84)
            val tertiaryContainerLight = mix(tertiaryLight, Color.WHITE, 0.84)
            val primaryContainerDark = mix(primaryDark, Color.BLACK, 0.34)
            val secondaryContainerDark = mix(secondaryDark, Color.BLACK, 0.34)
            val tertiaryContainerDark = mix(tertiaryDark, Color.BLACK, 0.34)

            val primaryLightHex = seed.toArgbHex()
            val secondaryLightHex = secondaryLight.toArgbHex()
            val tertiaryLightHex = tertiaryLight.toArgbHex()
            val primaryDarkHex = primaryDark.toArgbHex()
            val secondaryDarkHex = secondaryDark.toArgbHex()
            val tertiaryDarkHex = tertiaryDark.toArgbHex()
            val backgroundLight = tintColor("0xFFFFFBFE", primaryLightHex, 0.03)
            val backgroundDark = tintColor("0xFF141218", primaryDarkHex, 0.04)

            return ThemePalette(
                primaryLightHex = primaryLightHex,
                onPrimaryLightHex = recommendedOnColor(primaryLightHex),
                primaryContainerLightHex = primaryContainerLight.toArgbHex(),
                onPrimaryContainerLightHex = recommendedOnColor(primaryContainerLight.toArgbHex()),
                secondaryLightHex = secondaryLightHex,
                onSecondaryLightHex = recommendedOnColor(secondaryLightHex),
                secondaryContainerLightHex = secondaryContainerLight.toArgbHex(),
                onSecondaryContainerLightHex = recommendedOnColor(secondaryContainerLight.toArgbHex()),
                tertiaryLightHex = tertiaryLightHex,
                onTertiaryLightHex = recommendedOnColor(tertiaryLightHex),
                tertiaryContainerLightHex = tertiaryContainerLight.toArgbHex(),
                onTertiaryContainerLightHex = recommendedOnColor(tertiaryContainerLight.toArgbHex()),
                backgroundLightHex = backgroundLight,
                surfaceLightHex = backgroundLight,
                surfaceVariantLightHex = tintColor("0xFFE7E0EC", secondaryLightHex, 0.07),
                outlineLightHex = tintColor("0xFF79747E", primaryLightHex, 0.06),
                primaryDarkHex = primaryDarkHex,
                onPrimaryDarkHex = recommendedOnColor(primaryDarkHex),
                primaryContainerDarkHex = primaryContainerDark.toArgbHex(),
                onPrimaryContainerDarkHex = recommendedOnColor(primaryContainerDark.toArgbHex()),
                secondaryDarkHex = secondaryDarkHex,
                onSecondaryDarkHex = recommendedOnColor(secondaryDarkHex),
                secondaryContainerDarkHex = secondaryContainerDark.toArgbHex(),
                onSecondaryContainerDarkHex = recommendedOnColor(secondaryContainerDark.toArgbHex()),
                tertiaryDarkHex = tertiaryDarkHex,
                onTertiaryDarkHex = recommendedOnColor(tertiaryDarkHex),
                tertiaryContainerDarkHex = tertiaryContainerDark.toArgbHex(),
                onTertiaryContainerDarkHex = recommendedOnColor(tertiaryContainerDark.toArgbHex()),
                backgroundDarkHex = backgroundDark,
                surfaceDarkHex = backgroundDark,
                surfaceVariantDarkHex = tintColor("0xFF49454F", secondaryDarkHex, 0.08),
                outlineDarkHex = tintColor("0xFF938F99", primaryDarkHex, 0.08)
            )
        }

        private fun recommendedOnColor(backgroundHex: String): String {
            val blackContrast = contrastRatio(backgroundHex, "0xFF000000")
            val whiteContrast = contrastRatio(backgroundHex, "0xFFFFFFFF")
            return if (blackContrast >= whiteContrast) "0xFF000000" else "0xFFFFFFFF"
        }

        private fun tintColor(baseHex: String, tintHex: String, amount: Double): String {
            val base = Color(baseHex.removePrefix("0x").toLong(16).toInt(), true)
            val tint = Color(tintHex.removePrefix("0x").toLong(16).toInt(), true)
            return mix(base, tint, amount).toArgbHex()
        }

        private fun mix(first: Color, second: Color, amount: Double): Color = Color(
            (first.red + (second.red - first.red) * amount).toInt(),
            (first.green + (second.green - first.green) * amount).toInt(),
            (first.blue + (second.blue - first.blue) * amount).toInt()
        )

        private fun Color.toArgbHex(): String = "0xFF%02X%02X%02X".format(red, green, blue)
    }
}