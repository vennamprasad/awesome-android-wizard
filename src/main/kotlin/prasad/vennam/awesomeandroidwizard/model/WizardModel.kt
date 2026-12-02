package prasad.vennam.awesomeandroidwizard.model

enum class ArchitectureType(val displayName: String, val description: String) {
    MODULAR_CLEAN_MVI("Modular Clean Architecture (MVI)", "Decoupled layers (:core:*, :feature:*) with immutable UI State and Unidirectional Data Flow."),
    MODULAR_MVVM("Modular Feature-First (MVVM)", "Modular features with ViewModel and StateFlow data binding."),
    SINGLE_MODULE("Single Module (Lightweight)", "Standard monolithic :app structure with Jetpack Compose.")
}

enum class DiFramework(val displayName: String) {
    KOIN("Koin (Lightweight Kotlin DSL)"),
    HILT("Hilt / Dagger (Google Standard Annotation Processing)")
}

enum class NetworkingFramework(val displayName: String) {
    KTOR("Ktor Client (Modern, multiplatform-ready)"),
    RETROFIT("Retrofit 2 + OkHttp (Industry veteran)")
}

enum class CoreModuleType(val displayName: String, val pluginId: String, val description: String) {
    JVM_LIBRARY("Pure Kotlin JVM Library", "awesome.jvm.library", "Zero Android SDK/AGP overhead. Ideal for domain models, business logic, math engines."),
    ANDROID_LIBRARY("Android Library", "awesome.android.library", "Standard Android library with Android context and system APIs."),
    COMPOSE_LIBRARY("Compose UI Library", "awesome.android.library.compose", "Android library configured with Jetpack Compose & Compose Compiler.")
}

enum class DatabaseFramework(val displayName: String) {
    ROOM("AndroidX Room (SQLite ORM)"),
    NONE("None (In-memory / Network only)")
}

enum class ArchetypeBlueprint(val title: String, val subtitle: String) {
    STARTUP("🚀 Modern Consumer / Startup", "Compose M3, Koin, Ktor, Navigation Compose, Clean MVI, GitHub Actions"),
    FINTECH("🏦 Enterprise / Fintech", "Compose M3, Hilt, Retrofit 2, Room DB, Proguard, Strict Detekt, GitHub Actions"),
    MINIMAL("⚡ Minimal / Spike Prototype", "Single module, Compose M3, Koin, ultra-fast builds for POCs"),
    CUSTOM("🛠 Custom Configuration", "Fine-tune every library, module, and architecture option individually")
}

enum class TargetFormFactor(val displayName: String, val description: String) {
    MOBILE("Mobile (Phone)", "Edge-to-edge touch UI with bottom navigation"),
    TABLET_FOLDABLE("Tablet & Foldables", "Dual-pane & Navigation Rail large-screen layouts"),
    TV("Android TV", "D-pad navigation, Leanback manifest flags, and TV focus styles"),
    UNIVERSAL_ADAPTIVE("Adaptive (Universal)", "Responsive layout dynamically adapting to Phone, Tablet & Foldable")
}

