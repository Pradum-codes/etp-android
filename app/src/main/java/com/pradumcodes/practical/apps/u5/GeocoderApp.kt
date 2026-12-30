package com.pradumcodes.practical.apps.u5

import android.location.Geocoder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class GeocodeService {
    suspend fun forwardGeocode(
        geocoder: Geocoder,
        query: String
    ): String {
        return withContext(Dispatchers.IO) {
            try {
                val addresses = geocoder.getFromLocationName(
                    query,
                    1
                )

                val address = addresses?.firstOrNull()

                if (address == null) {
                    "No matching location found."
                } else {
                    val latitude = address.latitude
                    val longitude = address.longitude
                    val addressLine =
                        address.getAddressLine(0) ?: query

                    "$addressLine\n" +
                            "Latitude: $latitude\n" +
                            "Longitude: $longitude"
                }
            } catch (exception: Exception) {
                "Geocoding failed: ${exception.localizedMessage}"
            }
        }
    }

    suspend fun reverseGeocode(
        geocoder: Geocoder,
        latitude: Double,
        longitude: Double
    ): String {
        return withContext(Dispatchers.IO) {
            try {
                val addresses = geocoder.getFromLocation(
                    latitude,
                    longitude,
                    1
                )

                val address = addresses?.firstOrNull()

                if (address == null) {
                    "No address found for these coordinates."
                } else {
                    address.getAddressLine(0)
                        ?: "Address found, but no address line is available."
                }
            } catch (exception: Exception) {
                "Reverse geocoding failed: ${exception.localizedMessage}"
            }
        }
    }
}
@Composable
fun GeocoderApp() {
    val context = LocalContext.current
    val geocoder = Geocoder(context, Locale.getDefault())
    val service = GeocodeService()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ForwardGeocoder(service, geocoder)
        ReverseGeocoder(service, geocoder)
    }
}

@Composable
fun ForwardGeocoder(service: GeocodeService, geocoder: Geocoder) {
    val scope = rememberCoroutineScope()

    var query by remember {
        mutableStateOf("")
    }

    var resultText by remember {
        mutableStateOf("Enter a place or address.")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Forward Geocoding")

            TextField(
                value = query,
                onValueChange = { query = it },
                label = {
                    Text("Place or address")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    scope.launch {
                        resultText = service.forwardGeocode(
                            geocoder = geocoder,
                            query = query
                        )
                    }
                },
                enabled = query.isNotBlank()
            ) {
                Text("Find Coordinates")
            }

            Text(resultText)
        }
    }
}

@Composable
fun ReverseGeocoder(
    service: GeocodeService,
    geocoder: Geocoder
) {
    val scope = rememberCoroutineScope()

    var latitudeText by remember {
        mutableStateOf("")
    }

    var longitudeText by remember {
        mutableStateOf("")
    }

    var resultText by remember {
        mutableStateOf("Enter latitude and longitude.")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Reverse Geocoding")

            TextField(
                value = latitudeText,
                onValueChange = { latitudeText = it },
                label = {
                    Text("Latitude")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            TextField(
                value = longitudeText,
                onValueChange = { longitudeText = it },
                label = {
                    Text("Longitude")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    val latitude = latitudeText.toDoubleOrNull()
                    val longitude = longitudeText.toDoubleOrNull()

                    if (latitude == null || longitude == null) {
                        resultText = "Please enter valid numbers."
                        return@Button
                    }

                    if (latitude !in -90.0..90.0) {
                        resultText = "Latitude must be between -90 and 90."
                        return@Button
                    }

                    if (longitude !in -180.0..180.0) {
                        resultText = "Longitude must be between -180 and 180."
                        return@Button
                    }

                    scope.launch {
                        resultText = service.reverseGeocode(
                            geocoder = geocoder,
                            latitude = latitude,
                            longitude = longitude
                        )
                    }
                },
                enabled = latitudeText.isNotBlank() &&
                        longitudeText.isNotBlank()
            ) {
                Text("Find Address")
            }

            Text(resultText)
        }
    }
}