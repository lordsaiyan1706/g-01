package dev.instrument.search

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import org.junit.Rule
import org.junit.Test

/**
 * Renders the real widget layouts with layoutlib, at several launcher widths, on a
 * black and on a light wallpaper. `./gradlew recordPaparazziDebug` writes the PNGs to
 * app/src/test/snapshots; `verifyPaparazziDebug` fails on visual regressions.
 */
class WidgetSnapshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        theme = "android:Theme.Material.NoActionBar",
        renderingMode = SessionParams.RenderingMode.SHRINK,
        maxPercentDifference = 0.1,
    )

    @Test fun allSizes_onBlack() = paparazzi.snapshot(sheet(Color.BLACK))

    @Test fun allSizes_onLightWallpaper() = paparazzi.snapshot(sheet(Color.rgb(0x9F, 0xB4, 0xC7)))

    @Test fun pressedKeys() {
        val d = paparazzi.context.resources.displayMetrics.density
        val root = FrameLayout(paparazzi.context).apply { setBackgroundColor(Color.BLACK) }
        val widget = LayoutInflater.from(paparazzi.context).inflate(R.layout.widget_full, root, false)
        root.addView(widget, FrameLayout.LayoutParams((380 * d).toInt(), (96 * d).toInt()))
        listOf(R.id.btn_lens, R.id.btn_voice, R.id.search_field).forEach { widget.findViewById<View>(it).isPressed = true }
        paparazzi.snapshot(root)
    }

    /** Source for res/drawable-nodpi/widget_preview.png (widget picker before Android 12). */
    @Test fun pickerPreview_onBlack() = paparazzi.snapshot(pickerPreview(Color.BLACK))

    @Test fun pickerPreview_onWhite() = paparazzi.snapshot(pickerPreview(Color.WHITE))

    /** tools/make_preview.py mattes the black/white pair into a transparent PNG. */
    private fun pickerPreview(bg: Int): View {
        val d = paparazzi.context.resources.displayMetrics.density
        val root = FrameLayout(paparazzi.context).apply { setBackgroundColor(bg) }
        val widget = LayoutInflater.from(paparazzi.context).inflate(R.layout.widget_full, root, false)
        root.addView(widget, FrameLayout.LayoutParams((360 * d).toInt(), (72 * d).toInt()))
        return root
    }

    @Test fun searchPanel() {
        val d = paparazzi.context.resources.displayMetrics.density
        val root = FrameLayout(paparazzi.context)
        val panel = LayoutInflater.from(paparazzi.context).inflate(R.layout.activity_search, root, false)
        root.addView(panel, FrameLayout.LayoutParams((393 * d).toInt(), (140 * d).toInt()))
        paparazzi.snapshot(root)
    }

    private fun sheet(bg: Int): View {
        val ctx = paparazzi.context
        val d = ctx.resources.displayMetrics.density
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding((12 * d).toInt(), (12 * d).toInt(), (12 * d).toInt(), (12 * d).toInt())
            // Widths a 4- and 5-column launcher actually report, plus the resize floor.
            for ((width, layout) in listOf(
                380 to WidgetLayout.FULL, 340 to WidgetLayout.FULL, 300 to WidgetLayout.MEDIUM,
                250 to WidgetLayout.MEDIUM, 200 to WidgetLayout.COMPACT,
            )) {
                val v = LayoutInflater.from(ctx).inflate(layout.layoutRes, this, false)
                addView(v, LinearLayout.LayoutParams((width * d).toInt(), (84 * d).toInt()))
            }
            layoutParams = ViewGroup.LayoutParams((404 * d).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }
}
