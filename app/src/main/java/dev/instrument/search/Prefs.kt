package dev.instrument.search

import android.content.Context

object Prefs {
    enum class Target { GOOGLE_APP, BROWSER }

    private const val FILE = "instrument"
    private const val KEY_TARGET = "results_target"

    /** Defaults to the Google app when it is installed, otherwise the browser. */
    fun resultsTarget(context: Context): Target {
        val stored = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY_TARGET, null)
        return stored?.let { runCatching { Target.valueOf(it) }.getOrNull() }
            ?: if (GoogleActions.isInstalled(context, GoogleActions.GOOGLE_APP)) Target.GOOGLE_APP else Target.BROWSER
    }

    fun setResultsTarget(context: Context, target: Target) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY_TARGET, target.name).apply()
    }
}
