package com.ghostev.salesapp.Utils

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Client(
    var id: Int? = 0,
    var name: String,
    var phone: String,
    var notes: String,
    var latitude: String,
    var longitude: String,
    var registeration_date: String,
    var buy_times: Int,
    var money_spent: Float,
    var my_profit: Float,
    var debt: Float,
    var is_active: Boolean
) : Parcelable