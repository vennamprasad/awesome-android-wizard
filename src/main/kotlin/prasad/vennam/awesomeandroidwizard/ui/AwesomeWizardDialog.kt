package prasad.vennam.awesomeandroidwizard.ui

import prasad.vennam.awesomeandroidwizard.generator.ProjectGenerator
import prasad.vennam.awesomeandroidwizard.model.ColorPreset
import prasad.vennam.awesomeandroidwizard.model.WizardModel
import prasad.vennam.awesomeandroidwizard.ui.steps.ArchitectureStep
import prasad.vennam.awesomeandroidwizard.ui.steps.DeviceAndThemeStep
import prasad.vennam.awesomeandroidwizard.ui.steps.ProjectBasicsStep
import prasad.vennam.awesomeandroidwizard.ui.steps.SummaryStep
import prasad.vennam.awesomeandroidwizard.ui.steps.TechStackStep
import com.intellij.ide.impl.ProjectUtil
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.Messages
import java.awt.BorderLayout
import java.awt.CardLayout
import java.awt.Dimension
import java.io.File
import javax.swing.Action
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel

import prasad.vennam.awesomeandroidwizard.model.ProjectValidator

class AwesomeWizardDialog(private val project: Project?) : DialogWrapper(project, true) {

    private val model = WizardModel()

    private val cardLayout = CardLayout()
    private val contentPanel = JPanel(cardLayout)

    private val step1 = ProjectBasicsStep(model, project)
    private val step2 = ArchitectureStep(model)
    private val step3 = DeviceAndThemeStep(model)
    private val step4 = TechStackStep(model)
    private val step5 = SummaryStep(model)

    private var currentStep = 0
    private val totalSteps = 5

    private lateinit var prevButton: JButton
    private lateinit var nextButton: JButton

    init {
        title = "Awesome Android Project Wizard"
        step1.onValidationChanged = {
            if (currentStep == 0 && ::nextButton.isInitialized) {
                nextButton.isEnabled = !it.isError
            }
        }
        step1.onBlueprintImported = {
            step2.refreshFromModel(resetSavedSelections = true)
            step3.refreshFromModel()
            step4.refreshFromModel()
        }
        init()
        updateStepUI()
    }

    override fun createCenterPanel(): JComponent {
        val root = JPanel(BorderLayout()).apply {
            preferredSize = Dimension(650, 480)
        }

        contentPanel.add(step1, "0")
        contentPanel.add(step2, "1")
        contentPanel.add(step3, "2")
        contentPanel.add(step4, "3")
        contentPanel.add(step5, "4")

        root.add(contentPanel, BorderLayout.CENTER)
        return root
    }

    override fun createActions(): Array<Action> {
        val cancelAction = cancelAction
        val customOkAction = okAction
        return arrayOf(cancelAction, customOkAction)
    }

    override fun createButtonsPanel(buttons: MutableList<out JButton>): JPanel {
        val panel = super.createButtonsPanel(buttons)

        prevButton = JButton("Previous").apply {
            addActionListener {
                if (currentStep > 0) {
                    currentStep--
                    updateStepUI()
                }
            }
        }

        nextButton = JButton("Next").apply {
            addActionListener {
                if (currentStep == 0) {
                    val validation = step1.validateInputs()
                    if (validation.isError) {
                        return@addActionListener
                    }
                }
                if (currentStep < totalSteps - 1) {
                    currentStep++
                    updateStepUI()
                }
            }
        }

        panel.add(prevButton, 0)
        panel.add(nextButton, 1)

        return panel
    }

    private fun updateStepUI() {
        when (currentStep) {
            0 -> step1.refreshFromModel()
            1 -> step2.refreshFromModel()
            2 -> step3.refreshFromModel()
            3 -> step4.refreshFromModel()
            4 -> {
                model.ensureCoreModuleDependencies()
                step5.refresh()
            }
        }

        cardLayout.show(contentPanel, currentStep.toString())

        if (::prevButton.isInitialized) {
            prevButton.isEnabled = currentStep > 0
        }
        if (::nextButton.isInitialized) {
            val step0Valid = if (currentStep == 0) !step1.validateInputs().isError else true
            nextButton.isEnabled = currentStep < totalSteps - 1 && step0Valid
        }

        // Enable OK button only on last step
        isOKActionEnabled = currentStep == totalSteps - 1

        title = "Awesome Android Wizard (${currentStep + 1}/$totalSteps): " + when (currentStep) {
            0 -> "Project Basics"
            1 -> "Architecture & Modules"
            2 -> "Device & Theme Setup"
            3 -> "Tech Stack & Frameworks"
            else -> "Review & Generate"
        }
    }

    override fun doOKAction() {
        if (model.colorPreset == ColorPreset.CUSTOM_SEED) {
            val seedValidation = ProjectValidator.validateCustomSeedColor(model.customSeedColor)
            if (seedValidation is ProjectValidator.ValidationResult.Error) {
                Messages.showErrorDialog(contentPanel, seedValidation.message, "Invalid Theme Color")
                return
            }
        }

        val preflight = ProjectValidator.validateAll(
            model.projectName,
            model.packageName,
            model.projectLocation
        )

        if (preflight is ProjectValidator.ValidationResult.Error) {
            Messages.showErrorDialog(contentPanel, preflight.message, "Invalid Project Configuration")
            return
        }

        if (preflight is ProjectValidator.ValidationResult.Warning) {
            val proceed = Messages.showYesNoDialog(
                contentPanel,
                "${preflight.message}\n\nDo you want to proceed and generate inside this directory?",
                "Target Directory Warning",
                Messages.getWarningIcon()
            )
            if (proceed != Messages.YES) {
                return
            }
        }

        super.doOKAction()

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Generating Awesome Android Project...", false) {
            override fun run(indicator: ProgressIndicator) {
                indicator.isIndeterminate = false
                indicator.fraction = 0.2
                indicator.text = "Scaffolding directory structure..."

                val generatedDir = try {
                    ProjectGenerator.generate(model)
                } catch (e: Exception) {
                    com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                        Messages.showErrorDialog(
                            project,
                            "Could not generate the project at:\n${model.projectLocation}\n\n${e.message ?: e.javaClass.simpleName}",
                            "Project Generation Failed"
                        )
                    }
                    return
                }

                indicator.fraction = 0.7
                indicator.text = "Configuring Gradle build files and dependencies..."

                Thread.sleep(500) // Brief UI feedback

                indicator.fraction = 1.0
                indicator.text = "Project generated successfully!"

                // Open newly created project in Android Studio
                com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                    val prompt = Messages.showYesNoDialog(
                        project,
                        "Project successfully generated at:\n${generatedDir.absolutePath}\n\nWould you like to open it now?",
                        "Project Created",
                        Messages.getInformationIcon()
                    )

                    if (prompt == Messages.YES) {
                        try {
                            ProjectUtil.openOrImport(generatedDir.toPath(), null, true)
                        } catch (e: Exception) {
                            Messages.showErrorDialog("Could not automatically open project: ${e.message}", "Open Project Error")
                        }
                    }
                }
            }
        })
    }
}
