package dev.instrument.search

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews

/**
 * Stateless provider: no services, no periodic updates. Views are rebuilt only when
 * the launcher asks (placement, resize, app update).
 */
class SearchWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle,
    ) {
        update(context, manager, id, newOptions)
    }

    companion object {

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, SearchWidgetProvider::class.java))
            ids.forEach { update(context, manager, it) }
        }

        fun update(
            context: Context,
            manager: AppWidgetManager,
            id: Int,
            options: Bundle = manager.getAppWidgetOptions(id),
        ) {
            val views = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12+: the launcher picks the right layout itself, live, while resizing.
                RemoteViews(WidgetLayout.entries.associate {
                    SizeF(maxOf(it.minWidthDp, 160f), 40f) to build(context, it)
                })
            } else {
                // Portrait width is reported as MIN_WIDTH.
                build(context, WidgetLayout.forWidth(options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)))
            }
            manager.updateAppWidget(id, views)
        }

        fun build(context: Context, layout: WidgetLayout): RemoteViews =
            RemoteViews(context.packageName, layout.layoutRes).apply {
                setOnClickPendingIntent(R.id.search_field, searchIntent(context))
                setOnClickPendingIntent(R.id.btn_lens, actionIntent(context, ActionActivity.ACTION_LENS))
                setOnClickPendingIntent(R.id.btn_voice, actionIntent(context, ActionActivity.ACTION_VOICE))
                if (layout.hasBrand) {
                    setOnClickPendingIntent(R.id.brand, actionIntent(context, ActionActivity.ACTION_GOOGLE))
                }
            }

        private fun searchIntent(context: Context): PendingIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, SearchActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        private fun actionIntent(context: Context, action: String): PendingIntent = PendingIntent.getActivity(
            context, action.hashCode(),
            Intent(context, ActionActivity::class.java).setAction(action)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
