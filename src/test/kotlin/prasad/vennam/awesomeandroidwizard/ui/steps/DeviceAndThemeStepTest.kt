package prasad.vennam.awesomeandroidwizard.ui.steps

import org.junit.Assert.assertEquals
import org.junit.Test
import prasad.vennam.awesomeandroidwizard.model.ColorPreset

class DeviceAndThemeStepTest {
    @Test
    fun customPaletteSwatchHandlesIncompleteSeedInput() {
        val icon = PaletteSwatchesIcon(ColorPreset.CUSTOM_SEED, "#12")

        assertEquals(72, icon.iconWidth)
    }
}