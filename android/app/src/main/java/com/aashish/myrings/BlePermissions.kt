package com.aashish.myrings

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Runtime permissions the ring needs, per Android version.
 *  - Android 12+ (API 31): "Nearby devices" (BLUETOOTH_SCAN / BLUETOOTH_CONNECT), plus notifications on 13+.
 *  - Android 10-11 (API 29-30): those permissions don't exist. Connecting needs only the install-time
 *    BLUETOOTH permission, but finding a ring in a Bluetooth scan requires location permission, and the phone's
 *    Location setting switched on. The app never reads location.
 */
object BlePermissions {
    private val modern = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** What the app asks for when it starts. */
    fun toRequest(): Array<String> = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.POST_NOTIFICATIONS)
        modern -> arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        else -> arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun granted(ctx: Context, p: String) = ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED

    /** Everything needed to use the app, including finding a new ring. */
    fun canUseRings(ctx: Context): Boolean =
        if (modern) granted(ctx, Manifest.permission.BLUETOOTH_SCAN) && granted(ctx, Manifest.permission.BLUETOOTH_CONNECT)
        else granted(ctx, Manifest.permission.ACCESS_FINE_LOCATION)

    /** Enough to talk to a ring that's already paired (background sync connects by address, no scan). */
    fun canConnect(ctx: Context): Boolean = if (modern) granted(ctx, Manifest.permission.BLUETOOTH_CONNECT) else true

    /** On Android 10-11 a Bluetooth scan returns nothing while the phone's Location setting is off. */
    fun scanBlockedByLocationOff(ctx: Context): Boolean {
        if (modern) return false
        val lm = ctx.getSystemService(LocationManager::class.java) ?: return false
        return !lm.isLocationEnabled
    }

    val explanation: String
        get() = if (modern) "My Rings talks to your ring over Bluetooth. Nothing is sent to the internet."
        else "My Rings talks to your ring over Bluetooth. On Android 10 and 11, finding a Bluetooth device requires the " +
            "location permission; the app never reads your location, and nothing is sent to the internet."
}
