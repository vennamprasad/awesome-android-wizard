package prasad.vennam.awesomeandroidwizard.ui.steps

import prasad.vennam.awesomeandroidwizard.config.AwesomeVersions
import prasad.vennam.awesomeandroidwizard.model.ArchitectureType
import prasad.vennam.awesomeandroidwizard.model.DatabaseFramework
import prasad.vennam.awesomeandroidwizard.model.DiFramework
import prasad.vennam.awesomeandroidwizard.model.NetworkingFramework
import prasad.vennam.awesomeandroidwizard.model.WizardModel
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.treeStructure.Tree
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.BorderFactory
import javax.swing.BoxLayout
import javax.swing.JSplitPane
import javax.swing.JPanel
import javax.swing.tree.DefaultMutableTreeNode

class SummaryStep(private val model: WizardModel) : JPanel(BorderLayout()) {

    private val summaryLabel = JBLabel()
    private val configurationDetails = JBTextArea().apply {
        isEditable = false
        lineWrap = true
        wrapStyleWord = true
        isOpaque = false
        border = BorderFactory.createEmptyBorder(8, 10, 8, 10)
    }
    private val treeRoot = DefaultMutableTreeNode("Project")
    private val previewTree = Tree(treeRoot)

    init {
        border = BorderFactory.createEmptyBorder(15, 20, 15, 20)

        val headerPanel = JPanel()
        headerPanel.layout = BoxLayout(headerPanel, BoxLayout.Y_AXIS)
        headerPanel.add(JBLabel("<html><h2>Review & Generate</h2><p color='#888888'>Confirm your configuration before generating the project</p></html>"))
        headerPanel.add(summaryLabel)

        add(headerPanel, BorderLayout.NORTH)

        val hierarchyScrollPane = JBScrollPane(previewTree).apply {
            preferredSize = Dimension(300, 220)
            border = BorderFactory.createTitledBorder("Project Hierarchy Preview")
        }
        val configurationScrollPane = JBScrollPane(configurationDetails).apply {
            preferredSize = Dimension(300, 220)
            border = BorderFactory.createTitledBorder("Configuration Details")
        }
        add(JSplitPane(JSplitPane.HORIZONTAL_SPLIT, hierarchyScrollPane, configurationScrollPane).apply {
            resizeWeight = 0.5
            border = BorderFactory.createEmptyBorder()
        }, BorderLayout.CENTER)
    }

    fun refresh() {
        val featuresList = if (model.featureModules.isEmpty()) "None" else model.featureModules.joinToString(", ") { ":feature:$it" }
        val selectedTheme = if (model.colorPreset == prasad.vennam.awesomeandroidwizard.model.ColorPreset.CUSTOM_SEED) {
            "${model.colorPreset.displayName} (${model.customSeedColor})"
        } else {
            model.colorPreset.displayName
        }

        summaryLabel.text = """
            <html>
            <table cellpadding='3' style='margin-top: 8px;'>
                <tr><td><b>Project:</b></td><td>${model.projectName} (${model.packageName})</td></tr>
                <tr><td><b>Architecture:</b></td><td>${model.architecture.displayName}</td></tr>
                <tr><td><b>Device Target:</b></td><td>${model.targetFormFactor.displayName}</td></tr>
                <tr><td><b>Theme & Palette:</b></td><td>$selectedTheme (${model.cornerStyle.displayName})</td></tr>
                <tr><td><b>Features:</b></td><td>$featuresList</td></tr>
                <tr><td><b>Tech Stack:</b></td><td>Compose M3 | ${model.diFramework.displayName} | ${model.networking.displayName}</td></tr>
                <tr><td><b>Target Location:</b></td><td><code>${model.projectLocation}</code></td></tr>
            </table>
            </html>
        """.trimIndent()

        configurationDetails.text = buildConfigurationDetails()

        // Rebuild tree preview
        treeRoot.removeAllChildren()
        treeRoot.userObject = model.projectName

        val gradleNode = DefaultMutableTreeNode("gradle")
        gradleNode.add(DefaultMutableTreeNode("libs.versions.toml"))
        val wrapperNode = DefaultMutableTreeNode("wrapper")
        wrapperNode.add(DefaultMutableTreeNode("gradle-wrapper.properties"))
        gradleNode.add(wrapperNode)
        treeRoot.add(gradleNode)

        if (model.useConventionPlugins) {
            val buildLogicNode = DefaultMutableTreeNode("build-logic")
            val conventionNode = DefaultMutableTreeNode("convention")
            conventionNode.add(DefaultMutableTreeNode("AndroidApplicationConventionPlugin.kt"))
            conventionNode.add(DefaultMutableTreeNode("AndroidLibraryConventionPlugin.kt"))
            conventionNode.add(DefaultMutableTreeNode("AndroidComposeConventionPlugin.kt"))
            buildLogicNode.add(conventionNode)
            treeRoot.add(buildLogicNode)
        }

        val appNode = DefaultMutableTreeNode(":app")
        appNode.add(DefaultMutableTreeNode("build.gradle.kts"))
        appNode.add(DefaultMutableTreeNode("AndroidManifest.xml"))
        appNode.add(DefaultMutableTreeNode("MainActivity.kt"))
        appNode.add(DefaultMutableTreeNode("AwesomeApplication.kt"))
        treeRoot.add(appNode)

        // Core Modules
        for (mod in model.selectedCoreModules) {
            val modNode = DefaultMutableTreeNode(":$mod")
            modNode.add(DefaultMutableTreeNode("build.gradle.kts"))
            treeRoot.add(modNode)
        }

        // Custom Feature Modules
        for (feat in model.featureModules) {
            val pascal = WizardModel.toPascalCase(feat)
            val featNode = DefaultMutableTreeNode(":feature:$feat")
            featNode.add(DefaultMutableTreeNode("build.gradle.kts"))
            featNode.add(DefaultMutableTreeNode("${pascal}Screen.kt"))
            featNode.add(DefaultMutableTreeNode("${pascal}ViewModel.kt"))
            treeRoot.add(featNode)
        }

        treeRoot.add(DefaultMutableTreeNode("settings.gradle.kts"))
        treeRoot.add(DefaultMutableTreeNode("build.gradle.kts"))
        treeRoot.add(DefaultMutableTreeNode("README.md"))

        previewTree.model?.let {
            (it as javax.swing.tree.DefaultTreeModel).reload()
        }
        for (i in 0 until previewTree.rowCount) {
            previewTree.expandRow(i)
        }
    }

