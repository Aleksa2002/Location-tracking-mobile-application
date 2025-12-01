package com.example.findteacher.services.location

import androidx.compose.runtime.mutableStateOf
import com.google.android.gms.maps.model.LatLng

object UserLocation {
    var location = mutableStateOf<LatLng?>(null)
}