package prasad.vennam.awesomeandroidwizard.ui.steps

import prasad.vennam.awesomeandroidwizard.model.ColorPreset
import prasad.vennam.awesomeandroidwizard.model.CornerStyle
import prasad.vennam.awesomeandroidwizard.model.ThemePalette
import prasad.vennam.awesomeandroidwizard.model.TargetFormFactor
import prasad.vennam.awesomeandroidwizard.model.WizardModel
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.GridLayout
import java.awt.Insets
import javax.swing.JButton
import javax.swing.JColorChooser
import javax.swing.Icon
import javax.swing.BorderFactory
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.ButtonGroup
import javax.swing.DefaultListCellRenderer
import javax.swing.JList
import javax.swing.JPanel
import javax.swing.JRadioButton
import javax.swing.SwingConstants
import javax.swing.JTextField
import javax.swing.UIManager
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener

class DeviceAndThemeStep(private val model: WizardModel) : JPanel(BorderLayout()) {

    private val deviceRadios = mutableMapOf<TargetFormFactor, JRadioButton>()
    private val colorCombo: ComboBox<ColorPreset>
    private val cornerCombo: ComboBox<CornerStyle>
    private val seedField = JTextField(model.customSeedColor, 8)
    private val contrastLabel = JBLabel()
    private val customHintLabel = JBLabel("Choose Custom Seed Color to enter your own palette.")
    private val lightPreview = ThemePreviewPanel("Light")
    private val darkPreview = ThemePreviewPanel("Dark")
    private val customEditorPanel = JPanel()

    init {
        border = BorderFactory.createEmptyBorder(15, 20, 15, 20)

        val mainPanel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints().apply {
            anchor = GridBagConstraints.WEST
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(6, 6, 6, 6)
            gridx = 0; gridy = 0; gridwidth = 2
            weightx = 1.0
        }

        mainPanel.add(
            JBLabel("<html><h2>Device & Theme Customization</h2><p color='#888888'>Configure target form factor, brand palette, and UI geometry</p></html>"),
            gbc
        )

        // 1. Target Form Factor
        gbc.gridy = 1
        val devicePanel = JPanel(GridLayout(0, 1, 4, 4))
        devicePanel.border = BorderFactory.createTitledBorder("Target Form Factor & Device Layout")
        val deviceGroup = ButtonGroup()

        for (device in TargetFormFactor.entries) {
            val radio = JRadioButton("<html><b>${device.displayName}</b> &mdash; <font color='#888888'>${device.description}</font></html>")
            radio.isSelected = device == model.targetFormFactor
            radio.addActionListener { model.targetFormFactor = device }
            deviceRadios[device] = radio
            deviceGroup.add(radio)
            devicePanel.add(radio)
        }
        mainPanel.add(devicePanel, gbc)

        // 2. Theme & Brand Color Preset
        gbc.gridy = 2
        val themePanel = JPanel(BorderLayout(8, 6))
        themePanel.border = BorderFactory.createTitledBorder("Brand Palette & Theme Preset")

        colorCombo = ComboBox(ColorPreset.entries.toTypedArray()).apply {
            selectedItem = this@DeviceAndThemeStep.model.colorPreset
            renderer = object : DefaultListCellRenderer() {
                override fun getListCellRendererComponent(
                    list: JList<*>?,
                    value: Any?,
                    index: Int,
                    isSelected: Boolean,
                    cellHasFocus: Boolean
                ): Component {
                    val comp = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)
                    if (value is ColorPreset) {
                        text = "${value.displayName} - ${value.description}"
                        icon = PaletteSwatchesIcon(value, this@DeviceAndThemeStep.model.customSeedColor)
                        iconTextGap = 8
                        toolTipText = "Light and dark primary, secondary, and tertiary colors"
                    }
                    return comp
                }
            }
            addActionListener {
                val selected = selectedItem as? ColorPreset ?: ColorPreset.DYNAMIC
                this@DeviceAndThemeStep.model.colorPreset = selected
                updateCustomEditorVisibility()
            }
        }
        themePanel.add(JPanel(BorderLayout(8, 0)).apply {
            add(JBLabel("Color palette:"), BorderLayout.WEST)
            add(colorCombo, BorderLayout.CENTER)
        }, BorderLayout.NORTH)

