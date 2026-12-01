package prasad.vennam.awesomeandroidwizard.generator

import org.junit.Assert.*
import org.junit.Test
import prasad.vennam.awesomeandroidwizard.generator.templates.ModulesTemplate
import prasad.vennam.awesomeandroidwizard.model.ArchetypeBlueprint
import prasad.vennam.awesomeandroidwizard.model.ArchitectureType
import prasad.vennam.awesomeandroidwizard.model.ColorPreset
import prasad.vennam.awesomeandroidwizard.model.WizardModel

class GeneratorTemplateTest {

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
            val generated = ModulesTemplate.generateDesignSystemColor(WizardModel(colorPreset = preset))

            assertTrue(generated.contains("val SecondaryContainerLight = Color(${preset.secondaryContainerLightHex})"))
            assertTrue(generated.contains("val TertiaryLight = Color(${preset.tertiaryLightHex})"))
            assertTrue(generated.contains("val SecondaryContainerDark = Color(${preset.secondaryContainerDarkHex})"))
            assertTrue(generated.contains("val TertiaryDark = Color(${preset.tertiaryDarkHex})"))
            assertTrue(generated.contains("val BackgroundLight = Color(${preset.backgroundLightHex})"))
            assertTrue(generated.contains("val SurfaceVariantLight = Color(${preset.surfaceVariantLightHex})"))
            assertTrue(generated.contains("val BackgroundDark = Color(${preset.backgroundDarkHex})"))
            assertTrue(generated.contains("val SurfaceVariantDark = Color(${preset.surfaceVariantDarkHex})"))

            val foregroundPairs = listOf(
                preset.primaryLightHex to preset.onPrimaryLightHex,
                preset.primaryContainerLightHex to preset.onPrimaryContainerLightHex,
                preset.secondaryLightHex to preset.onSecondaryLightHex,
                preset.secondaryContainerLightHex to preset.onSecondaryContainerLightHex,
                preset.tertiaryLightHex to preset.onTertiaryLightHex,
                preset.tertiaryContainerLightHex to preset.onTertiaryContainerLightHex,
                preset.backgroundLightHex to "0xFF1C1B1F",
                preset.surfaceVariantLightHex to "0xFF49454F",
                preset.primaryDarkHex to preset.onPrimaryDarkHex,
                preset.primaryContainerDarkHex to preset.onPrimaryContainerDarkHex,
                preset.secondaryDarkHex to preset.onSecondaryDarkHex,
                preset.secondaryContainerDarkHex to preset.onSecondaryContainerDarkHex,
                preset.tertiaryDarkHex to preset.onTertiaryDarkHex,
                preset.tertiaryContainerDarkHex to preset.onTertiaryContainerDarkHex,
                preset.backgroundDarkHex to "0xFFE6E1E5",
                preset.surfaceVariantDarkHex to "0xFFCAC4D0"
            )
            for ((background, foreground) in foregroundPairs) {
                assertTrue(
                    "${preset.displayName} foreground $foreground lacks contrast on $background",
                    contrastRatio(background, foreground) >= 4.5
                )
            }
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
