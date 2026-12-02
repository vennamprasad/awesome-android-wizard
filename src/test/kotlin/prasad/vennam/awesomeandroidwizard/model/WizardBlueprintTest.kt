package prasad.vennam.awesomeandroidwizard.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.StringReader
import java.io.StringWriter

class WizardBlueprintTest {
    @Test
    fun codecRoundTripsAllReusableSelections() {
        val model = WizardModel().apply {
            minSdk = 26
            targetSdk = 36
            targetFormFactor = TargetFormFactor.TABLET_FOLDABLE
            colorPreset = ColorPreset.CUSTOM_SEED
            customSeedColor = "#12AB34"
            cornerStyle = CornerStyle.SOFT_PILL
            architecture = ArchitectureType.MODULAR_MVVM
            diFramework = DiFramework.HILT
            networking = NetworkingFramework.RETROFIT
            database = DatabaseFramework.ROOM
            useCompose = true
            useVersionCatalog = false
            useConventionPlugins = false
            generateCiWorkflow = false
            generateDetekt = true
            generateDependabot = false
            selectedCoreModules = mutableSetOf("core:model", "core:data", "core:designsystem")
            featureModules = mutableSetOf("checkout", "profile")
        }
        val writer = StringWriter()

        WizardBlueprintCodec.write(WizardBlueprint.fromModel(model), writer)
        val restored = WizardBlueprintCodec.read(StringReader(writer.toString()))

        assertEquals(WizardBlueprint.fromModel(model), restored)
    }

    @Test
    fun applyingBlueprintPreservesProjectIdentityAndUsesCurrentCompileSdk() {
        val source = WizardModel().apply {
            projectName = "Team Defaults"
            minSdk = 26
            targetSdk = 36
            architecture = ArchitectureType.MODULAR_MVVM
            selectedCoreModules = mutableSetOf("core:model", "core:data")
            featureModules = mutableSetOf("profile")
        }
        val target = WizardModel().apply {
            projectName = "My Existing App"
            packageName = "com.example.existing"
            projectLocation = "/tmp/existing-app"
        }

        WizardBlueprint.fromModel(source).applyTo(target)

        assertEquals("My Existing App", target.projectName)
        assertEquals("com.example.existing", target.packageName)
        assertEquals("/tmp/existing-app", target.projectLocation)
        assertEquals(26, target.minSdk)
        assertEquals(36, target.targetSdk)
        assertTrue(target.compileSdk >= 36)
        assertEquals(ArchitectureType.MODULAR_MVVM, target.architecture)
        assertEquals(setOf("profile"), target.featureModules)
        assertTrue(target.selectedCoreModules.containsAll(setOf("core:model", "core:data")))
    }

    @Test
    fun readRejectsUnsupportedFormatVersionAndInvalidEnumValues() {
        val valid = StringWriter().also { WizardBlueprintCodec.write(WizardBlueprint.fromModel(WizardModel()), it) }
            .toString()

        assertInvalidBlueprint(valid.replace("formatVersion=1", "formatVersion=99"), "format version")
        assertInvalidBlueprint(valid.replace("colorPreset=DYNAMIC", "colorPreset=NOT_A_PRESET"), "unsupported value")
    }

    @Test
    fun singleModuleBlueprintDoesNotCarryModularSelections() {
        val model = WizardModel().apply {
            architecture = ArchitectureType.SINGLE_MODULE
            selectedCoreModules.clear()
            featureModules.clear()
        }

        val encoded = StringWriter().also { WizardBlueprintCodec.write(WizardBlueprint.fromModel(model), it) }.toString()
        val restored = WizardBlueprintCodec.read(StringReader(encoded))

        assertEquals(ArchitectureType.SINGLE_MODULE, restored.architecture)
        assertTrue(restored.selectedCoreModules.isEmpty())
        assertTrue(restored.featureModules.isEmpty())
    }

    private fun assertInvalidBlueprint(contents: String, message: String) {
        val exception = runCatching { WizardBlueprintCodec.read(StringReader(contents)) }.exceptionOrNull()
        assertTrue("Expected an error containing '$message', got: $exception", exception?.message?.contains(message) == true)
    }
}
