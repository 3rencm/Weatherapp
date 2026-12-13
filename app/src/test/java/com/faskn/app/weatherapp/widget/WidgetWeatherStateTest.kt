package com.faskn.app.weatherapp.widget

import com.faskn.app.weatherapp.domain.model.Clouds
import com.faskn.app.weatherapp.domain.model.Coord
import com.faskn.app.weatherapp.domain.model.CurrentWeatherResponse
import com.faskn.app.weatherapp.domain.model.Main
import com.faskn.app.weatherapp.domain.model.Sys
import com.faskn.app.weatherapp.domain.model.WeatherItem
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Created by Furkan on 2019-10-31
 */

class WidgetWeatherStateTest {

    @Test
    fun `from response must fill city, temperature, description and icon`() {
        val response = createCurrentWeatherResponse()

        val state = WidgetWeatherState.fromResponse(response, "20:15")

        assertThat(state.status).isEqualTo(WidgetStatus.READY)
        assertThat(state.city).isEqualTo("Istanbul")
        assertThat(state.temperature).isEqualTo("25°")
        assertThat(state.description).isEqualTo("Clouds & sun")
        assertThat(state.icon).isEqualTo("10d")
        assertThat(state.updatedAt).isEqualTo("20:15")
        assertThat(state.showsWeather).isTrue()
    }

    @Test
    fun `from response without weather must not show the weather`() {
        val response = createCurrentWeatherResponse(weather = null)

        val state = WidgetWeatherState.fromResponse(response, "20:15")

        assertThat(state.status).isEqualTo(WidgetStatus.READY)
        assertThat(state.temperature).isEqualTo("25°")
        assertThat(state.description).isEmpty()
        assertThat(state.icon).isNull()
    }

    @Test
    fun `no city state must not show the weather`() {
        val state = WidgetWeatherState.noCity("Open the app to pick a city")

        assertThat(state.status).isEqualTo(WidgetStatus.NO_CITY)
        assertThat(state.city).isEqualTo("Open the app to pick a city")
        assertThat(state.showsWeather).isFalse()
    }

    @Test
    fun `error state must not show the weather`() {
        val state = WidgetWeatherState.error("no connection", "20:15")

        assertThat(state.status).isEqualTo(WidgetStatus.ERROR)
        assertThat(state.city).isEqualTo("no connection")
        assertThat(state.updatedAt).isEqualTo("20:15")
        assertThat(state.showsWeather).isFalse()
    }

    private fun createCurrentWeatherResponse(
        weather: List<WeatherItem?>? = listOf(WeatherItem("10d", "clouds & sun", "Clouds", 801))
    ) = CurrentWeatherResponse(
        visibility = 10000,
        timezone = 10800,
        main = Main(25.4, 24.0, 24.0, 0.0, 60, 1012.0, 1012.0, 26.0),
        clouds = Clouds(20),
        sys = Sys("a"),
        dt = 1577836800,
        coord = Coord(28.98, 41.01),
        weather = weather,
        name = "Istanbul",
        cod = 200,
        id = 745044,
        base = "stations",
        wind = null
    )
}