    private fun buildConfigurationDetails(): String {
        val isSingleModule = model.architecture == ArchitectureType.SINGLE_MODULE
        val coreModules = model.selectedCoreModules
            .map { ":" + it.replace("/", ":").removePrefix(":") }
            .sorted()
        val featureModules = model.featureModules
            .map { ":feature:$it" }
            .sorted()
        val requirements = buildList {
            if (featureModules.isNotEmpty()) {
                add("Feature modules require :core:model, :core:data, :core:ui, and :core:designsystem.")
            }
            if (coreModules.any { it == ":core:testing" }) {
                add(":core:testing requires :core:model and :core:data.")
            }
            if (coreModules.any { it in setOf(":core:data", ":core:network", ":core:database") }) {
                add("Selecting :core:data, :core:network, or :core:database also includes :core:model.")
            }
            if (coreModules.contains(":core:ui")) {
                add("Selecting :core:ui also includes :core:designsystem.")
            }
        }
        val hasNetworkModule = coreModules.contains(":core:network")
        val hasDatabaseModule = coreModules.contains(":core:database")
        val hasRoom = model.database == DatabaseFramework.ROOM || hasDatabaseModule
        val compileSdk = if (model.compileSdkMinor > 0) {
            "${model.compileSdk}.${model.compileSdkMinor}"
        } else {
            model.compileSdk.toString()
        }

        return buildString {
            appendLine("PROJECT STRUCTURE")
            appendLine("Architecture: ${model.architecture.displayName}")
            if (isSingleModule) {
                appendLine("Modules: :app (single-module project)")
            } else {
                appendLine("Core modules: ${coreModules.ifEmpty { listOf("None") }.joinToString(", ")}")
                appendLine("Feature modules: ${featureModules.ifEmpty { listOf("None") }.joinToString(", ")}")
            }

            appendLine()
            appendLine("ANDROID SDK")
            appendLine("compileSdk: $compileSdk")
            appendLine("minSdk: ${model.minSdk}")
            appendLine("targetSdk: ${model.targetSdk}")

            appendLine()
            appendLine("BUILD TOOLCHAIN")
            appendLine("Gradle Wrapper: ${AwesomeVersions.GRADLE_WRAPPER}")
            appendLine("Android Gradle Plugin: ${AwesomeVersions.AGP}")
            appendLine("Kotlin: ${AwesomeVersions.KOTLIN}")
            appendLine("Java/Kotlin JVM target: 17")

            appendLine()
            appendLine("FRAMEWORK DEPENDENCIES")
            appendLine("Jetpack Compose + Material 3 (always generated)")
            appendLine("  androidx.compose:compose-bom:${AwesomeVersions.COMPOSE_BOM}")
            appendLine("  androidx.activity:activity-compose:${AwesomeVersions.ACTIVITY_COMPOSE}")
            appendLine("  androidx.navigation:navigation-compose:${AwesomeVersions.NAVIGATION_COMPOSE}")
            appendLine("  Compose UI and Material 3 versions are managed by the BOM.")
            appendLine("  kotlinx-coroutines-android:${AwesomeVersions.COROUTINES}")
            appendLine("  kotlinx-serialization-json:${AwesomeVersions.SERIALIZATION}")

            appendLine()
            when (model.diFramework) {
                DiFramework.KOIN -> {
                    appendLine("Dependency injection: Koin")
                    appendLine("  io.insert-koin:koin-android:${AwesomeVersions.KOIN}")
                    appendLine("  io.insert-koin:koin-androidx-compose:${AwesomeVersions.KOIN}")
                }
                DiFramework.HILT -> {
                    appendLine("Dependency injection: Hilt")
                    appendLine("  com.google.dagger:hilt-android:${AwesomeVersions.HILT}")
                    appendLine("  com.google.dagger:hilt-compiler:${AwesomeVersions.HILT}")
                    appendLine("  androidx.hilt:hilt-navigation-compose:${AwesomeVersions.HILT_NAVIGATION_COMPOSE}")
                }
            }

            appendLine()
            when (model.networking) {
                NetworkingFramework.KTOR -> {
                    appendLine("Networking: Ktor Client${if (hasNetworkModule) " (:core:network)" else " (catalog only)"}")
                    appendLine("  io.ktor:ktor-client-core:${AwesomeVersions.KTOR}")
                    appendLine("  io.ktor:ktor-client-okhttp:${AwesomeVersions.KTOR}")
                    appendLine("  io.ktor:ktor-client-content-negotiation:${AwesomeVersions.KTOR}")
                    appendLine("  io.ktor:ktor-serialization-kotlinx-json:${AwesomeVersions.KTOR}")
                }
                NetworkingFramework.RETROFIT -> {
                    appendLine("Networking: Retrofit + OkHttp${if (hasNetworkModule) " (:core:network)" else " (catalog only)"}")
                    appendLine("  com.squareup.retrofit2:retrofit:${AwesomeVersions.RETROFIT}")
                    appendLine("  com.squareup.retrofit2:converter-kotlinx-serialization:${AwesomeVersions.RETROFIT}")
                    appendLine("  com.squareup.okhttp3:logging-interceptor:${AwesomeVersions.OKHTTP}")
                }
            }

            appendLine()
            if (hasRoom) {
                val roomSource = if (hasDatabaseModule) ":core:database module" else "version catalog only"
                appendLine("Database: Room ${AwesomeVersions.ROOM} ($roomSource)")
                appendLine("  androidx.room:room-runtime:${AwesomeVersions.ROOM}")
                appendLine("  androidx.room:room-ktx:${AwesomeVersions.ROOM}")
                appendLine("  androidx.room:room-compiler:${AwesomeVersions.ROOM} (KSP)")
            } else {
                appendLine("Database: None")
            }

            appendLine()
            appendLine("BUILD PLUGINS & VERSION CATALOG")
            appendLine("Version catalog: gradle/libs.versions.toml (always generated)")
            if (model.useConventionPlugins) {
                appendLine("Convention plugins: Enabled (build-logic/convention)")
                appendLine("  awesome.android.application, awesome.android.library, awesome.android.library.compose, awesome.jvm.library")
            } else {
                appendLine("Convention plugins: Disabled (direct Gradle plugin aliases)")
            }
            appendLine("App plugins: Android application, Kotlin Compose, Kotlin serialization")
            when {
                model.diFramework == DiFramework.HILT -> appendLine("Hilt and KSP plugins: Enabled (KSP ${AwesomeVersions.KSP})")
                hasDatabaseModule -> appendLine("KSP plugin: Enabled for Room (KSP ${AwesomeVersions.KSP})")
                else -> appendLine("KSP plugin: Not applied")
            }

            appendLine()
            appendLine("OPTIONAL BUILD TOOLING")
            appendLine("GitHub Actions CI: ${if (model.generateCiWorkflow) "Enabled (.github/workflows/android-ci.yml)" else "Disabled"}")
            appendLine("Detekt: ${if (model.generateDetekt) "Enabled (config/detekt/detekt.yml)" else "Disabled"}")
            appendLine("Dependabot: ${if (model.generateDependabot) "Enabled (.github/dependabot.yml)" else "Disabled"}")

            appendLine()
            appendLine("CONFIGURATION ADVISORIES")
            val advisories = buildConfigurationAdvisories(hasNetworkModule, hasDatabaseModule)
            if (advisories.isEmpty()) {
                appendLine("No configuration advisories.")
            } else {
                advisories.forEach { appendLine("• $it") }
            }

            appendLine()
            appendLine("AUTOMATIC MODULE REQUIREMENTS")
            if (isSingleModule || requirements.isEmpty()) {
                appendLine("No automatic core-module dependencies apply.")
            } else {
                requirements.forEach { appendLine(it) }
                appendLine("Required modules are included automatically.")
            }
        }
    }

    private fun buildConfigurationAdvisories(hasNetworkModule: Boolean, hasDatabaseModule: Boolean): List<String> = buildList {
        if (!hasNetworkModule) {
            add("${model.networking.displayName} is selected, but :core:network is not included; its artifacts are cataloged without a generated networking module.")
        }
        if (model.database == DatabaseFramework.ROOM && !hasDatabaseModule) {
            add("Room is selected, but :core:database is not included; Room artifacts are cataloged without a generated persistence module.")
        }
        if (model.database == DatabaseFramework.NONE && hasDatabaseModule) {
            add(":core:database scaffolds Room dependencies even though local storage is set to None.")
        }
        if (!model.useCompose) {
            add("Compose cannot be disabled in generated output; the app template always generates Compose and Material 3.")
        }
        if (!model.useVersionCatalog) {
            add("Version catalogs cannot be disabled in generated output; gradle/libs.versions.toml is always generated.")
        }
    }
}
