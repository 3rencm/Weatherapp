package com.faskn.app.weatherapp.db.entity

import android.os.Parcelable
import android.text.SpannableString
import androidx.room.*
import com.faskn.app.weatherapp.domain.model.GeoLocation
import com.faskn.app.weatherapp.utils.extensions.bold
import com.faskn.app.weatherapp.utils.extensions.italic
import com.faskn.app.weatherapp.utils.extensions.plus
import com.faskn.app.weatherapp.utils.extensions.spannable
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "CitiesForSearch")
data class CitiesForSearchEntity(
    @ColumnInfo(name = "administrative")
    val administrative: String?,
    @ColumnInfo(name = "Country")
    val country: String?,
    @Embedded
    val coord: CoordEntity?,
    @ColumnInfo(name = "fullName")
    val name: String?,
    @ColumnInfo(name = "county")
    val county: String?,
    @ColumnInfo(name = "importance")
    val importance: Int?,
    @PrimaryKey
    @ColumnInfo(name = "Id")
    val id: String
) : Parcelable {
    @Ignore
    constructor(location: GeoLocation?, importance: Int) : this(
        country = location?.country,
        importance = importance,
        administrative = location?.state,
        coord = CoordEntity(lon = location?.lon, lat = location?.lat),
        name = location?.name,
        county = location?.state,
        id = "${location?.lat},${location?.lon}"
    )

    fun getFullName(): SpannableString {
        return spannable {
            listOfNotNull(
                name?.takeIf { it.isNotBlank() }?.let { bold(it) },
                county?.takeIf { it.isNotBlank() }?.let { bold(it) },
                administrative?.takeIf { it.isNotBlank() }?.let { italic(it) },
                country?.takeIf { it.isNotBlank() }?.let { italic(it) }
            ).fold(SpannableString("")) { acc, part ->
                if (acc.isEmpty()) part else acc.plus(", ").plus(part)
            }
        }
    }
}
