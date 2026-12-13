package com.faskn.app.weatherapp.domain.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Created by Furkan on 2019-10-31
 *
 * Single item of the OpenWeatherMap geocoding response.
 * It replaces the retired Algolia Places payload.
 */
@JsonClass(generateAdapter = true)
data class GeoLocation(

    @Json(name = "name")
    val name: String? = null,

    @Json(name = "lat")
    val lat: Double? = null,

    @Json(name = "lon")
    val lon: Double? = null,

    @Json(name = "country")
    val country: String? = null,

    @Json(name = "state")
    val state: String? = null
)
