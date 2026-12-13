package com.faskn.app.weatherapp.domain.datasource.searchCities

import com.faskn.app.weatherapp.domain.GeoCodingAPI
import com.faskn.app.weatherapp.domain.model.GeoLocation
import io.reactivex.Single
import javax.inject.Inject

/**
 * Created by Furkan on 2019-10-31
 */

class SearchCitiesRemoteDataSource @Inject constructor(
    private val api: GeoCodingAPI
) {

    fun getCityWithQuery(query: String): Single<List<GeoLocation>> {
        return api.getCitiesByName(query, SEARCH_LIMIT)
    }

    companion object {
        private const val SEARCH_LIMIT = 25
    }
}
