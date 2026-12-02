package prasad.vennam.awesomeandroidwizard.model

import prasad.vennam.awesomeandroidwizard.config.AwesomeVersions
import java.io.Reader
import java.io.Writer
import java.util.Properties

data class WizardBlueprint(
    val minSdk: Int,
    val targetSdk: Int,
    val targetFormFactor: TargetFormFactor,
    val colorPreset: ColorPreset,
    val customSeedColor: String,
    val cornerStyle: CornerStyle,
    val archetype: ArchetypeBlueprint,
    val architecture: ArchitectureType,
    val diFramework: DiFramework,
    val networking: NetworkingFramework,
    val database: DatabaseFramework,
    val useCompose: Boolean,
    val useVersionCatalog: Boolean,
    val useConventionPlugins: Boolean,
    val generateCiWorkflow: Boolean,
    val generateDetekt: Boolean,
    val generateDependabot: Boolean,
    val selectedCoreModules: Set<String>,
    val featureModules: Set<String>
) {
    fun applyTo(model: WizardModel) {
        model.minSdk = minSdk
        model.targetSdk = targetSdk
        model.compileSdk = maxOf(targetSdk, AwesomeVersions.COMPILE_SDK)
        model.targetFormFactor = targetFormFactor
        model.colorPreset = colorPreset
        model.customSeedColor = customSeedColor
        model.cornerStyle = cornerStyle
        model.archetype = archetype
        model.architecture = architecture
        model.diFramework = diFramework
        model.networking = networking
        model.database = database
        model.useCompose = useCompose
        model.useVersionCatalog = useVersionCatalog
        model.useConventionPlugins = useConventionPlugins
        model.generateCiWorkflow = generateCiWorkflow
        model.generateDetekt = generateDetekt
        model.generateDependabot = generateDependabot
        model.selectedCoreModules.clear()
        model.selectedCoreModules.addAll(selectedCoreModules)
        model.featureModules.clear()
        model.featureModules.addAll(featureModules)
        model.ensureCoreModuleDependencies()
    }

    companion object {
        fun fromModel(model: WizardModel) = WizardBlueprint(
            minSdk = model.minSdk,
            targetSdk = model.targetSdk,
            targetFormFactor = model.targetFormFactor,
            colorPreset = model.colorPreset,
            customSeedColor = model.customSeedColor,
            cornerStyle = model.cornerStyle,
            archetype = model.archetype,
            architecture = model.architecture,
            diFramework = model.diFramework,
            networking = model.networking,
            database = model.database,
            useCompose = model.useCompose,
            useVersionCatalog = model.useVersionCatalog,
            useConventionPlugins = model.useConventionPlugins,
            generateCiWorkflow = model.generateCiWorkflow,
            generateDetekt = model.generateDetekt,
            generateDependabot = model.generateDependabot,
            selectedCoreModules = model.selectedCoreModules.toSet(),
            featureModules = model.featureModules.toSet()
        )
    }
}

object WizardBlueprintCodec {
    const val FILE_EXTENSION = "aawblueprint"
    private const val FORMAT_VERSION = 1
    private const val MAX_FEATURES = 100
    private val validCoreModules = setOf(
        "core:model", "core:data", "core:network", "core:database",
        "core:ui", "core:designsystem", "core:testing"
    )

    fun write(blueprint: WizardBlueprint, writer: Writer) {
        val properties = Properties().apply {
            setProperty("formatVersion", FORMAT_VERSION.toString())
            setProperty("minSdk", blueprint.minSdk.toString())
            setProperty("targetSdk", blueprint.targetSdk.toString())
            setProperty("targetFormFactor", blueprint.targetFormFactor.name)
            setProperty("colorPreset", blueprint.colorPreset.name)
            setProperty("customSeedColor", blueprint.customSeedColor)
            setProperty("cornerStyle", blueprint.cornerStyle.name)
            setProperty("archetype", blueprint.archetype.name)
            setProperty("architecture", blueprint.architecture.name)
            setProperty("diFramework", blueprint.diFramework.name)
            setProperty("networking", blueprint.networking.name)
            setProperty("database", blueprint.database.name)
            setProperty("useCompose", blueprint.useCompose.toString())
            setProperty("useVersionCatalog", blueprint.useVersionCatalog.toString())
            setProperty("useConventionPlugins", blueprint.useConventionPlugins.toString())
            setProperty("generateCiWorkflow", blueprint.generateCiWorkflow.toString())
            setProperty("generateDetekt", blueprint.generateDetekt.toString())
            setProperty("generateDependabot", blueprint.generateDependabot.toString())
            setProperty("selectedCoreModules", blueprint.selectedCoreModules.sorted().joinToString(","))
            setProperty("featureModules", blueprint.featureModules.sorted().joinToString(","))
        }
        properties.store(writer, "Awesome Android Wizard team blueprint")
    }

