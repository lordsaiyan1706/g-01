package dev.instrument.search

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast

/**
 * Invisible hand-off for the widget's keys. Resolving targets at tap time (instead of
 * baking intents into the widget) means installing / removing the Google app or Lens
 * takes effect immediately. Finishes as soon as it has handed off.
 */
class ActionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return // recreated while waiting for a speech result

        when (intent?.action) {
            ACTION_LENS -> GoogleActions.lens(this)
            ACTION_GOOGLE -> GoogleActions.openGoogle(this)
            ACTION_VOICE -> if (!GoogleActions.voiceDirect(this) && startRecognizer()) return
        }
        finishQuietly()
    }

    /** Last-resort voice path: any speech recognizer, then a normal web search. */
    private fun startRecognizer(): Boolean = try {
        @Suppress("DEPRECATION")
        startActivityForResult(GoogleActions.speechRecognizerIntent(this), REQ_SPEECH)
        true
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.toast_no_voice, Toast.LENGTH_SHORT).show()
        // Still let the user search: open the text panel.
        startActivity(Intent(this, SearchActivity::class.java))
        false
    }

    @Deprecated("Framework Activity API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK) {
            data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
                ?.let { GoogleActions.search(this, it) }
        }
        finishQuietly()
    }

    private fun finishQuietly() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    companion object {
        const val ACTION_LENS = "dev.instrument.search.LENS"
        const val ACTION_VOICE = "dev.instrument.search.VOICE"
        const val ACTION_GOOGLE = "dev.instrument.search.GOOGLE"
        private const val REQ_SPEECH = 7
    }
}
