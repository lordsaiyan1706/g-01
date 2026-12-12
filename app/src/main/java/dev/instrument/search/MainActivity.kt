package dev.instrument.search

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView

/** Launcher screen: a working copy of the instrument, placement, and integration status. */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.main_root).setOnApplyWindowInsetsListener { v, insets ->
            @Suppress("DEPRECATION")
            v.setPadding(0, insets.systemWindowInsetTop, 0, insets.systemWindowInsetBottom)
            insets
        }

        val preview = findViewById<FrameLayout>(R.id.preview)
        LayoutInflater.from(this).inflate(R.layout.widget_full, preview, true)
        preview.findViewById<View>(R.id.search_field).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        preview.findViewById<View>(R.id.btn_lens).setOnClickListener { GoogleActions.lens(this) }
        preview.findViewById<View>(R.id.btn_voice).setOnClickListener {
            startActivity(Intent(this, ActionActivity::class.java).setAction(ActionActivity.ACTION_VOICE))
        }
        preview.findViewById<View>(R.id.brand).setOnClickListener { GoogleActions.openGoogle(this) }

        val manager = AppWidgetManager.getInstance(this)
        val add = findViewById<View>(R.id.add)
        if (manager.isRequestPinAppWidgetSupported) {
            add.setOnClickListener {
                manager.requestPinAppWidget(ComponentName(this, SearchWidgetProvider::class.java), null, null)
            }
        } else {
            add.visibility = View.GONE
            findViewById<View>(R.id.add_hint).visibility = View.VISIBLE
        }

        findViewById<View>(R.id.target_google).setOnClickListener { setTarget(Prefs.Target.GOOGLE_APP) }
        findViewById<View>(R.id.target_browser).setOnClickListener { setTarget(Prefs.Target.BROWSER) }
    }

    override fun onResume() {
        super.onResume()
        renderTarget()
        renderStatus()
    }

    private fun setTarget(target: Prefs.Target) {
        Prefs.setResultsTarget(this, target)
        renderTarget()
    }

    private fun renderTarget() {
        val current = Prefs.resultsTarget(this)
        for ((id, target) in listOf(R.id.target_google to Prefs.Target.GOOGLE_APP, R.id.target_browser to Prefs.Target.BROWSER)) {
            val v = findViewById<TextView>(id)
            val on = current == target
            v.isSelected = on
            v.setBackgroundResource(if (on) R.drawable.key_face_orange else R.drawable.key_face_light)
            v.setTextColor(getColor(if (on) R.color.ink else R.color.ink_soft))
        }
        findViewById<View>(R.id.target_google).isEnabled = GoogleActions.isInstalled(this, GoogleActions.GOOGLE_APP)
    }

    private fun renderStatus() {
        val google = GoogleActions.isInstalled(this, GoogleActions.GOOGLE_APP)
        val lens = google || GoogleActions.isInstalled(this, GoogleActions.LENS_APP)
        val voice = google ||
            GoogleActions.canResolve(this, Intent(RecognizerIntent.ACTION_WEB_SEARCH)) ||
            GoogleActions.canResolve(this, Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH))
        fun row(label: Int, ok: Boolean) =
            getString(label).padEnd(12, '.') + " " + getString(if (ok) R.string.status_ok else R.string.status_fallback)
        findViewById<TextView>(R.id.status).text = listOf(
            row(R.string.status_google, google),
            row(R.string.status_lens, lens),
            row(R.string.status_voice, voice),
        ).joinToString("\n")
    }
}
