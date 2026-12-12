package dev.instrument.search

import android.app.Activity
import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.Toast
import java.net.URLEncoder

/**
 * Every hand-off to Google lives here. Each action tries the richest integration
 * first and degrades to something that works on any device; nothing throws.
 */
object GoogleActions {

    const val GOOGLE_APP = "com.google.android.googlequicksearchbox"
    const val LENS_APP = "com.google.ar.lens"

    /** Pure, unit-tested: the web URL used whenever the Google app isn't used. */
    fun searchUrl(query: String): String =
        "https://www.google.com/search?q=" + URLEncoder.encode(query.trim(), "UTF-8")

    /** Submit a text query. Returns false only for a blank query or a device with no browser. */
    fun search(context: Context, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return false

        if (Prefs.resultsTarget(context) == Prefs.Target.GOOGLE_APP &&
            start(context, Intent(Intent.ACTION_WEB_SEARCH)
                .setPackage(GOOGLE_APP)
                .putExtra(SearchManager.QUERY, q))
        ) return true

        // The user's default browser.
        if (start(context, Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl(q)))
                .addCategory(Intent.CATEGORY_BROWSABLE))
        ) return true

        // Anything else that claims web search (e.g. a browser without https VIEW).
        if (start(context, Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, q))) return true

        toast(context, R.string.toast_no_browser)
        return false
    }

    /** Open Google Lens: Google app deep link, its exported Lens activity, the Lens app, then web. */
    fun lens(context: Context): Boolean {
        val candidates = listOf(
            Intent(Intent.ACTION_VIEW, Uri.parse("googleapp://lens")).setPackage(GOOGLE_APP),
            Intent().setClassName(GOOGLE_APP, "com.google.android.apps.search.lens.LensExportedActivity"),
            context.packageManager.getLaunchIntentForPackage(LENS_APP),
        )
        if (candidates.any { it != null && start(context, it) }) return true

        toast(context, R.string.toast_no_lens)
        return start(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://images.google.com/"))
            .addCategory(Intent.CATEGORY_BROWSABLE))
    }

    /**
     * Voice search that ends on a results page. The plain speech recognizer fallback
     * needs an Activity to receive the transcript, see [ActionActivity].
     */
    fun voiceDirect(context: Context): Boolean =
        start(context, Intent(RecognizerIntent.ACTION_WEB_SEARCH).setPackage(GOOGLE_APP)) ||
            start(context, Intent(RecognizerIntent.ACTION_WEB_SEARCH))

    fun speechRecognizerIntent(context: Context): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH)
            .putExtra(RecognizerIntent.EXTRA_PROMPT, context.getString(R.string.search_hint))
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)

    /** Tap on the printed G: the Google app, or google.com. */
    fun openGoogle(context: Context): Boolean {
        context.packageManager.getLaunchIntentForPackage(GOOGLE_APP)?.let {
            if (start(context, it)) return true
        }
        return start(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/"))
            .addCategory(Intent.CATEGORY_BROWSABLE))
    }

    fun isInstalled(context: Context, pkg: String): Boolean =
        context.packageManager.getLaunchIntentForPackage(pkg) != null

    fun canResolve(context: Context, intent: Intent): Boolean =
        intent.resolveActivity(context.packageManager) != null

    private fun start(context: Context, intent: Intent): Boolean = try {
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false // e.g. a component that exists but is not exported on this build
    }

    private fun toast(context: Context, res: Int) =
        Toast.makeText(context.applicationContext, res, Toast.LENGTH_SHORT).show()
}
