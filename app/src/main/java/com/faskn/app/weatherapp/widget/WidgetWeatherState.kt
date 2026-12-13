package com.faskn.app.weatherapp.widget

import com.faskn.app.weatherapp.domain.model.CurrentWeatherResponse

/**
 * Created by Furkan on 2019-10-31
 *
 * State that is rendered by the home screen widget.
 */

enum class WidgetStatus {
    READY,
    NO_CITY,
    ERROR
}

data class WidgetWeatherState(
    val status: WidgetStatus,
    val city: String = "",
    val temperature: String = "",
    val description: String = "",
    val icon: String? = null,
    val updatedAt: String = ""
) {

    val showsWeather: Boolean
        get() = status == WidgetStatus.READY

    companion object {

        fun fromResponse(response: CurrentWeatherResponse, updatedAt: String): WidgetWeatherState {
            val weatherItem = response.weather?.firstOrNull { it != null }
            return WidgetWeatherState(
                status = WidgetStatus.READY,
                city = response.name.orEmpty(),
                temperature = response.main?.temp?.let { formatTemperature(it) } ?: EMPTY_VALUE,
                description = weatherItem?.description?.capitalizeFirst().orEmpty(),
                icon = weatherItem?.icon,
                updatedAt = updatedAt
            )
        }

        fun noCity(message: String): WidgetWeatherState = WidgetWeatherState(
            status = WidgetStatus.NO_CITY,
            city = message,
            temperature = EMPTY_VALUE
        )

        fun error(message: String, updatedAt: String): WidgetWeatherState = WidgetWeatherState(
            status = WidgetStatus.ERROR,
            city = message,
            temperature = EMPTY_VALUE,
            updatedAt = updatedAt
        )

        private const val EMPTY_VALUE = "--"

        private fun formatTemperature(temp: Double): String =
            temp.toString().substringBefore(".") + "°"

        private fun String.capitalizeFirst(): String =
            if (isEmpty()) this else this[0].uppercase() + substring(1)
    }
}