        val seedRow = JPanel(FlowLayout(FlowLayout.LEFT, 6, 0)).apply {
            add(JBLabel("Seed color (#RRGGBB):"))
            add(seedField)
            add(JButton("Choose…").apply {
                addActionListener {
                    val currentSeed = ThemePalette.normalizeSeedHex(seedField.text) ?: this@DeviceAndThemeStep.model.customSeedColor
                    val initialColor = Color(currentSeed.removePrefix("#").toInt(16))
                    val selectedColor = JColorChooser.showDialog(
                        this@DeviceAndThemeStep,
                        "Choose custom theme seed color",
                        initialColor
                    )
                    if (selectedColor != null) {
                        seedField.text = "#%02X%02X%02X".format(selectedColor.red, selectedColor.green, selectedColor.blue)
                    }
                }
            })
        }
        val previews = JPanel(GridLayout(1, 2, 8, 0)).apply {
            add(lightPreview)
            add(darkPreview)
        }
        customEditorPanel.layout = GridLayout(0, 1, 4, 4)
        customEditorPanel.add(seedRow)
        customEditorPanel.add(contrastLabel)
        customEditorPanel.add(customHintLabel)
        val themeDetails = JPanel(BorderLayout(0, 6)).apply {
            add(customEditorPanel, BorderLayout.NORTH)
            add(previews, BorderLayout.CENTER)
        }
        themePanel.add(themeDetails, BorderLayout.CENTER)

        seedField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(event: DocumentEvent) = updateSeedColor()
            override fun removeUpdate(event: DocumentEvent) = updateSeedColor()
            override fun changedUpdate(event: DocumentEvent) = updateSeedColor()
        })
        updateCustomEditorVisibility()
        mainPanel.add(themePanel, gbc)

        // 3. Corner / Shape Geometry Style
        gbc.gridy = 3
        val shapePanel = JPanel(GridBagLayout())
        shapePanel.border = BorderFactory.createTitledBorder("Corner Geometry & Shape Tokens")
        val sGbc = GridBagConstraints().apply {
            anchor = GridBagConstraints.WEST
            fill = GridBagConstraints.HORIZONTAL
            insets = Insets(4, 8, 4, 8)
            gridx = 0; gridy = 0
            weightx = 0.0
        }

        shapePanel.add(JBLabel("Corner style:"), sGbc)

        cornerCombo = ComboBox(CornerStyle.entries.toTypedArray()).apply {
            selectedItem = this@DeviceAndThemeStep.model.cornerStyle
            renderer = object : DefaultListCellRenderer() {
                override fun getListCellRendererComponent(
                    list: JList<*>?,
                    value: Any?,
                    index: Int,
                    isSelected: Boolean,
                    cellHasFocus: Boolean
                ): Component {
                    val comp = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)
                    if (value is CornerStyle) {
                        text = "${value.displayName} - ${value.description}"
                    }
                    return comp
                }
            }
            addActionListener {
                val selected = selectedItem as? CornerStyle ?: CornerStyle.ROUNDED
                this@DeviceAndThemeStep.model.cornerStyle = selected
            }
        }
        sGbc.gridx = 1; sGbc.weightx = 1.0
        shapePanel.add(cornerCombo, sGbc)
        mainPanel.add(shapePanel, gbc)

        add(JBScrollPane(mainPanel), BorderLayout.CENTER)
    }

    fun refreshFromModel() {
        deviceRadios[model.targetFormFactor]?.isSelected = true
        colorCombo.selectedItem = model.colorPreset
        if (seedField.text != model.customSeedColor) seedField.text = model.customSeedColor
        cornerCombo.selectedItem = model.cornerStyle
        updateCustomEditorVisibility()
    }

    private fun updateSeedColor() {
        val normalized = ThemePalette.normalizeSeedHex(seedField.text)
        if (normalized == null) {
            model.customSeedColor = seedField.text
            contrastLabel.text = "Enter a valid 6-digit hex color, such as #6750A4."
            contrastLabel.foreground = Color(0xFF8A1C1C.toInt(), true)
            colorCombo.repaint()
            return
        }

        model.customSeedColor = normalized
        colorCombo.repaint()
        refreshPalettePreview()
    }

    private fun updateCustomEditorVisibility() {
        val isCustom = model.colorPreset == ColorPreset.CUSTOM_SEED
        seedField.parent.isVisible = isCustom
        contrastLabel.isVisible = isCustom
        customHintLabel.isVisible = !isCustom
        refreshPalettePreview()
        revalidate()
        repaint()
    }

    private fun refreshPalettePreview() {
        val normalizedSeed = ThemePalette.normalizeSeedHex(model.customSeedColor)
        if (model.colorPreset == ColorPreset.CUSTOM_SEED && normalizedSeed == null) {
            contrastLabel.text = "Enter a valid 6-digit hex color, such as #6750A4."
            contrastLabel.foreground = Color(0xFF8A1C1C.toInt(), true)
            return
        }

        val palette = ThemePalette.from(model.colorPreset, normalizedSeed ?: model.customSeedColor)
        lightPreview.update(palette, dark = false)
        darkPreview.update(palette, dark = true)
        val contrast = palette.minimumBrandTextContrastRatio()
        contrastLabel.text = if (contrast < 4.5) {
            "Contrast warning: ${"%.2f".format(contrast)}:1 is below WCAG AA (4.5:1)."
        } else {
            "Minimum sample text contrast: ${"%.2f".format(contrast)}:1 — meets WCAG AA."
        }
        contrastLabel.foreground = if (contrast < 4.5) Color(0xFF8A1C1C.toInt(), true)
        else UIManager.getColor("Label.foreground") ?: Color.BLACK
    }
}

