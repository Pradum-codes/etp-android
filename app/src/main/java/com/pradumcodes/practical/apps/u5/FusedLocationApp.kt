package com.pradumcodes.practical.apps.u5

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun FusedLocationApp() {
    val context = LocalContext.current
    val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    val scope = rememberCoroutineScope()

    val hasFineLocationPermission =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    val hasCoarseLocationPermission =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    val hasLocationPermission =
        hasFineLocationPermission || hasCoarseLocationPermission

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Location Services",
            style = MaterialTheme.typography.headlineSmall
        )

        LastLocationCard(
            scope = scope,
            fusedLocationClient = fusedLocationClient,
            hasLocationPermission = hasLocationPermission
        )

        ContinuousLocationCard(
            fusedLocationClient = fusedLocationClient,
            hasLocationPermission = hasLocationPermission
        )
    }
}

@SuppressLint("MissingPermission")
@Composable
fun LastLocationCard(
    scope: CoroutineScope,
    fusedLocationClient: FusedLocationProviderClient,
    hasLocationPermission: Boolean
) {
    var location by remember {
        mutableStateOf<Location?>(null)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Last Known Location",
                style = MaterialTheme.typography.titleMedium
            )

            Button(
                onClick = {
                    if (hasLocationPermission) {
                        scope.launch {
                            location = fusedLocationClient.lastLocation.await()
                        }
                    }
                }
            ) {
                Text("Get Last Location")
            }

            if (!hasLocationPermission) {
                Text("Location permission is required.")
            } else if (location == null) {
                Text("No location available.")
            } else {
                Text(
                    text = "Latitude: ${location!!.latitude}\n" +
                            "Longitude: ${location!!.longitude}"
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun ContinuousLocationCard(
    fusedLocationClient: FusedLocationProviderClient,
    hasLocationPermission: Boolean
) {
    var location by remember {
        mutableStateOf<Location?>(null)
    }

    var isTracking by remember {
        mutableStateOf(false)
    }

    var locationCallback by remember {
        mutableStateOf<LocationCallback?>(null)
    }

    fun startLocationUpdates() {
        if (!hasLocationPermission || isTracking) {
            return
        }

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L
        )
            .setMinUpdateIntervalMillis(2500L)
            .setMinUpdateDistanceMeters(5f)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(
                result: LocationResult
            ) {
                location = result.lastLocation
            }
        }

        locationCallback = callback

        fusedLocationClient.requestLocationUpdates(
            request,
            callback,
            Looper.getMainLooper()
        )

        isTracking = true
    }

    fun stopLocationUpdates() {
        locationCallback?.let { callback ->
            fusedLocationClient.removeLocationUpdates(callback)
        }

        locationCallback = null
        isTracking = false
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Continuous Location Updates",
                style = MaterialTheme.typography.titleMedium
            )

            if (!hasLocationPermission) {
                Text("Location permission is required.")
            } else {
                Button(
                    onClick = {
                        if (isTracking) {
                            stopLocationUpdates()
                        } else {
                            startLocationUpdates()
                        }
                    }
                ) {
                    Text(
                        if (isTracking) {
                            "Stop Updates"
                        } else {
                            "Start Updates"
                        }
                    )
                }

                if (location == null) {
                    Text(
                        if (isTracking) {
                            "Waiting for location updates..."
                        } else {
                            "Updates are stopped."
                        }
                    )
                } else {
                    Text(
                        text = "Latitude: ${location!!.latitude}\n" +
                                "Longitude: ${location!!.longitude}"
                    )
                }
            }
        }
    }
}