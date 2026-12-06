package com.bookloop.app.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun DeviceLocationButton(onLocation: (Double, Double) -> Unit) {
    val context = LocalContext.current
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var signal by remember { mutableStateOf<CancellationSignal?>(null) }
    val latestCallback by rememberUpdatedState(onLocation)
    DisposableEffect(Unit) { onDispose { signal?.cancel() } }
    fun locate() {
        busy = true
        message = "Finding location…"
        try {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = manager.getProviders(true).filter { it != LocationManager.PASSIVE_PROVIDER }
            val preferred = providers.firstOrNull { it == LocationManager.GPS_PROVIDER && context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED }
                ?: providers.firstOrNull { it == LocationManager.NETWORK_PROVIDER } ?: providers.firstOrNull()
            if (preferred == null) { busy = false; message = "Turn on location services or enter coordinates."; return }
            if (Build.VERSION.SDK_INT >= 30) {
                val cancellation = CancellationSignal()
                signal = cancellation
                manager.getCurrentLocation(preferred, cancellation, context.mainExecutor) { location ->
                    busy = false
                    if (location == null) message = "Location unavailable. Enter coordinates manually."
                    else { message = "Location selected. Check that it is your intended pickup point."; latestCallback(location.latitude, location.longitude) }
                }
            } else {
                val location = providers.mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }.maxByOrNull { it.time }
                busy = false
                if (location == null) message = "No recent location. Enter coordinates manually."
                else { message = "Last known location selected. Verify the pickup point."; latestCallback(location.latitude, location.longitude) }
            }
        } catch (_: Exception) { busy = false; message = "Location unavailable. Enter coordinates manually." }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.any { it }) locate() else message = "Location permission denied. Manual coordinates still work."
    }
    Column {
        OutlinedButton(enabled = !busy, onClick = {
            if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) locate()
            else permission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }) { Text("Use my current location") }
        if (message.isNotBlank()) Text(message)
    }
}

fun openPickupMap(context: Context, latitude: Double, longitude: Double) {
    try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + latitude + "," + longitude + "?q=" + latitude + "," + longitude))) }
    catch (_: Exception) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/?mlat=" + latitude + "&mlon=" + longitude + "#map=16/" + latitude + "/" + longitude))) }
    }
}