private class ThemePreviewPanel(themeName: String) : JPanel(BorderLayout()) {
    init {
        border = BorderFactory.createTitledBorder("$themeName preview")
        preferredSize = Dimension(210, 188)
        minimumSize = Dimension(180, 170)
    }

    fun update(palette: ThemePalette, dark: Boolean) {
        val backgroundHex = if (dark) palette.backgroundDarkHex else palette.backgroundLightHex
        val surfaceHex = if (dark) palette.surfaceDarkHex else palette.surfaceLightHex
        val surfaceVariantHex = if (dark) palette.surfaceVariantDarkHex else palette.surfaceVariantLightHex
        val outlineHex = if (dark) palette.outlineDarkHex else palette.outlineLightHex
        val primaryHex = if (dark) palette.primaryDarkHex else palette.primaryLightHex
        val primaryContainerHex = if (dark) palette.primaryContainerDarkHex else palette.primaryContainerLightHex
        val onPrimaryContainerHex = if (dark) palette.onPrimaryContainerDarkHex else palette.onPrimaryContainerLightHex
        val secondaryContainerHex = if (dark) palette.secondaryContainerDarkHex else palette.secondaryContainerLightHex
        val onSecondaryContainerHex = if (dark) palette.onSecondaryContainerDarkHex else palette.onSecondaryContainerLightHex
        val tertiaryContainerHex = if (dark) palette.tertiaryContainerDarkHex else palette.tertiaryContainerLightHex
        val onTertiaryContainerHex = if (dark) palette.onTertiaryContainerDarkHex else palette.onTertiaryContainerLightHex
        val background = colorFromHex(backgroundHex)
        val surface = colorFromHex(surfaceHex)
        val surfaceVariant = colorFromHex(surfaceVariantHex)
        val outline = colorFromHex(outlineHex)
        val contentColor = readableForeground(backgroundHex)
        val mutedContentColor = mixWithBackground(contentColor, background)

        val appPreview = JPanel(BorderLayout()).apply {
            this.background = background
            border = BorderFactory.createLineBorder(outline)
        }
        val appBar = JPanel(BorderLayout(6, 0)).apply {
            this.background = surface
            border = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, outline),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
            )
            add(JBLabel("●").apply { foreground = colorFromHex(primaryHex) }, BorderLayout.WEST)
            add(JBLabel("Awesome app").apply { foreground = readableForeground(surfaceHex) }, BorderLayout.CENTER)
            add(JBLabel("⋮").apply { foreground = readableForeground(surfaceHex) }, BorderLayout.EAST)
        }
        val content = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            this.background = background
            border = BorderFactory.createEmptyBorder(7, 8, 7, 8)
            add(JBLabel("Welcome back").apply { foreground = contentColor })
            add(JBLabel("Your workspace at a glance").apply { foreground = mutedContentColor })
            add(Box.createVerticalStrut(6))
        }
        val featureCard = JPanel(BorderLayout(8, 0)).apply {
            this.background = colorFromHex(primaryContainerHex)
            border = BorderFactory.createEmptyBorder(7, 8, 7, 8)
            add(JBLabel("<html><b>Make it yours</b><br>Start with a fresh project</html>").apply {
                foreground = colorFromHex(onPrimaryContainerHex)
            }, BorderLayout.CENTER)
            add(JPanel(BorderLayout()).apply {
                this.background = colorFromHex(primaryHex)
                isOpaque = true
                border = BorderFactory.createEmptyBorder(4, 8, 4, 8)
                add(JBLabel("Create").apply {
                    foreground = readableForeground(primaryHex)
                    horizontalAlignment = SwingConstants.CENTER
                }, BorderLayout.CENTER)
            }, BorderLayout.EAST)
        }
        val statsCard = JPanel(BorderLayout()).apply {
            this.background = surfaceVariant
            border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(outline),
                BorderFactory.createEmptyBorder(4, 7, 4, 7)
            )
            add(JBLabel("<html><b>12 projects</b> &nbsp; Ready to explore</html>").apply {
                foreground = readableForeground(surfaceVariantHex)
            }, BorderLayout.CENTER)
        }
        val categoryChips = JPanel(FlowLayout(FlowLayout.LEFT, 5, 0)).apply {
            this.background = background
            add(tonalChip("Overview", secondaryContainerHex, onSecondaryContainerHex))
            add(tonalChip("Insights", tertiaryContainerHex, onTertiaryContainerHex))
        }

        content.add(featureCard)
        content.add(Box.createVerticalStrut(5))
        content.add(statsCard)
        content.add(Box.createVerticalStrut(5))
        content.add(categoryChips)
        appPreview.add(appBar, BorderLayout.NORTH)
        appPreview.add(content, BorderLayout.CENTER)
        removeAll()
        add(appPreview, BorderLayout.CENTER)
        revalidate()
        repaint()
    }

    private fun colorFromHex(hex: String): Color = Color(hex.removePrefix("0x").toLong(16).toInt(), true)

    private fun readableForeground(backgroundHex: String): Color =
        if (ThemePalette.contrastRatio(backgroundHex, "0xFF000000") >= ThemePalette.contrastRatio(backgroundHex, "0xFFFFFFFF")) {
            Color.BLACK
        } else {
            Color.WHITE
        }

    private fun mixWithBackground(foreground: Color, background: Color): Color = Color(
        (foreground.red + (background.red - foreground.red) * 0.48).toInt(),
        (foreground.green + (background.green - foreground.green) * 0.48).toInt(),
        (foreground.blue + (background.blue - foreground.blue) * 0.48).toInt()
    )

    private fun tonalChip(text: String, backgroundHex: String, foregroundHex: String) = JPanel(FlowLayout(FlowLayout.CENTER, 0, 0)).apply {
        background = colorFromHex(backgroundHex)
        border = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(colorFromHex(backgroundHex)),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)
        )
        add(JBLabel(text).apply { foreground = colorFromHex(foregroundHex) })
    }
}

internal class PaletteSwatchesIcon(preset: ColorPreset, seedHex: String) : Icon {
    private val palette = ThemePalette.from(
        preset,
        ThemePalette.normalizeSeedHex(seedHex) ?: "#6750A4"
    )
    private val colors = listOf(
        palette.primaryLightHex,
        palette.secondaryLightHex,
        palette.tertiaryLightHex,
        palette.primaryDarkHex,
        palette.secondaryDarkHex,
        palette.tertiaryDarkHex
    ).map { Color(it.removePrefix("0x").toLong(16).toInt(), true) }

    override fun getIconWidth(): Int = 72

    override fun getIconHeight(): Int = 16

    override fun paintIcon(component: Component?, graphics: Graphics, x: Int, y: Int) {
        val g = graphics.create() as Graphics2D
        try {
            colors.forEachIndexed { index, color ->
                val swatchX = x + index * 12
                g.color = color
                g.fillRect(swatchX, y + 2, 10, 12)
                g.color = Color(0x66000000, true)
                g.drawRect(swatchX, y + 2, 9, 11)
            }
        } finally {
            g.dispose()
        }
    }
}
