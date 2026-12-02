package prasad.vennam.awesomeandroidwizard.ui.steps

import com.intellij.ui.components.JBTextArea
import com.intellij.ui.treeStructure.Tree
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import prasad.vennam.awesomeandroidwizard.config.AwesomeVersions
import prasad.vennam.awesomeandroidwizard.generator.templates.BuildLogicTemplate
import prasad.vennam.awesomeandroidwizard.generator.templates.ModulesTemplate
import prasad.vennam.awesomeandroidwizard.generator.templates.RootFilesTemplate
import prasad.vennam.awesomeandroidwizard.generator.templates.VersionCatalogTemplate
import prasad.vennam.awesomeandroidwizard.model.ArchetypeBlueprint
import prasad.vennam.awesomeandroidwizard.model.DatabaseFramework
import prasad.vennam.awesomeandroidwizard.model.DiFramework
import prasad.vennam.awesomeandroidwizard.model.NetworkingFramework
import prasad.vennam.awesomeandroidwizard.model.WizardModel
import java.awt.Component
import java.awt.Container
import javax.swing.tree.DefaultMutableTreeNode

class SummaryStepTest {

    @Test
    fun previewShowsEffectiveModulesAndCurrentBuildSettings() {
        val model = WizardModel(
            selectedCoreModules = mutableSetOf("core:testing", "core:network"),
            featureModules = mutableSetOf("search"),
            compileSdk = AwesomeVersions.COMPILE_SDK,
            minSdk = 24,
            targetSdk = 35
        )
        model.ensureCoreModuleDependencies()

        val step = SummaryStep(model)
        step.refresh()

        val details = detailsText(step)
        assertTrue(details.contains(":core:model"))
        assertTrue(details.contains(":core:data"))
        assertTrue(details.contains(":core:ui"))
        assertTrue(details.contains(":core:designsystem"))
        assertTrue(details.contains(":feature:search"))
        assertTrue(details.contains("compileSdk: ${AwesomeVersions.COMPILE_SDK}.${AwesomeVersions.COMPILE_SDK_MINOR}"))
        assertTrue(details.contains("minSdk: 24"))
        assertTrue(details.contains("targetSdk: 35"))
        assertTrue(details.contains("Gradle Wrapper: ${AwesomeVersions.GRADLE_WRAPPER}"))
        assertTrue(details.contains("Android Gradle Plugin: ${AwesomeVersions.AGP}"))
        assertTrue(details.contains("Kotlin: ${AwesomeVersions.KOTLIN}"))
        assertTrue(details.contains("Required modules are included automatically."))
    }

    @Test
    fun refreshUpdatesConfigurationAndRetainsHierarchyPreview() {
        val model = WizardModel()
        model.ensureCoreModuleDependencies()
        val step = SummaryStep(model)
        step.refresh()

        model.featureModules.clear()
        model.featureModules.add("profile")
        model.compileSdk = 35
        model.minSdk = 23
        model.targetSdk = 34
        step.refresh()

        val details = detailsText(step)
        assertTrue(details.contains(":feature:profile"))
        assertFalse(details.contains(":feature:home"))
        assertTrue(details.contains("compileSdk: 35"))
        assertTrue(details.contains("minSdk: 23"))
        assertTrue(details.contains("targetSdk: 34"))

        val tree = descendants(step).filterIsInstance<Tree>().single()
        val root = tree.model.root as DefaultMutableTreeNode
        val treeNodes = root.depthFirstEnumeration().toList()
            .map { (it as DefaultMutableTreeNode).userObject.toString() }
        assertTrue(treeNodes.contains(":feature:profile"))
        assertFalse(treeNodes.contains(":feature:home"))
        assertTrue(treeNodes.contains(":core:model"))
    }

    @Test
    fun singleModulePreviewOmitsModularModuleSelections() {
        val model = WizardModel().apply { applyArchetype(ArchetypeBlueprint.MINIMAL) }
        val step = SummaryStep(model)
        step.refresh()

        val details = detailsText(step)
        assertTrue(details.contains(":app (single-module project)"))
        assertFalse(details.contains("Core modules:"))
        assertFalse(details.contains("Feature modules:"))
        assertTrue(details.contains("Convention plugins: Disabled"))
        assertFalse(details.contains("awesome.android.application"))
        assertTrue(details.contains("No automatic core-module dependencies apply."))
    }

