package dev.instrument.search

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression: a 9-patch without content-area lines gets its stretch area as padding,
 * which (as the chassis background) squeezed the whole widget into a 2dp strip on
 * devices. layoutlib snapshots did not show it, so check the PNG markers directly.
 */
class NinePatchTest {
    @Test fun chassisGrainHasZeroPadding() {
        val png = listOf("src/main/res/drawable-xxhdpi/chassis_grain.9.png",
            "app/src/main/res/drawable-xxhdpi/chassis_grain.9.png").map(::File).first { it.exists() }
        // javax.imageio is on the test JVM but hidden by android.jar at compile time.
        val img = Class.forName("javax.imageio.ImageIO").getMethod("read", File::class.java).invoke(null, png)
        val cls = img.javaClass
        val w = cls.getMethod("getWidth").invoke(img) as Int
        val h = cls.getMethod("getHeight").invoke(img) as Int
        val getRgb = cls.getMethod("getRGB", Int::class.java, Int::class.java)
        fun marked(x: Int, y: Int) = getRgb.invoke(img, x, y) as Int == 0xFF000000.toInt()
        assertTrue("bottom content line must span full width", (1 until w - 1).all { marked(it, h - 1) })
        assertTrue("right content line must span full height", (1 until h - 1).all { marked(w - 1, it) })
    }
}