enum class ColorPreset(
    val displayName: String,
    val description: String,
    val primaryLightHex: String,
    val onPrimaryLightHex: String,
    val primaryContainerLightHex: String,
    val onPrimaryContainerLightHex: String,
    val secondaryLightHex: String,
    val primaryDarkHex: String,
    val onPrimaryDarkHex: String,
    val primaryContainerDarkHex: String,
    val onPrimaryContainerDarkHex: String,
    val secondaryDarkHex: String,
    val secondaryContainerLightHex: String,
    val tertiaryLightHex: String,
    val tertiaryContainerLightHex: String,
    val secondaryContainerDarkHex: String,
    val tertiaryDarkHex: String,
    val tertiaryContainerDarkHex: String
) {
    DYNAMIC(
        "Dynamic Material You",
        "Uses user wallpaper palette on Android 12+ (falls back to Purple)",
        "0xFF6750A4", "0xFFFFFFFF", "0xFFEADDFF", "0xFF21005D", "0xFF625B71",
        "0xFFD0BCFF", "0xFF381E72", "0xFF4F378B", "0xFFEADDFF", "0xFFCCC2DC",
        "0xFFE8DEF8", "0xFF7D5260", "0xFFFFD8E4", "0xFF4A4458", "0xFFEFB8C8", "0xFF633B48"
    ),
    OCEAN_BLUE(
        "Ocean Blue",
        "Calm and professional corporate blue tones",
        "0xFF0061A4", "0xFFFFFFFF", "0xFFD1E4FF", "0xFF001D36", "0xFF535F70",
        "0xFF9ECAFF", "0xFF003258", "0xFF00497D", "0xFFD1E4FF", "0xFFBBC7DB",
        "0xFFDCE7F4", "0xFF006B62", "0xFFA8F0E7", "0xFF35495F", "0xFF65DBD0", "0xFF005048"
    ),
    EMERALD_GREEN(
        "Emerald Green",
        "Fresh, vibrant, eco and fintech-oriented green",
        "0xFF006D44", "0xFFFFFFFF", "0xFF90F7BE", "0xFF002111", "0xFF4E6354",
        "0xFF73DAA3", "0xFF003920", "0xFF005232", "0xFF90F7BE", "0xFFB4CCB8",
        "0xFFD8E8DA", "0xFF6750A4", "0xFFEADDFF", "0xFF364A39", "0xFFD0BCFF", "0xFF4F378B"
    ),
    VIBRANT_PURPLE(
        "Vibrant Purple",
        "Default Material 3 expressive purple aesthetic",
        "0xFF6750A4", "0xFFFFFFFF", "0xFFEADDFF", "0xFF21005D", "0xFF625B71",
        "0xFFD0BCFF", "0xFF381E72", "0xFF4F378B", "0xFFEADDFF", "0xFFCCC2DC",
        "0xFFE8DEF8", "0xFF7D5260", "0xFFFFD8E4", "0xFF4A4458", "0xFFEFB8C8", "0xFF633B48"
    ),
    SUNSET_ORANGE(
        "Sunset Orange",
        "Warm, energetic social and consumer brand palette",
        "0xFF984715", "0xFFFFFFFF", "0xFFFFDBCF", "0xFF360F00", "0xFF77574A",
        "0xFFFFB598", "0xFF591D00", "0xFF793000", "0xFFFFDBCF", "0xFFE6BEAD",
        "0xFFF4E1D8", "0xFF77536A", "0xFFF4D8E7", "0xFF574139", "0xFFE7B8CF", "0xFF59364B"
    ),
    MIDNIGHT_MONO(
        "Midnight Monochrome",
        "Sleek, minimalist dark-slate & titanium palette",
        "0xFF2B3137", "0xFFFFFFFF", "0xFFE1E4E8", "0xFF141618", "0xFF586069",
        "0xFFC9D1D9", "0xFF161B22", "0xFF30363D", "0xFFE1E4E8", "0xFF8B949E",
        "0xFFE2E5E8", "0xFF465A71", "0xFFD4E3F8", "0xFF3D444B", "0xFFB7C8DF", "0xFF2E4057"
    ),
    SPOTIFY_GREEN(
        "Spotify Green",
        "Music-inspired green tones",
        "0xFF006B32", "0xFFFFFFFF", "0xFFB8F2C2", "0xFF00210B", "0xFF385B3B",
        "0xFF6DD58C", "0xFF003915", "0xFF005321", "0xFFB8F2C2", "0xFFB7DDB9",
        "0xFFCDE8D2", "0xFF6A5D00", "0xFFF1E4A4", "0xFF284D32", "0xFFD7C66B", "0xFF514700"
    ),
    INSTAGRAM_PINK(
        "Instagram Pink",
        "Social-inspired pink and violet tones",
        "0xFF9C286B", "0xFFFFFFFF", "0xFFFFD8E8", "0xFF3E0024", "0xFF77536A",
        "0xFFFFB1D0", "0xFF61003F", "0xFF7D1B50", "0xFFFFD8E8", "0xFFE7B8CF",
        "0xFFF8DDEB", "0xFF554281", "0xFFE8DDFF", "0xFF56344B", "0xFFCAB8FF", "0xFF403063"
    ),
    YOUTUBE_RED(
        "YouTube Red",
        "Video-inspired bold red tones",
        "0xFFB3261E", "0xFFFFFFFF", "0xFFFFDAD6", "0xFF410002", "0xFF775653",
        "0xFFFFB4AB", "0xFF690005", "0xFF93000A", "0xFFFFDAD6", "0xFFE7BDB8",
        "0xFFF5DEDC", "0xFF6B5E00", "0xFFF2E5A7", "0xFF553938", "0xFFD8C66A", "0xFF514700"
    ),
    WHATSAPP_GREEN(
        "WhatsApp Green",
        "Messaging-inspired deep green tones",
        "0xFF006D5B", "0xFFFFFFFF", "0xFFA8F0D8", "0xFF002117", "0xFF4A635A",
        "0xFF5CDBC0", "0xFF00382E", "0xFF005144", "0xFFA8F0D8", "0xFFB3CCC1",
        "0xFFD0EAE0", "0xFF654A6F", "0xFFF3DAFF", "0xFF254B40", "0xFFD7BFE0", "0xFF4A3551"
    ),
    NETFLIX_RED(
        "Netflix Red",
        "Streaming-inspired cinematic red tones",
        "0xFFB20710", "0xFFFFFFFF", "0xFFFFDAD6", "0xFF410002", "0xFF775653",
        "0xFFFFB4AB", "0xFF690005", "0xFF93000A", "0xFFFFDAD6", "0xFFE7BDB8",
        "0xFFF5DEDC", "0xFF684E50", "0xFFF5DEDC", "0xFF553938", "0xFFE7BDB8", "0xFF583D3B"
    ),
    DISCORD_BLURPLE(
        "Discord Blurple",
        "Community-inspired indigo and periwinkle tones",
        "0xFF404EAA", "0xFFFFFFFF", "0xFFDDE1FF", "0xFF000D61", "0xFF535D7E",
        "0xFFB9C3FF", "0xFF202F8A", "0xFF323F99", "0xFFDDE1FF", "0xFFBEC6E0",
        "0xFFDDE1F7", "0xFF64517D", "0xFFEADDFF", "0xFF3C456E", "0xFFD0BCFF", "0xFF4B3A64"
    ),
    CUSTOM_SEED(
        "Custom Seed Color",
        "Build a light and dark palette from your own seed color",
        "0xFF6750A4", "0xFFFFFFFF", "0xFFEADDFF", "0xFF21005D", "0xFF625B71",
        "0xFFD0BCFF", "0xFF381E72", "0xFF4F378B", "0xFFEADDFF", "0xFFCCC2DC",
        "0xFFE8DEF8", "0xFF7D5260", "0xFFFFD8E4", "0xFF4A4458", "0xFFEFB8C8", "0xFF633B48"
    );

    val onSecondaryLightHex: String get() = recommendedOnColor(secondaryLightHex)
    val onSecondaryContainerLightHex: String get() = recommendedOnColor(secondaryContainerLightHex)
    val onTertiaryLightHex: String get() = recommendedOnColor(tertiaryLightHex)
    val onTertiaryContainerLightHex: String get() = recommendedOnColor(tertiaryContainerLightHex)
    val onSecondaryDarkHex: String get() = recommendedOnColor(secondaryDarkHex)
    val onSecondaryContainerDarkHex: String get() = recommendedOnColor(secondaryContainerDarkHex)
    val onTertiaryDarkHex: String get() = recommendedOnColor(tertiaryDarkHex)
    val onTertiaryContainerDarkHex: String get() = recommendedOnColor(tertiaryContainerDarkHex)

    val backgroundLightHex: String get() = tintColor("0xFFFFFBFE", primaryLightHex, 0.03)
    val surfaceLightHex: String get() = backgroundLightHex
    val surfaceVariantLightHex: String get() = tintColor("0xFFE7E0EC", secondaryLightHex, 0.07)
    val outlineLightHex: String get() = tintColor("0xFF79747E", primaryLightHex, 0.06)
    val backgroundDarkHex: String get() = tintColor("0xFF141218", primaryDarkHex, 0.04)
    val surfaceDarkHex: String get() = backgroundDarkHex
    val surfaceVariantDarkHex: String get() = tintColor("0xFF49454F", secondaryDarkHex, 0.08)
    val outlineDarkHex: String get() = tintColor("0xFF938F99", primaryDarkHex, 0.08)
}

