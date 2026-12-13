package com.faskn.app.weatherapp.core

/**
 * Created by Furkan on 2019-10-16
 */

object Constants {

    object NetworkService {
        const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
        const val GEO_BASE_URL = "https://api.openweathermap.org/geo/1.0/"
        const val API_KEY_VALUE = "751d80f6c314139192ffcb62c107e654"
        const val RATE_LIMITER_TYPE = "data"
        const val API_KEY_QUERY = "appid"
    }

    object Coords {
        const val LAT = "lat"
        const val LON = "lon"
        const val METRIC = "metric"
    }
}
