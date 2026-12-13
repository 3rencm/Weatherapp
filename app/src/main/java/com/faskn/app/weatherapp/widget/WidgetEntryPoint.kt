package com.faskn.app.weatherapp.widget

import android.content.SharedPreferences
import com.faskn.app.weatherapp.domain.WeatherAppAPI
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Created by Furkan on 2019-10-31
 *
 * Gives the widget access to the objects that are already provided by the
 * application graph. The widget is created by the system, so it cannot be
 * injected directly.
 */

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {

    fun weatherAppAPI(): WeatherAppAPI

    fun sharedPreferences(): SharedPreferences
}