private fun recommendedOnColor(backgroundHex: String): String {
    val rgb = backgroundHex.removePrefix("0x").toLong(16)
    fun linearChannel(shift: Int): Double {
        val channel = ((rgb shr shift) and 0xFF).toDouble() / 255.0
        return if (channel <= 0.04045) channel / 12.92 else Math.pow((channel + 0.055) / 1.055, 2.4)
    }

    val luminance = 0.2126 * linearChannel(16) + 0.7152 * linearChannel(8) + 0.0722 * linearChannel(0)
    val blackContrast = (luminance + 0.05) / 0.05
    val whiteContrast = 1.05 / (luminance + 0.05)
    return if (blackContrast >= whiteContrast) "0xFF000000" else "0xFFFFFFFF"
}

private fun tintColor(baseHex: String, tintHex: String, amount: Double): String {
    val base = baseHex.removePrefix("0x").toLong(16)
    val tint = tintHex.removePrefix("0x").toLong(16)
    fun channel(shift: Int): Int {
        val baseChannel = (base shr shift) and 0xFF
        val tintChannel = (tint shr shift) and 0xFF
        return (baseChannel + (tintChannel - baseChannel) * amount).toInt()
    }

    return "0xFF%02X%02X%02X".format(channel(16), channel(8), channel(0))
}

