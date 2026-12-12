package dev.instrument.search

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText

/**
 * The instrument, docked above the keyboard: a real EditText in the dot-matrix display,
 * so typing, selection, long-press menus, autocorrect and accessibility all behave
 * like any Android text field.
 */
class SearchActivity : Activity() {

    private lateinit var input: EditText
    private lateinit var panel: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        val scrim = findViewById<View>(R.id.scrim)
        panel = findViewById(R.id.panel)
        input = findViewById(R.id.input)

        fitAboveKeyboard(scrim)
        scrim.setOnClickListener { finish() }

        input.setOnEditorActionListener { _, actionId, event ->
            val enter = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_GO || enter) {
                submit(); true
            } else false
        }

        physicalKey(findViewById(R.id.key_lens)) {
            GoogleActions.lens(this); finish()
        }
        physicalKey(findViewById(R.id.key_voice)) {
            // Voice from the panel: Google voice search, else the system recognizer via the trampoline.
            if (!GoogleActions.voiceDirect(this)) {
                startActivity(Intent(this, ActionActivity::class.java)
                    .setAction(ActionActivity.ACTION_VOICE))
            }
            finish()
        }

        if (savedInstanceState == null) {
            panel.translationY = resources.displayMetrics.density * 28
            panel.alpha = 0f
            panel.animate().translationY(0f).alpha(1f).setDuration(200)
                .setInterpolator(DecelerateInterpolator(2f)).start()
        }
    }

    override fun onResume() {
        super.onResume()
        input.requestFocus()
        input.post {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.insetsController?.show(WindowInsets.Type.ime())
            } else {
                getSystemService(InputMethodManager::class.java).showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
            }
        }
    }

    private fun submit() {
        val query = input.text.toString()
        if (query.isBlank()) {
            nudge(findViewById(R.id.display))
            return
        }
        input.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        if (GoogleActions.search(this, query)) finish()
    }

    /** Empty submit: a small mechanical "no" — two short lateral ticks, no bounce. */
    private fun nudge(view: View) {
        val d = resources.displayMetrics.density
        ObjectAnimator.ofFloat(view, View.TRANSLATION_X, 0f, 3 * d, -3 * d, 2 * d, 0f)
            .setDuration(180).start()
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    /**
     * Haptic tick on key-down (the cap's travel is the XML StateListAnimator). The listener
     * returns false, so clicks, and accessibility's performClick, still go through onClick.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun physicalKey(key: View, onClick: () -> Unit) {
        key.setOnTouchListener { v, e ->
            if (e.actionMasked == MotionEvent.ACTION_DOWN) {
                v.performHapticFeedback(
                    if (Build.VERSION.SDK_INT >= 27) HapticFeedbackConstants.KEYBOARD_PRESS
                    else HapticFeedbackConstants.VIRTUAL_KEY,
                )
            }
            false
        }
        key.setOnClickListener { onClick() }
    }

    /** Edge-to-edge (forced on Android 15): keep the panel above the IME and nav bar. */
    private fun fitAboveKeyboard(root: View) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            root.setOnApplyWindowInsetsListener { v, insets ->
                val bottom = insets.getInsets(WindowInsets.Type.ime() or WindowInsets.Type.navigationBars()).bottom
                v.setPadding(0, 0, 0, bottom)
                insets
            }
        }
    }
}
