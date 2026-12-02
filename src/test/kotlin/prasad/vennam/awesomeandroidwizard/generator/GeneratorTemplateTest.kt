package prasad.vennam.awesomeandroidwizard.generator

import org.junit.Assert.*
import org.junit.Test
import prasad.vennam.awesomeandroidwizard.generator.templates.BuildLogicTemplate
import prasad.vennam.awesomeandroidwizard.generator.templates.ModulesTemplate
import prasad.vennam.awesomeandroidwizard.model.ArchetypeBlueprint
import prasad.vennam.awesomeandroidwizard.model.ArchitectureType
import prasad.vennam.awesomeandroidwizard.model.ColorPreset
import prasad.vennam.awesomeandroidwizard.model.ThemePalette
import prasad.vennam.awesomeandroidwizard.model.WizardModel

class GeneratorTemplateTest {

    @Test
    fun testGeneratedAndroidModulesCompileAgainstRequiredMinorApiLevel() {
        val model = WizardModel()
        val conventionPlugin = BuildLogicTemplate.generateKotlinAndroidExtension(model)
        val directApp = ModulesTemplate.generateAppBuildGradle(model.copy(useConventionPlugins = false))

        for (generated in listOf(conventionPlugin, directApp)) {
            assertTrue(generated.contains("version = release(37) {"))
            assertTrue(generated.contains("minorApiLevel = 1"))
            assertFalse(generated.contains("compileSdk = 37"))
        }
    }

    @Test
    fun testSingleModuleMainActivityDoesNotCallTabsFirstOrImportDesignSystem() {
        val model = WizardModel().apply {
            applyArchetype(ArchetypeBlueprint.MINIMAL)
        }
        assertEquals(ArchitectureType.SINGLE_MODULE, model.architecture)
        assertTrue(model.featureModules.isEmpty())
        assertTrue(model.selectedCoreModules.isEmpty())

        val mainActivityContent = ModulesTemplate.generateMainActivity(model)
        assertFalse("Must not call tabs.first() when tabs are empty", mainActivityContent.contains("tabs.first()"))
        assertFalse("Must not import core.designsystem when not selected", mainActivityContent.contains("core.designsystem"))
        assertTrue("Must declare MainScreen composable", mainActivityContent.contains("fun MainScreen("))
        assertTrue("Must use MaterialTheme wrapper", mainActivityContent.contains("MaterialTheme {"))
    }

    @Test
    fun testCoreModuleDependencyCascading() {
        val model = WizardModel(
            architecture = ArchitectureType.MODULAR_CLEAN_MVI,
            selectedCoreModules = mutableSetOf("core:testing"),
            featureModules = mutableSetOf()
        )
        model.ensureCoreModuleDependencies()
        assertTrue("Testing module requires core:model", model.selectedCoreModules.contains("core:model"))
        assertTrue("Testing module requires core:data", model.selectedCoreModules.contains("core:data"))

        val featureModel = WizardModel(
            architecture = ArchitectureType.MODULAR_CLEAN_MVI,
            selectedCoreModules = mutableSetOf(),
            featureModules = mutableSetOf("home")
        )
        featureModel.ensureCoreModuleDependencies()
        assertTrue("Features require core:model", featureModel.selectedCoreModules.contains("core:model"))
        assertTrue("Features require core:ui", featureModel.selectedCoreModules.contains("core:ui"))
        assertTrue("Features require core:designsystem", featureModel.selectedCoreModules.contains("core:designsystem"))
        assertTrue("Features require core:data", featureModel.selectedCoreModules.contains("core:data"))
    }