    fun read(reader: Reader): WizardBlueprint {
        val properties = Properties().apply { load(reader) }
        val formatVersion = properties.requiredInt("formatVersion")
        require(formatVersion == FORMAT_VERSION) {
            "Unsupported blueprint format version: $formatVersion"
        }

        val minSdk = properties.requiredInt("minSdk")
        val targetSdk = properties.requiredInt("targetSdk")
        require(minSdk in 1..100 && targetSdk in minSdk..100) {
            "Blueprint SDK values are invalid: minSdk must be positive and no greater than targetSdk."
        }

        val customSeedColor = properties.required("customSeedColor")
        val normalizedSeed = ThemePalette.normalizeSeedHex(customSeedColor)
        require(normalizedSeed != null) { "Blueprint custom seed color must be a 6-digit hex color." }

        val coreModules = properties.requiredList("selectedCoreModules")
        require(coreModules.all { it in validCoreModules }) {
            "Blueprint contains an unsupported core module."
        }
        val features = properties.requiredList("featureModules")
        require(features.size <= MAX_FEATURES && features.all {
            WizardModel.sanitizeFeatureName(it) == it && it.isNotBlank()
        }) {
            "Blueprint feature modules contain invalid names or exceed the supported limit."
        }

        val architecture = properties.requiredEnum<ArchitectureType>("architecture")
        require(architecture != ArchitectureType.SINGLE_MODULE || (coreModules.isEmpty() && features.isEmpty())) {
            "Single-module blueprints cannot include modular modules."
        }

        return WizardBlueprint(
            minSdk = minSdk,
            targetSdk = targetSdk,
            targetFormFactor = properties.requiredEnum("targetFormFactor"),
            colorPreset = properties.requiredEnum("colorPreset"),
            customSeedColor = normalizedSeed,
            cornerStyle = properties.requiredEnum("cornerStyle"),
            archetype = properties.requiredEnum("archetype"),
            architecture = architecture,
            diFramework = properties.requiredEnum("diFramework"),
            networking = properties.requiredEnum("networking"),
            database = properties.requiredEnum("database"),
            useCompose = properties.requiredBoolean("useCompose"),
            useVersionCatalog = properties.requiredBoolean("useVersionCatalog"),
            useConventionPlugins = properties.requiredBoolean("useConventionPlugins"),
            generateCiWorkflow = properties.requiredBoolean("generateCiWorkflow"),
            generateDetekt = properties.requiredBoolean("generateDetekt"),
            generateDependabot = properties.requiredBoolean("generateDependabot"),
            selectedCoreModules = coreModules,
            featureModules = features
        )
    }

    private fun Properties.required(key: String): String = getProperty(key)
        ?: throw IllegalArgumentException("Blueprint is missing required field '$key'.")

    private fun Properties.requiredInt(key: String): Int = required(key).toIntOrNull()
        ?: throw IllegalArgumentException("Blueprint field '$key' must be an integer.")

    private fun Properties.requiredBoolean(key: String): Boolean = required(key).toBooleanStrictOrNull()
        ?: throw IllegalArgumentException("Blueprint field '$key' must be true or false.")

    private inline fun <reified T : Enum<T>> Properties.requiredEnum(key: String): T {
        val value = required(key)
        return enumValues<T>().firstOrNull { it.name == value }
            ?: throw IllegalArgumentException("Blueprint field '$key' has unsupported value '$value'.")
    }

    private fun Properties.requiredList(key: String): Set<String> {
        val value = required(key)
        if (value.isBlank()) return emptySet()
        val items = value.split(',')
        require(items.none { it.isBlank() } && items.size == items.toSet().size) {
            "Blueprint field '$key' contains empty or duplicate values."
        }
        return items.toSet()
    }
}
