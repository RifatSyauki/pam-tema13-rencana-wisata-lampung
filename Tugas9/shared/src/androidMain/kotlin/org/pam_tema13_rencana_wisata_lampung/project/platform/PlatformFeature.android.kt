package org.pam_tema13_rencana_wisata_lampung.project.platform

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager

private const val LOCATION_PERMISSION_REQUEST = 840
private var activeActivity: Activity? = null
private var pendingLocationResult: ((String) -> Unit)? = null

fun registerPlatformActivity(activity: Activity) {
    activeActivity = activity
}

fun handleLocationPermissionResult(requestCode: Int, granted: Boolean) {
    if (requestCode != LOCATION_PERMISSION_REQUEST) return
    val callback = pendingLocationResult ?: return
    pendingLocationResult = null
    callback(if (granted) lastKnownLocation() else "Izin lokasi ditolak. Aplikasi tetap dapat digunakan tanpa lokasi.")
}

actual fun requestCurrentLocation(onResult: (String) -> Unit) {
    val activity = activeActivity
    if (activity == null) {
        onResult("Fitur lokasi belum siap.")
        return
    }

    if (activity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    ) {
        onResult(lastKnownLocation())
        return
    }

    pendingLocationResult = onResult
    activity.requestPermissions(
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
        LOCATION_PERMISSION_REQUEST,
    )
}

@Suppress("MissingPermission", "DEPRECATION")
private fun lastKnownLocation(): String {
    val context = activeActivity ?: return "Fitur lokasi belum siap."
    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val location = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .firstNotNullOfOrNull(manager::getLastKnownLocation)
        if (location == null) {
            "Izin lokasi diberikan, tetapi lokasi terakhir belum tersedia."
        } else {
            "Lokasi terakhir: ${location.latitude}, ${location.longitude}"
        }
    } catch (_: SecurityException) {
        "Izin lokasi tidak tersedia. Aplikasi tetap dapat digunakan."
    }
}
