package com.faskn.app.weatherapp.domain

import com.faskn.app.weatherapp.domain.model.GeoLocation
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Created by Furkan on 2019-10-31
 *
 * City search endpoint. It replaces Algolia Places, whose service was shut down
 * and whose hosts no longer resolve.
 */

interface GeoCodingAPI {

    @GET("direct")
    fun getCitiesByName(
        @Query("q")
        query: String,
        @Query("limit")
        limit: Int
    ): Single<List<GeoLocation>>
}