    @Test
    fun testColorPresetsGenerateBrandRolesWithReadableForegrounds() {
        for (preset in ColorPreset.entries) {
            val model = WizardModel(colorPreset = preset)
            val palette = ThemePalette.from(preset, model.customSeedColor)
            val generated = ModulesTemplate.generateDesignSystemColor(model)

            assertTrue(generated.contains("val SecondaryContainerLight = Color(${palette.secondaryContainerLightHex})"))
            assertTrue(generated.contains("val TertiaryLight = Color(${palette.tertiaryLightHex})"))
            assertTrue(generated.contains("val SecondaryContainerDark = Color(${palette.secondaryContainerDarkHex})"))
            assertTrue(generated.contains("val TertiaryDark = Color(${palette.tertiaryDarkHex})"))
            assertTrue(generated.contains("val BackgroundLight = Color(${palette.backgroundLightHex})"))
            assertTrue(generated.contains("val SurfaceVariantLight = Color(${palette.surfaceVariantLightHex})"))
            assertTrue(generated.contains("val BackgroundDark = Color(${palette.backgroundDarkHex})"))
            assertTrue(generated.contains("val SurfaceVariantDark = Color(${palette.surfaceVariantDarkHex})"))

            val foregroundPairs = listOf(
                palette.primaryLightHex to palette.onPrimaryLightHex,
                palette.primaryContainerLightHex to palette.onPrimaryContainerLightHex,
                palette.secondaryLightHex to palette.onSecondaryLightHex,
                palette.secondaryContainerLightHex to palette.onSecondaryContainerLightHex,
                palette.tertiaryLightHex to palette.onTertiaryLightHex,
                palette.tertiaryContainerLightHex to palette.onTertiaryContainerLightHex,
                palette.backgroundLightHex to "0xFF1C1B1F",
                palette.surfaceVariantLightHex to "0xFF49454F",
                palette.primaryDarkHex to palette.onPrimaryDarkHex,
                palette.primaryContainerDarkHex to palette.onPrimaryContainerDarkHex,
                palette.secondaryDarkHex to palette.onSecondaryDarkHex,
                palette.secondaryContainerDarkHex to palette.onSecondaryContainerDarkHex,
                palette.tertiaryDarkHex to palette.onTertiaryDarkHex,
                palette.tertiaryContainerDarkHex to palette.onTertiaryContainerDarkHex,
                palette.backgroundDarkHex to "0xFFE6E1E5",
                palette.surfaceVariantDarkHex to "0xFFCAC4D0"
            )
            for ((background, foreground) in foregroundPairs) {
                assertTrue(
                    "${preset.displayName} foreground $foreground lacks contrast on $background",
                    contrastRatio(background, foreground) >= 4.5
                )
            }
        }
    }

    @Test
    fun testCustomSeedColorsGenerateDifferentAccessibleThemes() {
        val firstModel = WizardModel(colorPreset = ColorPreset.CUSTOM_SEED, customSeedColor = "#E53935")
        val secondModel = WizardModel(colorPreset = ColorPreset.CUSTOM_SEED, customSeedColor = "#1976D2")

        val firstTheme = ModulesTemplate.generateDesignSystemColor(firstModel)
        val secondTheme = ModulesTemplate.generateDesignSystemColor(secondModel)

        assertTrue(firstTheme.contains("val PrimaryLight = Color(0xFFE53935)"))
        assertTrue(secondTheme.contains("val PrimaryLight = Color(0xFF1976D2)"))
        assertNotEquals(firstTheme, secondTheme)
        assertTrue(ThemePalette.from(ColorPreset.CUSTOM_SEED, firstModel.customSeedColor).minimumBrandTextContrastRatio() >= 4.5)
        assertTrue(ThemePalette.from(ColorPreset.CUSTOM_SEED, secondModel.customSeedColor).minimumBrandTextContrastRatio() >= 4.5)
    }

    @Test
    fun testCustomSeedValidationAndExtremeColorsRemainAccessible() {
        assertEquals("#FFABCD", ThemePalette.normalizeSeedHex(" #ffAbCd "))
        assertNull(ThemePalette.normalizeSeedHex("#12FG45"))
        assertNull(ThemePalette.normalizeSeedHex("#12345"))

        for (seed in listOf("#000000", "#FFFFFF", "#808080", "#FFFF00")) {
            val palette = ThemePalette.from(ColorPreset.CUSTOM_SEED, seed)
            assertTrue("Seed $seed produces insufficient text contrast", palette.minimumBrandTextContrastRatio() >= 4.5)
        }
    }

    private fun contrastRatio(firstHex: String, secondHex: String): Double {
        fun luminance(hex: String): Double {
            val rgb = hex.removePrefix("0x").toLong(16)
            fun channel(shift: Int): Double {
                val value = ((rgb shr shift) and 0xFF).toDouble() / 255.0
                return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
        }

        val firstLuminance = luminance(firstHex)
        val secondLuminance = luminance(secondHex)
        return (maxOf(firstLuminance, secondLuminance) + 0.05) / (minOf(firstLuminance, secondLuminance) + 0.05)
    }
}