enum class CornerStyle(
    val displayName: String,
    val description: String,
    val smallDp: Int,
    val mediumDp: Int,
    val largeDp: Int,
    val extraLargeDp: Int
) {
    ROUNDED("Rounded (Default Material 3)", "Standard balanced corners: 8dp, 12dp, 16dp, 28dp", 8, 12, 16, 28),
    SOFT_PILL("Soft & Pill (Playful)", "Friendly, extra rounded contours: 12dp, 18dp, 24dp, 36dp", 12, 18, 24, 36),
    SHARP("Sharp & Geometric (Technical)", "Crisp, square edges for modern tech apps: 2dp, 4dp, 6dp, 10dp", 2, 4, 6, 10)
}

data class WizardModel(
    var projectName: String = "MyAwesomeApp",
    var packageName: String = "com.example.myawesomeapp",
    var projectLocation: String = System.getProperty("user.home") + "/AndroidStudioProjects/MyAwesomeApp",
    var minSdk: Int = prasad.vennam.awesomeandroidwizard.config.AwesomeVersions.MIN_SDK,
    var targetSdk: Int = prasad.vennam.awesomeandroidwizard.config.AwesomeVersions.TARGET_SDK,
    var compileSdk: Int = prasad.vennam.awesomeandroidwizard.config.AwesomeVersions.COMPILE_SDK,
    var targetFormFactor: TargetFormFactor = TargetFormFactor.MOBILE,
    var colorPreset: ColorPreset = ColorPreset.DYNAMIC,
    var customSeedColor: String = "#6750A4",
    var cornerStyle: CornerStyle = CornerStyle.ROUNDED,
    var archetype: ArchetypeBlueprint = ArchetypeBlueprint.STARTUP,
    var architecture: ArchitectureType = ArchitectureType.MODULAR_CLEAN_MVI,
    var diFramework: DiFramework = DiFramework.KOIN,
    var networking: NetworkingFramework = NetworkingFramework.KTOR,
    var database: DatabaseFramework = DatabaseFramework.ROOM,
    var useCompose: Boolean = true,
    var useVersionCatalog: Boolean = true,
    var useConventionPlugins: Boolean = true,
    var generateCiWorkflow: Boolean = true,
    var generateDetekt: Boolean = true,
    var generateDependabot: Boolean = true,
    var selectedCoreModules: MutableSet<String> = mutableSetOf(
        "core:model",
        "core:data",
        "core:network",
        "core:database",
        "core:ui",
        "core:designsystem",
        "core:testing"
    ),
    var featureModules: MutableSet<String> = mutableSetOf(
        "home"
    )
) {
    val compileSdkMinor: Int
        get() = if (compileSdk == prasad.vennam.awesomeandroidwizard.config.AwesomeVersions.COMPILE_SDK) {
            prasad.vennam.awesomeandroidwizard.config.AwesomeVersions.COMPILE_SDK_MINOR
        } else {
            0
        }

    fun getFormattedPackagePath(): String {
        return packageName.replace(".", "/")
    }

    fun applyArchetype(blueprint: ArchetypeBlueprint) {
        archetype = blueprint
        when (blueprint) {
            ArchetypeBlueprint.STARTUP -> {
                architecture = ArchitectureType.MODULAR_CLEAN_MVI
                diFramework = DiFramework.KOIN
                networking = NetworkingFramework.KTOR
                database = DatabaseFramework.ROOM
                useCompose = true
                useConventionPlugins = true
                generateCiWorkflow = true
                generateDetekt = true
                generateDependabot = true
                selectedCoreModules = mutableSetOf("core:model", "core:data", "core:network", "core:database", "core:ui", "core:designsystem", "core:testing")
                featureModules = mutableSetOf("home")
            }
            ArchetypeBlueprint.FINTECH -> {
                architecture = ArchitectureType.MODULAR_CLEAN_MVI
                diFramework = DiFramework.HILT
                networking = NetworkingFramework.RETROFIT
                database = DatabaseFramework.ROOM
                useCompose = true
                useConventionPlugins = true
                generateCiWorkflow = true
                generateDetekt = true
                generateDependabot = true
                selectedCoreModules = mutableSetOf("core:model", "core:data", "core:network", "core:database", "core:ui", "core:designsystem", "core:testing")
                featureModules = mutableSetOf("auth", "dashboard")
            }
            ArchetypeBlueprint.MINIMAL -> {
                architecture = ArchitectureType.SINGLE_MODULE
                diFramework = DiFramework.KOIN
                networking = NetworkingFramework.KTOR
                database = DatabaseFramework.NONE
                useCompose = true
                useConventionPlugins = false
                generateCiWorkflow = true
                generateDetekt = false
                generateDependabot = false
                selectedCoreModules.clear()
                featureModules.clear()
            }
            ArchetypeBlueprint.CUSTOM -> {
                // Keep manual config
            }
        }
    }

    fun addFeature(rawName: String): Boolean {
        val sanitized = sanitizeFeatureName(rawName)
        if (sanitized.isNotBlank()) {
            return featureModules.add(sanitized)
        }
        return false
    }

    fun removeFeature(rawName: String) {
        val sanitized = sanitizeFeatureName(rawName)
        featureModules.remove(sanitized)
    }

    fun ensureCoreModuleDependencies() {
        if (architecture == ArchitectureType.SINGLE_MODULE) {
            selectedCoreModules.clear()
            featureModules.clear()
            return
        }

        // If feature modules exist, core:model, core:ui, core:designsystem, core:data are required
        if (featureModules.isNotEmpty()) {
            selectedCoreModules.add("core:model")
            selectedCoreModules.add("core:designsystem")
            selectedCoreModules.add("core:ui")
            selectedCoreModules.add("core:data")
        }

        // If testing is selected, model and data are required
        if (selectedCoreModules.contains("core:testing") || selectedCoreModules.contains("core/testing")) {
            selectedCoreModules.add("core:model")
            selectedCoreModules.add("core:data")
        }

        // If data, network, or database are selected, model is required
        if (selectedCoreModules.contains("core:data") ||
            selectedCoreModules.contains("core:network") ||
            selectedCoreModules.contains("core:database")
        ) {
            selectedCoreModules.add("core:model")
        }

        // If ui is selected, designsystem is required
        if (selectedCoreModules.contains("core:ui") || selectedCoreModules.contains("core/ui")) {
            selectedCoreModules.add("core:designsystem")
        }
    }

    fun getAllSelectedModules(): List<String> {
        ensureCoreModuleDependencies()
        val list = mutableListOf<String>()
        list.addAll(selectedCoreModules)
        list.addAll(featureModules.map { "feature:$it" })
        return list
    }

    companion object {
        fun sanitizeFeatureName(raw: String): String {
            return raw.trim()
                .removePrefix("feature:")
                .removePrefix(":")
                .lowercase()
                .replace("[^a-z0-9_-]".toRegex(), "")
        }

        fun toPascalCase(name: String): String {
            val clean = name.trim()
                .removePrefix("feature:")
                .removePrefix(":")
                .replace("[^a-zA-Z0-9_-]".toRegex(), "")
            if (clean.isEmpty()) return "Feature"
            val words = clean.split("(?<=[a-z])(?=[A-Z])|[-_]".toRegex()).filter { it.isNotEmpty() }
            return words.joinToString("") { part ->
                part.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
        }
    }
}
