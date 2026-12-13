package com.faskn.app.weatherapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import com.faskn.app.weatherapp.R
import com.faskn.app.weatherapp.core.Constants
import com.faskn.app.weatherapp.ui.main.MainActivity
import dagger.hilt.android.EntryPointAccessors
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Created by Furkan on 2019-10-31
 *
 * Home screen widget that shows the current weather of the selected city.
 */

class WeatherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId -> render(context, appWidgetManager, widgetId) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val widgetIds = appWidgetManager.getAppWidgetIds(
                ComponentName(context, WeatherWidgetProvider::class.java)
            )
            widgetIds.forEach { widgetId -> render(context, appWidgetManager, widgetId) }
        }
    }

    private fun render(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetId: Int
    ) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )

        val lat = entryPoint.sharedPreferences().getString(Constants.Coords.LAT, null)
        val lon = entryPoint.sharedPreferences().getString(Constants.Coords.LON, null)

        if (lat.isNullOrEmpty() || lon.isNullOrEmpty()) {
            applyState(
                context,
                appWidgetManager,
                widgetId,
                WidgetWeatherState.noCity(context.getString(R.string.widget_no_city))
            )
            return
        }

        val pendingResult = goAsync()
        entryPoint.weatherAppAPI()
            .getCurrentByGeoCords(lat.toDouble(), lon.toDouble(), Constants.Coords.METRIC)
            .timeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { response ->
                    applyState(
                        context,
                        appWidgetManager,
                        widgetId,
                        WidgetWeatherState.fromResponse(response, currentTime())
                    )
                    pendingResult.finish()
                },
                { error ->
                    applyState(
                        context,
                        appWidgetManager,
                        widgetId,
                        WidgetWeatherState.error(
                            error.message?.takeIf { it.isNotBlank() }
                                ?: context.getString(R.string.widget_error),
                            currentTime()
                        )
                    )
                    pendingResult.finish()
                }
            )
    }

    private fun applyState(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetId: Int,
        state: WidgetWeatherState
    ) {
        val views = buildViews(context)
        views.setTextViewText(R.id.textWidgetCity, state.city)
        views.setTextViewText(R.id.textWidgetTemperature, state.temperature)
        views.setTextViewText(R.id.textWidgetDescription, state.description)
        views.setTextViewText(
            R.id.textWidgetUpdated,
            if (state.updatedAt.isEmpty()) "" else context.getString(R.string.widget_updated, state.updatedAt)
        )

        val visibility = if (state.showsWeather) View.VISIBLE else View.INVISIBLE
        views.setViewVisibility(R.id.imageWidgetIcon, visibility)
        views.setViewVisibility(R.id.textWidgetTemperature, visibility)
        views.setViewVisibility(R.id.textWidgetDescription, visibility)

        if (state.showsWeather) {
            val iconRes = resolveWeatherIcon(context, state.icon)
            if (iconRes != 0) {
                views.setImageViewResource(R.id.imageWidgetIcon, iconRes)
            }
        }

        appWidgetManager.updateAppWidget(widgetId, views)
    }

    private fun buildViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_weather)
        views.setOnClickPendingIntent(R.id.widgetRoot, openAppPendingIntent(context))
        views.setOnClickPendingIntent(R.id.buttonWidgetRefresh, refreshPendingIntent(context))
        return views
    }

    private fun resolveWeatherIcon(context: Context, icon: String?): Int {
        if (icon.isNullOrEmpty()) {
            return 0
        }
        return context.resources.getIdentifier(
            "a${icon}_svg",
            "drawable",
            context.packageName
        )
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(context, REQUEST_OPEN_APP, intent, pendingIntentFlags())
    }

    private fun refreshPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WeatherWidgetProvider::class.java).apply {
            action = ACTION_REFRESH
        }
        return PendingIntent.getBroadcast(context, REQUEST_REFRESH, intent, pendingIntentFlags())
    }

    private fun pendingIntentFlags(): Int {
        var flags = PendingIntent.FLAG_UPDATE_CURRENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags = flags or PendingIntent.FLAG_IMMUTABLE
        }
        return flags
    }

    private fun currentTime(): String =
        SimpleDateFormat(TIME_FORMAT, Locale.getDefault()).format(Date())

    companion object {
        const val ACTION_REFRESH = "com.faskn.app.weatherapp.widget.action.REFRESH"

        private const val NETWORK_TIMEOUT_SECONDS = 15L
        private const val TIME_FORMAT = "HH:mm"
        private const val REQUEST_OPEN_APP = 0
        private const val REQUEST_REFRESH = 1

        /**
         * Asks the widget to refresh itself, for example right after the user
         * selected another city.
         */
        fun requestUpdate(context: Context) {
            val intent = Intent(context, WeatherWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            context.sendBroadcast(intent)
        }
    }
}