    @Test
    fun defaultFrameworkPreviewMatchesGeneratedCatalogAndBuildLogic() {
        val model = WizardModel()
        model.ensureCoreModuleDependencies()
        val details = detailsText(SummaryStep(model).apply { refresh() })
        val catalog = VersionCatalogTemplate.generate(model)
        val networkBuild = ModulesTemplate.generateCoreNetworkBuildGradle(model)
        val databaseBuild = ModulesTemplate.generateCoreDatabaseBuildGradle(model)
        val rootBuild = RootFilesTemplate.generateRootBuildGradle(model)
        val settings = RootFilesTemplate.generateSettingsGradle(model)
        val conventionBuild = BuildLogicTemplate.generateConventionBuildGradle()

        assertTrue(catalog.contains("koin = \"${AwesomeVersions.KOIN}\""))
        assertTrue(catalog.contains("ktor = \"${AwesomeVersions.KTOR}\""))
        assertTrue(catalog.contains("room = \"${AwesomeVersions.ROOM}\""))
        assertTrue(details.contains("io.insert-koin:koin-android:${AwesomeVersions.KOIN}"))
        assertTrue(details.contains("io.ktor:ktor-client-core:${AwesomeVersions.KTOR}"))
        assertTrue(details.contains("androidx.room:room-runtime:${AwesomeVersions.ROOM}"))
        assertTrue(networkBuild.contains("implementation(libs.ktor.client.core)"))
        assertTrue(databaseBuild.contains("implementation(libs.androidx.room.runtime)"))
        assertTrue(rootBuild.contains("alias(libs.plugins.ksp) apply false"))
        assertTrue(settings.contains("includeBuild(\"build-logic\")"))
        assertTrue(conventionBuild.contains("awesome.android.application"))
        assertTrue(details.contains("Convention plugins: Enabled"))
        assertTrue(details.contains("GitHub Actions CI: Enabled (.github/workflows/android-ci.yml)"))
        assertTrue(details.contains("Detekt: Enabled (config/detekt/detekt.yml)"))
        assertTrue(details.contains("Dependabot: Enabled (.github/dependabot.yml)"))
    }

    @Test
    fun hiltRetrofitPreviewMatchesGeneratedDependenciesWithoutKoinKtorOrRoom() {
        val model = WizardModel().apply {
            diFramework = DiFramework.HILT
            networking = NetworkingFramework.RETROFIT
            database = DatabaseFramework.NONE
            selectedCoreModules.clear()
            selectedCoreModules.add("core:network")
            featureModules.clear()
            generateCiWorkflow = false
            generateDetekt = false
            generateDependabot = false
        }
        model.ensureCoreModuleDependencies()
        val details = detailsText(SummaryStep(model).apply { refresh() })
        val catalog = VersionCatalogTemplate.generate(model)
        val appBuild = ModulesTemplate.generateAppBuildGradle(model)
        val networkBuild = ModulesTemplate.generateCoreNetworkBuildGradle(model)

        assertTrue(catalog.contains("hilt = \"${AwesomeVersions.HILT}\""))
        assertTrue(catalog.contains("retrofit = \"${AwesomeVersions.RETROFIT}\""))
        assertTrue(catalog.contains("okhttp = \"${AwesomeVersions.OKHTTP}\""))
        assertFalse(catalog.contains("koin = "))
        assertFalse(catalog.contains("ktor = "))
        assertFalse(catalog.contains("room = "))
        assertTrue(appBuild.contains("implementation(libs.hilt.android)"))
        assertFalse(appBuild.contains("implementation(libs.koin.android)"))
        assertTrue(networkBuild.contains("implementation(libs.retrofit.core)"))
        assertFalse(networkBuild.contains("implementation(libs.ktor.client.core)"))
        assertTrue(details.contains("com.google.dagger:hilt-android:${AwesomeVersions.HILT}"))
        assertTrue(details.contains("com.squareup.retrofit2:retrofit:${AwesomeVersions.RETROFIT}"))
        assertTrue(details.contains("com.squareup.okhttp3:logging-interceptor:${AwesomeVersions.OKHTTP}"))
        assertFalse(details.contains("io.insert-koin:"))
        assertFalse(details.contains("io.ktor:"))
        assertFalse(details.contains("androidx.room:room-"))
        assertTrue(details.contains("Database: None"))
        assertTrue(details.contains("GitHub Actions CI: Disabled"))
        assertTrue(details.contains("Detekt: Disabled"))
        assertTrue(details.contains("Dependabot: Disabled"))
    }

    @Test
    fun previewAdvisesWhenFrameworksHaveNoMatchingModuleAndWhenRoomIsForcedByModule() {
        val model = WizardModel().apply {
            database = DatabaseFramework.ROOM
            selectedCoreModules.clear()
            featureModules.clear()
        }
        val step = SummaryStep(model)
        step.refresh()

        var details = detailsText(step)
        assertTrue(details.contains("Room is selected, but :core:database is not included"))
        assertTrue(details.contains("Ktor Client (catalog only)"))
        assertTrue(details.contains("is selected, but :core:network is not included"))

        model.selectedCoreModules.add("core:database")
        model.database = DatabaseFramework.NONE
        step.refresh()
        details = detailsText(step)

        assertTrue(details.contains("Database: Room ${AwesomeVersions.ROOM} (:core:database module)"))
        assertTrue(details.contains(":core:database scaffolds Room dependencies even though local storage is set to None."))
        assertFalse(details.contains("Room is selected, but :core:database is not included"))
    }

    private fun detailsText(step: SummaryStep): String =
        descendants(step).filterIsInstance<JBTextArea>().single().text

    private fun descendants(container: Container): List<Component> =
        container.components.flatMap { component ->
            listOf(component) + if (component is Container) descendants(component) else emptyList()
        }
}
